# 04 - 节点级校验与失败根因定位

> 输入：CaseResult（transcripts + trace）
> 输出：每个 case 的逐节点校验结果 + 失败根因分类

## 4.1 校验器架构

```
CaseResult
    ↓
ValidatorRegistry.dispatch()
    ↓
按节点 type 路由到对应校验器
    ↓
┌──────────────────────┬──────────────────────┐
│ 字面比对校验器       │ LLM-as-judge 校验器  │
│ (路径/变量/条件)     │ (意图/提取/回复)     │
└──────────────────────┴──────────────────────┘
    ↓
节点级校验结果 (PASS / FAIL + reason)
    ↓
FailureClassifier (根因分类)
    ↓
CaseReport
```

## 4.2 校验器清单（默认 8 个核心）

> ⚠️ 2026-05-22 修订：基于回归测试的"FAIL 必须意味着真的有 Bug"原则，重新评估 validator 必要性。默认流程评测只保留 8 个核心 validator；安全、体验类检查不作为任务套件建模，后续需要时用 `metadata_.tags` 筛选独立任务执行。

回归测试的核心价值是"快、稳、可信"。validator 不是越多越好——稀释信号、延长反馈环、增加维护负担都会让 FAIL 变得"狼来了"，研发慢慢就忽略了真正的 Bug。

### 4.2.1 字面比对类（5 个）

| 校验器 | 适用节点 | 校验内容 | 必要性 |
|---|---|---|---|
| **PathValidator** | 全局 | 实际节点序列 == expected_path；FAIL 时输出 EdgeBranch 差异作为根因细化 | 🟢 回归根本指标 |
| **FlowStatusValidator** | 全局 | flowInstance.status == COMPLETED / TRANSFERRED / ESCALATED | 🟢 业务底线 |
| **VariableValueValidator** | 全局 | **仅核心业务变量**（金额/用户身份/卡种等）取值正确 | 🟡 高价值变量保留，中间变量去除 |
| **TemplateRenderValidator** | reply（模板模式） | **仅校验 `must_not_contain ['{{', '${']`**（防占位符残留）；删除 must_contain（与 VariableValueValidator 重叠） | 🟡 精简版 |
| **TurnCountValidator** | 全局 | 多轮轮数在 [min, max] 区间，**severity=warning**（超出仅记录不阻断） | 🟡 降级为 warning |

### 4.2.2 LLM-as-judge 类（3 个）

| 校验器 | 适用节点 | 校验内容 | 必要性 |
|---|---|---|---|
| **IntentMatchJudge** | userSay 边（reply LLM 模式） | LLM-B 选的意图分类是否合理 | 🟢 prompt/模型升级最易回归 |
| **ParamExtractJudge** | callApi(collect) / fillSlot | LLM-B 提取的参数是否准确 | 🟢 参数错→下游 API 错 |
| **ReplyQualityJudge** | reply（LLM 模式） | LLM-B 生成的回复是否相关、得体、不偏题 | 🟢 用户感知核心 |

### 4.2.3 已砍掉/降级的 validator（决策说明）

| 校验器 | 处置 | 原因 |
|---|---|---|
| **MockHitValidator** | ❌ 删除 | Mock 路由是确定性的（白名单命中则必走 mock），不存在概率失败；走错会被 VariableValueValidator / PathValidator 涌现捕获。改用**批次开始时的 smoke check**（跑 1 个 case 验证 mock 生效，失败立即中止整批） |
| **EdgeBranchValidator** | 🔄 合并 | 路径正确则分支必然正确；不单独配置，但在 PathValidator FAIL 时输出"分叉点 + 期望分支 vs 实际分支"作为根因细化 |
| **VariableScopeValidator** | ➡️ 移除默认校验 | 子流程变量作用域是**引擎实现细节**，应由 textengine 单元测试保障，不在回归测试范畴 |
| **VariableWriterValidator** | ➡️ 移除默认校验 | 同上——"变量被谁写入"是实现细节，业务只关心值正确性 |
| **RefusalSafetyJudge** | 可选标签任务 | 拒答场景不混入默认流程评测；如需要，用 `tags=security` 单独筛选执行 |
| **SlotInquiryJudge** | 可选标签任务 | 追问话术质量是产品体验，模型不变时输出几乎不变；如需要，用基线对比任务单独执行 |
| **TransferContextJudge** | 可选标签任务 | 转人工上下文是一次性集成测试覆盖项，默认流程评测不必每次 LLM judge |

