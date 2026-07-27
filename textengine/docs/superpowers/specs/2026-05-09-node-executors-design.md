# textengine-chat-graph TODO 节点执行器设计

## 背景

`textengine-chat-graph` 当前已具备流程编译、主循环执行、节点生命周期记录、边路由、变量上下文、模板渲染和表达式判断能力。已完成的节点包括 `START`、`REPLY`、`RETURN`，其余 6 个节点仍为 TODO 桩代码，推进到这些节点时会抛出 `UnsupportedOperationException`。

本设计目标是在不大幅改造现有执行引擎的前提下，补齐 6 个节点执行器的最小可运行闭环：

- `JUDGEMENT`
- `FILL_SLOT`
- `CALL_API`
- `SUB_FLOW`
- `TRANSFER_TO_HUMAN`
- `ESCALATE`

依赖的 `ApiServiceCaller` 与 `LlmService` 本期先提供可替换桩实现，保证节点执行器和主流程语义完整，后续再接入真实 HTTP/LLM 能力。

## 设计原则

- 复用现有 `AbstractFlowNodeExecutor` 生命周期，只实现各节点 `doExecute`。
- 复用现有 `FlowExecutionEngine` 主循环，不引入新的递归执行入口。
- 多轮节点状态写入 `NodeExecutionState.collectedParams`，避免把运行态混入业务 slot 变量。
- 参数读取统一走 `VariablePathResolver`，回复文案统一走 `TemplateRenderer`。
- 对外部依赖先做稳定桩实现，不让 TODO 依赖阻塞节点执行器闭环。
- 变更范围限定在 `textengine-chat-graph` 模块内。

## 总体架构

```plantuml
@startuml
skinparam componentStyle rectangle

component FlowExecutionEngine
component FlowNodeExecutorRegistry
component AbstractFlowNodeExecutor
component EdgeRouter
component VariableContext
component VariablePathResolver
component TemplateRenderer
component ParamCollectHelper
component ApiServiceCaller
component LlmService

component JudgementNodeExecutor
component FillSlotNodeExecutor
component CallApiNodeExecutor
component SubFlowNodeExecutor
component TransferToHumanNodeExecutor
component EscalateNodeExecutor

FlowExecutionEngine --> FlowNodeExecutorRegistry
FlowExecutionEngine --> EdgeRouter
FlowNodeExecutorRegistry --> AbstractFlowNodeExecutor
AbstractFlowNodeExecutor <|-- JudgementNodeExecutor
AbstractFlowNodeExecutor <|-- FillSlotNodeExecutor
AbstractFlowNodeExecutor <|-- CallApiNodeExecutor
AbstractFlowNodeExecutor <|-- SubFlowNodeExecutor
AbstractFlowNodeExecutor <|-- TransferToHumanNodeExecutor
AbstractFlowNodeExecutor <|-- EscalateNodeExecutor

FillSlotNodeExecutor --> ParamCollectHelper
CallApiNodeExecutor --> ParamCollectHelper
CallApiNodeExecutor --> ApiServiceCaller
ParamCollectHelper --> LlmService
ParamCollectHelper --> VariablePathResolver
CallApiNodeExecutor --> VariablePathResolver
TransferToHumanNodeExecutor --> TemplateRenderer
EscalateNodeExecutor --> TemplateRenderer
SubFlowNodeExecutor --> VariablePathResolver
VariablePathResolver --> VariableContext
TemplateRenderer --> VariablePathResolver
@enduml
```

## 基础能力补充

### NodeExecuteResult

新增等待用户输入的结果工厂方法，用于 `FILL_SLOT` 与 `CALL_API` 参数采集未完成的场景。

```java
public static NodeExecuteResult waitingInput(String nodeId, FlowNodeType nodeType, String replyText)
```

语义：

- `nodeStatus = WAITING_INPUT`
- `waitingInput = true`
- `finished = false`
- `replyText` 为对用户的采集提示

另需支持“结束并回复”的场景，用于停留次数超限、转人工、升级等节点。本期新增以下重载：

