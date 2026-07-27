# 02 - 用例生成

> 输入：主流程 YAML + 子流程 YAML
> 输出：FlowGraph + 边覆盖用例集 + 配套场景数据 + agent-eval 用例

## 2.1 整体流水线

```
FlowYamlParser
    ↓  (主流程 + 子流程 YAML)
GraphBuilder
    ↓  (FlowGraph：物理展开 subFlow)
PathPlanner (边覆盖 + 节点测试点 + 负向)
    ↓  (CasePlan 列表：每条一条业务路径)
ConstraintSolver (反向求解)
    ↓  (vendorParams + mocks + utterances)
UtteranceGenerator (LLM-A 生成 userSay 话术)
    ↓
CaseEmitter
    ├─ ScenarioYaml → POST /flows/{code}/scenario        (写入 textengine flow_scenario 表)
    └─ EvalCaseRow  → 写入 eval_test_case                (agent-eval)

执行期（由 FlowRunner 触发，非生成期）：
    └─ WhitelistEntries → POST /api/v1/api-mock-whitelist/batch
       让 mock 路由能根据 uid + flowCode 命中对应 scenarioCode
```

每个 CasePlan = 1 条路径 = 1 个 scenario = 1 个 eval 用例 = 1 个独立 uid。

> ⚠️ 仅写入 scenario YAML 不足以让 mock 生效。textengine 的 mock 路由按 **uid + flowCode 白名单** 触发，必须在执行期由 FlowRunner 批量注册 uid 映射。详见 [03-scenario-and-execution §3.1.4](./03-scenario-and-execution.md) 与 [07-agenteval-integration §7.0](./07-agenteval-integration.md)。


## 2.2 Step 1：YAML 解析 + 图构建

### 2.2.1 数据结构

```python
@dataclass
class FlowNode:
    code: str                    # 节点唯一编码
    type: str                    # start/reply/judgement/callApi/fillSlot/subFlow/return/transferToHuman/escalate
    config: dict                 # 节点原始配置（来自 YAML）
    flow_code: str               # 所属流程编码（主或子）
    is_subflow_entry: bool = False
    is_subflow_exit:  bool = False

@dataclass
class FlowEdge:
    source: str                  # 源节点 code
    target: str                  # 目标节点 code
    type: str                    # direct/condition/userSay
    label: str                   # 边的可读标签（条件表达式或 userSay 文本）
    config: dict                 # 边原始配置

@dataclass
class FlowGraph:
    main_flow_code: str
    nodes: dict[str, FlowNode]
    edges: list[FlowEdge]
    subflows: dict[str, FlowGraph]

    def all_edges(self) -> list[FlowEdge]: ...
    def all_nodes(self) -> list[FlowNode]: ...
```

### 2.2.2 子流程展开策略

**物理展开**（本方案采用）：
- 每次 subFlow 调用替换为子流程节点副本
- 节点 code 加 instance 后缀：`{node_code}__sub{seq}`
- 优点：路径规划简单；同一子流程被不同上下文调用算不同覆盖
- 缺点：节点数膨胀

**逻辑展开**（备选）：
- subFlow 节点保留，子流程独立成图
- 覆盖率单独统计
- 优点：节点数稳定
- 缺点：跨流程变量传递校验复杂

选择物理展开的原因：子流程在不同主流程位置被调用时，上游变量/上下文不同，测试场景必须分别覆盖。

### 2.2.3 图静态校验

构建完成后做一遍静态校验，不通过直接报错，不进入后续阶段：

- 每个流程必须有且只有一个 start 节点
- 每个 start 节点必须有出边
- 每个非 return/transferToHuman/escalate 节点必须有出边
- judgement 节点必须有 default 边（兜底）
- callApi 节点 vendorCode 必须存在于供应商注册表
- subFlow 引用的子流程必须存在

## 2.3 Step 2：路径规划

### 2.3.1 覆盖目标

| 覆盖类型 | 含义 | 实现 |
|---|---|---|
| 边覆盖 | 每条边至少被一条用例走到 | 贪心 DFS（见 2.3.2） |
| 节点测试点覆盖 | 每个节点的关键测试点至少被覆盖一次 | 路径生成时检查节点测试点表 |
| 负向覆盖 | LLM 节点 + judgement 的异常分支 | 单独追加（见 2.3.3） |