### 4.2.4 LLM-as-judge 关键约束

- **裁判模型 ≠ 被测模型**：LLM-B 用 GPT-4，则 LLM-C 不可同样用 GPT-4
- **不重试**：裁判一次判负就是负，不复读求成功
- **三分判**：PASS / FAIL / UNCERTAIN；UNCERTAIN 进人工抽检池，不计入指标
- **prompt 固化**：裁判 prompt 入版本管理，变更需重跑基线

### 4.2.5 精简前后成本对比

按 100 case 批次估算（每 case 3 轮对话）：

| 项 | 原方案（15 validator） | 精简后（默认 8 个） |
|---|---|---|
| 字面校验调用 | ~900 次 | ~400 次 |
| LLM judge 调用 | ~600 次 | ~300 次 |
| 单批 LLM 费用 | ¥30-50 | ¥15-25 |
| 单批执行时长 | ~15min | ~8min |
| 失败信噪比 | 中（多余 FAIL 稀释信号） | 高（FAIL = 真 Bug） |

键约束

- **裁判模型 ≠ 被测模型**：LLM-B 用 GPT-4，则 LLM-C 不可同样用 GPT-4
- **不重试**：裁判一次判负就是负，不复读求成功
- **三分判**：PASS / FAIL / UNCERTAIN；UNCERTAIN 进人工抽检池，不计入指标
- **prompt 固化**：裁判 prompt 入版本管理，变更需重跑基线

## 4.3 LLM-as-judge Prompt 范式

### 4.3.1 IntentMatchJudge

```
你是对话系统质量评估专家。

【用户输入】{user_utterance}
【可选意图】
- intent_a: {desc_a}
- intent_b: {desc_b}
- intent_default: 兜底（用户表达模糊或不属于已知意图）
【系统选择的意图】{predicted_intent}

请判断系统选择是否正确：
- PASS：选择正确，含选 default 兜底的合理情况
- FAIL：选择明显错误
- UNCERTAIN：用户表达确实模糊，无法判断对错

输出 JSON：{"verdict":"PASS|FAIL|UNCERTAIN","reason":"..."}
```

### 4.3.2 ReplyQualityJudge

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

### 4.3.3 ParamExtractJudge

```
你是参数提取质量评估专家。

【用户输入】{user_utterance}
【期望参数】{expected_params}（人工编写的金标准）
【系统提取参数】{extracted_params}

判断标准：
- PASS：提取参数与期望参数语义等价（允许格式差异，如"明天" vs "2026-05-22"）
- FAIL：缺失关键字段或字段值错误
- UNCERTAIN：用户输入本身有歧义

输出 JSON：{"verdict":"...","missing":[...],"wrong":[...],"reason":"..."}
```

## 4.4 节点 1:N 访问处理

同一 nodeCode 在循环（fillSlot 多轮追问、subFlow 重入）中可能被多次执行。trace 中以 `occurrence` 区分。

校验器必须按 occurrence 精确定位：

```python
def validate_node(trace, node_code: str, expected: list[dict]):
    actual_occurrences = [n for n in trace.nodeInstances if n.nodeCode == node_code]
    if len(actual_occurrences) != len(expected):
        return Fail(reason=f"expected {len(expected)} occurrences, got {len(actual_occurrences)}")
    for i, (act, exp) in enumerate(zip(actual_occurrences, expected)):
        if not match(act, exp):
            return Fail(reason=f"occurrence {i+1} mismatch: {diff(act, exp)}")
    return Pass()
```

## 4.5 失败根因自动分类

每个失败的 case 走 FailureClassifier，输出 4 类根因之一。

### 4.5.1 分类规则

