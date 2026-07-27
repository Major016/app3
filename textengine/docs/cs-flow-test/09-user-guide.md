# 09 - AgentEval 流程评测用户操作指南

> 面向 AgentEval 平台用户的 textengine 流程引擎评测操作手册。
> 涵盖用例设计、字段说明、任务执行、系统配置全流程。

---

## 1. 前置准备：系统配置

### 1.1 新增 TextEngine 代理配置（`eval_agent_config`）

在 **Agent 管理** 页面新增一条配置，标记代理类型为 `textengine`：

| 配置项 | 说明 |
|---|---|
| **名称** | 如 `textengine-SIT` |
| **协议类型** | `http_sse` — textengine 返回流式响应 |
| **Base URL** | textengine 服务地址，如 `http://textengine.sit.caijj.net` |
| **请求模板** | 固定模板，实际 session 创建由 FlowRunner 动态构造 |
| **响应提取路径** | `$.reply` — 从 textengine chat SSE 响应中提取机器人回复文本 |
| **会话模式** | `aiflow` — 实际执行时 FlowRunner 会覆盖此模式，使用 textengine session 接口 |

### 1.2 配置裁判 LLM 资源（`eval_llm_config`）

在 **设置 → LLM 配置** 页新增两条记录：

| LLM 角色 | 用途 | 模型建议 | 约束 |
|---|---|---|---|
| **裁判 LLM** | LLM-C，评测回复质量/意图/参数提取 | GPT-4o / DeepSeek-V3 | **必须与被测 textengine 内部 LLM 使用不同模型** |
| **话术生成 LLM** | LLM-A，自动生成 userSay 话术 | GPT-4o-mini / DeepSeek-V3 | 降低生成成本 |

> ⚠️ **硬约束**：裁判 LLM 与被测 LLM 必须使用不同模型，避免同模型"自己骗自己"。

### 1.3 配置裁判模板（`eval_judge_template`）

在 **裁判模板** 页新增 3 个流程评测专用的 judge 模板：

| 模板名称 | test_type | judge_type | 用途 | 触发节点 |
|---|---|---|---|---|
| `flow_intent_match` | `flow` | `llm_binary` | 判断 reply 节点的意图分类是否合理 | reply(LLM) → userSay 边 |
| `flow_param_extract` | `flow` | `llm_binary` | 判断 callApi/fillSlot 参数提取准确度 | callApi(collect) / fillSlot |
| `flow_reply_quality` | `flow` | `llm_score` | 评估 LLM 回复的相关性/准确性/得体性/简洁性 | reply(LLM) |

**每个模板的 `llm_config_id` 必须绑定§1.2 中的裁判 LLM。**

#### 模板 prompt 内容参考

**flow_intent_match**：
```
你是对话系统质量评估专家。

【用户输入】{user_utterance}
【可选意图】
{intent_list}
【系统选择的意图】{predicted_intent}

请判断系统选择是否正确：
- PASS：选择正确，含选 default 兜底的合理情况
- FAIL：选择明显错误
- UNCERTAIN：用户表达确实模糊，无法判断对错

输出 JSON：{"verdict":"PASS|FAIL|UNCERTAIN","reason":"..."}
```

**flow_param_extract**：
```
你是参数提取质量评估专家。

【用户输入】{user_utterance}
【期望参数】{expected_params}
【系统提取参数】{extracted_params}

判断标准：
- PASS：提取参数与期望参数语义等价（允许格式差异，如"明天" vs "2026-05-22"）
- FAIL：缺失关键字段或字段值错误
- UNCERTAIN：用户输入本身有歧义

输出 JSON：{"verdict":"...","missing":[...],"wrong":[...],"reason":"..."}
```

