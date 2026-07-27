# CS Flow PRD Changes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `subagent-driven-development` or `executing-plans` to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** 按 `docs/cs-flow/prd/` 最新需求变更改造多轮对话引擎后端，覆盖 API 出参 schema、变量类型、LLM 消息协议、测试场景 mock 序列和会话日志，不包含管理端类型展示 Task 16/17 和流程监控指标扩展。

**Architecture:** 优先保持现有 DTO/Executor/Service 分层，做最小兼容改造。API 响应体统一用 `Object` 承载顶层 object/array，LLM 请求在服务层统一模板化和协议校验，测试场景 mock 在测试执行上下文内解析并传递。

**Tech Stack:** Java 17、Spring Boot、FastJSON 1.2.83、SnakeYAML、JUnit 4、Mockito。

---

## Phase 1: API 出参 Schema 支持

### Task 1: 支持 output 顶层 schema 解析

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigDTO.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParser.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParserTest.java`

- [ ] 新增失败测试：`output` 为顶层 `type: array` schema 时可解析为单个响应体 schema，且 `name` 为空。
- [ ] 将 `ApiServiceConfigDTO.output` 从 `List<ApiServiceFieldDTO>` 改为 `Object` 或新增 schema 字段，确保字段列表和顶层 schema 都可表达。
- [ ] `ApiServiceConfigParser` 区分 `output` 为 `List` 与 `Map` 两种结构，`input/properties/items.properties` 仍保持字段列表语义。
- [ ] 回归现有字段列表解析测试。

### Task 2: API output 保存校验

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParser.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParserTest.java`

- [ ] 新增失败测试：字段列表中字段缺少 `name` 时返回校验错误。
- [ ] 新增失败测试：顶层响应体 schema 填写 `name` 时返回校验错误。
- [ ] 新增失败测试：字段 `name` 非 camelCase 时返回校验错误。
- [ ] 实现递归校验：字段列表必须有 camelCase `name`，顶层 schema 必须无 `name`。

### Task 3: API 顶层 array/object 响应运行时写入

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiCallResponse.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCallerTest.java`

- [ ] 新增失败测试：HTTP 返回顶层 array 时 `ApiCallResponse.responseBody` 保留为 `List`。
- [ ] 将 `ApiCallResponse.responseBody` 类型改为 `Object`，`callWithMock` 同步支持 object/array。
- [ ] 使用 `JSON.parse(responseBody)` 解析任意 JSON 顶层对象，非法 JSON 返回 parse error。
- [ ] 确认 `CallApiNodeExecutor` 写入 `svc.{service}.output` 时不再假设 Map。

## Phase 2: 变量类型模型与画布校验

### Task 4: 补齐参数绑定类型元数据

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/domain/config/ParamBinding.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java`

- [ ] 新增失败测试：`ParamBinding.type` 存在时初始化 `CollectedParam.type` 使用该类型。
- [ ] 给 `ParamBinding` 增加 `type/desc/required` 字段及完整 Javadoc。
- [ ] `ParamCollectHelper.initFromCollectBindings` 不再硬编码 `string`，按绑定声明回退到 `string`。

### Task 5: 画布变量类型校验

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/CanvasFlowJson.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonValidator.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonValidatorTest.java`

- [ ] 新增失败测试：开始节点 `inputs` 缺少 `type` 时校验失败。
- [ ] 新增失败测试：流程级 `vendorParams` 缺少必填基础随路参数类型时校验失败。
- [ ] `CanvasFlowJson` 增加 `vendorParams` 声明列表。
- [ ] `FlowCanvasJsonValidator` 校验 `uid/isLoggedIn/inboundChannel/isSuspectedFraud/today` 声明、类型与枚举值规则。

## Phase 3: LLM 消息协议

### Task 6: LLM per-purpose 配置模型

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmPromptConfig.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] 新增失败测试：意图分类可使用 purpose 配置覆盖 `model/temperature/historySize`。
- [ ] 增加 `LlmPromptConfig.PromptTemplateConfig`，包含 `model/temperature/historySize/systemTemplate/userTemplate`。
- [ ] 保留旧 `systemPrompts` 回退，避免已有配置立即失效。

### Task 7: LLM request 模板变量

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] 新增失败测试：`userTemplate` 中 `{{userInput}}/{{replyMode}}` 被实际变量替换。
- [ ] `LlmRequest` 增加 `templateVariables`，调用方只传结构化变量。
- [ ] `LlmServiceImpl` 渲染 `systemTemplate/userTemplate`，最后一条 message 必须是渲染后的 user。

### Task 8: LLM messages 协议校验

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] 新增失败测试：无任何 user message 时不发起 HTTP 调用并返回错误。
- [ ] 新增失败测试：最后一条不是 user message 时返回错误。
- [ ] 在构造请求后、HTTP 调用前校验 messages 至少包含一条 user 且最后一条为 user。

### Task 9: 意图分类 user message 协议化

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java`

