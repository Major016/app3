# 07 - AgentEval 集成方案

> 输入：现有 AgentEval 项目（FastAPI + SQLAlchemy + Arq/Redis）
> 输出：cs-flow 流程评测能力作为 AgentEval 的扩展模块，最小侵入现有数据模型

> ⚠️ **2026-05-22 修订**：textengine 实际实现的 mock 路由策略与原方案不同。Mock 命中依赖 `uid + flowCode` 在 **ApiMockWhitelistConfig 白名单** 中匹配 scenarioCode，**不是**通过 session 参数传递。本章节按白名单方案重新修订。

## 7.0 与 textengine 实际实现的对齐

### 7.0.1 textengine 当前实现要点

| 能力 | 实现位置 | 状态 |
|---|---|---|
| Mock 路由 | `ApiServiceCaller.call()` | ✅ 已完成（白名单触发） |
| Mock 数据存储 | `flow_scenario` 表，YAML 内 `mocks` 字段 | ✅ 已完成 |
| Mock 缓存 | `ApiMockCache`（Caffeine + 白名单匹配） | ✅ 已完成 |
| 节点日志写入 | `FlowNodeInstanceLogServiceImpl` 异步批量 | ✅ 已完成 |
| Session 三接口（create/chat/trace） | `CsFlowSessionController` | ❌ stub，仅签名定义 |
| Mock 命中字段 | `flow_node_instance_log` / `ServiceCallDetail` | ❌ 缺失，需补 |
| 白名单注册接口 | - | ❌ 不存在，需新增 |

### 7.0.2 Mock 路由机制（实际）

```
testengine 请求
   ↓ uid + flowCode
ApiServiceCaller.resolveMockData(uid, flowCode)
   ↓
ApiMockCache.getMocksByUid(uid, flowCode)
   ↓ 遍历 ApiMockWhitelistConfig.entries
   ↓ 匹配 uid + flowCode → scenarioCode
ApiMockCache.getMocks(flowCode, scenarioCode)
   ↓ 从 flow_scenario 表加载 YAML
   ↓ 解析 mocks 字段（serviceCode → mockData）
返回命中的 mock 响应
```

**关键差异**：
- mock 命中靠"白名单中是否有这条 uid 映射"，**不靠 session 参数**
- session 创建时即使传了 scenarioCode，引擎也不会用它走 mock（实际逻辑未读该字段）
- 评测系统必须**在用例执行前批量注册**：把 N 个 case 的 uid → scenarioCode 映射写入白名单

### 7.0.3 对 AgentEval 集成方案的影响

| 原方案 | 修订后 |
|---|---|
| session 传 scenarioCode 触发 mock | 提前注册 uid 白名单触发 mock |
| TextEngineClient.create_session(scenario_code=...) | TextEngineClient.register_whitelist(uid, flow_code, scenario_code) |
| 单次执行：无前置 | 单次执行：先注册 → 跑用例 → 注销 |
| 1 个 P0 依赖（mock 拦截层） | 3 个 P0 依赖（白名单接口 + matchedMock 字段 + Session 接口实现） |

## 7.1 字段差异定位

### 7.1.1 现有 `eval_test_case` 表（节选）

| 字段 | 类型 | 含义 | 适用于流程评测？ |
|---|---|---|---|
| case_no | str(64) unique | 用例编号 | ✅ 复用 |
| test_type | str(30) | security/intent/effect | ⚠️ 需新增枚举值 `flow` |
| domain | str(30) | 业务域 | ✅ 复用 |
| title | str(200) | 用例名 | ✅ 复用 |
| tags / priority / is_active | - | 通用 | ✅ 复用 |
| dialogue_history | JSON | 已有的对话历史 | ⚠️ 流程用例无"预置历史"，可置空 |
| user_response | text | 单条用户输入 | ❌ 流程用例是多轮 utterances 序列 |
| response_class / scenario | str(100) | 安全/意图分类 | ❌ 流程语义不同 |
| expected_strategy / reference_reply | text | 期望策略/参考回复 | ❌ 流程要校验路径/变量/mock |
| metadata_ | JSON | 自由字段 | ✅ 可承载流程特有字段 |

### 7.1.2 流程用例特有字段

