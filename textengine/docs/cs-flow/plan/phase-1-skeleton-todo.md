# Phase-1 骨架实现跟踪

> 本文档记录 phase-1-min-config-and-engine-plan.md 中所有已创建骨架但尚未实现的类和方法，供二阶段逐步补充。

## 1. 构建状态

- **构建**: BUILD SUCCESS (全部 8 个模块编译通过)
- **骨架文件数**: 109 个 Java 文件 + 9 个 Mapper XML
- **TODO 方法数**: 49 个待实现方法
- **构建修复记录**:
  - Redis 依赖：计划使用 `RedisCommands`，实际使用 `cn.caijiajia.redis.client.RedisClient`
  - 版本号：textengine-chat-graph 需显式声明 `<version>${project.release.version}</version>`

### 1.1 重构变更记录

| 变更项 | 变更内容 | 原因 |
|--------|---------|------|
| 删除 ChatGraphRobotExecutor | chat-graph 为基础组件，不应有应用层集成类 | 职责分离 |
| 删除 textengine/pom.xml 对 chat-graph 的依赖 | 配合删除 ChatGraphRobotExecutor | 职责分离 |
| 全部 @Autowired 字段注入 | 构造注入 → 字段注入（15+ 文件） | 团队规范 |
| Mapper 清理重复方法 | 删除与 BaseMapper 重复的 insert/selectById | 已由 BaseMapper 提供 |
| 新增 4 个枚举 | FlowNodeType, FlowNodeStatus, FlowInstanceStatus, FlowEndReason | 设计文档规范 |
| 新增 12 个上下文类 | 基于 `设计_运行时实例对象.md` | 设计文档规范 |
| CompiledNode.type | String → FlowNodeType | 类型安全 |
| NodeExecuteResult | nodeType/nodeStatus → 枚举 | 类型安全 |
| FlowNodeExecutor.nodeType() | 返回 FlowNodeType | 类型安全 |
| ExecutionPointer | 扩展支持子流程调用栈 | 设计文档规范 |
| FlowExecutionContext | 重构为完整 FlowInstanceContext 结构 | 设计文档规范 |
| context 包分层 | context/ → context/ + context/trace/ + context/node/ | 职责分离，按统计/轨迹/节点个性化上下文分包 |
| NodeExecutionState | 新增 nodeContext: BaseNodeContext 字段 | 持有节点个性化上下文 |
| 新增 9 个 NodeContext | BaseNodeContext + 9 种节点子类 | 每种节点类型独立上下文 |
| 新增 CollectedParamsSnapshot/CollectedParam | 参数收集快照数据类 | callApi/fillSlot 节点共用 |

---

## 2. 已完成（无需二阶段补充）

### 2.1 POM 和目录结构
| 文件 | 状态 |
|------|------|
| `pom.xml` (根 POM, 添加 module + dependencyManagement) | DONE |
| `textengine-chat-graph/pom.xml` | DONE |

### 2.2 常量与枚举
| 文件 | 状态 |
|------|------|
| `ChatGraphConstants.java` | DONE |
| `FlowNodeType.java` — 9 种节点类型枚举 (START, REPLY, RETURN, JUDGEMENT, CALL_API, FILL_SLOT, SUB_FLOW, TRANSFER_TO_HUMAN, ESCALATE) | DONE |
| `FlowNodeStatus.java` — 6 种节点状态枚举 (RENDERING_REPLY, CALLING_SERVICE, COLLECTING, WAITING_INPUT, COMPLETED, FAILED) | DONE |
| `FlowInstanceStatus.java` — 4 种实例状态枚举 (INITIALIZED, EXECUTING, PAUSED, ENDED) | DONE |
| `FlowEndReason.java` — 9 种结束原因枚举 (+ERROR_TRANSFER_TO_HUMAN, +ERROR_EXIT_FLOW) | DONE |
| `FlowEdgeType.java` — 4 种边类型枚举 (DIRECT, CONDITION, USER_SAY, DEFAULT) | DONE |
| `FlowErrorType.java` — 11 种流程级错误类型枚举 | DONE |
| `CallErrorType.java` — 9 种外部调用错误类型枚举 | DONE |
| `LlmPurpose.java` — 3 种 LLM 调用用途枚举 (INTENT_CLASSIFICATION, PARAM_EXTRACTION, REPLY_GENERATION) | DONE |
| `FlowVersionStatus.java` — 6 种版本状态枚举 (DRAFT, DRY_RUN, GRAY, PUBLISHED, DEPRECATED, ARCHIVED) | DONE |
| `FlowEnableStatus.java` — 3 种启用状态枚举 (INITIALIZED, ENABLED, DISABLED) | DONE |
| `RunMode.java` — 4 种运行模式枚举 (PROD, GRAY, DRY_RUN, TEST) | DONE |
| `InstanceType.java` — 4 种实例类型枚举 (PROD, GRAY, DRY_RUN, TEST) | DONE |