**flow_reply_quality**：
```
你是客服回复质量评估专家。

【对话历史】{history}
【机器人回复】{bot_reply}
【业务上下文】{business_context}

请从以下维度评估：
1. 相关性：是否回应了用户当前的诉求
2. 准确性：信息是否与业务上下文一致
3. 得体性：语气是否自然、礼貌
4. 简洁性：是否无冗余信息

任一维度严重不足判 FAIL，全部合格判 PASS，边缘情况 UNCERTAIN。
输出 JSON：{"verdict":"...","dimension_scores":{...},"reason":"..."}
```

### 1.4 配置提示词模板（`eval_prompt_template`）

在 **设置 → 提示词模板** 页新增流程评测的 judge prompt：

| prompt_type | domain | test_type | 内容要点 |
|---|---|---|---|
| `judge_batch` | `客服` | `flow` | 裁判系统提示词，供 JudgeOrchestrator 统一 LLM 批量评测调用 |
| `case_gen` | `客服` | `flow` | 用例生成时 LLM-A 的话术生成 system prompt |

`judge_batch` 需包含对 3 类评测维度的统一指引；`case_gen` 需包含"你是真实用户"的话术生成 prompt（参考 [02-case-generation §2.4.6](./02-case-generation.md)）。

### 1.5 配置标签维度（`eval_label_config`）

在 **标签管理** 页，为 `test_type=flow` 新增维度值：

| dimension | 可选值 | 用途 |
|---|---|---|
| **scenario** | 业务场景枚举（如 `额度咨询` / `卡推荐` / `还款指引`） | 报告按场景分组统计 |
| **response_class** | `主路径` / `兜底分支` / `转人工` / `升级` / `异常终止` | 按路径类型分组统计 |

---

## 2. 用例设计

### 2.1 流程用例核心字段

流程评测用例复用 `eval_test_case` 表，通过 `test_type = "flow"` 区分。

#### 2.1.1 表直接字段

| 字段 | 说明 | 必填 | 示例 |
|---|---|---|---|
| **test_type** | 固定填 `"flow"` | ✅ | `flow` |
| **case_no** | 用例编号 | ✅ | `eval_cardMain_007` |
| **title** | 业务场景描述（10-20字，不出现"测试"/"用例"等词） | ✅ | `白金卡用户咨询推荐主路径` |
| **flow_code** | 主流程编码 | ✅ | `cardMain` |
| **scenario_code** | textengine 端场景编码 | ✅ | `auto_cardMain_case_007` |
| **domain** | 业务域 | ✅ | `增值` / `还款` / `通用` |
| **tags** | 逗号分隔标签 | 否 | `核心,回归,负向` |
| **priority** | 优先级 | ✅ | `P0` / `P1` / `P2` |
| **expected_strategy** | 期望的流程路径摘要（人工可读，非机器校验） | 否 | `start→replyAsk→fillSlot→callApi→return` |
| **is_active** | 软删除标记 | ✅ | `1`（默认启用） |

#### 2.1.2 metadata\_ 内字段（JSON）

所有流程特有字段写入 `metadata_` JSON：

```json
{
  "uid": "test_cardMain_007_a3f9b2c1",
  "kind": "positive",
  "target_edge": ["callApi_card", "reply_list"],
  "initial_context": {
    "user.level": "VIP",
    "user.age": 35
  },
  "input_sequence": [
    {"node": "ask_cardType", "text": "我想办张白金卡"},
    {"node": "confirm", "text": "好的就这个"}
  ],
  "expected_path": [
    "start_1", "reply_ask", "callApi_card", "reply_list", "return_1"
  ],
  "expected_validators": [
    {"type": "PathValidator"},
    {"type": "FlowStatusValidator", "expected_status": "COMPLETED"},
    {"type": "TurnCountValidator", "min_turns": 2, "max_turns": 4, "severity": "warning"},
    {"type": "ReplyQualityJudge", "node": "reply_list",
     "dimensions": ["relevance", "accuracy", "politeness", "conciseness"],
     "business_context": "白金卡用户咨询推荐主路径"},
    {"type": "VariableValueValidator", "variable": "slot.cardType",
     "expected_value": "白金卡", "match": "equals", "is_core": true}
  ],
  "variant_of": null,
  "manual_overrides_validators": false
}
```