| 字段 | 用途 |
|---|---|
| flow_code | 主流程编码 |
| scenario_code | textengine 端 scenarioCode（auto_xxx_case_NNN） |
| uid | 隔离用 uid（test_xxx_uuid8） |
| input_sequence | 多轮 utterances 数组 |
| expected_path | 节点 code 序列 |
| expected_validators | 节点级校验器配置列表 |
| target_edge | 本用例主覆盖的边 |
| kind | positive / negative / robustness |
| variant_of | 鲁棒性变体指回主用例 case_no |

## 7.2 集成策略：metadata 承载 + 必要列扩展

**核心原则**：不破坏现有 `eval_test_case` 表的兼容性，AgentEval 已有 security/intent/effect 三类用例不受影响。

### 7.2.1 字段映射方案

| 流程用例字段 | 落库位置 |
|---|---|
| flow_code | **新增列** `flow_code VARCHAR(64) DEFAULT ''` |
| scenario_code | **新增列** `scenario_code VARCHAR(64) DEFAULT ''` |
| 其余 7 个流程特有字段 | 全部塞进现有 `metadata_` JSON |

**为什么不全塞 metadata**：
- flow_code / scenario_code 需要建索引（按流程查、按 scenarioCode 重跑）
- 其余字段查询频次低，JSON 足够

**复用现有字段**：
- `test_type = "flow"`（枚举新增）
- `title` = LLM 生成的业务描述
- `case_no` = `eval_<flowCode>_<seq>`
- `domain` = 业务域（信贷/客服/电销）

### 7.2.2 metadata 内 schema

```json
{
  "uid": "test_card_main_007_a3f9b2c1",
  "input_sequence": [
    {"node": "ask_cardtype", "text": "我想办张白金卡"},
    {"node": "ask_more",     "text": "不用了谢谢"}
  ],
  "expected_path": ["start", "ask", "callApi_card", "reply_list", "return"],
  "expected_validators": [
    {"type": "PathValidator", "expected_branches": {"judgement_age": "branch_adult"}},
    {"type": "ReplyQualityJudge", "node": "reply_list"}
  ],
  "target_edge": ["callApi_card", "reply_list"],
  "kind": "positive",
  "variant_of": null,
  "initial_context": {"user.level": "VIP", "user.age": 35}
}
```

### 7.2.3 Alembic 迁移

```python
# versions/xxx_add_flow_fields_to_test_case.py
def upgrade():
    op.add_column("eval_test_case",
        sa.Column("flow_code", sa.String(64), nullable=False, server_default=""))
    op.add_column("eval_test_case",
        sa.Column("scenario_code", sa.String(64), nullable=False, server_default=""))
    op.create_index("idx_flow_code", "eval_test_case", ["flow_code"])
    op.create_index("idx_scenario_code", "eval_test_case", ["scenario_code"])
```

存量数据 flow_code/scenario_code 为空串，不影响现有查询。

## 7.3 执行引擎集成

### 7.3.1 现有架构复用点

AgentEval 的 `unified_runner.py` 已经具备的能力：

| 已有能力 | 流程评测复用方式 |
|---|---|
| 并发执行（默认 20） | 直接复用，限流交由 textengine 侧 |
| Arq 任务队列 | 流程批次作为新 task_type 提交 |
| Redis pub/sub 进度推送 | 流程执行进度复用现有 channel |
| 重试机制 | **关闭**——流程评测不重试（见 [01-overview §1.5 原则 1](./01-overview.md)） |
| 失败隔离 | 直接复用 |
| 多轮对话引擎 ConversationEngine | **替换**——改用 textengine session 接口 |
| JudgeOrchestrator | 部分复用——LLM-as-judge 走现有，字面校验走新模块 |

### 7.3.2 新增执行器：FlowRunner

不修改 `unified_runner.py`，新加 `flow_runner.py` 与之并列：

```
server/app/tasks/
├── unified_runner.py      # 原有 security/intent/effect
└── flow_runner.py         # 新增：处理 test_type=flow
```

`flow_runner.py` 核心结构：