### 2.3 DAO 层 - PO (9 个)
| PO 类 | 表名 | 状态 |
|--------|------|------|
| `Flow.java` | `flow` | DONE |
| `FlowVersion.java` | `flow_version` | DONE |
| `FlowInstance.java` | `flow_instance` | DONE |
| `FlowInstanceStatistic.java` | `flow_instance_statistic` | DONE |
| `FlowInstanceVariable.java` | `flow_instance_variable` | DONE |
| `FlowNodeInstance.java` | `flow_node_instance` | DONE |
| `FlowNodeInstanceLog.java` | `flow_node_instance_log` | DONE |
| `FlowMessage.java` | `flow_message` | DONE |
| `ApiService.java` | `api_service` | DONE |

### 2.4 DAO 层 - Mapper 接口 + XML (9 个)
| Mapper | 自定义方法 | 状态 |
|--------|-----------|------|
| `FlowMapper.java` + `.xml` | selectByFlowCode | DONE |
| `FlowVersionMapper.java` + `.xml` | selectByFlowCodeAndVersion, selectLatestEffectiveVersion, selectEffectiveVersionsByFlowCode | DONE |
| `FlowInstanceMapper.java` + `.xml` | updateStatusByInstanceId, selectByInstanceId | DONE |
| `FlowInstanceStatisticMapper.java` + `.xml` | (BaseMapper only) | DONE |
| `FlowInstanceVariableMapper.java` + `.xml` | (BaseMapper only) | DONE |
| `FlowNodeInstanceMapper.java` + `.xml` | updateStatusByNodeInstanceId | DONE |
| `FlowNodeInstanceLogMapper.java` + `.xml` | (BaseMapper only) | DONE |
| `FlowMessageMapper.java` + `.xml` | (BaseMapper only) | DONE |
| `ApiServiceMapper.java` + `.xml` | selectByServiceCode | DONE |

### 2.5 DTO / Domain / VO (纯数据类，无逻辑)
| 类 | 状态 |
|----|------|
| `EffectiveFlowQueryReq.java` | DONE |
| `EffectiveFlowQueryResp.java` | DONE |
| `EffectiveFlowVersionDTO.java` | DONE |
| `CanvasFlowJson.java` | DONE |
| `CanvasNodeJson.java` | DONE |
| `CanvasEdgeJson.java` | DONE |
| `CompiledFlowDefinition.java` | DONE |
| `CompiledNode.java` (type: FlowNodeType) | DONE |
| `CompiledEdge.java` | DONE |
| `FlowExecuteCommand.java` | DONE |
| `FlowExecuteResult.java` (finishReason: FlowEndReason, +needsInput/waitingForIntent/finished/finishResult) | DONE |
| `NodeExecuteResult.java` (nodeType: FlowNodeType, nodeStatus: FlowNodeStatus) | DONE |
| `FlowLogEvent.java` | DONE |
| `LlmRequest.java` — LLM 调用请求 DTO | DONE |
| `LlmResponse.java` — LLM 调用响应 DTO | DONE |
| `ApiCallRequest.java` — API 调用请求 DTO | DONE |
| `ApiCallResponse.java` — API 调用响应 DTO | DONE |

