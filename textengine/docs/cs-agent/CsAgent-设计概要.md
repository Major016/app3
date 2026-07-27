# CS Agent 设计概要

> 从多角色 Agent、Skills 渐进式加载、工具按需加载、多级意图 Prompt 缓存、会话记忆与异步持久化五个维度，提炼设计中的重点。

---

## 一、多角色扮演的 Agent 设计

**L1/L2 双层分治，一个 Agent 两种人格**

- 不是两个独立 Agent，而是同一个 ReAct 引擎通过 Redis 会话状态切换角色：L1"小还"处理常规问题（maxLoops=4），L2"小呗"处理复杂问题（maxLoops=5）。省去多 Agent 编排的复杂度。
- L1→L2 升级采用**跨轮延迟生效**：当前轮仅写状态后退出，下一轮自然加载 L2 的 Prompt/工具集/循环上限。避免循环中途切换导致上下文撕裂。
- 会话终止（转人工/超范围）时同步清除 Redis 状态，下次对话从 L1 全新开始，不被历史上下文污染。

**手动 ReAct 而非框架托管**

- 自建循环获得对 Prompt 注入时机、工具列表、退出条件的完全控制权。
- 三层退出判定清晰无歧义：无 tool_calls → 直接输出；控制流工具 → 执行后退出；业务工具 → 继续循环。
- 最后一轮 Prompt 层强制回答 + 代码层兜底取 text，双保险防无限循环。

---

## 二、Skills 渐进式加载

**三层渐进式加载：Metadata → Content → Reference**

- **第一层 Metadata**：System Prompt 始终携带所有 SKILL 的元数据摘要（`skill_meta_list`：name + type + description），LLM 据此匹配用户意图，调用 `i_set_skill_tool` 激活目标 SKILL。轻量、常驻，不占上下文。
- **第二层 Content**：SKILL 激活后，将该 SKILL 的核心知识内容注入 System Prompt，工具列表同步收缩为该 SKILL 声明的子集。**知识域和工具域同时聚焦**，从根源上减少幻觉和误调用。
- **第三层 Reference**：具体问题 → 加载对应 Reference 详情；泛化问题 → 只加载 SKILL.md 概述。按需加载，避免一次性灌入全部 Reference 撑爆上下文。

每一层只在需要时才加载下一层，逐步细化上下文，兼顾准确率和 Token 成本。

**三级缓存 + 启动预热，消除运行时 IO**

- Caffeine 两级缓存：列表（100 条/60min）+ 详情（1000 条/60min），分离高频小数据与低频大数据。
- 远程获取完整 SKILL 后本地按 refNames 过滤，相同 SKILL 不因 refNames 不同产生多份缓存。
- 启动时 `ApplicationReadyEvent` + `@Async` 异步两阶段预热（metadata → details），首个请求即命中。

---

## 三、工具按需加载及自主工具

**三分类命名规范，命名即策略**

| 前缀   | 类型 | 行为 |
|------|------|------|
| `i_` | 内部控制（升级/转人工/SKILL 管理） | 触发流程跳转，不持久化到 ChatMemory |
| `w_` | 写操作（退订/创建工单） | 执行后自动清空前序查询缓存 |
| `r_` | 查询（账户/订单查询） | 结果缓存到 ChatMemory 跨轮复用 |

命名约定零配置驱动缓存裁剪和持久化策略，无需额外元数据标注。

**每次 LLM 调用动态裁剪工具列表**

每次调用大模型前，根据当前会话状态动态判断只传递当前需要的 tools，而非全量传递：

- **无 SKILL 激活** → 仅传递 5 个控制/管理工具（`i_set_skill_tool`、`i_escalate_to_l2_tool` 等）
- **SKILL 激活后** → 仅传递该 SKILL 声明的业务工具 + 5 个常驻工具
- **L1 vs L2** → 工具集不同（L1 有升级工具，L2 有转人工工具）

效果：减少每次请求的 tools JSON 体积（省 Token），收窄 LLM 选择空间（降幻觉概率、提升工具调用准确率）。

**双轨注册，统一调度**

- **注解式**（`@Tool` 反射）：适合内部控制工具，Java 实现。
- **配置式**（JSON 声明 + HTTP）：适合业务 API 工具，运营通过配置中心自助增删改，零代码上线。
- `fixedParams`（固定参数）/ `contextParams`（从 AgentContext 自动提取 UID 等）对 LLM 不可见，执行时自动注入。减少 Token 消耗和安全暴露面。

**工具结果跨轮缓存复用**