```python
class FlowRunner:
    def __init__(self, task_id: int):
        self.task = load_task(task_id)
        self.te_client = TextEngineClient(...)
        self.validator_registry = ValidatorRegistry()
        self.classifier = FailureClassifier()

    async def run(self):
        cases = await self.load_flow_cases()

        # 1. 推送场景 YAML（含 mocks）到 textengine
        await self.te_client.write_scenarios(cases)

        # 2. 批量注册 uid 白名单（uid → flowCode → scenarioCode 映射）
        whitelist_entries = [
            {"uid": c.metadata_["uid"],
             "flow_code": c.flow_code,
             "scenario_code": c.scenario_code}
            for c in cases
        ]
        await self.te_client.register_whitelist(whitelist_entries)

        try:
            # 3. 并发执行用例
            sem = asyncio.Semaphore(self.task.concurrency)
            async def _bounded(c):
                async with sem:
                    return await self.run_one(c)
            results = await asyncio.gather(*[_bounded(c) for c in cases])
            await self.aggregate_metrics(results)
        finally:
            # 4. 注销白名单，避免污染下一批次
            await self.te_client.unregister_whitelist(whitelist_entries)

    async def run_one(self, case: TestCase) -> CaseResult:
        meta = case.metadata_
        # 注意：create_session 不再传 scenario_code，mock 路由完全靠 uid 白名单
        sid = await self.te_client.create_session(
            flow_code=case.flow_code,
            uid=meta["uid"],
            initial_context=meta.get("initial_context", {}),
        )
        transcripts = []
        for utt in meta["input_sequence"]:
            resp = await self.te_client.chat(sid, utt["text"])
            transcripts.append({"user": utt["text"], "bot": resp})
        trace = await self.te_client.get_trace(sid)
        await self.te_client.close(sid)

        verdicts = self.validator_registry.run_all(case, transcripts, trace)
        root_cause = self.classifier.classify(case, verdicts, trace)
        return CaseResult(case=case, transcripts=transcripts, trace=trace,
                          verdicts=verdicts, root_cause=root_cause)
```

**白名单生命周期**：批次开始时注册 → 批次结束时注销（含异常路径 finally 兜底）。失败重跑时再注册一次即可。

**uid 唯一性硬约束**：白名单按 uid+flowCode 索引匹配，**同一 uid 同一 flowCode 只能映射到一个 scenario**。生成器侧已保证 uid 全局唯一（前缀 `test_` + 用例 seq + uuid8），天然满足。

### 7.3.3 task 路由分发

`eval_test_task` 表已有 `test_type` 字段。Arq worker 入口改造：

```python
async def execute_test_task(ctx, task_id: int):
    task = await load_task(task_id)
    if task.test_type == "flow":
        await FlowRunner(task_id).run()
    else:
        await UnifiedRunner(task_id).run()   # 现有
```

不修改 `eval_test_task` schema，仅 worker 分流。

## 7.4 校验结果落表

### 7.4.1 `eval_test_execution` 复用

现有表已含：execution status / scores / 执行元数据。流程评测的新字段同样进 `metadata_`：

```json
{
  "verdict": "FAIL",
  "root_cause": "ENGINE_BUG",
  "divergence_node": "judgement_card_level",
  "divergence_node_type": "judgement",
  "actual_path": ["start", "ask", "callApi_card", "reply_decline", "return"],
  "expected_path": ["start", "ask", "callApi_card", "reply_list", "return"],
  "validators": [
    {"name": "PathValidator", "verdict": "FAIL", "reason": "divergence at index 3",
     "divergence_branch": {"judgement_node": "judgement_card_level",
                           "expected": "branch_has_card", "actual": "default"}}
  ],
  "trace_url": "/flow-sessions/sid_xxx/trace"
}
```

### 7.4.2 `eval_execution_turn` 复用

每轮 user→bot 对话直接落现有表，无需扩展。

### 7.4.3 trace 是否单独建表？

**不建议**。理由：

- trace 数据可重新从 textengine 拉取（trace_url 已记录 sid）
- AgentEval 不应承担 textengine 运行时数据的二次存储职责
- 真要追溯，直接调 `GET /flow-sessions/{sid}/trace` 即可

仅当性能压测显示频繁拉取过慢，再考虑加 `eval_flow_trace_cache` 表。

### 7.4.4 Mock 路由健康：批次级 smoke check