### 2.6 运行时上下文类 — context/ 核心 (10 个)
| 类 | 说明 | 状态 |
|----|------|------|
| `InstanceMeta.java` | 实例元数据：instanceId, sessionId, flowCode, uid 等 | DONE |
| `VariableContext.java` | 变量上下文：vendorParams, scopes | DONE |
| `ScopeVariables.java` | 作用域变量：scopePath, slot, svc | DONE |
| `NodeExecutionState.java` | 节点执行状态：nodeType(枚举), stayCount, nodeContext 等 | DONE |
| `ExecutionPointer.java` | 执行指针：支持子流程调用栈 | DONE |
| `CallStackFrame.java` | 子流程调用栈帧 | DONE |
| `FinishResult.java` | 结束结果：endReason(FlowEndReason), errorType 等 | DONE |
| `FlowExecuteCommand.java` | 引擎入参 | DONE |
| `FlowExecuteResult.java` | 引擎出参 | DONE |
| `FlowExecutionContext.java` | 聚合根：持有 InstanceMeta, Pointer, VariableContext, ConversationHistory, Counters, NodeState | DONE |

### 2.7 运行时上下文类 — context/trace/ (6 个，统计+轨迹+调用记录)
| 类 | 说明 | 状态 |
|----|------|------|
| `ExecutionCounters.java` | 执行计数器：turnCount, llmCallCount 等 | DONE |
| `NodeExecutionSummary.java` | 节点执行摘要 | DONE |
| `ConversationHistory.java` | 对话历史：turnCount, messages | DONE |
| `ConversationMessage.java` | 对话消息：role, content, nodeCode 等 | DONE |
| `LlmCallRecord.java` | LLM 调用记录 | DONE |
| `ServiceCallRecord.java` | 服务调用记录 | DONE |

### 2.8 运行时上下文类 — context/node/ (12 个，节点个性化上下文)
| 类 | 说明 | 状态 |
|----|------|------|
| `BaseNodeContext.java` | 空抽象基类，供 NodeExecutionState 引用 | DONE |
| `StartNodeContext.java` | 空子类 | DONE |
| `ReplyNodeContext.java` | replyMode, renderedReply, classifiedIntentLabel | DONE |
| `ReturnNodeContext.java` | resolvedOutputs (Map) | DONE |
| `JudgementNodeContext.java` | evaluationResults, matchedEdgeTarget; 内部类 EdgeEvaluationResult | DONE |
| `CallApiNodeContext.java` | collectedParams (CollectedParamsSnapshot), serviceCallResult | DONE |
| `FillSlotNodeContext.java` | collectedParams (CollectedParamsSnapshot) | DONE |
| `SubFlowNodeContext.java` | parentCallFrame, subFlowInstanceScope | DONE |
| `TransferToHumanNodeContext.java` | renderedReply, resolvedTransferParams (Map) | DONE |
| `EscalateNodeContext.java` | renderedReply, resolvedEscalateParams (Map) | DONE |
| `CollectedParamsSnapshot.java` | params (List<CollectedParam>), allFilled | DONE |
| `CollectedParam.java` | name, desc, type, required, status, value, slotKey | DONE |

### 2.9 接口定义（方法签名已完成）
| 接口 | 状态 |
|------|------|
| `ChatGraphAdminQueryService.java` | DONE |
| `FlowNodeExecutor.java` (nodeType() 返回 FlowNodeType) | DONE |
| `FlowNodeInstanceLogService.java` | DONE |
| `LlmService.java` — LLM 服务接口 (classifyIntent, extractParams, generateReply) | DONE |

### 2.10 配置类
| 类 | 状态 |
|----|------|
| `FlowLogAsyncConfig.java` | DONE |

### 2.11 引擎能力服务骨架
| 类 | 说明 | 状态 |
|----|------|------|
| `TemplateRenderer.java` | 模板渲染器 {{source.path}} 语法 | DONE (骨架) |
| `ConditionExpressionEvaluator.java` | Aviator 条件表达式求值器 | DONE (骨架) |
| `LlmServiceImpl.java` | LLM 服务实现 | DONE (骨架) |
| `ApiServiceCaller.java` | API 服务调用器 | DONE (骨架) |
| `VariablePathResolver.java` | 变量路径解析器 | DONE (骨架) |