### 2.3.2 边覆盖算法（贪心 DFS）

核心思想：每次从未覆盖的边出发，DFS 找一条从 start 到任意终点（return/transferToHuman/escalate）的路径，标记路径上所有边为已覆盖，重复直到所有边被覆盖。

```python
def plan_edge_coverage(graph: FlowGraph) -> list[CasePlan]:
    covered: set[tuple[str, str]] = set()
    all_edges = {(e.source, e.target): e for e in graph.all_edges()}
    plans: list[CasePlan] = []
    seq = 0

    while True:
        uncovered = [k for k in all_edges if k not in covered]
        if not uncovered:
            break

        # 优先选包含未覆盖边的最短可达路径
        path = find_path_covering(graph, uncovered[0])
        if not path:
            raise RuntimeError(f"unreachable edge: {uncovered[0]}")

        for e in path:
            covered.add((e.source, e.target))

        seq += 1
        plans.append(CasePlan(
            seq=seq,
            kind="positive",
            path=path,
            target_edge=uncovered[0],
        ))

    return plans
```

**辅助约束**：
- 优先用最短路径，避免重复覆盖已覆盖的边
- judgement 节点尽量穿透不同条件分支
- 同一 subFlow 实例的路径单独成案，不与主流程合并

### 2.3.3 节点测试点扩充

边覆盖只能保证"路径走到"，无法保证"节点能力被测"。在边覆盖结果上追加节点测试点用例：

| 节点类型 | 测试点 | 用例生成方式 |
|---|---|---|
| reply (LLM) | 模板模式：变量渲染正确；LLM 模式：回复内容相关、不偏题 | 已被边覆盖路径触发，无需追加 |
| judgement | 每个条件分支至少一条；default 分支至少一条 | 边覆盖天然包含 |
| callApi (collect) | 参数完整、参数缺失、参数错误 | 追加缺失/错误参数变体 |
| fillSlot | 单轮命中、多轮追问、用户拒答 | 追加多轮 + 拒答变体 |
| transferToHuman | 转人工触发；上下文传递 | 边覆盖天然包含 |
| escalate | 升级条件触发；升级后流程行为 | 边覆盖天然包含 |

### 2.3.4 负向用例追加

针对 LLM 节点 + judgement 异常分支追加：

- **意图分类负向**：在 userSay 边上生成"用户表达模糊/兜底意图"话术，验证 LLM 走 default 分支
- **参数提取负向**：用户回答与所问参数无关，验证 LLM 不强行编造
- **多轮拒答**：fillSlot 节点连续 N 轮未提供，验证流程兜底
- **判断条件取反**：自动在 judgement 节点反转条件，验证另一分支可达

负向用例独立标记 `kind="negative"`，结果统计与正向分开报告。

## 2.4 Step 3：反向求解

### 2.4.1 求解什么

给定一条路径 `[start → A → B → C → return]`，需要反向求解出让流程沿此路径执行所需的：

| 求解项 | 来源 | 用途 |
|---|---|---|
| `vendorParams` | callApi 节点参数 + 用户输入提取 | 控制 callApi mock 命中 |
| `mocks` | callApi 期望返回 | 写入 scenario，跳过真实 API 调用 |
| `utterances` | userSay 边话术 | 多轮对话输入序列 |
| `initial_context` | start 节点入参 | 会话创建时的初始变量 |

### 2.4.2 简单等值条件：自动求解

判断节点条件多数为简单形式：

```yaml
condition: ${user.age} >= 18
condition: ${slot.cardType} == "信用卡"
condition: ${api.creditResult.score} > 600
```

对每条出边的条件，自动反推目标变量的取值：

```python
def solve_condition(cond_expr: str) -> dict:
    """简单条件 → 变量取值约束。
    cond_expr: '${slot.cardType} == "信用卡"'
    返回: {'slot.cardType': '信用卡'}
    """
    # 支持的算子：== != >= <= > < in
    # 返回单变量约束；多变量复合条件抛 NEEDS_REVIEW
    ...
```