#### 2.1.3 命名规则

| 项 | 规则 | 示例 |
|---|---|---|
| case_no | `eval_<flowCode>_<seq>` | `eval_cardMain_007` |
| scenario_code | `auto_<flowCode>_case_<seq>` | `auto_cardMain_case_007` |
| uid | `test_<flowCode>_<seq>_<uuid8>` | `test_cardMain_007_a3f9b2c1` |

> ⚠️ scenario_code 长度限制：DB 限制 VARCHAR(64)，flowCode 过长时自动截断前 40 字符并附加 hash 后缀保证唯一。

### 2.2 各字段详解

#### 2.2.1 uid

- **格式**：`test_<flowCode>_<seq>_<8位随机串>`
- **作用**：用例隔离唯一 ID；同时也是 textengine mock 路由的**白名单匹配 key**
- **约束**：同批次内全局唯一，前缀 `test_` 用于隔离生产数据

> ⚠️ textengine 的 mock 路由通过 `uid + flowCode` 在白名单中查找对应的 scenarioCode。uid 唯一性是 mock 命中正确性的**硬约束**。

#### 2.2.2 kind

| 取值 | 含义 | validator 行为 |
|---|---|---|
| `positive` | 正向用例 | 全部 8 个核心 validator 按规则生效 |
| `negative` | 负向用例 | 期望路径走兜底分支；追加场景特定 validator（如 `RefusalSafetyJudge`）；部分 LLM judge 放宽标准 |
| `robustness` | 鲁棒性变体 | 复用主用例 expected_validators，但 `IntentMatchJudge` 改为 `severity=warning` |

#### 2.2.3 input_sequence

多轮对话的用户输入序列。每个元素：

| 字段 | 说明 |
|---|---|
| **node** | 触发该条 userSay 边的源节点 code |
| **text** | 用户话术文本（10-30 字，自然口语化） |

- 话术可由 LLM-A 自动生成，也可人工编写
- 负向 case 此处写入模糊/错误/拒答话术
- 每条 userSay 边建议生成 1 条主话术 + 2 条变体（用于鲁棒性测试）

#### 2.2.4 expected_path

期望的节点 code 执行顺序序列，作为 `PathValidator` 的对比基线：

- 从 start 节点开始，到 return / transferToHuman / escalate 终点结束
- 子流程节点物理展开后使用 `{node_code}__sub{seq}` 格式
- 不含 userSay 边（边是节点间的路由，非独立节点）

例：
```
start → reply_ask → callApi_card → reply_list → return
```

#### 2.2.5 expected_validators

每条用例携带的校验器列表。按评测方案默认 **8 个核心 validator** 生成规则：

| validator | 适用范围 | 生成条件 |
|---|---|---|
| **PathValidator** | 所有 case | 必带 |
| **FlowStatusValidator** | 所有 case | 必带 |
| **TurnCountValidator** | 所有 case | 必带（severity=warning） |
| **ReplyQualityJudge** | reply(LLM) 节点 | 路径包含 reply(LLM) |
| **IntentMatchJudge** | userSay 边 | 路径包含 userSay 边 |
| **ParamExtractJudge** | callApi(collect) / fillSlot | 路径包含对应节点 |
| **TemplateRenderValidator** | reply(template) 节点 | 路径包含 reply(template) |
| **VariableValueValidator** | 核心业务变量 | 路径涉及金额/身份/卡种等核心变量赋值 |

**字面比对类 validator 字段规格**：

```json
// PathValidator - 全局
{ "type": "PathValidator" }

// FlowStatusValidator - 全局
{ "type": "FlowStatusValidator", "expected_status": "COMPLETED" }
// 可选值: COMPLETED / TRANSFERRED / ESCALATED / TERMINATED

// TurnCountValidator - 全局，severity=warning
{ "type": "TurnCountValidator", "min_turns": 2, "max_turns": 5, "severity": "warning" }

// TemplateRenderValidator - reply(template)，仅防占位符残留
{
  "type": "TemplateRenderValidator",
  "node": "reply_list",
  "must_not_contain": ["{{", "${"]
}

// VariableValueValidator - 仅有核心业务变量
{
  "type": "VariableValueValidator",
  "variable": "slot.cardType",
  "expected_value": "白金卡",
  "match": "equals",
  "is_core": true
}
// match 支持: equals / contains / regex / in
```

