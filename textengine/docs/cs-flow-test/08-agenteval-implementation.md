# 08 - AgentEval 改造方案详细设计

> 输入：现有 AgentEval（FastAPI + SQLAlchemy + Arq/Redis + Vue3）
> 输出：流程评测能力的数据库/后端/前端三层改造，**严格兼容**现有 security/intent/effect 评测

## 8.0 兼容性铁律

任何改动遵循三条铁律：

1. **现有 router 一律不改**：只新增 `/flow/*` 子路由
2. **现有数据表只加列不改列**：新增字段一律 `nullable=True` 或 `server_default=""`
3. **现有 unified_runner.py 不动**：worker 入口新增分流分支，原路径完整保留

发布前回归只需跑现有 security/intent/effect 端到端用例，无差异即视为兼容通过。

## 8.1 数据库改造

### 8.1.1 现有表扩展（2 张表，3 个新字段）

#### eval_test_case 加 2 列

```python
# alembic/versions/xxx_add_flow_fields_to_test_case.py
def upgrade():
    op.add_column("eval_test_case",
        sa.Column("flow_code", sa.String(64), nullable=False, server_default=""))
    op.add_column("eval_test_case",
        sa.Column("scenario_code", sa.String(64), nullable=False, server_default=""))
    op.create_index("idx_tc_flow_code", "eval_test_case", ["flow_code"])
    op.create_index("idx_tc_scenario_code", "eval_test_case", ["scenario_code"])

def downgrade():
    op.drop_index("idx_tc_scenario_code", "eval_test_case")
    op.drop_index("idx_tc_flow_code", "eval_test_case")
    op.drop_column("eval_test_case", "scenario_code")
    op.drop_column("eval_test_case", "flow_code")
```

兼容性：现有用例 `flow_code/scenario_code` 默认空串，所有现有查询不带 `test_type=flow` 过滤时自动忽略这两列。

#### eval_test_task 加 1 列

```python
def upgrade():
    op.add_column("eval_test_task",
        sa.Column("flow_code", sa.String(64), nullable=False, server_default=""))
    op.create_index("idx_tt_flow_code", "eval_test_task", ["flow_code"])
```

- `flow_code`：本次任务针对的流程；非流程评测任务为空串

### 8.1.2 新增表（3 张）

#### eval_flow_definition（流程元数据缓存）

```sql
CREATE TABLE eval_flow_definition (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  flow_code     VARCHAR(64)  NOT NULL UNIQUE,
  flow_name     VARCHAR(200) NOT NULL DEFAULT '',
  domain        VARCHAR(30)  NOT NULL DEFAULT '',
  version       INT          NOT NULL DEFAULT 0,
  node_count    INT          NOT NULL DEFAULT 0,
  edge_count    INT          NOT NULL DEFAULT 0,
  graph_json    JSON,                 -- 解析后的 FlowGraph（节点+边+子流程）
  last_synced_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_fd_domain (domain)
);
```

存储用例生成器解析后的流程结构，避免每次重跑都重新调 textengine 拉 YAML。

#### eval_flow_generation_job（用例生成任务）

```sql
CREATE TABLE eval_flow_generation_job (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  job_no        VARCHAR(64)  NOT NULL UNIQUE,
  flow_code     VARCHAR(64)  NOT NULL,
  options_json  JSON,                 -- 生成选项（覆盖策略/变体数等）
  status        VARCHAR(20)  NOT NULL DEFAULT 'pending', -- pending/running/completed/failed
  progress      INT          NOT NULL DEFAULT 0,         -- 0-100
  current_stage VARCHAR(30)  NOT NULL DEFAULT '',         -- yaml_parse/path_plan/llm_gen/emit
  result_json   JSON,                 -- 含 coverage_report + needs_review 清单
  error_message TEXT,
  created_by    BIGINT,
  created_at    DATETIME NOT NULL,
  updated_at    DATETIME NOT NULL,
  INDEX idx_fgj_flow_code (flow_code),
  INDEX idx_fgj_status (status)
);
```

异步任务，前端轮询 `GET /api/v2/flow/cases/generate/{job_no}` 显示进度。

#### eval_flow_whitelist_log（白名单注册审计）