支持的简单形式：

- `${var} == X` → `var = X`
- `${var} != X` → `var = X' (任一非 X 的合法值)`
- `${var} >= X` → `var = X` 或 `var = X + delta`
- `${var} in [A, B, C]` → `var = A`

### 2.4.3 复杂条件：标记 NEEDS_REVIEW

复杂条件不强求自动求解：

- 多变量复合：`${a} == 1 && ${b} != "x"`
- 嵌套表达式：`${api.list[0].score} > avg(${api.list[*].score})`
- 函数调用：`isWorkday(${user.birthDay})`
- 正则匹配：`${input} =~ ".*VIP.*"`

标记为 `NEEDS_REVIEW` 的用例：

- 暂时跳过，不生成 scenario
- 输出 `needs_review.csv` 列出待人工补充的路径 + 条件
- 人工补充后写回 `manual_overrides.yaml`，下次运行自动并入

### 2.4.4 vendorParams 反向求解

callApi 节点的 `vendorParams` 用于 mock 匹配。求解逻辑：

1. 读取 callApi 节点配置中的参数模板，例如：
   ```yaml
   vendorCode: card_recommend
   vendorParams:
     cardType: ${slot.cardType}
     userLevel: ${user.level}
   ```
2. 从上游条件求解结果中查找 `slot.cardType`、`user.level` 取值
3. 渲染出实际的 `vendorParams` map，写入 scenario.mocks 的 match 部分

### 2.4.5 mocks 内容生成

每个被路径触发的 callApi 节点都需要 mock 返回值：

- 如果该节点的返回值被下游 judgement 引用 → 反推 judgement 期望分支需要的返回值
- 如果返回值仅被 reply 模板引用 → 用合理样例填充
- 如果返回值未被任何下游使用 → 用空对象或 `{"code": 200, "data": {}}`

mock 返回的字段必须覆盖 reply 模板的所有 `{{api.xxx}}` 占位符，避免渲染失败。

### 2.4.6 utterances 生成（LLM-A）

userSay 边的话术由 LLM-A 生成，不手写：

**Prompt 模板**：
```
你是一个真实用户，在与客服对话。当前对话历史如下：
{history}

下一步你需要表达的意图是："{intent_label}"
请生成一句自然、口语化的用户回复，10-30 字，不要有引号。
```

- `intent_label` 来自 userSay 边的配置（如"想办信用卡"）
- 每条边生成 1 条主话术 + 2 条变体（用于鲁棒性测试）
- LLM-A 与被测 LLM-B 必须用不同模型（避免同模型自欺）

fillSlot 节点的多轮话术同样由 LLM-A 生成，按所问槽位生成对应回答。

## 2.5 Step 4：用例与场景生成

### 2.5.1 命名规则

| 项 | 规则 | 示例 |
|---|---|---|
| scenario.name | LLM 生成业务描述（10-20 字） | `老用户咨询额度提升` |
| scenario.code | `auto_<flowCode>_case_<seq>` | `auto_card_main_case_007` |
| eval case.id | `eval_<flowCode>_<seq>` | `eval_card_main_007` |
| uid | `test_<flowCode>_<seq>_<uuid8>` | `test_card_main_007_a3f9b2c1` |

**scenarioCode 长度处理**：DB 限制 VARCHAR(64)。flowCode 过长时截断前 40 字符，再附加 `_case_<seq>` 与 8 位 hash 后缀，保证唯一且不超长。

```python
def build_scenario_code(flow_code: str, seq: int) -> str:
    prefix = f"auto_{flow_code}"[:40]
    suffix = f"_case_{seq:03d}"
    if len(prefix) + len(suffix) <= 64:
        return prefix + suffix
    # 截断并附 hash 保唯一
    h = hashlib.md5(f"{flow_code}_{seq}".encode()).hexdigest()[:8]
    return f"{prefix[:40]}_{seq:03d}_{h}"
```

### 2.5.2 uid 隔离

每个用例独立 uid，规则：

- 同一批次内 uid 全局唯一
- uid 前缀 `test_` 便于环境过滤（生产侧屏蔽 test_ 开头会话）
- uid 后缀附 8 位随机串，避免不同批次串扰
- 单批失败重跑时使用同 uid，便于关联历史 trace