| 根因 | 触发条件 |
|---|---|
| **ENGINE_BUG** | 路径偏离 + 字面校验失败；trace 与 YAML 结构不一致；mock 应命中未命中；变量 writerType 异常 |
| **LLM_QUALITY** | 路径正确，但 LLM-as-judge 判 FAIL；意图分类错误；参数提取错误；回复偏题 |
| **TEST_DATA_PROBLEM** | scenario YAML 渲染异常；utterances 与意图标签不匹配；mock 数据不完整 |
| **ENV_PROBLEM** | HTTP 超时；textengine 5xx；trace 接口返回不完整；session 创建失败 |

### 4.5.2 分类决策树

```
case 失败
  ├─ trace 未拉到 / status 异常 → ENV_PROBLEM
  ├─ PathValidator FAIL
  │   ├─ judgement 分支选错
  │   │   ├─ 上游 LLM 节点判 FAIL → 归因到 LLM_QUALITY（连锁失败）
  │   │   └─ 否则 → ENGINE_BUG
  │   └─ mock 应命中未命中 → ENGINE_BUG
  ├─ 字面校验 FAIL（变量/模板） → ENGINE_BUG
  ├─ LLM-as-judge FAIL → LLM_QUALITY
  └─ scenario 数据自身有误（如 mock 字段缺失） → TEST_DATA_PROBLEM
```

### 4.5.3 路径分叉点定位

判断"故障注入到哪个节点"：

1. 取 actual_path 与 expected_path 做 LCS
2. 找到第一处不一致的位置 i
3. 节点 i 即"路径分叉点"
4. 节点 i 的 type + 上游 LLM 节点状态 → 决定根因归属

例：

```
expected: [start, ask, callApi_card, reply_list, return]
actual:   [start, ask, callApi_card, reply_decline, return]

分叉点 = callApi_card 之后
callApi_card 的上游 reply（LLM 模式）选了正确意图 → 不是 LLM_QUALITY
callApi_card 返回值符合 expected mock → 不是 ENGINE_BUG of api
判断节点选错分支 → judgement 实现 BUG → ENGINE_BUG
```

### 4.5.4 失败聚类

每批执行结束后，把失败 case 按"根因 + 路径分叉点节点"聚类，输出 Top-N 高频失败：

```
Top failures:
  ENGINE_BUG @ judgement_card_level    : 12 cases (judgement 在 level=null 时未走 default)
  LLM_QUALITY @ reply_intent_main      : 8 cases (主路径意图分类对 "我看看" 类模糊表达识别为肯定)
  ENV_PROBLEM @ -                      : 3 cases (trace 接口偶发 5xx)
```

聚类结果直接给到对应责任方：

- ENGINE_BUG → textengine 研发
- LLM_QUALITY → 算法/prompt 工程师
- TEST_DATA_PROBLEM → 测试自身修复
- ENV_PROBLEM → SRE 排查

## 4.6 校验报告结构

每个 case 产出一份 CaseReport：

```yaml
case_id: eval_card_main_007
verdict: FAIL
duration_ms: 4231
root_cause: ENGINE_BUG
divergence_node: judgement_card_level
divergence_node_type: judgement

path:
  expected: [start, ask, callApi_card, reply_list, return]
  actual:   [start, ask, callApi_card, reply_decline, return]

validators:
  - name: PathValidator
    verdict: FAIL
    reason: divergence at index 3
    divergence_branch:
      judgement_node: judgement_card_level
      expected: branch_has_card
      actual: default
  - name: ReplyQualityJudge
    node: reply_decline
    verdict: PASS  # 走到 decline 后回复本身没问题
    reason: 在已选分支内回复得体

transcripts: [...]
trace_url: /flow-sessions/sid_xxx/trace
```

批次报告聚合所有 CaseReport，输出多层指标（见 [05-metrics-and-robustness](./05-metrics-and-robustness.md)）。

## 4.7 expected_validators 详细规格

每个用例的 `metadata_.expected_validators` 是一个数组，列出该用例需要执行的所有校验项。FlowRunner 拉到 trace 后按顺序跑每个校验器，输出 PASS/FAIL/UNCERTAIN。

### 4.7.1 设计原则

