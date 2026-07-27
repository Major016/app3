# 03 - 场景写入与并发执行

> 输入：CasePlan 列表 + scenario YAML
> 输出：textengine 已写入 scenario；并发执行 N 个用例并采集 trace

## 3.1 场景写入

### 3.1.1 接口契约

复用 textengine 已有的 REST API：

```http
POST /flows/{flowCode}/scenario
Content-Type: application/yaml

flowCode: card_main
scenarios:
  - code: auto_card_main_case_007
    ...
```

返回：
```json
{ "success": true, "savedCount": 1, "scenarioCode": "auto_card_main_case_007" }
```

写入即生效，textengine 内部走 `FlowScenarioServiceImpl.saveScenario`。

### 3.1.2 关键约束：先删后插语义

`FlowScenarioServiceImpl.saveScenario` 实现为 **delete-all-then-batch-insert**：

```java
public void saveScenario(SaveReq req) {
    flowScenarioMapper.deleteByFlowCode(req.getFlowCode());
    flowScenarioMapper.batchSave(req.getScenarios());
}
```

⇒ 写入新场景会清空该 flowCode 下所有旧场景。

**应对策略**：

1. 每次自动生成前，先 `GET /flows/{flowCode}/scenario` 拉取现有场景
2. 过滤出 `manual_` 前缀的人工场景，与本次 `auto_` 前缀场景合并
3. 合并后整体 POST 写入

```python
def write_scenarios(flow_code: str, new_auto: list[dict]):
    existing = api.get_scenarios(flow_code)
    manual = [s for s in existing if s["code"].startswith("manual_")]
    payload = {
        "flowCode": flow_code,
        "scenarios": manual + new_auto,
    }
    api.post_scenarios(flow_code, payload)
```

### 3.1.3 写入失败处理

| 失败类型 | 处理 |
|---|---|
| HTTP 4xx（schema 错误） | 立即报错，定位到具体 case，不写入任何 |
| HTTP 5xx（textengine 异常） | 重试 3 次（指数退避），仍失败则中止整批 |
| 部分 case schema 错误 | 整批回滚（先校验后写入） |

写入前必须本地预校验 schema，避免污染线上 scenario 表。

### 3.1.4 Mock 触发：白名单注册（关键步骤）

> ⚠️ 2026-05-22 修订：仅写入 scenario YAML **不会**让 mock 生效。还必须注册 uid 白名单。

textengine 的 mock 路由逻辑（`ApiServiceCaller.call()`）：

```
请求到达 CallApiNodeExecutor
   ↓ 传入 uid + flowCode
ApiMockCache.getMocksByUid(uid, flowCode)
   ↓ 遍历 ApiMockWhitelistConfig
   ↓ 匹配 uid+flowCode 命中？→ 取对应 scenarioCode
   ↓ 加载 flow_scenario YAML 中的 mocks
命中 mock → 返回 mock 响应
未命中   → 走真实 HTTP 调用
```

**关键结论**：
- session 创建时即使传 `scenarioCode`，**引擎也不会读它来决定走 mock**
- mock 触发**只看白名单中是否有 `uid + flowCode → scenarioCode` 映射**
- 不注册白名单 = 调真实 API

### 3.1.5 白名单注册接口

每个批次执行前，把所有 case 的 uid → scenarioCode 映射批量写入白名单：

```http
POST /api/v1/api-mock-whitelist/batch
Content-Type: application/json

[
  {"uid": "test_card_main_007_a3f9b2c1", "flowCode": "card_main", "scenarioCode": "auto_card_main_case_007"},
  {"uid": "test_card_main_008_b7e1f5d2", "flowCode": "card_main", "scenarioCode": "auto_card_main_case_008"}
]
```

批次结束后注销，避免污染下批次：

```http
DELETE /api/v1/api-mock-whitelist/batch
Content-Type: application/json

[
  {"uid": "test_card_main_007_a3f9b2c1", "flowCode": "card_main"},
  {"uid": "test_card_main_008_b7e1f5d2", "flowCode": "card_main"}
]
```

> ⚠️ 此接口当前 textengine 侧不存在，是 P0 前置依赖（见 [06-roadmap §6.1.2](./06-roadmap.md)）。FlowRunner 必须能调通该接口才能跑通端到端。

## 3.2 并发执行

### 3.2.1 执行单位

最小执行单位 = 1 个 CasePlan：