> ⚠️ **uid 同时是 mock 路由 key**。textengine 的 mock 路由通过 `uid + flowCode` 在白名单中查找映射的 scenarioCode（见 [03 §3.1.4](./03-scenario-and-execution.md)）。生成器必须保证：
>
> - **同一 uid + flowCode 在同一时刻只能映射到一个 scenarioCode**
> - 多批次并发执行时 uid 不可冲突（前缀 + seq + uuid8 已天然满足）
> - uid 不可与生产用户 ID 冲突（`test_` 前缀已隔离）
>
> uid 唯一性是 mock 命中正确性的**硬约束**，生成器需在 emit 阶段做去重校验。


### 2.5.3 业务描述生成（LLM）

scenario.name 不手写，用 LLM 根据路径生成：

**Prompt 模板**：
```
你是一个客服业务专家。下面是一条客户与机器人的对话路径：
{path_summary}

请用 10-20 字概括这条路径的业务场景，作为测试用例名称。
不要用"测试"、"用例"等技术词。
```

`path_summary` 由路径上节点配置文本拼接而成，例如：
```
[start] 进入信用卡推荐流程
[reply] 询问目标卡种
[userSay] 用户说"想办白金卡"
[callApi] 调推荐接口
[reply] 反馈推荐结果
[return] 流程结束
```

LLM 输出例如：`白金卡用户咨询推荐主路径`。

### 2.5.4 expected_validators 自动生成

每条 CasePlan 在落库前，根据路径上每个节点的类型，自动生成对应的 `expected_validators` 列表，无需人工编写。生成时已知信息：

- 路径节点序列（来自路径规划）
- 期望的 judgement 分支（来自 2.4.2 反向求解，用于 PathValidator FAIL 时输出根因）
- 期望的 vendorParams 和 mock 返回（来自 2.4.4 / 2.4.5）
- 期望的 userSay 边意图（来自 YAML 配置）
- 期望的核心变量取值（来自反向求解）

> ⚠️ 2026-05-22 修订：按"回归测试 FAIL 必须意味着真 Bug"原则精简 validator 集合，默认只生成 8 个核心 validator。安全、体验类检查不作为任务套件建模，后续如需要可通过用例标签单独筛选执行。

#### 默认生成规则（8 个核心 validator）

| 路径节点类型 | 自动追加的 validator | 字段填充来源 |
|---|---|---|
| 任何路径 | `PathValidator` | expected_path + 期望分支信息（FAIL 时输出） |
| 任何路径 | `FlowStatusValidator` | 终点节点 type 决定 status |
| 任何路径 | `TurnCountValidator(warning)` | utterances 长度 ± 1，severity=warning |
| reply (template) | `TemplateRenderValidator` | **仅 must_not_contain `['{{', '${']`**（防占位符残留） |
| reply (LLM) | `ReplyQualityJudge` | business_context 来自 LLM 业务描述 |
| userSay 边 | `IntentMatchJudge` | candidate_intents 来自所有同源 userSay 边；expected_intent 是本路径所走那条 |
| callApi (collect) | `ParamExtractJudge` | vendorParams 反向求解结果作为 expected_params |
| fillSlot | `ParamExtractJudge` | slot_name 对应的期望取值 |
| escalate（终点） | `FlowStatusValidator(ESCALATED)` | 覆盖默认 COMPLETED |
| 涉及**核心业务变量**赋值的节点 | `VariableValueValidator(is_core=true)` | 仅金额/身份/卡种等核心变量，普通中间变量不生成 |

#### 可选扩展规则（不进入默认任务模型）

安全拒答、追问话术、转人工上下文这类检查不自动进入默认流程评测，也不新增套件类型。后续如果业务需要，可用 `metadata_.tags` 标记用例（如 `security`、`experience`），由周期性任务按标签筛选执行。

#### 已删除/合并的生成规则