```sql
CREATE TABLE eval_flow_whitelist_log (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_no       VARCHAR(64)  NOT NULL,
  action        VARCHAR(10)  NOT NULL,  -- register / unregister
  entries_count INT          NOT NULL DEFAULT 0,
  request_json  JSON,                   -- 实际请求体
  response_code INT,
  duration_ms   INT,
  created_at    DATETIME NOT NULL,
  INDEX idx_fwl_task_no (task_no)
);
```

用途：审计白名单操作，排查 mock 路由未生效问题。每个批次开始/结束各 1 条记录。

### 8.1.3 不新增的表（决策说明）

| 候选表 | 不建表理由 |
|---|---|
| `eval_flow_trace_cache` | trace 数据可从 textengine 实时拉取，AgentEval 不应承担二次存储；如频繁拉取过慢再考虑 |
| `eval_flow_validator_result` | 已落 `eval_test_execution.execution_metadata.validators[]`，无需独立表 |
| `eval_flow_coverage_history` | 已落 `eval_flow_generation_job.result_json.coverage_report`，按生成任务回溯即可 |
| `eval_flow_mock_whitelist` | 白名单在 textengine 侧维护，AgentEval 只调接口，不重复存储 |

### 8.1.4 metadata 字段约定（不改 schema 仅约定）

`eval_test_case.metadata_` JSON 内（流程评测专用）：

```json
{
  "uid": "test_card_main_007_a3f9b2c1",
  "kind": "positive | negative | robustness",
  "variant_of": null | "<父用例 case_no>",
  "target_edge": ["source_node", "target_node"],
  "initial_context": {"user.level": "VIP"},
  "input_sequence": [{"node": "ask", "text": "..."}],
  "expected_path": ["start", "ask", "...", "return"],
  "expected_validators": [...],
  "manual_overrides_validators": false
}
```

`eval_test_execution.execution_metadata` JSON 内（流程评测专用）：

```json
{
  "verdict": "PASS | FAIL",
  "root_cause": "ENGINE_BUG | LLM_QUALITY | TEST_DATA_PROBLEM | ENV_PROBLEM",
  "divergence_node": "judgement_xxx",
  "actual_path": [...],
  "expected_path": [...],
  "validators": [
    {"name": "PathValidator", "verdict": "FAIL", "reason": "...", "divergence_branch": {...}}
  ],
  "trace_session_id": "sid_xxx"
}
```

`eval_test_task.config_snapshot` JSON 内（流程评测专用）：

```json
{
  "flow_code": "card_main",
  "flow_version": 3,
  "case_filter": {"kind": ["positive", "negative"], "tags": ["核心"]},
  "stability_runs": 1,
  "whitelist_strategy": "auto_register_per_batch"
}
```

## 8.2 后端服务层改造

### 8.2.1 新增模块结构

```
server/app/
├── api/v2/
│   └── flow/                     # 新增：流程评测专属路由
│       ├── __init__.py
│       ├── definitions.py        # /api/v2/flow/definitions/*
│       ├── generation.py         # /api/v2/flow/cases/generate/*
│       ├── coverage.py           # /api/v2/flow/coverage/*
│       └── schemas.py            # Pydantic 模型
│
├── core/
│   ├── engines/
│   │   └── flow_engine.py        # 新增：替代 ConversationEngine（流程评测路径）
│   ├── services/
│   │   └── flow_service.py       # 新增：流程定义同步、白名单管理
│   └── validators/               # 新增：字面 validator 注册表
│       ├── __init__.py           # VALIDATOR_REGISTRY
│       ├── path_validator.py
│       ├── flow_status_validator.py
│       ├── variable_value_validator.py
│       ├── template_render_validator.py
│       ├── turn_count_validator.py
│       └── failure_classifier.py
│
├── clients/
│   └── textengine_client.py      # 新增：textengine HTTP 客户端
│
├── tasks/
│   ├── unified_runner.py         # 不动
│   └── flow_runner.py            # 新增：流程评测专属 runner
│
├── scripts/
│   └── flow_case_gen/            # 新增：CLI 用例生成器
│       ├── __main__.py
│       ├── yaml_parser.py
│       ├── graph_builder.py
│       ├── path_planner.py
│       ├── constraint_solver.py
│       ├── utterance_generator.py
│       └── case_emitter.py
│
└── models/
    ├── flow_definition.py        # 新增表对应
    ├── flow_generation_job.py    # 新增表对应
    └── flow_whitelist_log.py     # 新增表对应
```