```python
def run_case(case: CasePlan) -> CaseResult:
    sid = api.create_session(
        flow_code=case.flow_code,
        scenario_code=case.scenario_code,
        uid=case.uid,
    )
    transcripts = []
    for utterance in case.input_sequence:
        resp = api.chat(sid, utterance)
        transcripts.append({"user": utterance, "bot": resp})
    trace = api.get_trace(sid)
    api.close_session(sid)
    return CaseResult(case=case, transcripts=transcripts, trace=trace)
```

每个 case 独立 session、独立 uid、独立 scenario，互不影响。

### 3.2.2 并发模型

- **并发度**：默认 8 worker（asyncio Semaphore 或线程池）
- **限流**：textengine LLM 后端限流约 20 QPS，并发度 8 留出缓冲
- **失败隔离**：单个 case 异常不影响其他 case
- **超时**：单 case 总超时 60s（多轮对话 + trace 拉取）

```python
async def run_batch(cases: list[CasePlan], concurrency: int = 8):
    sem = asyncio.Semaphore(concurrency)

    async def _run(case):
        async with sem:
            try:
                return await asyncio.wait_for(run_case_async(case), timeout=60)
            except Exception as e:
                return CaseResult(case=case, error=str(e))

    return await asyncio.gather(*[_run(c) for c in cases])
```

### 3.2.3 不重试原则

> 错就是错，正确是缺陷，被测系统需要改进而非测试侧容忍。

- 单 case 执行失败 = 一次明确的失败记录，不重试
- LLM 抖动失败 = 算法稳定性问题，应被发现而非掩盖
- 网络/超时失败 = 标记 ENV_PROBLEM，不计入 LLM 质量指标

稳定性度量改用：**同一用例独立执行 N 次（N=10），统计成功率**，而非"重试到成功为止"。

## 3.3 Trace 采集

### 3.3.1 接口契约

```http
GET /flow-sessions/{sid}/trace
```

返回 5 张运行时表的数据：

```json
{
  "flowInstance": { "sid": "...", "status": "COMPLETED", ... },
  "nodeInstances": [
    { "nodeCode": "start_1", "occurrence": 1, "status": "DONE", ... },
    { "nodeCode": "judgement_age", "occurrence": 1, "branch": "branch_adult", ... }
  ],
  "nodeInstanceLogs": [
    { "nodeCode": "callApi_card", "occurrence": 1,
      "input": {...}, "output": {...}, "vendorCode": "card_recommend",
      "matchedMock": "auto_card_main_case_007" }
  ],
  "variables": [
    { "name": "slot.cardType", "value": "白金卡", "writerType": "USER_SAY",
      "writerNode": "ask_cardtype", "scopePath": "/" }
  ],
  "messages": [
    { "role": "user", "content": "我想办白金卡", "ts": "..." },
    { "role": "bot",  "content": "为您推荐 3 张白金卡...", "ts": "..." }
  ]
}
```

### 3.3.2 关键字段

| 字段 | 用途 |
|---|---|
| `nodeInstances[].occurrence` | 同一 nodeCode 在循环/重入场景下的执行序号；校验器需按 occurrence 精确定位 |
| `nodeInstances[].branch` | judgement 节点实际走的分支 |
| `nodeInstanceLogs[].matchedMock` | 实际命中的 mock scenarioCode（验证 mock 拦截生效） |
| `variables[].writerType` | USER_SAY / API_CALL / SYSTEM；用于变量来源校验 |
| `variables[].scopePath` | 主流程 `/`、子流程 `/sub_xxx/`；隔离子流程变量 |

### 3.3.3 Trace 时序

不少 trace 写入是异步的（流式响应优先返回）。采集策略：

1. session 关闭后等待 500ms（让异步写入落库）
2. 拉取 trace
3. 若 trace 中 `flowInstance.status != "COMPLETED" / "TERMINATED"`，等 500ms 再拉一次（最多 3 次）
4. 仍未完成 → 标记 `TRACE_INCOMPLETE`，不参与节点级校验

## 3.4 用例隔离矩阵

| 维度 | 隔离方式 |
|---|---|
| 数据 | 1 scenarioCode = 1 用例，互不引用 |
| 会话 | 每用例独立 sid + 独立 uid |
| 上下文 | initialContext 用例独立指定，不读历史会话 |
| 并发 | semaphore 控制，无共享可变状态 |
| 失败 | 单 case 异常不传播，结果独立记录 |
| 重跑 | 按 case_id 单独重跑，不影响其他 case |