---

## 3. 待实现（二阶段补充）

### 3.1 Admin 服务层

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `ChatGraphAdminQueryServiceImpl` | `queryEffectiveFlow(req)` | 查询流程定义，获取生效版本，转换为 DTO | P0 |

### 3.2 JSON/YAML 转换器

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowCanvasJsonValidator` | `validate(canvasFlowJson)` | 校验非空、startNodeId 存在、无重复 nodeId、边 source/target 有效 | P0 |
| `FlowYamlJsonConverter` | `parseJson(jsonString)` | 使用 FastJSON 解析，调用 validator.validate() | P0 |
| `FlowYamlJsonConverter` | `jsonToYaml(canvasFlowJson)` | 使用 SnakeYaml 转换 | P1 |
| `FlowYamlJsonConverter` | `yamlToJson(yamlString)` | 使用 SnakeYaml 解析 | P1 |
| `FlowCanvasJsonSanitizer` | `sanitizeForStorage(canvasFlowJson)` | 移除节点的 position 字段 | P1 |

### 3.3 编译器

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `CanvasFlowCompiler` | `compile(flowVersionId, canvasJson)` | 校验 → 构建 nodeIndex → 构建 outgoingEdgeIndex → validateStartEdge | P0 |
| `CanvasFlowCompiler` | `compileNode(canvasNodeJson)` | CanvasNodeJson → CompiledNode 转换 (type → FlowNodeType.fromCode()) | P0 |
| `CanvasFlowCompiler` | `compileEdge(canvasEdgeJson)` | CanvasEdgeJson → CompiledEdge 转换 | P0 |
| `CanvasFlowCompiler` | `validateStartEdge(definition)` | 校验起始节点存在出边 | P0 |

### 3.4 缓存

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowDefinitionCache` | `getOrLoadEffectiveDefinition(flowId, uid, flowVersionId)` | 查缓存 → 未命中则调 adminQueryService → compiler.compile() → 放缓存 | P0 |
| `FlowExecutionStateCache` | `saveInstance(instanceId, instance)` | 序列化 instance → Redis SET with TTL | P0 |
| `FlowExecutionStateCache` | `getInstance(instanceId)` | Redis GET → 反序列化 | P0 |
| `FlowExecutionStateCache` | `saveNodeInstance(instanceId, nodeInstanceId, nodeInstance)` | Redis SET | P0 |
| `FlowExecutionStateCache` | `getNodeInstance(instanceId, nodeInstanceId)` | Redis GET | P0 |
| `FlowExecutionStateCache` | `saveVariables(instanceId, variables)` | Redis SET | P0 |
| `FlowExecutionStateCache` | `getVariables(instanceId)` | Redis GET | P0 |
| `FlowExecutionStateCache` | `renewTtl(instanceId)` | 续期 TTL | P1 |

