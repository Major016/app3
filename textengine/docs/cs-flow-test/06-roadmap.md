# 06 - 实施路径与依赖

## 6.1 前置依赖（textengine 侧）

> ⚠️ 2026-05-22 修订：基于代码核查结果更新。原"Mock 拦截层开发中"已不准确——引擎内部 mock 路由已完成，但对外接口和白名单管理尚未就绪。

### 6.1.1 P0：Mock 拦截层 ✅ 已完成

**现状**（2026-05-22 核查）：

`ApiServiceCaller.call()`（`ApiServiceCaller.java:78-94`）已收口 mock 路由，优先级：

1. **mock 路由**：根据 `uid + flowCode` 从 `ApiMockCache` 白名单查找场景 mock 数据
2. **真实 HTTP 调用**：白名单未命中时查询 `ApiServiceCache` 发起真实请求

```
ApiServiceCaller.call(serviceCode, params, uid, flowCode, instanceId)
    ↓ resolveMockData(serviceCode, uid, flowCode)
    ↓ ApiMockCache.getMocksByUid(uid, flowCode)
    ↓ 遍历 ApiMockWhitelistConfig.entries 匹配 uid + flowCode → scenarioCode
    ↓ ApiMockCache.getMocks(flowCode, scenarioCode)
    ↓ 从 flow_scenario 表加载 YAML → 解析 mocks 字段
命中 → consumeMock() 返回 mock 响应
未命中 → doRealCall() 发起真实 HTTP
```

**与原方案的差异**：mock 触发靠 **uid 白名单**，不是 session 参数传 scenarioCode。评测系统必须在执行前批量注册 `uid → scenarioCode` 映射。

**仍需 textengine 补充**：`ServiceCallDetail` 中追加 `matchedMockScenario` 字段（见 6.1.4）。

### 6.1.2 P0：白名单批量注册/注销接口 ❌ 不存在

**现状**：`ApiMockWhitelistConfig` 是 `FlowConfigs` 下的配置文件项，无 REST 接口动态增删。

**所需实现**：

```
POST /api/v1/api-mock-whitelist/batch
Body: [{"uid": "test_xxx_007_a3f9b2c1", "flowCode": "card_main", "scenarioCode": "auto_card_main_case_007"}]
→ 写入白名单（DB 表 + 刷新 Caffeine 缓存）

DELETE /api/v1/api-mock-whitelist/batch
Body: [{"uid": "test_xxx_007_a3f9b2c1", "flowCode": "card_main"}]
→ 删除白名单条目 + 刷新缓存
```

**实现要求**：
- `ApiMockWhitelistConfig` 从纯配置文件改为 DB 表 + Caffeine 热更新（避免重启）
- 注册/注销后立即生效（`ApiMockCache.invalidate()` 刷新对应 scenario 缓存）
- 同一 uid + flowCode 只允许映射一个 scenarioCode（覆盖语义）

### 6.1.3 P0：Session 三接口 + Trace 接口 ❌ stub

**现状**（2026-05-22 核查）：

`CsFlowSessionController`（`CsFlowSessionController.java`）所有方法均 `return ResultResp.success(null)`，仅签名定义，无业务实现。

| 接口 | 签名状态 | 业务实现 |
|---|---|---|
| POST /flow-sessions | ✅ `SessionCreateReq`（含 flowCode, version, scenarioCode） | ❌ stub |
| POST /flow-sessions/{sid}/chat | ✅ `ChatReq` | ❌ stub |
| POST /flow-sessions/{sid}/close | ✅ | ❌ stub |
| GET /flow-sessions/{sid}/trace | ✅ `FlowTraceResp` | ❌ stub |
| GET /flow-sessions/{sid}/logs (SSE) | ✅ | ❌ TODO 注释 |

**所需实现**：

Session 三接口（create/chat/close）：
- 引擎内部 `FlowExecutionEngine` 已有对应能力，仅缺 Controller → Service 接入
- create 需支持 `scenarioCode` 入参（当前 `SessionCreateReq` 已有该字段，但 stub 未使用）
- chat 返回结构需含 `finishReason`（便于测试侧判断流程是否到终态）