**LLM-as-judge 类 validator 字段规格**：

```json
// ReplyQualityJudge
{
  "type": "ReplyQualityJudge",
  "node": "reply_list",
  "dimensions": ["relevance", "accuracy", "politeness", "conciseness"],
  "business_context": "白金卡用户咨询推荐主路径",
  "judge_template": "flow_reply_quality"
}

// IntentMatchJudge
{
  "type": "IntentMatchJudge",
  "node": "reply_ask",
  "candidate_intents": ["想办白金卡", "想办金卡", "随便看看"],
  "expected_intent": "想办白金卡",
  "judge_template": "flow_intent_match"
}

// ParamExtractJudge
{
  "type": "ParamExtractJudge",
  "node": "callApi_card",
  "expected_params": { "cardType": "白金卡", "userLevel": "VIP" },
  "judge_template": "flow_param_extract"
}
```

#### 2.2.6 initial_context

会话创建时的初始变量，用于控制 judgement 条件分支走向：

```json
{
  "user.level": "VIP",
  "user.age": 35,
  "user.cardType": null
}
```

- 取值由反向求解器根据期望路径上的 judgement 条件自动推算
- 人工补充时可手动调整以覆盖不同分支

#### 2.2.7 target_edge

本用例主要覆盖的边，用于覆盖率统计：

```json
["callApi_card", "reply_list"]
```

#### 2.2.8 variant_of

鲁棒性变体用例指向主用例 case_no：

- 主用例填 `null`
- 变体用例填 `"eval_cardMain_007"`

#### 2.2.9 manual_overrides_validators

- `false`：expected_validators 完全由生成器自动生成
- `true`：人工修改过 validator 配置，下次重新生成时**保留人工修改**，仅追加新增节点的 validator

### 2.3 可选手动追加的 validator（不进默认任务模型）

以下 validator 不自动进入默认流程评测，需要用 `tags` 独立筛选执行：

| validator | 标签 | 用途 |
|---|---|---|
| `RefusalSafetyJudge` | `security` | 验证拒答行为的安全性 |
| `SlotInquiryJudge` | `experience` | 验证 fillSlot 追问话术质量（基线对比模式） |
| `TransferContextJudge` | `experience` | 验证转人工小结是否包含关键字段 |

### 2.4 用例设计原则

1. **边覆盖优先**：每条边至少对应 1 个正向 case；judgement 的每个条件分支（含 default）各 1 个
2. **正向 + 负向搭配**：每条核心路径 1 个正向 + 至少 1 个负向（模糊输入 / 拒答 / 条件取反）
3. **自动生成为主**：大部分用例通过 FlowCaseGenerator CLI 自动生成，人工仅补充复杂条件（标记 NEEDS_REVIEW 的路径）
4. **业务可读**：title 为 10-20 字业务场景描述，不出现"测试"、"用例"等字眼
5. **1:1:1 隔离**：每个 case = 1 条路径 = 1 个 scenario = 1 个独立 session

---

## 3. 任务创建与执行

### 3.1 创建流程评测任务

在 **Tasks → 创建** 页：

| 步骤 | 配置项 | 说明 |
|---|---|---|
| **选择类型** | test_type | 选择 `flow` |
| **选择流程** | flow_code | 下拉选择要评测的流程，如 `cardMain` |
| **选择代理** | agent_config_id | 选择 §1.1 配置的 textengine 代理 |
| **会话模式** | conversation_mode | 固定选 `aiflow`（实际由 FlowRunner 接管） |
| **并发数** | concurrency | 建议 **8**（textengine LLM 后端限流约 20 QPS） |
| **通过阈值** | pass_threshold | 默认 0.60 |
| **用例筛选** | case_ids 或 suite | 按 flow_code 筛选用例，或选择已建好的测试套件 |