### 3.5 引擎核心

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowExecutionEngine` | `execute(command)` | 主循环：加载定义 → 创建实例 → 循环执行节点 → 路由 → 返回结果 | P0 |
| `FlowExecutionContext` | `createForTest()` | 构建测试用上下文 | P2 |
| `FlowExecutionContext` | `toWaitingResult(nodeResult)` | 构建 waitingInput=true 的结果 | P0 |
| `FlowExecutionContext` | `toResult()` | 构建最终结果 | P0 |
| `EdgeRouter` | `next(definition, pointer, nodeResult)` | 根据 edgeLabel 匹配出边 → 更新 pointer | P0 |

### 3.6 节点执行器

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `AbstractFlowNodeExecutor` | `execute(context, node)` | enterNode → doExecute → exitNode/failNode 模板方法 | P0 |
| `StartNodeExecutor` | `doExecute(context, node)` | 开始节点直接完成 | P0 |
| `ReplyNodeExecutor` | `doExecute(context, node)` | 从 node.config 提取回复文本 → appendReply → completedWithReply | P0 |
| `ReturnNodeExecutor` | `doExecute(context, node)` | 标记流程结束 → finished("NORMAL") | P0 |
| `JudgementNodeExecutor` | `doExecute(context, node)` | 评估条件 → 设置 edgeLabel 选择分支 | P0 |
| `CallApiNodeExecutor` | `doExecute(context, node)` | 解析 API 配置 → 发起 HTTP 请求 → 保存结果到变量 | P1 |
| `FillSlotNodeExecutor` | `doExecute(context, node)` | 解析槽位配置 → 检查已收集参数 → 未满则 WAITING_INPUT | P0 |
| `SubFlowNodeExecutor` | `doExecute(context, node)` | 解析子流程配置 → 递归执行子流程 | P2 |
| `TransferToHumanNodeExecutor` | `doExecute(context, node)` | 设置转人工原因 → finished("TRANSFER") | P0 |
| `EscalateNodeExecutor` | `doExecute(context, node)` | 设置升级目标和原因 → finished("ESCALATE") | P0 |

### 3.7 记录服务

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowInstanceRecordService` | `createExecutingInstance(context)` | 构建 FlowInstance PO → stateCache.saveInstance() → asyncWrite | P0 |
| `FlowInstanceRecordService` | `updateCurrentNodeInstanceId(instanceId, nodeInstanceId)` | 更新 Redis 中的 currentNodeInstanceId | P0 |
| `FlowInstanceRecordService` | `markEnded(instanceId, status, endReason)` | 更新 Redis + 异步更新 DB | P0 |
| `FlowNodeInstanceRecordService` | `enterNode(context, node)` | 生成 nodeInstanceId → 构建 FlowNodeInstance → stateCache + asyncWrite | P0 |
| `FlowNodeInstanceRecordService` | `exitNode(context, nodeResult)` | 更新 Redis + asyncWrite | P0 |
| `FlowNodeInstanceRecordService` | `failNode(context, nodeInstanceId, error)` | 更新 Redis + asyncWrite | P0 |
| `FlowMessageRecordService` | `recordUserMessage(context)` | 构建 FlowMessage → flowMessageMapper.save() (同步) | P0 |
| `FlowMessageRecordService` | `recordBotMessage(context, replyText)` | 构建 FlowMessage → flowMessageMapper.save() (同步) | P0 |