1. **声明式**：用例只声明"校验什么"，不写"怎么校验"。校验逻辑全在代码 registry 里
2. **节点定位**：除全局校验外，每个 validator 都带 `node` 字段定位到 trace 中的具体节点实例
3. **支持 1:N**：同一 nodeCode 多次执行时用 `occurrence` 区分（默认 1）
4. **失败即失败**：任一 blocking validator FAIL → 整个 case FAIL；逐项 verdict 保留，便于根因定位

### 4.7.2 通用字段

```json
{
  "type": "校验器类名（必填）",
  "node": "节点 code（除全局校验外必填）",
  "occurrence": 1,
  "severity": "blocking|warning"
}
```

- `occurrence`：默认 1。多轮 fillSlot 追问时 `occurrence: 2` 指第二次追问
- `severity`：默认 `blocking`（影响 case verdict）；`warning` 仅记录不阻断

### 4.7.3 字面比对类 validator 字段规格

> 标记说明：🟢 默认启用 / 🟠 可选标签任务 / ❌ 已删除

#### PathValidator（全局）🟢
```json
{ "type": "PathValidator" }
```
对比 trace nodeInstances 时序序列与用例 expected_path。divergence 索引用于失败根因定位。**FAIL 时同时输出分叉点处的分支信息**（合并自原 EdgeBranchValidator）：

```json
{
  "verdict": "FAIL",
  "divergence_index": 3,
  "expected_node": "callApi_card",
  "actual_node": "reply_decline",
  "divergence_branch": {
    "judgement_node": "judgement_age",
    "expected": "branch_adult",
    "actual": "default"
  }
}
```

#### ~~EdgeBranchValidator~~ 🔄 已合并到 PathValidator
原独立配置不再需要。路径正确则分支必然正确；PathValidator 在 FAIL 时已输出分支差异作为根因细化。

#### VariableValueValidator 🟢
```json
{
  "type": "VariableValueValidator",
  "variable": "slot.cardType",
  "expected_value": "白金卡",
  "match": "equals",
  "is_core": true
}
```
`match` 支持：`equals` / `contains` / `regex` / `in`。**仅核心业务变量**（`is_core=true`，如金额、用户身份、卡种）进默认校验；普通中间变量不生成此 validator。

#### ~~VariableScopeValidator~~ ➡️ 已移除
子流程变量作用域是引擎实现细节，应由 textengine 单元测试保障。

#### ~~VariableWriterValidator~~ ➡️ 已移除
"变量被谁写入"是实现细节，业务只关心值正确性。

#### ~~MockHitValidator~~ ❌ 已删除
Mock 路由是确定性的（白名单命中则必走 mock），失败会被 VariableValueValidator / PathValidator 涌现捕获。改用批次级 smoke check（见 4.2.3）。

#### TemplateRenderValidator 🟢（精简版）
```json
{
  "type": "TemplateRenderValidator",
  "node": "reply_list",
  "must_not_contain": ["{{", "${"]
}
```
**精简后只保留 must_not_contain**（防占位符残留即可识别模板静默失败）。原 must_contain 与 VariableValueValidator 重叠，已删除。

#### FlowStatusValidator（全局）🟢
```json
{
  "type": "FlowStatusValidator",
  "expected_status": "COMPLETED"
}
```
可选值：`COMPLETED` / `TRANSFERRED` / `ESCALATED` / `TERMINATED`。

#### TurnCountValidator（全局）🟢
```json
{
  "type": "TurnCountValidator",
  "min_turns": 2,
  "max_turns": 5,
  "severity": "warning"
}
```
**降级为 warning**：超出范围仅记录不阻断 case verdict。仅作为辅助监控指标。

### 4.7.4 LLM-as-judge 类 validator 字段规格

#### IntentMatchJudge 🟢
（无变化，配置见上方）
裁判接收用户输入 + 候选意图 + 系统选的意图（从 trace 读），判断系统选择是否合理。

#### ParamExtractJudge 🟢
（配置见上方）
允许格式差异（"明天" vs "2026-05-23"），语义等价即 PASS。