将业务工具的 AI_TOOL_CALL 和 TOOL_RESULT 持久化到 ChatMemory，下一轮 LLM 可见历史结果。三层缓存控制：

1. **SKILL 切换** → 清空全部工具缓存（防跨场景数据污染）
2. **`w_` 操作执行** → 清空操作点之前的查询缓存（数据已变更，历史查询失效）
3. **Prompt 层引导** → 检测到有工具结果时注入"优先复用已有结果"提示

效果：减少重复工具调用 → 省 API 成本 + 降响应延迟。

**失败容错**

- 单个工具失败封装为结构化错误反馈给 LLM，不中断循环，由 LLM 自主决定重试/换策略/直接回答。

---

## 四、多级意图及高效缓存的 Prompt 设计

**三级意图识别，宁可多问不误判**

1. 句式模式硬匹配（"帮我查" → 查询，"帮我退" → 办理）
2. Skill 元数据语义匹配
3. 上下文指代消解兜底
4. 不符合查询和办理的一律归入咨询，默认安全分类

**防幻觉硬约束**

- 知识来源限定：只能使用 `skill_content`，明确禁止编造支付方式、操作路径、业务规则。
- 格式约束：50-100 字、禁标题/加粗/列表/编号，强制口语化。从格式层面压制长篇编造。
- 控制流工具必须同时输出 content + tool_call，杜绝"只调工具不回复用户"的静默行为。

**静态在前、动态在后，最大化前缀缓存命中**

```
基础 Prompt（静态）→ Skills Metadata（静态）→ Active Skill 内容（半静态）→ 用户状态（动态）→ 工具复用提示（动态）
```

同一会话级别和 SKILL 组合下，前缀不变，可被 LLM API Prompt Cache 复用，直接降低 Token 计费。

**Prompt 模板预加载 + 热更新**

- `@PostConstruct` 一次性加载到内存 Map，运行时零 IO。提供 `reload()` 方法支持热更新。

---

## 五、会话记忆管理及异步持久化

**跨对话的会话级记忆（Redis）**

- `cs:agent:session:{sessionId}` Hash 聚合会话全量状态（level、active_skills、user_id 等），原子读写，跨对话持久保持。
- 对话历史 Redis List 存储最近 20 条消息（含 AI_TOOL_CALL / TOOL_RESULT），下一轮对话 LLM 可见历史工具结果，避免重复调用。
- 滑动窗口 TTL（30min）：每次交互自动续期，空闲自动过期，无需后台清理。

**单次对话多轮 ReAct 循环的内存管理**

- 循环内 AgentContext 全程驻留内存，承载当前轮的 messages、工具调用结果、SKILL 状态快照，零 IO 开销。
- 每轮循环后检测 SKILL 变更（`snapshotSkillKeys` + `hasSkillsChanged`），变更时就地替换 SystemMessage，下一轮即生效，无需重建完整上下文。
- 循环结束后一次性异步写回 Redis（`CompletableFuture.runAsync`），而非每轮都写，减少 Redis 交互次数。

**异步持久化，降低主流程时延**

- Message / ToolCall / LlmTrace 三类事件通过 Spring Event + `@Async` 专用线程池写入 MySQL，主流程不等待 DB 写入。
- 发布/消费两端均 try-catch 隔离，DB 写入失败不影响用户响应。
- ChatMemory 保存使用专用线程池（CallerRunsPolicy 降级同步），缓存写入失败不影响当前轮返回。

**全方位降级**

- Redis 异常 → 返回安全默认值（L1 / 空 Map），不抛异常。
- 分布式锁 Redis 故障 → 降级为无锁执行，保可用性。
- 锁租期动态计算（`maxLoops × timeout × 1.2`），L1/L2 差异化，不提前释放也不长期占用。

---

## 设计原则总结

| 原则             | 核心体现 |
|----------------|---------|
| **按需加载，渐进披露**  | Skills 三层递进加载（Metadata→Content→Reference）、工具列表按会话状态动态裁剪、Reference 按问题粒度选择性加载 |
| **Token 即成本**  | 隐藏参数对 LLM 不可见、Prompt 静态前缀最大化缓存命中、工具结果跨轮复用减少重复调用 |
| **准确率靠约束**     | 三级意图识别兜底安全分类、SKILL 限定知识域防幻觉、回复格式硬约束压制编造 |
| **异步解耦，可用性优先** | 持久化全异步不阻塞主流程、Redis 故障降级无锁执行、单工具/单 SKILL 失败不中断整体流程 |