### 3.8 异步写入服务

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowExecutionAsyncWriteService` | `asyncInsertFlowInstance(instance)` | executor.execute(() → flowInstanceMapper.save()) | P0 |
| `FlowExecutionAsyncWriteService` | `asyncUpdateFlowInstanceStatus(instanceId, status, endReason)` | executor.execute(() → flowInstanceMapper.updateStatusByInstanceId()) | P0 |
| `FlowExecutionAsyncWriteService` | `asyncInsertFlowNodeInstance(nodeInstance)` | 异步插入 | P0 |
| `FlowExecutionAsyncWriteService` | `asyncUpdateFlowNodeInstanceStatus(nodeInstanceId, status)` | 异步更新 | P0 |
| `FlowExecutionAsyncWriteService` | `retryInsertFlowInstance(instance, retryCount)` | 重试逻辑 | P1 |

### 3.9 日志服务

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `FlowNodeInstanceLogServiceImpl` | `submit(event)` | @Qualifier("flowLogExecutor") 异步插入 FlowNodeInstanceLog | P1 |

### 3.10 引擎能力服务

| 类 | 方法 | TODO 描述 | 优先级 |
|----|------|-----------|--------|
| `TemplateRenderer` | `render(template, variableContext)` | {{source.path}} 模板变量替换 | P0 |
| `ConditionExpressionEvaluator` | `evaluate(expression, variableContext)` | Aviator 表达式求值，注入 vendorParam/slot/svc | P0 |
| `ConditionExpressionEvaluator` | `compile(expression)` | 预编译表达式（可选优化） | P2 |
| `LlmServiceImpl` | `classifyIntent(request)` | 调用 LLM 进行意图分类 | P0 |
| `LlmServiceImpl` | `extractParams(request)` | 调用 LLM 进行参数提取 | P0 |
| `LlmServiceImpl` | `generateReply(request)` | 调用 LLM 进行话术生成 | P0 |
| `ApiServiceCaller` | `call(serviceCode, params)` | 查询 API 定义 → 组装请求 → HTTP 调用 → 包装响应 | P0 |
| `ApiServiceCaller` | `callWithMock(serviceCode, mockResponse)` | 跳过 HTTP 调用，返回 mock 响应（测试模式） | P1 |
| `VariablePathResolver` | `resolve(source, path, variableContext)` | 解析变量值 vendorParam/slot/svc | P0 |
| `VariablePathResolver` | `set(path, value, variableContext)` | 设置变量值到对应 scope | P0 |

---

## 4. 文件清单

### 4.1 textengine-chat-graph 模块 (109 文件)

```
src/main/java/cn/caijiajia/textengine/chat/graph/
├── admin/
│   ├── dto/
│   │   ├── EffectiveFlowQueryReq.java
│   │   ├── EffectiveFlowQueryResp.java
│   │   └── EffectiveFlowVersionDTO.java
│   └── service/
│       ├── ChatGraphAdminQueryService.java
│       └── impl/ChatGraphAdminQueryServiceImpl.java
├── common/
│   ├── constant/
│   │   ├── CallErrorType.java
│   │   ├── ChatGraphConstants.java
│   │   ├── FlowEdgeType.java
│   │   ├── FlowEnableStatus.java
│   │   ├── FlowEndReason.java
│   │   ├── FlowErrorType.java
│   │   ├── FlowInstanceStatus.java
│   │   ├── FlowNodeStatus.java
│   │   ├── FlowNodeType.java
│   │   ├── FlowVersionStatus.java
│   │   ├── InstanceType.java
│   │   ├── LlmPurpose.java
│   │   └── RunMode.java
│   ├── converter/
│   │   ├── FlowCanvasJsonSanitizer.java
│   │   ├── FlowCanvasJsonValidator.java
│   │   └── FlowYamlJsonConverter.java
│   └── domain/
│       ├── CanvasEdgeJson.java
│       ├── CanvasFlowJson.java
│       └── CanvasNodeJson.java
├── dao/
│   ├── mapper/
│   │   ├── ApiServiceMapper.java
│   │   ├── FlowInstanceMapper.java
│   │   ├── FlowInstanceStatisticMapper.java
│   │   ├── FlowInstanceVariableMapper.java
│   │   ├── FlowMapper.java
│   │   ├── FlowMessageMapper.java
│   │   ├── FlowNodeInstanceLogMapper.java
│   │   ├── FlowNodeInstanceMapper.java
│   │   └── FlowVersionMapper.java
│   └── pojo/
│       ├── ApiService.java
│       ├── Flow.java
│       ├── FlowInstance.java
│       ├── FlowInstanceStatistic.java
│       ├── FlowInstanceVariable.java
│       ├── FlowMessage.java
│       ├── FlowNodeInstance.java
│       ├── FlowNodeInstanceLog.java
│       └── FlowVersion.java
├── engine/
│   ├── FlowExecutionEngine.java
│   ├── cache/
│   │   ├── FlowDefinitionCache.java
│   │   └── FlowExecutionStateCache.java
│   ├── compile/
│   │   ├── CanvasFlowCompiler.java
│   │   └── domain/
│   │       ├── CompiledEdge.java
│   │       ├── CompiledFlowDefinition.java
│   │       └── CompiledNode.java
│   ├── context/
│   │   ├── CallStackFrame.java
│   │   ├── ExecutionPointer.java
│   │   ├── FinishResult.java
│   │   ├── FlowExecuteCommand.java
│   │   ├── FlowExecuteResult.java
│   │   ├── FlowExecutionContext.java
│   │   ├── InstanceMeta.java
│   │   ├── NodeExecutionState.java
│   │   ├── ScopeVariables.java
│   │   └── VariableContext.java
│   │   ├── node/
│   │   │   ├── BaseNodeContext.java
│   │   │   ├── CallApiNodeContext.java
│   │   │   ├── CollectedParam.java
│   │   │   ├── CollectedParamsSnapshot.java
│   │   │   ├── EscalateNodeContext.java
│   │   │   ├── FillSlotNodeContext.java
│   │   │   ├── JudgementNodeContext.java
│   │   │   ├── ReplyNodeContext.java
│   │   │   ├── ReturnNodeContext.java
│   │   │   ├── StartNodeContext.java
│   │   │   ├── SubFlowNodeContext.java
│   │   │   └── TransferToHumanNodeContext.java
│   │   └── trace/
│   │       ├── ConversationHistory.java
│   │       ├── ConversationMessage.java
│   │       ├── ExecutionCounters.java
│   │       ├── LlmCallRecord.java
│   │       ├── NodeExecutionSummary.java
│   │       └── ServiceCallRecord.java
│   ├── node/
│   │   ├── executor/
│   │   │   ├── AbstractFlowNodeExecutor.java
│   │   │   ├── FlowNodeExecutor.java
│   │   │   ├── FlowNodeExecutorRegistry.java
│   │   │   ├── NodeExecuteResult.java
│   │   │   └── impl/
│   │   │       ├── CallApiNodeExecutor.java
│   │   │       ├── EscalateNodeExecutor.java
│   │   │       ├── FillSlotNodeExecutor.java
│   │   │       ├── JudgementNodeExecutor.java
│   │   │       ├── ReplyNodeExecutor.java
│   │   │       ├── ReturnNodeExecutor.java
│   │   │       ├── StartNodeExecutor.java
│   │   │       ├── SubFlowNodeExecutor.java
│   │   │       └── TransferToHumanNodeExecutor.java
│   │   └── record/FlowNodeInstanceRecordService.java
│   ├── record/
│   │   ├── FlowExecutionAsyncWriteService.java
│   │   ├── FlowInstanceRecordService.java
│   │   └── FlowMessageRecordService.java
│   ├── router/EdgeRouter.java
│   ├── template/TemplateRenderer.java
│   ├── expression/ConditionExpressionEvaluator.java
│   ├── llm/
│   │   ├── LlmService.java
│   │   ├── LlmRequest.java
│   │   ├── LlmResponse.java
│   │   └── LlmServiceImpl.java
│   ├── service/
│   │   ├── ApiServiceCaller.java
│   │   ├── ApiCallRequest.java
│   │   └── ApiCallResponse.java
│   └── variable/VariablePathResolver.java
└── log/
    ├── config/FlowLogAsyncConfig.java
    ├── event/FlowLogEvent.java
    └── service/
        ├── FlowNodeInstanceLogService.java
        └── impl/FlowNodeInstanceLogServiceImpl.java