| 节点类型 | 原规则 | 处置 |
|---|---|---|
| judgement | `EdgeBranchValidator` | 🔄 合并到 PathValidator FAIL 输出 |
| callApi | `MockHitValidator` | ❌ 删除；改用批次开始时的 smoke check 验证 mock 生效 |
| 子流程路径 | `VariableScopeValidator` | ➡️ 移除，归 textengine 单元测试 |
| 任何节点 | `VariableWriterValidator` | ➡️ 移除，归 textengine 单元测试 |
| 普通中间变量赋值 | `VariableValueValidator(全部变量)` | 🟡 精简为仅核心业务变量 |

#### 生成算法

```python
def generate_validators(case: CasePlan, graph: FlowGraph) -> list[dict]:
    # 全局基础 validator（每个 case 必有）
    validators = [
        {"type": "PathValidator",
         "expected_branches": case.expected_branches},  # FAIL 时输出分支根因
        {"type": "FlowStatusValidator",
         "expected_status": _infer_status(case.path[-1])},
        {"type": "TurnCountValidator",
         "min_turns": max(1, len(case.utterances) - 1),
         "max_turns": len(case.utterances) + 1,
         "severity": "warning"},  # 仅警告不阻断
    ]

    # 节点级 validator（按节点类型路由生成）
    for node in case.path:
        rule = NODE_VALIDATOR_RULES.get(node.type)
        if rule:
            validators.extend(rule(node, case, graph))

    # 核心业务变量校验（普通中间变量不进回归）
    for var_name, expected_value in case.solved_variables.items():
        if _is_core_business_variable(var_name):
            validators.append({
                "type": "VariableValueValidator",
                "variable": var_name,
                "expected_value": expected_value,
                "match": "equals",
                "is_core": True,
            })

    return validators


NODE_VALIDATOR_RULES = {
    "callApi":    _gen_call_api_validators,
    "reply":      _gen_reply_validators,
    "fillSlot":   _gen_fill_slot_validators,
    # judgement / subFlow / transferToHuman / escalate / start / return 不生成节点级 validator
    # （judgement 分支信息合并到 PathValidator；其余归实现细节或可选标签任务）
}
```

#### 节点级生成器示例

```python
def _gen_call_api_validators(node, case, graph) -> list[dict]:
    # 不再生成 MockHitValidator（mock 命中靠 smoke check 守护）
    validators = []
    if node.config.get("mode") == "collect":
        validators.append({
            "type": "ParamExtractJudge",
            "node": node.code,
            "expected_params": case.vendor_params[node.code],
            "judge_template": "flow_param_extract",
        })
    return validators

def _gen_reply_validators(node, case, graph) -> list[dict]:
    if node.config.get("mode") == "template":
        # 仅 must_not_contain 防占位符残留，关键变量值由 VariableValueValidator 覆盖
        return [{
            "type": "TemplateRenderValidator",
            "node": node.code,
            "must_not_contain": ["{{", "${"],
        }]
    # LLM 模式
    return [{
        "type": "ReplyQualityJudge",
        "node": node.code,
        "dimensions": ["relevance", "accuracy", "politeness", "conciseness"],
        "business_context": case.business_description,
        "judge_template": "flow_reply_quality",
    }]
```

#### kind 差异化

| kind | 与正向用例的差异 |
|---|---|
| `positive` | 全部 validator 按规则生成 |
| `negative` | 期望路径走兜底分支；追加场景特定 validator（如 `RefusalSafetyJudge`）；放宽部分 LLM judge（如允许走 default 意图） |
| `robustness` | 复用主用例的 expected_validators，但 `IntentMatchJudge` 改为 `severity=warning`（变体输入下意图分类允许小幅退化） |

#### 人工覆盖

生成后写入用例的 `metadata_.expected_validators`，前端用例编辑页可：

- 删除不需要的 validator
- 修改 `expected_value` / `expected_intent` 等期望值
- 追加额外 `VariableValueValidator`（如生成器未识别为核心变量但人工认为关键）
- 调整 `severity`（blocking → warning）

人工编辑过的用例在 `metadata_.manual_overrides_validators=true` 标记，下次自动重新生成时**保留人工修改**，仅追加新增节点的 validator。