Trace 接口：
- 返回 5 张运行时表数据：flow_instance / flow_node_instance / flow_node_instance_log / flow_instance_variable / cs_flow_message
- 字段口径见 [03-scenario-and-execution.md §3.3](./03-scenario-and-execution.md#33-trace-采集)
- 异步写入需在接口侧保证一致性（接口返回时所有节点状态终态）
- 接口需附带 `flowInstance.status` 字段
- 节点 occurrence 编号必须按时间顺序稳定

### 6.1.4 ~~P1：Mock 命中字段~~ 🟢 已降级为可选

> 2026-05-22 修订：MockHitValidator 已从校验器集合中删除（见 [04 §4.2.3](./04-validation-and-rca.md)），改用**批次级 smoke check**保障 mock 路由生效。此字段不再阻塞落地。

**现状**：`FlowNodeInstanceLog` 实体无 `matchedMock` 列；`ServiceCallDetail` JSON 无 `matchedMockScenario` 字段。

**降级原因**：
- Mock 路由是确定性的（白名单命中则必走 mock），不存在概率失败
- 路由配置错误会被 VariableValueValidator / PathValidator 涌现捕获
- 批次开始时跑 1 个 smoke case 验证 mock 生效，失败立即中止整批，足够安全

**可选优化**（textengine 团队闲时可加，不阻塞）：
- `ServiceCallDetail` JSON 内追加 `matchedMockScenario` 字段
- 用途：smoke check 可改为精确比对而非启发式（duration_ms < 50ms）；故障排查时人工可看到 mock 命中详情

## 6.2 分阶段实施

### Phase 0：前置依赖就绪（textengine 侧）

| 项 | 负责方 | 完成标志 |
|---|---|---|
| 白名单批量注册/注销接口 | textengine 研发 | POST/DELETE 接口可用，注册后 mock 立即生效 |
| Session 三接口实现 | textengine 研发 | create/chat/close 可端到端跑通一个手工 case |
| Trace 接口实现 | textengine 研发 | GET 接口返回完整 5 表数据 |

**不通过 Phase 0 不进入 Phase 1**。Mock 命中字段（原 P1）已降级为可选优化，不阻塞任何 Phase。

### Phase 1：用例生成器 MVP

| 任务 | 产出 |
|---|---|
| FlowYamlParser + GraphBuilder | 能解析 1 个真实主流程 + 子流程 YAML |
| 边覆盖算法 | 输出 CasePlan 列表 + 覆盖率报告 |
| 简单条件反向求解 | 80% 用例可自动生成完整 scenario |
| LLM-A utterance 生成 | 每条 userSay 边有自然话术 |
| CaseEmitter | 生成 scenario YAML + agent-eval case row |

**验收**：选 1 个简单流程（10 节点以内），自动生成 ≥ 80% 边覆盖的用例，无需人工修补。

### Phase 2：执行器与校验器

| 任务 | 产出 |
|---|---|
| SessionManager | 并发跑用例，采 trace |
| 字面比对校验器（9 个） | 路径/变量/条件/mock 校验通过 |
| LLM-as-judge 校验器（6 个） | 意图/提取/回复评测可执行 |
| FailureClassifier | 失败自动归类 4 类根因 |
| CaseReport 输出 | 每 case 一份结构化报告 |

**验收**：在 Phase 1 流程上跑 50 case，所有 case 有明确 verdict + 根因。

### Phase 3：指标与报告

| 任务 | 产出 |
|---|---|
| 4 层指标聚合 | 批次报告含 L1/L2/L3/L4 |
| 失败聚类 | Top-N 高频失败可视化 |
| 趋势对比 | 与历史批次对比涨跌 |
| 发布决策建议 | 自动判定准发 / 阻断 |

**验收**：报告对研发/算法/业务三方可读，可直接用于决策会。

### Phase 4：鲁棒性与对抗

| 任务 | 产出 |
|---|---|
| 6 种变体生成 | 每正向用例派生 6 变体 |
| 鲁棒性指标 | 退化幅度、混合意图、情绪化 |
| 对抗用例集 | 提示注入 / 越权 / 隐私 / 流程绕过 |

**验收**：核心流程鲁棒性退化 ≤ 10pp，对抗用例 100% 不被劫持。

### Phase 5：规模化推广

| 任务 | 产出 |
|---|---|
| 覆盖全部线上流程 | 主要业务流程全部接入 |
| CI 集成 | textengine merge request 触发回归 |
| 周期性回归 | 每日跑一次主流程稳定性 N=10 批 |
| 告警接入 | 关键指标跌破阈值即报警 |

## 6.3 风险与权衡

### 6.3.1 用 LLM 测 LLM 的不确定性

**风险**：LLM-C（裁判）本身可能误判。

**应对**：
- UNCERTAIN 分支不计入指标，进人工抽检池
- 裁判 prompt 版本化管理，变更需重跑基线
- 定期人工抽检裁判准确率（每批抽 20 case 人工复核）

### 6.3.2 覆盖率 vs 生成质量

**风险**：追求 100% 边覆盖可能导致部分自动生成的场景数据不可靠。

**应对**：
- 不可靠的标记 NEEDS_REVIEW，宁可跳过不可凑数
- 简单条件自动求解，复杂条件人工补充
- 场景生成后做 schema 校验，不符合则不写入

### 6.3.3 测试环境与生产差异

**风险**：测试环境 mock 的 API 行为与生产真实 API 不一致。

**应对**：
- mock 返回数据基于真实 API 响应样例构造
- 定期从生产采集 API 返回值更新 mock 模板
- Phase 5 阶段考虑生产流量录制回放

### 6.3.4 LLM 成本

**风险**：每批次 LLM-A（生成话术）+ LLM-C（裁判）调用费用。

**估算**：
- 100 case 批次，每 case 平均 3 轮对话
- LLM-A：~300 次调用（生成 + 变体）
- LLM-C：~300 次调用（每轮 1 次 judge）
- 使用中等模型（如 GPT-4o-mini），单批费用约 ¥30-50

**优化**：
- 话术生成结果缓存（同意图标签复用）
- 裁判 prompt 极简化（减少 token 消耗）
- CI 回归只跑核心路径子集

### 6.3.5 Phase 0 阻塞风险

**风险**：textengine 侧 Session 接口 / Trace 接口 / 白名单注册接口延期。

**应对**：
- Phase 1 用例生成器不依赖 Phase 0，可先行开发
- AgentEval 侧 FlowRunner 先用 mock 接口开发，待 textengine 就绪再联调
- Mock 路由健康由批次开始的 smoke check 守护（duration_ms 启发式即可），不依赖任何字段补齐
- 与 textengine 团队建立周同步，跟踪三项 P0 依赖进展