```java
public static NodeExecuteResult finished(
        String nodeId,
        FlowNodeType nodeType,
        FlowEndReason finishReason,
        String replyText)
```

### VariablePathResolver

当前 `set(ref, value, variableContext)` 仅支持 `slot` 前缀写入。为支持 `CALL_API` 服务结果写入，需要扩展为支持 `svc` 前缀写入。

约定：

- `slot.xxx` 写入 `VariableContext.setSlotVariable`
- `svc.xxx` 写入 `VariableContext.setSvcVariable`
- `vendorParam.xxx` 仍只读，不支持节点执行器写入
- 嵌套写入本期仅支持根级 key，例如 `svc.queryUser`、`slot.orderNo`

### ParamCollectHelper

新增内部辅助类，承载 `FILL_SLOT` 与 `CALL_API` 共享的参数采集逻辑。该类不是业务工具类，而是节点执行层的协作组件。

职责：

- 基于 `VariableDeclaration` 或 `ParamBinding(COLLECT)` 初始化 `CollectedParamsSnapshot`
- 每次进入节点都调用 `LlmService.extractParams` 尝试从上下文提取缺失参数
- 将提取成功的值写入 `CollectedParam.value`
- 对 `FILL_SLOT` 将值同步写入 `slot.<name>`
- 判断必填参数是否全部完成
- 渲染采集提示
- 处理 `stayCount` 与 `maxStayCount`

`CALL_API` 的 `COLLECT` 参数仅作为接口入参参与组装，不默认写入 `slot`，避免把临时接口参数污染为全局槽位。若后续需要沉淀为 slot，应通过流程配置显式声明 `FILL_SLOT` 或增加输出映射能力。

## 节点设计

### JUDGEMENT

职责：占位执行，触发后续条件边路由。

行为：

- 读取 `JudgementNodeConfig` 但不要求配置字段。
- 不直接评估条件表达式。
- 返回 `NodeExecuteResult.completed(nodeId, JUDGEMENT)`。
- 后续由 `EdgeRouter` 按 `CONDITION` 边执行 Aviator 表达式判断。

原因：当前判断表达式已经属于边模型，强行在节点中重复评估会造成职责重复和路由结果不一致。

### FILL_SLOT

职责：收集流程槽位变量，全部满足后继续流转，未满足则等待用户输入。

执行流程：

```plantuml
@startuml
start
:读取 FillSlotNodeConfig;
:恢复或初始化 CollectedParamsSnapshot;
:调用 LlmService.extractParams;
:更新参数快照并写入 slot 变量;
if (必填参数全部完成?) then (是)
  :返回 completed;
  stop
else (否)
  :递增 stayCount;
  if (超过 maxStayCount?) then (是)
    :渲染 collectPrompt;
    :返回 finished(STAY_COUNT_EXCEEDED, replyText);
    stop
  else (否)
    :渲染 collectPrompt;
    :保存 collectedParams;
    :返回 waitingInput(replyText);
    stop
  endif
endif
@enduml
```

关键约定：

- 每次进入节点都尝试 LLM 提取，因为第一次进入时也可能存在可提取的历史上文。
- `slots` 中声明的变量都进入快照；缺少显式 required 字段时按必填处理。
- `maxStayCount` 为空时使用系统默认值，默认值放入 `Constants`。
- 超限时使用 `FlowEndReason.STAY_COUNT_EXCEEDED`，并尽量返回最后一次采集提示。
- LLM 桩实现返回空提取结果时，节点会按未收集完成处理并等待输入。

### CALL_API

职责：解析接口入参，必要时多轮采集 COLLECT 参数，调用外部服务，将成功结果写入 `svc` 变量。

执行流程：

```plantuml
@startuml
start
:读取 CallApiNodeConfig;
:恢复或初始化 COLLECT 参数快照;
if (存在未完成 COLLECT 参数?) then (是)
  :调用 LlmService.extractParams;
  :更新 COLLECT 参数快照;
  if (仍未全部完成?) then (是)
    :递增 stayCount;
    if (超过 maxStayCount?) then (是)
      :返回 finished(STAY_COUNT_EXCEEDED, collectPrompt);
      stop
    else (否)
      :返回 waitingInput(collectPrompt);
      stop
    endif
  endif
endif
:解析 REF/LITERAL/COLLECT 入参;
:调用 ApiServiceCaller.call;
if (调用成功?) then (是)
  :写入 svc.<service>;
  :返回 completed;
  stop
else (否)
  :按 exceptionHandling 处理;
  stop
endif
@enduml
```