兼容性：现有目录文件零删除，仅新增；新增模块通过显式 import 引入，不影响现有模块加载顺序。

### 8.2.2 FlowRunner（核心执行器）

放在 `server/app/tasks/flow_runner.py`。**不修改** `unified_runner.py`。Arq worker 入口加一个分支：

```python
# server/app/tasks/unified_runner.py（仅在 execute_task 入口加 3 行）
async def execute_task(ctx, task_no: str):
    task = await load_task(task_no)
    if task.test_type == "flow":                   # 新增分流
        from app.tasks.flow_runner import execute_flow_task
        return await execute_flow_task(ctx, task_no)
    # ... 原有逻辑完全保留
```

flow_runner.py 主要结构：

```python
async def execute_flow_task(ctx, task_no: str):
    task = await load_task(task_no)
    cases = await load_flow_cases(task)

    te_client = TextEngineClient.from_task(task)
    validator_registry = ValidatorRegistry()
    classifier = FailureClassifier()

    # 1. 推送 scenario YAML（含 mocks）到 textengine
    await te_client.write_scenarios(task.flow_code, cases)

    # 2. 批量注册 uid 白名单
    whitelist_entries = [build_whitelist_entry(c) for c in cases]
    await te_client.register_whitelist(whitelist_entries, task_no=task_no)

    try:
        # 3. 批次开始：smoke check 验证 mock 路由
        await smoke_check_mock_routing(cases[0], te_client)

        # 4. 并发执行用例（复用现有 task.concurrency 字段）
        sem = asyncio.Semaphore(task.concurrency)
        results = await asyncio.gather(*[
            _run_one(c, te_client, validator_registry, classifier, sem)
            for c in cases
        ])

        # 5. 落 execution + 聚合 task 指标（复用现有表）
        await persist_executions(task_no, results)
        await aggregate_metrics(task_no)
    finally:
        # 6. 注销白名单
        await te_client.unregister_whitelist(whitelist_entries, task_no=task_no)
```

### 8.2.3 TextEngineClient

放在 `server/app/clients/textengine_client.py`。封装所有对 textengine 的 HTTP 调用，**独立于现有 AgentCaller**（AgentCaller 调被测 LLM，TextEngineClient 调流程引擎，职责不同）。

关键方法签名：

```python
class TextEngineClient:
    @classmethod
    def from_task(cls, task: TestTask) -> "TextEngineClient": ...

    # Scenario 写入
    async def write_scenarios(self, flow_code: str, cases: list[TestCase]) -> None: ...

    # 白名单（带审计落库）
    async def register_whitelist(self, entries: list[dict], task_no: str) -> None: ...
    async def unregister_whitelist(self, entries: list[dict], task_no: str) -> None: ...

    # Session
    async def create_session(self, flow_code: str, uid: str,
                              initial_context: dict | None = None) -> str: ...
    async def chat(self, sid: str, text: str) -> ChatResponse: ...
    async def close_session(self, sid: str) -> None: ...

    # Trace
    async def get_trace(self, sid: str, wait_ms: int = 500,
                        max_retries: int = 3) -> FlowTrace: ...
```

### 8.2.4 ValidatorRegistry

放在 `server/app/core/validators/__init__.py`：

```python
VALIDATOR_REGISTRY = {
    "PathValidator": PathValidator,
    "FlowStatusValidator": FlowStatusValidator,
    "VariableValueValidator": VariableValueValidator,
    "TemplateRenderValidator": TemplateRenderValidator,
    "TurnCountValidator": TurnCountValidator,
}

class ValidatorRegistry:
    def run_all(self, case: TestCase, transcripts: list, trace: FlowTrace) -> list[dict]:
        results = []
        for v_config in case.metadata_["expected_validators"]:
            v_type = v_config["type"]
            if v_type in VALIDATOR_REGISTRY:
                v = VALIDATOR_REGISTRY[v_type](v_config)
                results.append(v.validate(case, transcripts, trace))
            else:
                results.append(self._run_judge(v_config, case, transcripts, trace))
        return results
```

LLM-as-judge **复用** 现有 `JudgeOrchestrator`，仅追加流程评测必需的 judge 模板（见 8.2.5）。不重写 judge 框架。

### 8.2.5 Judge 模板入库

通过 alembic data migration 一次性 seed 3 条 `eval_judge_template` 记录：