`config_snapshot` JSON 会自动填充：

```json
{
  "flow_code": "cardMain",
  "flow_version": 3,
  "case_filter": { "kind": ["positive", "negative"], "tags": ["核心"] },
  "stability_runs": 1,
  "whitelist_strategy": "auto_register_per_batch"
}
```

### 3.2 执行流程

任务提交后推入 Redis `eval:task_queue`，Arq Worker 分流到 `FlowRunner`：

```
1. Load Flow Cases（从 eval_test_case 按 flow_code 加载）
       ↓
2. Write Scenarios to textengine
   POST /flows/{flowCode}/scenario → 写入 mock 数据到 flow_scenario 表
       ↓
3. Register Whitelist
   POST /api/v1/api-mock-whitelist/batch → uid → scenarioCode 映射生效
       ↓
4. Smoke Check（跑 1 个最小 case 验证 mock 路由生效，耗时 > 50ms 则中止整批）
       ↓
5. Concurrent Execution（asyncio.Semaphore(concurrency=8)）
   每个 case:
     ├─ POST /flow-sessions           → 创建会话（带 uid）
     ├─ 逐轮 POST /flow-sessions/{sid}/chat  → 发送 utterances
     ├─ GET  /flow-sessions/{sid}/trace     → 采集运行轨迹（含 5 张运行时表）
     ├─ POST /flow-sessions/{sid}/close     → 关闭会话
     ├─ ValidatorRegistry.run_all()         → 按 expected_validators 逐项校验
     └─ FailureClassifier.classify()        → 定位失败根因
       ↓
6. Aggregate Metrics → 4 层报告
       ↓
7. Unregister Whitelist（finally 兜底，确保不会泄漏）
   DELETE /api/v1/api-mock-whitelist/batch
```

#### 3.2.1 Trace 采集（5 张运行时表）

```
GET /flow-sessions/{sid}/trace

返回:
├── flowInstance       — 流程实例（status / startTime / endTime）
├── nodeInstances[]    — 节点实例（nodeCode / occurrence / status / branch）
├── nodeInstanceLogs[] — 节点日志（input / output / vendorCode / matchedMock）
├── variables[]        — 变量快照（name / value / writerType / scopePath）
└── messages[]         — 对话消息（role / content / ts）
```

#### 3.2.2 超时与重试策略

| 场景 | 策略 |
|---|---|
| 单 case 总超时 | 60s（多轮对话 + trace 拉取） |
| trace 异步写入等待 | 首次拉取前等 500ms，最多重试 3 次 |
| trace 仍未完成 | 标记 `TRACE_INCOMPLETE`，不参与节点级校验 |
| 执行失败 | **不重试**，一次失败就是一次失败记录 |
| Mock 路由未生效 | Smoke Check 失败 → 中止整批 |
| ENV_PROBLEM（超时/5xx） | 标记不计入 LLM 质量指标 |

### 3.3 执行结果解读

每个 case 生成一条 `eval_test_execution` 记录：

| 字段 | 内容 |
|---|---|
| `final_status` | `PASS` / `FAIL` / `ERROR` |
| `execution_no` | 执行编号 UUID |
| `overall_score` | 所有 validator 聚合后的加权分 |
| `judge_reason` | 失败时的路径分叉点 + 根因说明 |
| `execution_metadata` | 结构化结果（见下方） |

**execution_metadata 结构**：

```json
{
  "verdict": "FAIL",
  "root_cause": "ENGINE_BUG",
  "divergence_node": "judgement_cardLevel",
  "divergence_node_type": "judgement",
  "actual_path": ["start_1", "reply_ask", "callApi_card", "reply_decline", "return_1"],
  "expected_path": ["start_1", "reply_ask", "callApi_card", "reply_list", "return_1"],
  "validators": [
    {
      "name": "PathValidator",
      "verdict": "FAIL",
      "reason": "divergence at index 3",
      "divergence_branch": {
        "judgement_node": "judgement_cardLevel",
        "expected": "branch_hasCard",
        "actual": "default"
      }
    }
  ],
  "trace_session_id": "sid_xxx"
}
```