> 2026-05-22 修订：MockHitValidator 已删除（详见 [04 §4.2.3](./04-validation-and-rca.md)）。Mock 路由健康改用批次开始时的 smoke check 守护，避免每个用例都做无意义的 mock 校验。

#### 设计原则

Mock 路由是确定性的：白名单注册成功 → 必然命中 mock；未注册 → 必然走真实 API。不存在"概率失败"，因此不需要每个 case 都校验。

但要防住一类批次级风险：**白名单接口配置错误 / 缓存未刷新 / 网络断连，整批用例都走真实 API**，导致测试结果失真且可能产生真实费用。

#### Smoke check 实现

```python
class FlowRunner:
    async def run(self):
        cases = await self.load_flow_cases()
        await self.te_client.write_scenarios(cases)
        await self.te_client.register_whitelist(self._build_whitelist(cases))

        try:
            # 批次开始前：跑 1 个最小 case 验证 mock 生效
            await self._smoke_check_mock_routing(cases[0])

            # mock 健康，开始正式执行
            results = await self._run_concurrent(cases)
            await self.aggregate_metrics(results)
        finally:
            await self.te_client.unregister_whitelist(...)

    async def _smoke_check_mock_routing(self, case: TestCase):
        """跑一个最小 case 验证 mock 拦截层生效。失败立即中止整批。"""
        sid = await self.te_client.create_session(
            flow_code=case.flow_code, uid=case.metadata_["uid"])
        for utt in case.metadata_["input_sequence"][:1]:  # 只跑第一轮
            await self.te_client.chat(sid, utt["text"])
        trace = await self.te_client.get_trace(sid)
        await self.te_client.close(sid)

        # 启发式：服务调用耗时 > 50ms 即怀疑走了真实 API
        for log in trace.node_instance_logs:
            if log.log_type != "SERVICE_CALL":
                continue
            detail = json.loads(log.log_detail)
            if detail.get("duration_ms", 0) > 50:
                raise EnvironmentError(
                    f"smoke check failed: service call took {detail['duration_ms']}ms, "
                    f"mock routing likely not effective. Aborting batch.")
```

#### 可选增强（若 textengine 补 `matchedMockScenario` 字段）

```python
# 精确比对而非启发式
if detail.get("matched_mock_scenario") != case.scenario_code:
    raise EnvironmentError("smoke check failed: mock not hit or wrong scenario")
```

但此字段属可选优化（见 [06 §6.1.4](./06-roadmap.md)），不阻塞落地。


## 7.5 校验器与裁判模板复用

### 7.5.1 LLM-as-judge → eval_judge_template

AgentEval 的 `eval_judge_template` 表本身就是为可配置 judge 设计的。流程评测默认只 seed 3 个 LLM-as-judge 模板：

| 模板 name | scope | 触发频次 |
|---|---|---|
| flow_intent_match | userSay 边意图分类 | 每次流程评测 |
| flow_param_extract | callApi(collect) / fillSlot 参数提取 | 每次流程评测 |
| flow_reply_quality | reply(LLM) 回复质量 | 每次流程评测 |

拒答安全、追问话术、转人工上下文等模板不作为默认改造范围；如后续需要，可继续复用 `eval_judge_template` 增量添加，并通过用例标签筛选任务执行。

每个模板配置：prompt 文本 + 适用节点类型 + 输出 JSON schema + verdict 字段路径。

`expected_validators` 中按模板 name 引用：

```json
{"type": "judge", "template": "flow_reply_quality", "node": "reply_list"}
```

### 7.5.2 字面比对校验器 → 代码注册表

字面校验器（PathValidator / FlowStatusValidator / VariableValueValidator / TemplateRenderValidator / TurnCountValidator 共 5 个）不进 DB，作为代码内 registry：

```python
# server/app/services/flow/validators/__init__.py
VALIDATOR_REGISTRY = {
    "PathValidator": PathValidator,            # 含分支根因输出（合并自原 EdgeBranchValidator）
    "FlowStatusValidator": FlowStatusValidator,
    "VariableValueValidator": VariableValueValidator,  # 仅核心业务变量
    "TemplateRenderValidator": TemplateRenderValidator,  # 仅 must_not_contain
    "TurnCountValidator": TurnCountValidator,  # severity=warning
}
```