```python
# alembic/versions/xxx_seed_flow_judge_templates.py
FLOW_JUDGE_TEMPLATES = [
    {
        "name": "flow_intent_match",
        "category": "flow",
        "config": {
            "prompt": "...",  # 见 04 §4.3.1
            "output_schema": {"verdict": "string", "reason": "string"},
            "default_llm_config_id": None,  # 用户后续在 UI 选
        },
    },
    # flow_param_extract / flow_reply_quality
]
```

#### 复用 prompt_service 的四级降级

`prompt_service.load_prompt(name, domain, test_type)` 已有降级查找：
`(domain, "flow") → (domain, "") → ("", "flow") → ("", "")`

流程评测 judge prompt 用 `test_type="flow"` 注册，自然进入降级链。不破坏现有 prompt。

## 8.3 后端 API 设计

### 8.3.1 新增路由注册

在 `server/app/api/v2/__init__.py`（或主 router 文件）中追加一行：

```python
from app.api.v2.flow import definitions, generation, coverage
api_router.include_router(definitions.router, prefix="/flow", tags=["流程评测"])
api_router.include_router(generation.router, prefix="/flow", tags=["流程评测"])
api_router.include_router(coverage.router, prefix="/flow", tags=["流程评测"])
```

不影响现有任何 router。

### 8.3.2 新增接口清单

#### 流程定义管理（definitions.py）

| Method | Path | 功能 | 入参 | 出参 |
|---|---|---|---|---|
| GET | /api/v2/flow/definitions | 列出已接入的流程 | domain, keyword | `[{flow_code, flow_name, domain, node_count, edge_count}]` |
| POST | /api/v2/flow/definitions/sync | 同步指定流程的 YAML → 更新 graph_json | `{flow_code, version?}` | `{flow_code, node_count, edge_count, synced_at}` |
| GET | /api/v2/flow/definitions/{flow_code}/graph | 获取流程图结构（供前端可视化） | - | `{nodes, edges, subflows}` |

#### 用例生成（generation.py）

| Method | Path | 功能 | 入参 | 出参 |
|---|---|---|---|---|
| POST | /api/v2/flow/cases/generate | 提交用例生成任务（异步） | `{flow_code, options: {coverage, include_negative, variant_count}}` | `{job_no, status: "pending"}` |
| GET | /api/v2/flow/cases/generate/{job_no} | 查询生成进度 | - | `{job_no, status, progress, current_stage, result?}` |
| POST | /api/v2/flow/cases/generate/{job_no}/cancel | 取消生成 | - | `{cancelled: true}` |

#### 覆盖率查询（coverage.py）

| Method | Path | 功能 | 入参 | 出参 |
|---|---|---|---|---|
| GET | /api/v2/flow/coverage/{flow_code} | 查询边/节点覆盖率 | - | `{node_coverage, edge_coverage, uncovered, needs_review}` |

### 8.3.3 复用现有接口（无需改动）

| 接口 | 复用方式 |
|---|---|
| `GET /api/v2/cases?test_type=flow` | 列出流程评测用例（现有过滤已支持 test_type） |
| `POST /api/v2/cases` | 手工创建流程用例（metadata_ 字段已支持 JSON） |
| `GET /api/v2/cases/{id}` | 查看用例详情（前端按 test_type 渲染 metadata 区块） |
| `POST /api/v2/tasks` | 创建流程评测任务（test_type=flow + flow_code） |
| `GET /api/v2/tasks/{task_no}/report` | 查看任务报告（前端按 test_type 渲染不同维度） |
| `GET /api/v2/executions/by-task/{task_no}` | 查看执行明细 |
| `GET /api/v2/executions/{no}/turns` | 查看对话轮次 |
| `POST /api/v2/cases/{case_no}/debug` | 调试单个流程用例（复用现有 debug 入口） |

**TaskCreate 扩展**：现有 `POST /api/v2/tasks` 的入参 `TaskCreate` 需加可选字段：

```python
class TaskCreate(BaseModel):
    # ... 现有字段全部保留
    flow_code: str | None = None       # 新增可选
```

兼容性：`flow_code=None` 时走原逻辑，不影响现有任务创建。

## 8.4 前端改造

### 8.4.1 现有页面复用（零改动或极小改动）

#### 用例列表页（`web/src/views/cases/List.vue`）

改动量：约 20 行。