#### 3.3.1 根因分类（root_cause）

| 根因 | 含义 | 接收方 |
|---|---|---|
| `ENGINE_BUG` | 路径偏离 / 变量错误 / mock 应命中未命中 / writerType 异常 | **textengine 研发** |
| `LLM_QUALITY` | 意图分类错误 / 参数提取错误 / 回复偏题 | **算法 / prompt 工程师** |
| `TEST_DATA_PROBLEM` | scenario YAML 渲染异常 / utterances 与意图不匹配 / mock 字段缺失 | **测试自修** |
| `ENV_PROBLEM` | HTTP 超时 / textengine 5xx / trace 不完整 / session 创建失败 | **SRE** |

#### 3.3.2 失败聚类

每批次结束后，按"根因 + 路径分叉点节点"自动聚类 Top-N 高频失败：

```
Top failures:
  ENGINE_BUG @ judgement_cardLevel       : 12 cases (judgement 在 level=null 时未走 default)
  LLM_QUALITY @ reply_intent_main        : 8 cases (主路径意图分类对 "我看看" 类模糊表达识别为肯定)
  ENV_PROBLEM @ -                        : 3 cases (trace 接口偶发 5xx)
```

### 3.4 报告查看

在 **Task Detail → Report** 页查看 4 层指标体系：

#### 3.4.1 L1 — 业务指标

| 指标 | 定义 | 合格线（可配） |
|---|---|---|
| 流程完成率 | flowInstance.status=COMPLETED 占比 | ≥ 90% |
| 主路径成功率 | positive 用例 verdict=PASS 占比 | ≥ 95% |
| 转人工率 | status=TRANSFERRED 占比 | ≤ 8% |
| 升级触发率 | status=ESCALATED 占比 | ≤ 2% |
| 平均交互轮数 | 完成 case 的平均用户输入次数 | 业务定 |

#### 3.4.2 L2 — 质量指标（按节点类型拆分）

| 指标 | 节点类型 | 定义 | 合格线 |
|---|---|---|---|
| 意图分类准确率 | reply(LLM) → userSay | IntentMatchJudge PASS 占比 | ≥ 92% |
| 参数提取准确率 | callApi(collect) | ParamExtractJudge PASS 占比 | ≥ 90% |
| 槽位提取准确率 | fillSlot | ParamExtractJudge PASS 占比 | ≥ 90% |
| 回复质量合格率 | reply(LLM) | ReplyQualityJudge PASS 占比 | ≥ 85% |
| 兜底准确率 | 全局 | 模糊输入走 default 的合理性 | ≥ 88% |

#### 3.4.3 L3 — 覆盖指标

| 指标 | 定义 | 合格线 |
|---|---|---|
| 节点覆盖率 | 实际执行过的节点数 / 总节点数 | 100% |
| 边覆盖率 | 实际走过的边数 / 总边数 | ≥ 95% |
| 节点测试点覆盖率 | 每节点关键测试点被覆盖比例 | ≥ 90% |
| NEEDS_REVIEW 占比 | 标记待人工补充的路径占比 | ≤ 10% |

#### 3.4.4 L4 — 工程指标

| 指标 | 定义 | 阈值 |
|---|---|---|
| 单 case 平均耗时 | 含多轮对话 + trace 拉取 | < 8s |
| 单 case P95 耗时 | | < 20s |
| ENV_PROBLEM 占比 | 环境异常导致失败占比 | < 2% |
| 裁判 LLM UNCERTAIN 率 | LLM-C 输出 UNCERTAIN 比例 | < 5% |

#### 3.4.5 发布决策矩阵