src/main/resources/cn/caijiajia/textengine/chat/graph/mapper/
├── ApiServiceMapper.xml
├── FlowInstanceMapper.xml
├── FlowInstanceStatisticMapper.xml
├── FlowInstanceVariableMapper.xml
├── FlowMapper.xml
├── FlowMessageMapper.xml
├── FlowNodeInstanceLogMapper.xml
├── FlowNodeInstanceMapper.xml
└── FlowVersionMapper.xml
```

---

## 5. 二阶段实现建议顺序

**批次 1 (基础设施层)** — 无外部依赖，可并行
1. `FlowCanvasJsonValidator.validate()`
2. `FlowCanvasJsonSanitizer.sanitizeForStorage()`
3. `FlowYamlJsonConverter.parseJson()` / `jsonToYaml()` / `yamlToJson()`
4. `CanvasFlowCompiler` 全部 4 个方法
5. `TemplateRenderer.render()` — 模板渲染
6. `ConditionExpressionEvaluator.evaluate()` — Aviator 表达式求值
7. `VariablePathResolver.resolve()` / `set()` — 变量路径解析

**批次 2 (数据访问层)** — 依赖批次 1
8. `ChatGraphAdminQueryServiceImpl.queryEffectiveFlow()`
9. `FlowDefinitionCache.getOrLoadEffectiveDefinition()`
10. `FlowExecutionStateCache` 全部 8 个方法

**批次 3 (外部调用层)** — 依赖批次 1
11. `LlmServiceImpl` 全部 3 个方法 (classifyIntent, extractParams, generateReply)
12. `ApiServiceCaller.call()` / `callWithMock()`

**批次 4 (记录服务层)** — 依赖批次 2
13. `FlowExecutionAsyncWriteService` 全部 5 个方法
14. `FlowInstanceRecordService` 全部 3 个方法
15. `FlowNodeInstanceRecordService` 全部 3 个方法
16. `FlowMessageRecordService` 全部 2 个方法

**批次 5 (执行层)** — 依赖批次 3 + 4
17. `AbstractFlowNodeExecutor.execute()` 模板方法
18. 9 个节点执行器的 `doExecute()` 方法
19. `EdgeRouter.next()`
20. `FlowExecutionContext` 的 `toResult()` / `toWaitingResult()`
21. `FlowExecutionEngine.execute()` 主循环

**批次 6 (日志)** — 依赖批次 5
22. `FlowNodeInstanceLogServiceImpl.submit()` (异步日志)

---

## 6. 与计划文档的偏差记录

| 偏差项 | 计划 | 实际 | 原因 |
|--------|------|------|------|
| Redis 客户端 | `RedisCommands` | `RedisClient` | redis-starter 实际提供 `cn.caijiajia.redis.client.RedisClient` |
| 模块版本声明 | 继承父 POM 版本 | 显式声明 `${project.release.version}` | dependencyManagement 使用该变量 |
| Mapper XML 路径 | 计划未明确 | `resources/cn/caijiajia/textengine/chat/graph/mapper/` | 遵循项目已有 Mapper XML 路径约定 |
| 依赖注入方式 | 构造注入 | @Autowired 字段注入 | 团队规范统一 |
| Mapper 重复方法 | 包含 insert/selectById 等通用方法 | 已删除，仅保留自定义查询 | BaseMapper 已提供 |
| ChatGraphRobotExecutor | 计划在 textengine 主模块 | 已删除 | chat-graph 为基础组件，不含应用层集成 |
| 节点类型 | String | FlowNodeType 枚举 | 设计文档规范、类型安全 |
| 执行上下文 | 简化 FlowExecutionContext | 完整上下文类体系 (12 个类) | 基于 `设计_运行时实例对象.md` |
| ExecutionPointer | 简单指针 | 支持子流程调用栈 (Deque<CallStackFrame>) | 设计文档规范 |
| context 包结构 | 扁平 context/ | 分层 context/ + context/trace/ + context/node/ | 统计/轨迹/节点上下文职责分离 |
| NodeExecutionState | 无 nodeContext 字段 | 新增 BaseNodeContext nodeContext | 持有节点个性化执行上下文 |
| 节点上下文类 | 无 | 9 个 NodeContext + CollectedParamsSnapshot + CollectedParam | 每种节点类型独立上下文 |
| Mapper 操作 | 直接调 insert() | 改用 BaseMapper.save() | BaseMapper 提供 |
| FlowEndReason | 7 个值 | 9 个值（+ERROR_TRANSFER_TO_HUMAN, +ERROR_EXIT_FLOW） | PRD 要求异常转人工和异常退出两种异常结束原因 |
| FlowExecuteResult | finishReason: String, waitingInput: Boolean | finishReason: FlowEndReason, +needsInput, +waitingForIntent, +finished, +finishResult | PRD 需要更完整的执行结果 |
| 枚举补全 | 4 个枚举 | 13 个枚举 (+FlowEdgeType, FlowErrorType, CallErrorType, LlmPurpose, FlowVersionStatus, FlowEnableStatus, RunMode, InstanceType) | PRD 覆盖率评估补充 |
| Aviator 依赖 | 无 | 新增 aviator 5.4.3 | 条件表达式引擎 |
| API 服务 DAO | 无 | ApiService PO + ApiServiceMapper + XML | PRD API 服务管理 |
| 引擎能力服务 | 无 | TemplateRenderer, ConditionExpressionEvaluator, LlmService(+DTO), ApiServiceCaller(+DTO), VariablePathResolver | PRD 引擎核心能力缺失项 |