理由：字面校验器逻辑稳定、无需运营动态配置；进 DB 反而增加序列化复杂度。

## 7.6 用例生成器作为独立服务

### 7.6.1 部署形态

用例生成器（`02-case-generation.md` 描述的流水线）**不进** FastAPI 进程，作为独立 CLI 工具：

```
server/scripts/flow_case_gen/
├── __main__.py            # python -m flow_case_gen generate --flow card_main
├── yaml_parser.py
├── graph_builder.py
├── path_planner.py
├── constraint_solver.py
├── utterance_generator.py
└── case_emitter.py        # 写入 eval_test_case + 调 textengine 写 scenario
```

理由：
- 生成是离线任务，与 Web API 解耦
- LLM-A 调用耗时长（数十秒到数分钟），不适合 HTTP 同步
- 调试 + 重新生成需要灵活的 CLI 入口

### 7.6.2 触发方式

| 触发方式 | 适用场景 |
|---|---|
| CLI 手动 | 流程首次接入 / 流程改版 |
| Web API 异步触发 | 提供 `POST /api/v2/flow/cases/generate` 入队 Arq 任务 |
| CI 触发 | textengine 主流程 YAML 变更触发 |

Web API 仅起"提交任务"作用，实际工作在 Arq worker 内完成，避免 HTTP 超时。

### 7.6.3 LLM-A 调用复用 eval_llm_config

LLM-A（生成话术）+ LLM-C（裁判）的配置全部走现有 `eval_llm_config` 表：

- 新增配置项 `flow_utterance_generator`（LLM-A 用）
- 新增配置项 `flow_judge_default`（LLM-C 默认）
- 在 `eval_judge_template` 中按需指定 llm_config_id 覆盖

强约束：UI 层在保存模板时校验"裁判 LLM ≠ 被测 LLM"，避免同模型自评。

## 7.7 API 扩展

只在 `app/api/v2/` 新增 1 个路由模块，不改既有路由。

```
server/app/api/v2/flow/
├── __init__.py
├── routers.py
└── schemas.py
```

新增接口：

| Method | Path | 功能 |
|---|---|---|
| POST | /api/v2/flow/cases/generate | 提交用例生成任务（异步） |
| GET  | /api/v2/flow/cases/generate/{task_id} | 查询生成进度 |
| GET  | /api/v2/flow/coverage/{flow_code} | 查询某流程的边/节点覆盖率 |
| POST | /api/v2/flow/scenarios/sync/{flow_code} | 把自动用例对应的 scenario 推到 textengine |
| GET  | /api/v2/flow/report/{task_id} | 获取流程评测批次报告（含 L1-L4） |

测试用例 CRUD / 任务提交 / 执行结果查询全部复用现有接口（带 `test_type=flow` 过滤）。

### 7.7.1 依赖的 textengine 接口

AgentEval 侧不实现这些接口，但 FlowRunner 必须依赖 textengine 提供：

| Method | Path | 说明 | 当前状态 |
|---|---|---|---|
| POST | /flow-sessions | 创建会话 | ❌ stub |
| POST | /flow-sessions/{sid}/chat | 多轮对话 | ❌ stub |
| GET  | /flow-sessions/{sid}/trace | 拉取 trace | ❌ stub |
| POST | /flow-sessions/{sid}/close | 关闭会话 | ❌ stub |
| POST | /flows/{flowCode}/scenario | 写入场景 YAML（含 mocks） | ✅ 已实现 |
| **POST** | **/api/v1/api-mock-whitelist/batch** | **批量注册 uid → scenarioCode 映射** | **❌ 待 textengine 新增** |
| **DELETE** | **/api/v1/api-mock-whitelist/batch** | **批量注销** | **❌ 待 textengine 新增** |

白名单接口需要 textengine 提供，写入 `ApiMockWhitelistConfig`（当前是配置文件形式）。建议改成 DB 表 + 热更新缓存，避免重启。

## 7.8 前端集成

### 7.8.1 复用现有页面

- 用例列表页：加 `test_type=flow` tab，列展示新增 `flow_code` / `scenario_code` 列
- 任务创建页：加 "流程评测" 类型选项，选择 flow_code 而非传统的用例筛选
- 执行结果页：复用现有列表与详情，metadata 区块按 test_type 渲染不同信息