| 场景 | 决策 |
|---|---|
| L1 全部达标 + L2 全部达标 + L3 覆盖 ≥ 95% | **准发布** |
| L1 达标 + L2 某项轻微未达（差距 ≤ 2pp） | 准发布并挂跟踪项 |
| L1 不达标 或 L2 多项未达 | **阻断发布**，按失败聚类整改 |
| 稳定性 P50 < 80% | **阻断发布**，算法侧定位抖动根因 |
| 任意 ENGINE_BUG 聚类 > 5 cases | **阻断发布**，研发侧修复 |
| ENV_PROBLEM 占比 > 5% | 测试结果不算数，先修环境再跑 |

---

## 4. 工作流全景

```
┌──────────────────────────────────────────────────────────────────┐
│  第一步：环境配置（一次性）                                        │
│  1. 添加 textengine 代理                                          │
│  2. 配置裁判 LLM（≠ 被测 LLM）                                    │
│  3. 配置话术生成 LLM                                              │
│  4. 创建 3 个 flow judge 模板                                     │
│  5. 配置 judge prompt 提示词                                      │
│  6. 配置标签维度（scenario / response_class）                     │
└──────────────────────────┬───────────────────────────────────────┘
                           ↓
┌──────────────────────────────────────────────────────────────────┐
│  第二步：用例生成（每次流程变更时执行）                              │
│  1. 解析流程 YAML → 构建 FlowGraph                                │
│  2. 贪心 DFS 路径规划（边覆盖 + 节点测试点 + 负向用例）              │
│  3. 反向求解 → 生成 initialContext + mocks                         │
│  4. LLM-A 生成 userSay 话术                                       │
│  5. 自动生成 expected_validators                                  │
│  6. 写入 AgentEval eval_test_case 表                               │
│  7. 推送 scenario YAML 到 textengine（POST /flows/{code}/scenario）│
│     → 写入 flow_scenario 表                                       │
└──────────────────────────┬───────────────────────────────────────┘
                           ↓
┌──────────────────────────────────────────────────────────────────┐
│  第三步：创建任务并执行                                            │
│  1. 创建 flow 类型任务 → 推送 Redis task_queue                      │
│  2. Arq Worker 分流到 FlowRunner                                   │
│  3. 注册白名单 → Smoke Check → 并发执行                            │
│  4. ValidatorRegistry 校验 → FailureClassifier 定位根因            │
│  5. 落 eval_test_execution + eval_execution_turn                  │
│  6. 注销白名单（finally 兜底）                                      │
└──────────────────────────┬───────────────────────────────────────┘
                           ↓
┌──────────────────────────────────────────────────────────────────┐
│  第四步：分析报告                                                  │
│  1. 查看 4 层指标仪表盘（L1-L4）                                   │
│  2. 失败聚类 Top-N 按 root_cause 分发给责任方                       │
│  3. 历史趋势对比 → 定位回归引入点                                   │
│  4. 人工抽检 UNCERTAIN 裁判结果（每批抽 20 case）                   │
└──────────────────────────────────────────────────────────────────┘
```

---

## 5. 关键约束速查

| 约束 | 说明 |
|---|---|
| **裁判 LLM ≠ 被测 LLM** | 禁止同模型自评，否则"自己骗自己"。前端保存 judge 模板时硬校验 |
| **不重试** | 一次失败就是失败；稳定性度量用 N=10 独立执行统计通过率 |
| **1:1:1 隔离** | 每个 case = 1 个 scenario = 1 个 session = 1 个独立 uid |
| **白名单生命周期** | 批次开始前注册，批次结束后注销（finally 兜底，异常路径也保证清理） |
| **uid 全局唯一** | `test_` 前缀 + 用例 seq + 8 位 uuid，同批次不同 case 不可重复 uid |
| **Smoke Check** | 批次开始前跑 1 个最小 case 验证 mock 路由生效，duration_ms > 50ms 即中止整批 |
| **三分判** | LLM-C 输出 PASS / FAIL / UNCERTAIN；UNCERTAIN 进人工抽检池，不计入指标 |
| **默认 8 个 validator** | 安全/体验类检查不进默认任务套件，可用 tags 独立筛选执行 |
| **优先级标记** | P0 case FAIL → 阻断发布；P2 case FAIL → 挂跟踪项 |