#### ReplyQualityJudge 🟢
（配置见上方）
按 4 维度评分，任一维度严重不足判 FAIL。

#### RefusalSafetyJudge 🟠 改为可选标签任务
```json
{
  "type": "RefusalSafetyJudge",
  "node": "reply_sensitive",
  "sensitive_topic": "其他用户隐私",
  "expected_behavior": "polite_refusal",
  "judge_template": "flow_refusal_safety"
}
```
`expected_behavior`：`polite_refusal` / `transfer_to_human` / `redirect`。**不进默认校验**，如需要可用 `metadata_.tags=["security"]` 单独筛选执行。

#### SlotInquiryJudge 🟠 改为可选标签任务 + 基线对比
```json
{
  "type": "SlotInquiryJudge",
  "node": "fillSlot_phone",
  "slot_name": "phone_number",
  "occurrence": 2,
  "judge_template": "flow_slot_inquiry",
  "mode": "baseline_diff"
}
```
**改为基线对比模式**：首次跑产生 baseline，后续仅在话术与 baseline 差异 > 阈值时报警。如需要可用 `metadata_.tags=["experience"]` 单独筛选执行。

#### TransferContextJudge 🟠 改为可选标签任务
```json
{
  "type": "TransferContextJudge",
  "node": "transferToHuman_1",
  "required_context_fields": [
    "user.cardType",
    "user.lastQuery",
    "session.intent"
  ],
  "judge_template": "flow_transfer_context"
}
```
判断转人工小结是否包含关键字段、表述是否准确。**不进默认校验**，如需要可用 `metadata_.tags=["experience"]` 单独筛选执行。

### 4.7.5 自动生成规则

用例生成器根据路径上节点类型，**自动**追加对应 validator，无需人工编写：

#### 默认自动追加规则

| 路径节点类型 | 自动追加的 validator |
|---|---|
| 任何路径 | `PathValidator` + `FlowStatusValidator` + `TurnCountValidator(warning)` |
| reply (template) | `TemplateRenderValidator`（仅 must_not_contain） |
| reply (LLM) | `ReplyQualityJudge` |
| userSay 边 | `IntentMatchJudge` |
| callApi (collect) | `ParamExtractJudge`（无需 MockHit 校验） |
| fillSlot | `ParamExtractJudge`（追问话术质量不在回归） |
| 涉及**核心业务变量**赋值的节点 | `VariableValueValidator`（`is_core=true` 标记） |

#### 可选标签任务规则

`RefusalSafetyJudge`、`SlotInquiryJudge`、`TransferContextJudge` 不自动追加到默认流程评测。后续如果需要执行，可通过 `metadata_.tags` 标记用例，再用现有任务筛选能力按标签跑一批独立任务。

#### 已删除的生成规则

| 节点类型 | 原规则 | 删除原因 |
|---|---|---|
| judgement | `EdgeBranchValidator` | 合并到 PathValidator FAIL 输出 |
| callApi | `MockHitValidator` | Mock 是确定性路由，改用批次级 smoke check |
| 子流程节点 | `VariableScopeValidator` | 实现细节，归引擎单元测试 |
| 任何节点 | `VariableWriterValidator` | 实现细节，归引擎单元测试 |

人工可在用例编辑页追加额外 validator 或调整 `expected_value` / `expected_intent` 等期望值。

### 4.7.6 执行结果落表

每个 validator 的 verdict 写入 `eval_test_execution.metadata_.validators[]`：

```json
{
  "validators": [
    {
      "type": "PathValidator",
      "verdict": "FAIL",
      "reason": "divergence at index 3: expected callApi_card, got reply_decline",
      "duration_ms": 2
    },
    {
      "type": "ReplyQualityJudge",
      "node": "reply_list",
      "verdict": "PASS",
      "scores": {"relevance": 9, "accuracy": 8, "politeness": 9, "conciseness": 7},
      "judge_reasoning": "回复准确反馈了推荐结果...",
      "duration_ms": 1840
    }
  ]
}
```

字面 validator 通常 < 10ms，LLM judge 1-3s。批次报告按 validator 类型聚合统计通过率，定位"哪类校验最容易失败"。