- 筛选区增加 `test_type=flow` tab（现有 tab 是 security / intent / effect）
- 表格增加 `flow_code`、`scenario_code` 两列（`v-if="testType === 'flow'"` 控制显隐）
- 点击行进详情时，`test_type=flow` 跳转到 `FlowCaseDetail.vue`（新页面），其余跳原页面

#### 任务创建页（`web/src/views/tasks/Create.vue`）

改动量：约 30 行。

- 测试类型下拉增加"流程评测"选项
- 选择"流程评测"后，显示流程选择下拉（调 `GET /flow/definitions`）
- 其余表单项（并发度、judge 配置等）复用现有组件
- 提交时 `test_type="flow"` + `flow_code`

#### 执行结果页（`web/src/views/tasks/Report.vue`）

改动量：约 40 行。

- `test_type=flow` 时，指标卡片切换为 L1-L4 指标（见 05 章节定义）
- 明细表格增加"根因"列（从 execution_metadata.root_cause 读取）
- 点击执行详情时，`test_type=flow` 跳转到 `FlowExecutionDetail.vue`（新页面）

### 8.4.2 新增页面（3 个 Vue 页面）

```
web/src/views/flow/
├── FlowCaseDetail.vue          # 流程用例详情
├── FlowExecutionDetail.vue     # 流程执行详情
└── FlowCoverage.vue            # 流程覆盖率可视化
```

#### FlowCaseDetail.vue

路由：`/cases/:id/flow`（仅 test_type=flow 时进入）

布局：

```
┌────────────────────────────────────────────┐
│ 基本信息区                                  │
│ 用例名 / flow_code / scenario_code / uid   │
│ kind(正向/负向/鲁棒性) / variant_of         │
├────────────────────────────────────────────┤
│ 对话序列区（input_sequence 表格）            │
│ 轮次 | 节点 | 用户话术                       │
├────────────────────────────────────────────┤
│ 期望路径区（expected_path 可视化条）         │
│ start → ask → callApi → reply → return     │
├────────────────────────────────────────────┤
│ 校验器列表区（expected_validators 表格）     │
│ 类型 | 节点 | 期望值 | 校验目标              │
├────────────────────────────────────────────┤
│ 场景数据区（metadata.initial_context +      │
│   展开 scenario YAML）                       │
└────────────────────────────────────────────┘
```

#### FlowExecutionDetail.vue

路由：`/executions/:no/flow`（仅 test_type=flow 时进入）

布局：

```
┌────────────────────────────────────────────┐
│ 结果总览                                    │
│ verdict(大号 PASS/FAIL) | root_cause       │
│ 分叉节点 | 分叉类型                          │
├──────────────┬─────────────────────────────┤
│ 对话回放区    │  路径对比区                   │
│ user: ...    │  expected: start→ask→...→ret │
│ bot:  ...    │  actual:   start→ask→...→ret │
│              │  (diff 高亮)                  │
├──────────────┴─────────────────────────────┤
│ 校验器结果区                                 │
│ 名称 | verdict | reason | 耗时              │
│ (LLM judge 展开可看 judge_reasoning)        │
├────────────────────────────────────────────┤
│ Trace 链接：[在新标签页打开 textengine trace]│
└────────────────────────────────────────────┘
```

#### FlowCoverage.vue

路由：`/flow/coverage/:flowCode`

布局：

```
┌────────────────────────────────────────────┐
│ 覆盖率总览卡片                              │
│ 节点覆盖率 100% | 边覆盖率 94.7%            │
│ 用例总数 21 | NEEDS_REVIEW 2               │
├────────────────────────────────────────────┤
│ 流程图可视化（SVG/D3）                       │
│ 节点: 绿=已覆盖, 黄=部分, 红=未覆盖          │
│ 边:   实线=已覆盖, 虚线=未覆盖              │
│ (点击节点/边弹出覆盖该节点/边的用例列表)      │
├────────────────────────────────────────────┤
│ 未覆盖清单表格                              │
│ 边/节点 | 原因(NEEDS_REVIEW/不可达)          │
└────────────────────────────────────────────┘
```

### 8.4.3 路由注册

在 `web/src/router/index.ts` 追加（不修改现有路由）：

```typescript
{
  path: '/flow',
  component: Layout,
  children: [
    { path: 'coverage/:flowCode', component: FlowCoverage },
  ]
},
// 嵌入现有 /cases 和 /tasks 路由下（条件子路由）
```