参数解析规则：

- `REF`: 使用 `VariablePathResolver.resolve(from, variableContext)` 获取值。
- `LITERAL`: 使用 `ParamBinding.value`。
- `COLLECT`: 使用采集快照中同名参数的值。

服务结果写入规则：

- 成功响应写入 `svc.<service>`，值为 `ApiCallResponse.responseBody`。
- 若 `service` 为空，节点按服务调用失败处理。
- 本期不新增 `resultKey` 配置字段，避免扩大配置模型。

异常策略：

- `TRANSFER_TO_HUMAN`: 返回 `FlowEndReason.ERROR_TRANSFER_TO_HUMAN`，回复 `exceptionReply`。
- `EXIT_FLOW`: 返回 `FlowEndReason.ERROR_EXIT_FLOW`，回复 `exceptionReply`。
- 未配置时默认 `EXIT_FLOW`。

### SUB_FLOW

职责：压入子流程帧，将主循环切换到子流程起始节点执行。

执行模式：采用帧栈切换，不在 `SubFlowNodeExecutor` 中递归调用 `FlowExecutionEngine`。

执行流程：

```plantuml
@startuml
start
:读取 SubFlowNodeConfig;
:加载 subFlowCode 对应流程定义;
:解析 inputsMapping;
:构造子流程 ExecutionFrame;
:pushFrame;
:moveTo 子流程 start 节点;
:返回 completed;
stop
@enduml
```

关键约定：

- 子流程输入映射写入新 `ExecutionFrame.vendorParams`。
- 子流程拥有独立的 `slotVariables` 与 `svcVariables`。
- `scopePath` 基于父帧追加子流程节点编码，保证可追踪。
- 子流程执行完成后的回栈由 `RETURN` 语义负责。本期需扩展 `ReturnNodeExecutor`：如果存在父帧，则先处理输出映射，再 `popFrame` 回父流程，并返回 `completed`；如果没有父帧，则保持现有 `finished(COMPLETED)`。
- 父流程返回位置为 `SUB_FLOW` 节点的后续出边，由主循环在子流程回栈后继续路由。

### TRANSFER_TO_HUMAN

职责：结束流程并标记转人工。

行为：

- 使用 `TemplateRenderer` 渲染 `reply`。
- 使用 `VariablePathResolver` 解析 `params.from`。
- 构造 `TransferToHumanNodeContext` 作为节点上下文记录。
- 返回 `finished(TRANSFER_TO_HUMAN, replyText)`。

参数解析失败时对应参数值置为 `null`，不阻断转人工，因为转人工本身通常是兜底行为。

### ESCALATE

职责：结束当前流程并标记升级到目标流程或升级队列。

行为：

- 使用 `TemplateRenderer` 渲染 `reply`。
- 使用 `VariablePathResolver` 解析 `params.from`。
- 保留 `targetFlow` 与 `reason` 到 `EscalateNodeContext`。
- 返回 `finished(ESCALATE, replyText)`。

`ESCALATE` 本期只产生结束原因和上下文信息，不自动启动目标流程。自动跳转目标流程属于调度层能力，后续单独设计。

## 依赖桩实现

### LlmServiceImpl

本期目标是消除 TODO 异常，并提供稳定、可替换的默认行为。

- `extractParams`: 返回 `success=true`，`extracted=emptyMap`。
- `classifyIntent`: 返回 `success=true`，`matchedTo=null`。
- `generateReply`: 返回 `success=true`，`reply` 优先取请求中的 prompt 或空字符串。

该实现不会假装完成真实智能提取，业务效果是多轮采集会进入等待输入，直到未来接入真实 LLM。

### ApiServiceCaller

本期目标是消除 TODO 异常，并提供稳定失败/成功语义。