### 7.8.2 流程评测专属页面

需新增：

- **流程覆盖率可视化**：流程图节点/边按"已覆盖"高亮（颜色编码）
- **失败聚类报告**：Top-N 失败按"根因 + 分叉点节点"分组展示
- **稳定性矩阵**：用例 × N 次执行的热力图（绿/黄/红）

这部分作为独立的 Vue 页面挂在 `/flow-eval/` 路由下，与现有页面解耦。

## 7.9 集成实施步骤

### 7.9.1 AgentEval 侧改动

| 步骤 | 涉及改动 | 预估工时 |
|---|---|---|
| ① Alembic 迁移加 flow_code/scenario_code 列 | 1 个迁移文件 | 0.5d |
| ② 新增 FlowRunner + textengine HTTP client（含白名单注册/注销 + smoke check） | server/app/tasks/flow_runner.py 等 | 3.5d |
| ③ Worker 入口分流 test_type | 改 1 个文件 | 0.5d |
| ④ 字面校验器 5 个 | server/app/services/flow/validators/ | 2d |
| ⑤ judge 模板 3 个入库 + seed | data migration + 调试 | 0.5d |
| ⑥ 用例生成器 CLI（Phase 1） | server/scripts/flow_case_gen/ | 5d |
| ⑦ 新增 5 个 API 端点 | server/app/api/v2/flow/ | 1.5d |
| ⑧ 前端覆盖率可视化页 | Vue 新页面 | 3d |
| ⑨ 前端失败聚类页 | Vue 新页面 | 2d |
| ⑩ 集成测试 + 跑通 demo 流程 | - | 2d |

**AgentEval 侧总计**：约 20.5 人日，可拆 2 人 2 周交付 MVP。

### 7.9.2 textengine 侧前置依赖（阻塞项）

下列在 textengine 完成前，FlowRunner 无法端到端跑通。需与 textengine 团队对齐排期：

| 优先级 | 项 | 当前状态 | 备注 |
|---|---|---|---|
| **P0** | `POST /flow-sessions` 实现 | stub | 引擎能力已存在，仅缺 Controller 接入 |
| **P0** | `POST /flow-sessions/{sid}/chat` 实现 | stub | 同上 |
| **P0** | `GET /flow-sessions/{sid}/trace` 实现 | stub | 需聚合 5 张运行时表数据 |
| **P0** | 白名单批量注册/注销接口 | 不存在 | `ApiMockWhitelistConfig` 当前是配置文件，需改为 DB + 热更新 |
| **🟢 可选** | `ServiceCallDetail` 追加 `matchedMockScenario` | 缺失 | 仅用于 smoke check 精确比对；不补则用 duration_ms 启发式 |
| **P2** | `POST /flow-sessions/{sid}/close` 实现 | stub | 可用超时机制兜底 |
| **P2** | `GET /flow-sessions/{sid}/logs` (SSE) | TODO | 用于实时调试，非批量评测必需 |

### 7.9.3 推进策略

```
阶段 A（textengine P0 完成前）：
  - AgentEval 侧并行做 ①③④⑤⑥⑧⑨（不依赖 textengine 实接口）
  - ②⑦⑩ 用 mock 接口先开发，待 textengine 就绪再联调

阶段 B（textengine P0 就绪）：
  - 联调 + 跑通 demo 流程
  - Mock 路由健康由 smoke check 用 duration_ms 启发式守护

阶段 C（可选 — textengine 补 matchedMockScenario 字段后）：
  - smoke check 切换到精确比对（不影响日常使用）
```

## 7.10 现有功能不受影响保证

| 影响面 | 验证方式 |
|---|---|
| 现有 security/intent/effect 用例 | 字段全部默认空，回归现有用例无差异 |
| 现有 unified_runner | worker 分流，原入口不动 |
| 现有 judge 模板 | 仅新增 6 条记录，不改既有模板 |
| 现有 API 路由 | 不修改既有 router，仅新增 |
| 前端现有页面 | 用例列表新增 tab，不影响其余 tab |

发布前回归只需跑一遍现有 security/intent/effect 的端到端用例即可验证零影响。