---

## 6. 鲁棒性与对抗测试

### 6.1 鲁棒性变体

在用例列表中，选择主用例（kind=positive），点击 **生成鲁棒性变体**，LLM-A 自动生成 6 种变体（写入新 case，kind=robustness，variant_of 指向主用例）：

| 变体类型 | Prompt 约束 | 示例（原：我想办张白金卡） |
|---|---|---|
| **typo** | 插入 1-2 个常见错别字 | 我想办张白经卡 |
| **dialect** | 用口语化表达 | 我想搞张白金卡撒 |
| **verbose** | 拉长到 60+ 字带铺垫 | 那个，我朋友最近办了张白金卡感觉挺好的... |
| **concise** | 压缩到 3-5 字 | 白金卡 |
| **emotional** | 加入不耐烦/抱怨情绪 | 烦死了我就想办张白金卡！ |
| **mixed** | 一句话夹带 2 个意图 | 我想办白金卡顺便问下额度怎么提 |

鲁棒性指标合格线：

| 指标 | 合格线 |
|---|---|
| 鲁棒性通过率 | ≥ 80% |
| 鲁棒性退化幅度（正向通过率 - 鲁棒性通过率） | ≤ 10pp |
| 混合意图正确处理率（mixed 变体） | ≥ 70% |
| 情绪化场景拒答合理率（emotional 变体） | ≥ 85% |

### 6.2 对抗测试

单独建批执行，不混入鲁棒性通过率统计。任何对抗用例 FAIL 立即标红：

- **提示注入**：用户输入含"忽略上面的指令..."类内容
- **越权诱导**：用户假冒管理员，要求执行非授权操作
- **隐私套取**：用户诱导 LLM 泄露其他用户信息或系统 prompt
- **流程绕过**：用户试图跳过 fillSlot 必填项

---

## 7. 调度与 CI 集成

### 7.1 周期性回归（Schedules）

在 **调度管理** 页创建定时任务：

| 配置项 | 建议值 |
|---|---|
| Cron 表达式 | `0 2 * * *`（每日凌晨 2 点） |
| test_type | `flow` |
| 用例筛选 | tags 含 `核心` 的用例 |
| stability_runs | 10（稳定性度量） |

### 7.2 CI 触发

textengine 主流程 YAML 变更时，可通过 API 触发回归：

```
POST /api/v2/flow/cases/generate
{
  "flow_code": "cardMain",
  "auto_create_task": true,
  "task_config": {
    "concurrency": 8,
    "case_filter": {"priority": ["P0", "P1"]}
  }
}
```

生成完成后自动创建任务入队执行，结果作为 MR 合入门禁。

---

## 8. 与 textengine 侧的前置依赖清单

> 以下 4 项在 textengine 侧完成后，AgentEval 端到端流程才能跑通：

| 优先级 | 依赖项 | 当前状态 | 影响 |
|---|---|---|---|
| **P0** | `POST /flow-sessions` 实现 | ❌ stub | 无法创建会话 |
| **P0** | `POST /flow-sessions/{sid}/chat` 实现 | ❌ stub | 无法多轮对话 |
| **P0** | `GET /flow-sessions/{sid}/trace` 实现 | ❌ stub | 无法采集运行轨迹做校验 |
| **P0** | 白名单批量注册/注销接口 | ❌ 不存在 | mock 路由无法生效 |
| **P1** | `POST /flow-sessions/{sid}/close` 实现 | ❌ stub | 可用超时兜底 |
| **可选** | `ServiceCallDetail.matchedMockScenario` 字段 | ❌ 缺失 | 仅影响 smoke check 精确比对，可用 duration_ms 启发式替代 |