- [ ] 新增失败测试：意图分类请求变量包含 `userInput/candidates/replyMode`。
- [ ] 从 `USER_SAY` 出边构造候选意图列表，包含目标节点、标签和示例。
- [ ] 无本轮有效用户输入时跳过意图分类，避免从历史回捞。

### Task 10: 参数提取 user message 协议化

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java`

- [ ] 新增失败测试：参数提取请求变量包含 `userInput/rules/collectedParams/params/replyMode`。
- [ ] `params` 仅包含待收集参数，`collectedParams` 仅包含已收集参数。
- [ ] 无本轮有效用户输入时不调用参数提取。

### Task 11: 回复生成 user message 协议化

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java`

- [ ] 新增失败测试：回复生成请求变量包含 `userInput/prompt`。
- [ ] 回复生成最后一条 user message 按“用户最新输入 + 节点指令”模板生成。
- [ ] 保留历史消息真实 `user/assistant` role，不将历史拼入 system。

## Phase 4: 测试场景 Mock 序列

### Task 12: 测试命令携带 mock 上下文

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/command/FlowTestCommand.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/FlowExecutionEngine.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/FlowScenarioServiceImplTest.java`

- [ ] 新增失败测试：测试场景 YAML 中 `mocks.rX.sequence` 被解析为调用序列。
- [ ] `FlowTestCommand` 增加 mock 运行时上下文字段。
- [ ] `executeTest` 解析场景 YAML 中 mocks 并注入执行上下文。

### Task 13: CallApi mock 序列消费

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutorTest.java`

- [ ] 新增失败测试：同一服务多次调用按 `sequence` 顺序返回 mock。
- [ ] 顶层 array mock 作为完整响应体直接写入 `svc.{service}.output`。
- [ ] 普通对象型服务保留历史兼容：未包装对象数组仍可作为调用序列识别。

## Phase 5: 会话日志体系

### Task 14: LLM debug log 记录实际 messages

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmResponse.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] 新增失败测试：`LlmResponse` 返回 debug request 且包含实际发送的 `messages`。
- [ ] `LlmServiceImpl` 在调用前保存脱敏后的 request debug 对象。
- [ ] `ReplyNodeExecutor/ParamCollectHelper` 的 `LLM_CALL` 日志 `request` 字段改为实际 messages。

### Task 15: SUB_FLOW_RETURN 日志语义

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutorTest.java`

- [ ] 新增失败测试：子流程 `RETURN` 节点产生 `SUB_FLOW_RETURN` 日志。
- [ ] `ReturnNodeExecutor` 在存在父流程帧时追加当前 RETURN 节点日志，供前端先展示节点卡片再关闭容器。
- [ ] 直接测试子流程且无已打开容器时仍只展示当前 RETURN 节点，不强制生成容器关闭事件。

---

## Verification

- 单点测试：`cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceConfigParserTest,ApiServiceCallerTest`
- 分阶段测试：按 Phase 分别追加 `FlowCanvasJsonValidatorTest,LlmServiceImplTest,ReplyNodeExecutorTest,ParamCollectHelperTest,CallApiNodeExecutorTest,ReturnNodeExecutorTest`
- 最终测试：`cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe`