### 8.4.4 新增 API 调用模块

```
web/src/api/flow.ts   # 封装 /api/v2/flow/* 的请求函数
```

```typescript
export function getFlowDefinitions(params?: { domain?: string }) { ... }
export function syncFlowDefinition(flowCode: string) { ... }
export function generateFlowCases(flowCode: string, options: object) { ... }
export function getGenerationJob(jobNo: string) { ... }
export function getFlowCoverage(flowCode: string) { ... }
```

## 8.5 数据流全景

```
[用例生成] CLI / API 触发
    ↓
flow_case_gen 解析 YAML → 生成 CasePlan 列表
    ↓
CaseEmitter:
  ├─ 写入 eval_test_case (test_type=flow, metadata_ 含 uid/validators 等)
  └─ 同步 eval_flow_definition.graph_json

[任务执行] 前端 POST /api/v2/tasks (test_type=flow)
    ↓
Arq worker → execute_task → 分流到 execute_flow_task
    ↓
FlowRunner:
  1. 加载 test_type=flow 的 cases
  2. TextEngineClient.write_scenarios → POST /flows/{code}/scenario
  3. TextEngineClient.register_whitelist → POST /api/v1/api-mock-whitelist/batch
  4. smoke_check_mock_routing → 跑 1 个 case 验证
  5. 并发 run_one:
     a. create_session → POST /flow-sessions
     b. chat × N → POST /flow-sessions/{sid}/chat
     c. get_trace → GET /flow-sessions/{sid}/trace
     d. close → POST /flow-sessions/{sid}/close
     e. ValidatorRegistry.run_all → 字面 validator + JudgeOrchestrator
     f. FailureClassifier.classify → 根因
  6. 写入 eval_test_execution (execution_metadata 含 validators/root_cause)
  7. 写入 eval_execution_turn (每轮对话)
  8. TextEngineClient.unregister_whitelist

[前端查看]
  任务列表 → 复用现有
  报告页 → 渲染流程评测 L1-L4 指标
  执行详情 → FlowExecutionDetail.vue
  覆盖率 → FlowCoverage.vue
```

## 8.6 兼容性验证清单

| 验证项 | 方法 |
|---|---|
| 现有 security/intent/effect 用例 CRUD | 跑一遍列表/创建/编辑/删除，字段无缺失 |
| 现有任务创建与执行 | 创建一个 security 任务跑通，不走 flow 分支 |
| 现有 judge 模板 | 列出模板，确认 3 条新模板不覆盖旧模板 |
| 现有 prompt 降级链 | flow 类型 prompt 不影响 default 降级 |
| 前端现有 tab | security/intent/effect tab 切换正常，无新增列 |
| 数据库 downgrade | alembic downgrade 可完整回退 |
| Redis pub/sub 进度 | flow 任务进度推送走现有 channel，消费端无差异 |

## 8.7 实施步骤与工时

| # | 步骤 | 涉及文件 | 工时 |
|---|---|---|---|
| ① | Alembic 迁移（加列 + 新表 + seed judge 模板） | alembic/versions/ | 1d |
| ② | TextEngineClient + 白名单管理 | clients/ + services/ | 2d |
| ③ | FlowRunner + smoke check | tasks/flow_runner.py | 2d |
| ④ | ValidatorRegistry + 5 字面 validator | core/validators/ | 2d |
| ⑤ | Worker 入口分流（3 行） | tasks/unified_runner.py | 0.5d |
| ⑥ | Flow API 端点（5 个新接口） | api/v2/flow/ | 1.5d |
| ⑦ | TaskCreate 扩展 + 前端任务创建适配 | api/v2/tasks + Create.vue | 1d |
| ⑧ | 前端 FlowCaseDetail + FlowExecutionDetail | views/flow/ | 3d |
| ⑨ | 前端 FlowCoverage 可视化 | views/flow/FlowCoverage.vue | 3d |
| ⑩ | 用例生成器 CLI | scripts/flow_case_gen/ | 5d |
| ⑪ | 集成测试 + 兼容性验证 | - | 2d |

**总计**：23 人日，2 人 2.5 周交付 MVP。

关键路径：①②③⑥⑦（后端核心链路）→ ④⑤⑧⑨（校验+前端）→ ⑩（生成器独立开发）→ ⑪（联调）。