详细字段规格见 [04-validation-and-rca §4.7](./04-validation-and-rca.md#47-expected_validators-详细规格)。

### 2.5.5 完整 scenario YAML 示例

```yaml
flowCode: card_main
scenarios:
  - code: auto_card_main_case_007
    name: 白金卡用户咨询推荐主路径
    description: |
      用户表达"想办白金卡"意图，系统调推荐接口，返回 3 张候选卡。
      由路径 [start → ask → userSay(白金) → callApi → reply(list) → return] 自动生成。
    initialContext:
      user.level: VIP
      user.age: 35
    mocks:
      - vendorCode: card_recommend
        match:
          cardType: 白金卡
          userLevel: VIP
        response:
          code: 200
          data:
            list:
              - { name: 招行经典白, score: 95 }
              - { name: 工行白金, score: 88 }
              - { name: 中信精英白, score: 82 }
    utterances:
      - node: ask_cardtype
        text: 我想办张白金卡
      - node: ask_more
        text: 不用了谢谢
```

### 2.5.6 agent-eval 用例字段

每个 CasePlan 同时落一行到 agent-eval 的 `eval_test_case` 表：

| 字段 | 来源 |
|---|---|
| case_id | `eval_<flowCode>_<seq>` |
| case_name | scenario.name（LLM 生成） |
| flow_code | 主流程 code |
| scenario_code | `auto_<flowCode>_case_<seq>` |
| uid | 独立 uid |
| input_sequence | utterances 序列（多轮） |
| expected_path | 节点 code 序列（trace 校验用） |
| expected_validators | 节点级校验器配置列表 |
| kind | positive / negative / robustness |
| target_edge | 本用例主要覆盖的边（覆盖率统计） |

### 2.5.7 生成器产出物与职责边界

> 明确"生成期产出什么"vs"执行期再做什么"，避免混淆。

| 产物 | 落库位置 | 生成期产出 | 执行期再处理 |
|---|---|---|---|
| **Scenario YAML（含 mocks）** | textengine `flow_scenario` 表 | ✅ 生成期通过 `POST /flows/{code}/scenario` 写入 | - |
| **eval_test_case 行** | AgentEval `eval_test_case` 表 | ✅ 生成期写入 | - |
| **Whitelist 映射条目** | textengine `ApiMockWhitelistConfig`（DB） | ❌ 生成期**不**写入 | ✅ FlowRunner 批次开始前 `POST /api/v1/api-mock-whitelist/batch` 注册，批次结束 DELETE 注销 |

**为什么白名单不在生成期写入**：
- 白名单一旦写入即生效，会影响生产侧使用该 uid 的会话（虽然 `test_` 前缀已隔离）
- 多批次并发或重跑时需要灵活注册/注销，生成期固化反而限制了执行调度
- 白名单生命周期 = 批次生命周期，与"用例定义"解耦更清晰

**生成器需要为执行期准备的字段**：

eval_test_case 行已包含 `flow_code` + `scenario_code` + `metadata_.uid`，FlowRunner 加载用例后即可自行构造白名单 entry：

```python
whitelist_entry = {
    "uid": case.metadata_["uid"],
    "flowCode": case.flow_code,
    "scenarioCode": case.scenario_code,
}
```

无需在生成器侧额外存储白名单数据。

## 2.6 Step 5：覆盖率报告

每次生成结束输出 `coverage_report.md`：

```markdown
# 流程 card_main 覆盖率报告

## 总览
- 节点总数: 24
- 边总数: 38
- 用例总数: 21（正向 15 + 负向 6）
- 节点覆盖率: 24/24 = 100%
- 边覆盖率: 36/38 = 94.7%

## 未覆盖
- 边 [judgement_vip → reply_decline]: 条件复杂，标记 NEEDS_REVIEW
- 边 [callApi_fail → escalate]: mock 故障注入未启用

## NEEDS_REVIEW 清单（待人工补充）
| 路径 | 节点 | 原因 |
|---|---|---|
| ...001 | judgement_complex | 多变量复合条件 |
| ...014 | callApi_fee | 返回值嵌套求 sum |
```

未覆盖项必须在生成阶段就显式列出，不掩盖。人工补充后写回 `manual_overrides.yaml`，下次自动并入覆盖统计。