- `call(serviceCode, params)`: 如果 `serviceCode` 为空，返回 `success=false`；否则返回 `success=true`，`responseBody` 至少包含 `serviceCode`、`params`。
- `callWithMock(serviceCode, mockResponse)`: 返回 `success=true`，`responseBody=mockResponse`。
- `durationMs` 记录本地耗时。

该实现不进行真实 HTTP 请求，后续由服务配置和 HTTP 客户端接入替换。

## 状态持久化

多轮采集节点使用 `NodeExecutionState` 保存运行态：

- `stayCount`: 每次需要等待用户输入时递增。
- `maxStayCount`: 来自节点配置或默认值。
- `collectedParams`: `CollectedParamsSnapshot` 的 JSON 字符串。

恢复规则：

- 如果存在 `collectedParams`，优先反序列化恢复。
- 如果不存在，则根据节点配置初始化快照。
- 反序列化失败时重新初始化快照，并记录节点日志。

## 错误处理

- 配置为空：按空配置处理，尽量返回可控结果，不抛出空指针。
- 必填配置缺失：返回对应错误结束原因或等待输入，不让主循环异常退出。
- LLM 桩失败：按未提取到参数处理，继续走等待输入或超限逻辑。
- API 调用失败：按 `exceptionHandling` 分流到 `ERROR_TRANSFER_TO_HUMAN` 或 `ERROR_EXIT_FLOW`。
- 子流程不存在：返回 `FlowEndReason.ERROR_EXIT_FLOW`，回复可为空或使用固定错误提示常量。

## 测试策略

使用 JUnit 4，优先补充 `textengine-chat-graph` 模块单元测试。

建议测试类：

- `NodeExecuteResultTest`
- `FillSlotNodeExecutorTest`
- `CallApiNodeExecutorTest`
- `SubFlowNodeExecutorTest`
- `TransferToHumanNodeExecutorTest`
- `EscalateNodeExecutorTest`
- `ReturnNodeExecutorTest`

重点用例：

- `waitingInput` 结果字段正确。
- `FILL_SLOT` 首次进入仍调用 LLM 提取。
- `FILL_SLOT` 未收齐参数时等待输入。
- `FILL_SLOT` 超过停留次数后以 `STAY_COUNT_EXCEEDED` 结束。
- `CALL_API` 的 `REF`、`LITERAL`、`COLLECT` 参数能正确组装。
- `CALL_API` 成功后写入 `svc.<service>`。
- `CALL_API` 失败后按异常策略结束。
- `SUB_FLOW` 能压入新帧并切换到子流程起点。
- `RETURN` 在子流程帧中能回到父流程。
- `TRANSFER_TO_HUMAN` 与 `ESCALATE` 能渲染回复并结束流程。

验证命令：

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
cd textengine-chat-graph
mvn test -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -Dtest=FillSlotNodeExecutorTest,CallApiNodeExecutorTest,SubFlowNodeExecutorTest,TransferToHumanNodeExecutorTest,EscalateNodeExecutorTest,ReturnNodeExecutorTest
```

## 非目标范围

- 不接入真实 HTTP 服务调用。
- 不接入真实 LLM 模型能力。
- 不新增管理端 API。
- 不改造流程编译模型。
- 不实现 `ESCALATE` 自动启动目标流程。
- 不引入 JUnit 5。

## 待实施文件范围

预计涉及文件：

- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/NodeExecuteResult.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/JudgementNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/SubFlowNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/TransferToHumanNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/EscalateNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReturnNodeExecutor.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/variable/VariablePathResolver.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java`

## 验收标准

- 6 个 TODO 节点不再抛 `UnsupportedOperationException`。
- 主循环推进到上述节点时有确定结果：继续、等待输入或结束。
- 多轮采集节点支持状态恢复、停留次数限制与超限结束。
- `CALL_API` 成功结果可被后续条件表达式通过 `svc.<service>` 使用。
- `TRANSFER_TO_HUMAN`、`ESCALATE` 能结束流程并返回回复文案。
- 子流程采用帧栈切换，不引入递归主循环。
- 新增/修改测试使用 JUnit 4。
