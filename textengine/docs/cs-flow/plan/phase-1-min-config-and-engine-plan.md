# 阶段一（多轮对话引擎最小后管 + 执行端）Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在不引入完整 CRUD、灰度、工单、监控和调试台的前提下，交付一个可被 TextEngine 主链路调用的多轮对话引擎最小闭环：后管提供生效流程版本 JSON 查询，引擎加载 JSON、编译为执行索引、执行节点并记录流程/节点/日志状态。

**Architecture:** 阶段一使用单一 Maven 模块 `textengine-chat-graph`，模块名明确表达“多轮对话引擎”。模块内部按包名隔离职责：`admin` 负责后管查询与 JSON/YAML 转换，`dao` 只提供 PO + Mapper，不引入 Repository，后续 Service 直接引用 Mapper；`engine` 负责 JSON 编译缓存、执行编排、Redis 运行态缓存、节点执行与状态记录；`log` 负责异步日志落库。管理端持久化以执行 JSON 为主，入库前丢弃 `position` 字段并存入 `flow_version.config_content`；YAML 仅作为导入/导出格式，由管理端转换；引擎只消费 JSON，加载链路为“FlowExecutionEngine 调用 FlowDefinitionCache → FlowDefinitionCache 查询生效版本 → JSON 编译 → 构建索引缓存 → 执行”。执行状态采用 Redis 优先，`flow_instance`、`flow_node_instance`、`flow_instance_statistic`、`flow_instance_variable` 异步写库，`flow_message` 在引擎内同步写入。

**Tech Stack:** Java 17、Spring Boot 2.7、MyBatis、Redis、FastJSON、SnakeYAML、Aviator、Reactor、线程池、JUnit4、Mockito、H2（集成测试）

---

## 0. Phase1 整体类图

```plantuml
@startuml
skinparam packageStyle rectangle
skinparam classAttributeIconSize 0
left to right direction

' ============================================================
' common 层 — 常量、枚举、画布 Domain、转换/校验
' ============================================================
package "common.constant" as ConstPkg {
  class ChatGraphConstants <<final>>
  enum FlowNodeType
  enum FlowNodeStatus
  enum FlowInstanceStatus
  enum FlowEndReason
  enum FlowEdgeType
  enum FlowErrorType
  enum CallErrorType
  enum LlmPurpose
  enum FlowVersionStatus
  enum FlowEnableStatus
  enum RunMode
  enum InstanceType
}

package "common.domain" as DomainPkg {
  class CanvasFlowJson <<Domain>>
  class CanvasNodeJson <<Domain>>
  class CanvasEdgeJson <<Domain>>
}

package "common.converter" as ConvPkg {
  class FlowYamlJsonConverter
  class FlowCanvasJsonValidator
  class FlowCanvasJsonSanitizer
}

CanvasFlowJson *-- CanvasNodeJson
CanvasFlowJson *-- CanvasEdgeJson
FlowYamlJsonConverter --> FlowCanvasJsonValidator
FlowYamlJsonConverter ..> CanvasFlowJson

' ============================================================
' dao 层 — PO + Mapper（无 Repository）
' ============================================================
package "dao.pojo" as PojoPkg {
  class Flow <<PO>>
  class FlowVersion <<PO>>
  class FlowInstance <<PO>>
  class FlowInstanceStatistic <<PO>>
  class FlowInstanceVariable <<PO>>
  class FlowNodeInstance <<PO>>
  class FlowNodeInstanceLog <<PO>>
  class FlowMessage <<PO>>
  class ApiService <<PO>>
}

package "dao.mapper" as MapperPkg {
  interface FlowMapper
  interface FlowVersionMapper
  interface FlowInstanceMapper
  interface FlowInstanceStatisticMapper
  interface FlowInstanceVariableMapper
  interface FlowNodeInstanceMapper
  interface FlowNodeInstanceLogMapper
  interface FlowMessageMapper
  interface ApiServiceMapper
}

' ============================================================
' admin 层 — 后管查询 + DTO
' ============================================================
package "admin" as AdminPkg {
  class EffectiveFlowQueryReq <<DTO>>
  class EffectiveFlowQueryResp <<DTO>>
  class EffectiveFlowVersionDTO <<DTO>>
  class ApiServiceConfigDTO <<DTO>>
  class ApiServiceFieldDTO <<DTO>>
  interface ChatGraphAdminQueryService
  class ChatGraphAdminQueryServiceImpl
  interface ApiServiceQueryService
  class ApiServiceQueryServiceImpl
}

ChatGraphAdminQueryService <|.. ChatGraphAdminQueryServiceImpl
ChatGraphAdminQueryServiceImpl --> FlowMapper
ChatGraphAdminQueryServiceImpl --> FlowVersionMapper
ChatGraphAdminQueryServiceImpl --> FlowYamlJsonConverter

ApiServiceQueryService <|.. ApiServiceQueryServiceImpl
ApiServiceQueryServiceImpl --> ApiServiceMapper
ApiServiceConfigDTO *-- ApiServiceFieldDTO

' ============================================================
' engine.compile — 画布 JSON 编译
' ============================================================
package "engine.compile" as CompilePkg {
  class CanvasFlowCompiler
  class CompiledFlowDefinition <<Domain>>
  class CompiledNode <<Domain>>
  class CompiledEdge <<Domain>>
}

CanvasFlowCompiler --> FlowCanvasJsonValidator
CanvasFlowCompiler ..> CanvasFlowJson
CanvasFlowCompiler ..> CompiledFlowDefinition
CompiledFlowDefinition *-- CompiledNode
CompiledFlowDefinition *-- CompiledEdge
CompiledNode --> FlowNodeType : type

' ============================================================
' engine.cache — 定义缓存 + Redis 运行态缓存
' ============================================================
package "engine.cache" as CachePkg {
  class FlowDefinitionCache
  class FlowExecutionStateCache
}

FlowDefinitionCache --> ChatGraphAdminQueryService
FlowDefinitionCache --> CanvasFlowCompiler
FlowDefinitionCache ..> CompiledFlowDefinition
FlowExecutionStateCache --> "RedisClient" : redis

' ============================================================
' engine.context — 执行上下文体系
' ============================================================
package "engine.context" as CtxPkg {
  class FlowExecuteCommand <<DTO>>
  class FlowExecuteResult <<DTO>>
  class FlowExecutionContext <<Domain>>
  class ExecutionPointer <<Domain>>
  class InstanceMeta <<Domain>>
  class FinishResult <<Domain>>
  class CallStackFrame <<Domain>>
  class VariableContext <<Domain>>
  class ScopeVariables <<Domain>>
  class NodeExecutionState <<Domain>>
}

FlowExecutionContext *-- InstanceMeta
FlowExecutionContext *-- ExecutionPointer
FlowExecutionContext *-- VariableContext
FlowExecutionContext *-- NodeExecutionState
FlowExecutionContext *-- FinishResult
FlowExecuteResult --> FlowEndReason : finishReason
FlowExecuteResult --> FinishResult
VariableContext *-- ScopeVariables
ExecutionPointer *-- CallStackFrame
ExecutionPointer --> FlowNodeType : currentNodeType
NodeExecutionState --> FlowNodeType : nodeType
NodeExecutionState --> FlowNodeStatus : nodeStatus

' ============================================================
' engine.context.node — 各节点专属上下文
' ============================================================
package "engine.context.node" as NodeCtxPkg {
  abstract class BaseNodeContext
  class StartNodeContext
  class ReplyNodeContext
  class ReturnNodeContext
  class JudgementNodeContext
  class CallApiNodeContext
  class FillSlotNodeContext
  class SubFlowNodeContext
  class TransferToHumanNodeContext
  class EscalateNodeContext
  class CollectedParamsSnapshot <<Domain>>
  class CollectedParam <<Domain>>
}

BaseNodeContext <|-- StartNodeContext
BaseNodeContext <|-- ReplyNodeContext
BaseNodeContext <|-- ReturnNodeContext
BaseNodeContext <|-- JudgementNodeContext
BaseNodeContext <|-- CallApiNodeContext
BaseNodeContext <|-- FillSlotNodeContext
BaseNodeContext <|-- SubFlowNodeContext
BaseNodeContext <|-- TransferToHumanNodeContext
BaseNodeContext <|-- EscalateNodeContext
NodeExecutionState --> BaseNodeContext : nodeContext
CallApiNodeContext --> CollectedParamsSnapshot
FillSlotNodeContext --> CollectedParamsSnapshot
CollectedParamsSnapshot *-- CollectedParam

' ============================================================
' engine.context.trace — 统计 + 轨迹 + 对话 + 调用记录
' ============================================================
package "engine.context.trace" as TracePkg {
  class ExecutionCounters <<Domain>>
  class NodeExecutionSummary <<Domain>>
  class ConversationHistory <<Domain>>
  class ConversationMessage <<Domain>>
  class LlmCallRecord <<Domain>>
  class ServiceCallRecord <<Domain>>
}

FlowExecutionContext *-- ConversationHistory
FlowExecutionContext *-- ExecutionCounters
FlowExecutionContext o-- NodeExecutionSummary : executionTrace
ConversationHistory *-- ConversationMessage
NodeExecutionState o-- LlmCallRecord
NodeExecutionState o-- ServiceCallRecord

' ============================================================
' engine — 主入口
' ============================================================
package "engine" as EnginePkg {
  class FlowExecutionEngine
}

' ============================================================
' engine.router — 边路由
' ============================================================
package "engine.router" as RouterPkg {
  class EdgeRouter
}

' ============================================================
' engine.template — 模板渲染
' ============================================================
package "engine.template" as TemplatePkg {
  class TemplateRenderer
}

' ============================================================
' engine.expression — 条件表达式（Aviator）
' ============================================================
package "engine.expression" as ExprPkg {
  class ConditionExpressionEvaluator
}

' ============================================================
' engine.variable — 变量路径解析
' ============================================================
package "engine.variable" as VarPkg {
  class VariablePathResolver
}

' ============================================================
' engine.llm — LLM 服务封装
' ============================================================
package "engine.llm" as LlmPkg {
  interface LlmService
  class LlmServiceImpl
  class LlmRequest <<DTO>>
  class LlmResponse <<DTO>>
}

LlmService <|.. LlmServiceImpl
LlmRequest --> LlmPurpose : purpose
LlmResponse --> CallErrorType : errorType

' ============================================================
' engine.service — 外部 API 调用
' ============================================================
package "engine.service" as ApiSvcPkg {
  class ApiServiceCaller
  class ApiCallRequest <<DTO>>
  class ApiCallResponse <<DTO>>
}

ApiServiceCaller --> ApiServiceMapper
ApiCallResponse --> CallErrorType : errorType

' ============================================================
' engine.node.executor — 节点执行器体系
' ============================================================
package "engine.node.executor" as NodeExecPkg {
  interface FlowNodeExecutor
  abstract class AbstractFlowNodeExecutor
  class FlowNodeExecutorRegistry
  class NodeExecuteResult <<DTO>>
  class StartNodeExecutor
  class ReplyNodeExecutor
  class ReturnNodeExecutor
  class JudgementNodeExecutor
  class CallApiNodeExecutor
  class FillSlotNodeExecutor
  class SubFlowNodeExecutor
  class TransferToHumanNodeExecutor
  class EscalateNodeExecutor
}

FlowNodeExecutor <|.. AbstractFlowNodeExecutor
AbstractFlowNodeExecutor <|-- StartNodeExecutor
AbstractFlowNodeExecutor <|-- ReplyNodeExecutor
AbstractFlowNodeExecutor <|-- ReturnNodeExecutor
AbstractFlowNodeExecutor <|-- JudgementNodeExecutor
AbstractFlowNodeExecutor <|-- CallApiNodeExecutor
AbstractFlowNodeExecutor <|-- FillSlotNodeExecutor
AbstractFlowNodeExecutor <|-- SubFlowNodeExecutor
AbstractFlowNodeExecutor <|-- TransferToHumanNodeExecutor
AbstractFlowNodeExecutor <|-- EscalateNodeExecutor
FlowNodeExecutorRegistry --> FlowNodeExecutor : executorMap
NodeExecuteResult --> FlowNodeType : nodeType
NodeExecuteResult --> FlowNodeStatus : nodeStatus

' ============================================================
' engine.node.record — 节点实例记录
' ============================================================
package "engine.node.record" as NodeRecordPkg {
  class FlowNodeInstanceRecordService
}

' ============================================================
' engine.record — 流程实例/消息/异步写入记录
' ============================================================
package "engine.record" as RecordPkg {
  class FlowInstanceRecordService
  class FlowMessageRecordService
  class FlowExecutionAsyncWriteService
}

' ============================================================
' log — 异步日志
' ============================================================
package "log" as LogPkg {
  class FlowLogEvent <<DTO>>
  interface FlowNodeInstanceLogService
  class FlowNodeInstanceLogServiceImpl
  class FlowLogAsyncConfig <<Config>>
}

FlowNodeInstanceLogService <|.. FlowNodeInstanceLogServiceImpl

' ============================================================
' 引擎主入口依赖
' ============================================================
FlowExecutionEngine --> FlowDefinitionCache
FlowExecutionEngine --> FlowExecutionStateCache
FlowExecutionEngine --> FlowNodeExecutorRegistry
FlowExecutionEngine --> FlowInstanceRecordService
FlowExecutionEngine --> FlowMessageRecordService
FlowExecutionEngine --> EdgeRouter

' ============================================================
' 节点执行器依赖
' ============================================================
AbstractFlowNodeExecutor --> FlowNodeInstanceRecordService

' ============================================================
' 记录层依赖
' ============================================================
FlowInstanceRecordService --> FlowExecutionStateCache
FlowInstanceRecordService --> FlowExecutionAsyncWriteService
FlowNodeInstanceRecordService --> FlowExecutionStateCache
FlowNodeInstanceRecordService --> FlowExecutionAsyncWriteService
FlowExecutionAsyncWriteService --> FlowInstanceMapper
FlowExecutionAsyncWriteService --> FlowInstanceStatisticMapper
FlowExecutionAsyncWriteService --> FlowInstanceVariableMapper
FlowExecutionAsyncWriteService --> FlowNodeInstanceMapper
FlowMessageRecordService --> FlowMessageMapper
FlowNodeInstanceLogServiceImpl --> FlowNodeInstanceLogMapper

@enduml
```

**Lombok 约束：** 阶段一所有 `DTO`、`PO`、`Domain`、`VO` 类统一使用 Lombok，默认采用 `@Data`；需要构造能力时增加 `@Builder`、`@NoArgsConstructor`、`@AllArgsConstructor`。不得在这些模型类中手写 getter/setter，避免样板代码与 Javadoc 要求重复冲突。

---

## 1. 阶段一边界

### 1.1 本阶段必须交付

- 单模块 `textengine-chat-graph` 接入父 POM 聚合。
- DAO 初始化：以 `docs/cs-flow/design/database/设计_数据库表结构.md` 为准，创建阶段一需要的 PO、Mapper、Mapper XML；PO 层参考 `textengine/src/main/java/cn/caijiajia/textengine/repository/pojo/TextEngineRobot.java`，Mapper XML 参考 `textengine/src/main/resources/cn/caijiajia/textengine/mapper/TextEngineRobotMapper.xml`；不创建 Repository。
- 最小后管查询 Service：入参为 `流程ID + uid`，返回画布流程版本 ID、所有生效中的流程版本 ID 与对应 JSON，并额外提供 YAML 字符串给兼容调用方。
- 后管 JSON/YAML 双向转换：存储以 JSON 为准，YAML 只用于导入/导出；JSON 结构参考 `docs/cs-flow/design/ivr/` 的 `nodes + edges` 分离模型。
- 引擎内存缓存：维护 `flowVersionId -> canvasJson/CompiledFlowDefinition` 映射，支持启动加载与按需刷新。
- 引擎执行编排：通过 Redis 维护 `flow_instance`、`flow_node_instance`、`flow_instance_variable` 运行态，异步写入执行状态表，按节点推进并维护实例状态。
- 节点执行体系：抽象基类 + 每种节点一个实现类，并记录 `flow_node_instance` 节点状态。
- 异步日志记录：通过队列/线程池异步写入 `flow_node_instance_log`，不阻塞主执行链路。

### 1.2 本阶段明确不做

- 不做流程创建、编辑、删除、发布、灰度、空跑、工单审批等完整后管能力。
- 不做 Repository 层封装，Service 直接引用 Mapper。
- 不做前端画布页面，只定义并消费画布 JSON 格式。
- 不做完整调试接口、长轮询日志页、监控报表。
- 不让引擎执行 YAML；YAML 必须先由管理端转换成 JSON，再由引擎编译 JSON。
- 不使用 `flow_message` 作为流程调试与节点日志展示数据源；引擎同步写入 `flow_message` 作为主链路会话留痕，同时继续写 `flow_node_instance_log` 作为流程执行明细。

---

## 2. 模块与包名边界

### 2.1 Maven 模块

- 新模块：`textengine-chat-graph`
- 父工程聚合：根 `pom.xml` 增加 `<module>textengine-chat-graph</module>`
- 主工程依赖：`textengine` 后续需要依赖 `textengine-chat-graph` 才能接入引擎执行分支

### 2.2 包名规划

```text
textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph
├── admin
│   ├── convert        # JSON <-> YAML 转换
│   ├── dto            # 后管查询入参/出参
│   └── service        # 最小查询 Service
├── common
│   ├── constant       # 常量
│   ├── enums          # 状态/节点/日志枚举
│   └── util           # ID、JSONPath 等工具
├── dao
│   ├── pojo           # 数据库 PO，参考 TextEngineRobot.java 风格
│   └── mapper         # MyBatis Mapper；禁止 Repository
├── engine
│   ├── cache          # FlowDefinitionCache(flowVersionId -> 编译后定义) + FlowExecutionStateCache(Redis 运行态)
│   ├── compile        # Canvas JSON 编译为执行结构
│   ├── core           # 执行上下文、主循环、路由
│   ├── node           # 节点基类与各节点实现，FlowNodeExecutorRegistry 门面
│   ├── record         # Redis 状态缓存 + 异步数据库写入
│   └── variable       # 变量读写与作用域
└── log
    ├── async          # 异步日志队列/线程池
    └── service        # flow_node_instance_log 写入
```

### 2.3 依赖方向

```text
admin.service  -> dao.mapper
admin.convert  -> common.enums/common.util
engine.cache   -> admin.service, engine.compile                      # FlowDefinitionCache 查后管+编译；FlowExecutionStateCache 访问 Redis
engine.compile -> admin.convert                                       # CanvasFlowCompiler 只依赖 FlowCanvasJsonValidator + CanvasFlowJson，不依赖 FlowYamlJsonConverter
engine.core    -> engine.cache, engine.node, engine.record, log.service  # FlowExecutionEngine 通过 FlowDefinitionCache 获取定义，通过 FlowNodeExecutorRegistry 门面执行节点
engine.node    -> engine.variable, engine.record, log.service        # FlowNodeExecutorRegistry 提供 execute() 门面
engine.record  -> engine.cache, dao.mapper, log.async                # FlowInstanceRecordService / FlowNodeInstanceRecordService 写 Redis + 投递异步
log.service    -> dao.mapper
```

**约束：** `dao` 不依赖 `admin`、`engine`、`log`；`dao` 不出现 `Repository` 后缀类；所有数据库访问通过 Mapper 完成；所有 DTO/PO/Domain/VO 类必须使用 Lombok；PO 类使用 Lombok + `javax.persistence` 注解风格；类、成员变量、方法均必须有 Javadoc 注释。

**关键依赖变更说明：**

1. `FlowDefinitionCache` 直接依赖 `ChatGraphAdminQueryService` 和 `CanvasFlowCompiler`，不再经由 `FlowDefinitionLoader` 间接访问后管接口。`FlowDefinitionCache` 对外提供 `getOrLoadEffectiveDefinition(flowId, uid, flowVersionId)` 方法，`FlowExecutionEngine` 只依赖 `FlowDefinitionCache`，不直接访问后管服务。
2. `CanvasFlowCompiler` 只依赖 `FlowCanvasJsonValidator` 和 `CanvasFlowJson`，不再依赖 `FlowYamlJsonConverter`。YAML 转换是管理端职责，编译器只消费 JSON。
3. `FlowNodeExecutorRegistry` 改为门面模式，对外暴露 `execute(context, node)` 方法。`FlowExecutionEngine` 不再直接通过 `registry.get(nodeType).execute(...)` 调用，而是一步调用 `executorRegistry.execute(context, node)`，由注册表内部路由到具体执行器。
4. 运行态状态优先写 Redis（`FlowExecutionStateCache`），异步写数据库（`FlowExecutionAsyncWriteService`）。`flow_message` 在引擎内同步写数据库。

### 2.4 执行表更新时序

引擎运行态数据采用 **Redis 优先 + 异步落库** 策略，仅 `flow_message` 同步写入数据库以保证会话历史一致性。

| 表名 | 写入策略 | 写入类 | 说明 |
|------|---------|--------|------|
| `flow_instance` | Redis 主 → 异步 DB | `FlowInstanceRecordService` → `FlowExecutionAsyncWriteService` | 创建/更新状态先入 Redis，再投递异步写库 |
| `flow_node_instance` | Redis 主 → 异步 DB | `FlowNodeInstanceRecordService` → `FlowExecutionAsyncWriteService` | 同上 |
| `flow_instance_statistic` | 仅异步 DB | `FlowExecutionAsyncWriteService` | 统计数据容忍延迟，无需 Redis |
| `flow_instance_variable` | Redis 主 → 异步 DB | `FlowInstanceRecordService` → `FlowExecutionAsyncWriteService` | 下一轮恢复需要从 Redis 读变量 |
| `flow_message` | **同步 DB** | `FlowMessageRecordService` → `FlowMessageMapper` | 主链路会话留痕，保证同一会话内查询一致 |
| `flow_node_instance_log` | 异步 DB | `FlowNodeInstanceLogServiceImpl` → `FlowNodeInstanceLogMapper` | 已有方案不变 |

**Redis Key 设计（FlowExecutionStateCache）：**

```text
chat:flow:instance:{flowInstanceId}           → Hash: 实例状态快照
chat:flow:node_instance:{nodeInstanceId}      → Hash: 节点实例状态
chat:flow:variable:{flowInstanceId}           → Hash: 变量 KV
```

TTL 跟随会话超时（默认 30 分钟），引擎每次交互续期。异步写库由 `FlowExecutionAsyncWriteService` 通过线程池异步提交，失败时记录 ERROR 日志并重试一次。

**多轮节点恢复流程：** 当节点返回 `WAITING_INPUT` 时，引擎将当前 `nodeInstanceId` 写入 Redis 实例状态（`current_node_instance_id` 字段），同时更新 `flow_node_instance` 的 `stay_count`；下一轮用户输入到达时，引擎从 Redis 加载实例状态，恢复到同一节点继续执行，不经过 `EdgeRouter`。仅当节点返回终态（COMPLETED / FINISHED / TRANSFER / ESCALATE / FAIL）时才调用 `EdgeRouter` 决定下一跳。

---

## 3. 数据与格式约定

### 3.1 画布 JSON 存储格式

参考 `docs/cs-flow/design/ivr/` 的 IVR `raw_info` 思路，管理端接收前端画布 JSON，但数据库只保存执行 JSON 到 `flow_version.config_content`。保存前必须删除所有 `nodes[].position` 字段；阶段一不落库画布坐标，后续如需画布布局再单独使用 `canvas_layout`。

前端提交 JSON 可以包含 `position`，但以下是阶段一实际入库 JSON 示例（无 `position`）：

```json
{
  "schemaVersion": "1.0",
  "flowCode": "vasRefundFlow",
  "flowName": "增值服务退款流程",
  "startNodeId": "n_start",
  "nodes": [
    {
      "id": "n_start",
      "type": "start",
      "name": "开始",
      "config": {
        "inputs": [
          {"name": "uid", "source": "vendor_param", "required": true}
        ]
      }
    },
    {
      "id": "n_reply_welcome",
      "type": "reply",
      "name": "欢迎语",
      "config": {
        "replyMode": "fixed",
        "replyText": "您好，请问需要咨询什么问题？",
        "maxStayCount": 3
      }
    },
    {
      "id": "n_return",
      "type": "return",
      "name": "结束",
      "config": {
        "finishReason": "COMPLETED"
      }
    }
  ],
  "edges": [
    {
      "id": "e_start_reply",
      "source": "n_start",
      "target": "n_reply_welcome",
      "type": "direct",
      "label": "开始执行"
    },
    {
      "id": "e_reply_return",
      "source": "n_reply_welcome",
      "target": "n_return",
      "type": "userSay",
      "label": "默认结束",
      "userSay": {
        "examples": ["没有了", "谢谢"]
      }
    }
  ]
}
```

### 3.2 JSON 编译后的执行结构

“编译”不是代码生成，而是把画布友好的 JSON 转换成执行友好的内存结构，用于减少运行期遍历和字符串判断。

```java
@Data
public class CompiledFlowDefinition {
    private Long flowVersionId;
    private String flowCode;
    private Integer version;
    private String startNodeId;
    private Map<String, CompiledNode> nodeIndex;
    private Map<String, List<CompiledEdge>> outgoingEdgeIndex;
    private Map<String, List<CompiledEdge>> conditionEdgeIndex;
    private Map<String, CompiledEdge> defaultEdgeIndex;
}
```

编译动作必须完成：

- 校验 `nodes[].id` 全局唯一。
- 校验 `startNodeId` 存在，且 start 节点只有一条 `direct` 出边。
- 校验所有 `edge.source/edge.target` 指向存在节点。
- 按 `edge.source` 分组构建 `outgoingEdgeIndex`。
- 按节点类型校验边类型：`start -> direct`，`judgement/callApi/fillSlot/subFlow -> condition/direct`，`reply -> userSay/direct`，`return/transferToHuman/escalate` 默认无出边。
- 保留 condition 边顺序作为引擎表达式评估顺序；默认分支放最后。
- 编译输入默认已不包含 `position`；若历史数据残留 `position`，编译器也必须显式忽略。

### 3.4 Javadoc 注释规范

- 所有 DTO/PO/Domain/VO 类必须使用 Lombok，默认 `@Data`，按需增加 `@Builder`、`@NoArgsConstructor`、`@AllArgsConstructor`。
- DTO/PO/Domain/VO 类禁止手写 getter/setter；业务 Service、Converter、Executor 等行为类不使用 Lombok 代替明确依赖注入。
- 所有 Java 类必须有类级 Javadoc，说明职责、作者、创建时间。
- 所有成员变量必须有字段 Javadoc，PO 字段注释需与数据库字段业务含义一致。
- 所有 public/protected 方法必须有方法 Javadoc，说明用途、参数、返回值和异常。
- Mapper 接口方法必须有 Javadoc，说明查询条件和返回数据口径。
- 计划中的代码样例表达实现形态；实际编码不得提交缺失 Javadoc 的类、字段或方法。

### 3.3 JSON/YAML 转换边界

- `JSON -> YAML`：用于导出、人工审阅、兼容旧配置思路。
- `YAML -> JSON`：用于导入已有 YAML 配置，落库前转换为 JSON。
- `node.id` 对应 YAML `node.code`。
- `node.type` 对应 YAML 节点类型。
- `node.config` 解包为 YAML 节点字段。
- `edge.source/target/type/condition/userSay` 转为 YAML 节点内 `edges`。
- 转换必须保证语义等价，不要求文本顺序完全一致。

---

## 4. 文件结构总览

### Task 1 创建/修改

- Modify: `pom.xml`
- Create: `textengine-chat-graph/pom.xml`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/ChatGraphConstants.java`

### Task 2 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/Flow.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowVersion.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowInstance.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowInstanceStatistic.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowInstanceVariable.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowNodeInstance.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowNodeInstanceLog.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowVersionMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowInstanceMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowInstanceStatisticMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowInstanceVariableMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowNodeInstanceMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowNodeInstanceLogMapper.java`
- Create: `textengine-chat-graph/src/main/resources/cn/caijiajia/textengine/chat/graph/mapper/*.xml`

### Task 3 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowQueryReq.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowQueryResp.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowVersionDTO.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/ChatGraphAdminQueryService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ChatGraphAdminQueryServiceImpl.java`

### Task 4 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasFlowJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasNodeJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasEdgeJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowYamlJsonConverter.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowCanvasJsonValidator.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowCanvasJsonSanitizer.java`

### Task 5 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledFlowDefinition.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledNode.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledEdge.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowDefinitionCache.java`

### Task 6 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecutionEngine.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecutionContext.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecuteCommand.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecuteResult.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/ExecutionPointer.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/EdgeRouter.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowExecutionStateCache.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowInstanceRecordService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowMessageRecordService.java`

### Task 7 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/AbstractFlowNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/FlowNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/FlowNodeExecutorRegistry.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/StartNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/JudgementNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/ReplyNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/CallApiNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/FillSlotNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/SubFlowNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/ReturnNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/TransferToHumanNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/EscalateNodeExecutor.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowNodeInstanceRecordService.java`

### Task 8 创建/修改

- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowExecutionAsyncWriteService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowMessageMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowMessage.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/async/FlowLogAsyncProperties.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/async/FlowLogAsyncConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/FlowNodeInstanceLogService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/impl/FlowNodeInstanceLogServiceImpl.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/FlowLogEvent.java`

---

## Task 1: 搭建单模块骨架与父 POM 聚合

**Files:**
- Modify: `pom.xml`
- Create: `textengine-chat-graph/pom.xml`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/ChatGraphConstants.java`

- [ ] **Step 1: 执行模块未接入验证**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -am test -DskipTests=true
```

Expected: FAIL with `Could not find the selected project in the reactor`。

- [ ] **Step 2: 父 POM 增加模块聚合**

在根 `pom.xml` 的 `<modules>` 中加入：

```xml
<module>textengine-chat-graph</module>
```

保持模块顺序：`textengine-common`、`textengine-feignclient`、`textengine-chat-graph`、`textengine`。

- [ ] **Step 3: 新建模块 POM**

`textengine-chat-graph/pom.xml` 使用父工程版本，依赖最小化：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>cn.caijiajia</groupId>
        <artifactId>textengine-parent</artifactId>
        <version>1.0.0.RELEASE</version>
    </parent>

    <artifactId>textengine-chat-graph</artifactId>
    <name>textengine-chat-graph</name>
    <description>TextEngine 多轮对话流程引擎</description>

    <dependencies>
        <dependency>
            <groupId>cn.caijiajia</groupId>
            <artifactId>textengine-common</artifactId>
            <version>${project.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>fastjson</artifactId>
        </dependency>
        <dependency>
            <groupId>org.yaml</groupId>
            <artifactId>snakeyaml</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

- [ ] **Step 4: 新建模块常量类确认包名**

```java
package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 多轮对话流程引擎常量。
 *
 * @author AI
 * @date 2026-05-07
 */
public final class ChatGraphConstants {

    public static final String GLOBAL_SCOPE_PATH = "_global";
    public static final String DEFAULT_TENANT_CODE = "";

    private ChatGraphConstants() {
    }
}
```

- [ ] **Step 5: 验证模块可构建**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -am test -DskipTests=true
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 6: Commit**

```bash
git add pom.xml textengine-chat-graph/pom.xml textengine-chat-graph/src/main/java
git commit -m "feat(KFYW-0001): 新增多轮对话引擎单模块骨架"
```

---

## Task 2: DAO 层初始化（PO + Mapper，无 Repository）

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/*.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/*.java`
- Create: `textengine-chat-graph/src/main/resources/cn/caijiajia/textengine/chat/graph/mapper/*.xml`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowVersionMapperTest.java`

- [ ] **Step 1: 明确阶段一 Mapper 范围**

以 `docs/cs-flow/design/database/设计_数据库表结构.md` 为唯一依据，阶段一初始化 7 个 Mapper：

```text
FlowMapper                  -> flow
FlowVersionMapper           -> flow_version
FlowInstanceMapper          -> flow_instance
FlowInstanceStatisticMapper -> flow_instance_statistic
FlowInstanceVariableMapper  -> flow_instance_variable
FlowNodeInstanceMapper      -> flow_node_instance
FlowNodeInstanceLogMapper   -> flow_node_instance_log
```

`flow_statistic`、`flow_sampling_config`、`flow_version_log`、`flow_scenario`、`api_service` 留到后续阶段；`flow_message` 是已有表，引擎不写。

- [ ] **Step 2: 编写 Mapper 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 流程版本 Mapper 测试。
 *
 * @author AI
 * @date 2026-05-07
 */
public class FlowVersionMapperTest {

    /**
     * 流程版本 Mapper。
     */
    @Autowired
    private FlowVersionMapper flowVersionMapper;

    /**
     * 验证可按流程编码查询最新有效版本。
     */
    @Test
    public void should_query_published_version_by_flow_code() {
        FlowVersion flowVersion = flowVersionMapper.selectLatestEffectiveVersion("vasRefundFlow");
        Assert.assertNotNull(flowVersion);
        Assert.assertEquals("vasRefundFlow", flowVersion.getFlowCode());
        Assert.assertEquals("PUBLISHED", flowVersion.getStatus());
    }
}
```

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowVersionMapperTest test
```

Expected: FAIL with `FlowVersionMapper` missing。

- [ ] **Step 3: 创建 PO 字段**

PO 字段必须覆盖 DDL 中阶段一表的全部字段，参考 `TextEngineRobot.java` 使用 Lombok + `javax.persistence` 注解；时间字段使用 `java.util.Date` 或项目既有时间类型，字段名使用 camelCase。每个字段必须有 Javadoc。示例：

```java
package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 流程版本配置表 PO。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_version")
public class FlowVersion {

    /**
     * 主键。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 租户编码。
     */
    @Column(name = "tenant_code")
    private String tenantCode;

    /**
     * 流程编码。
     */
    @Column(name = "flow_code")
    private String flowCode;

    /**
     * 版本号。
     */
    @Column(name = "version")
    private Integer version;

    /**
     * 版本状态。
     */
    @Column(name = "status")
    private String status;

    /**
     * 配置原文，阶段一存储已删除画布坐标的执行 JSON。
     */
    @Column(name = "config_content")
    private String configContent;

    /**
     * 画布布局，阶段一暂不写入。
     */
    @Column(name = "canvas_layout")
    private String canvasLayout;

    /**
     * 版本备注。
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 发布时间。
     */
    @Column(name = "published_at")
    private Date publishedAt;

    /**
     * 废弃时间。
     */
    @Column(name = "deprecated_at")
    private Date deprecatedAt;

    /**
     * 创建人。
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新人。
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间。
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间。
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}
```

- [ ] **Step 4: 创建 Mapper 接口，不创建 Repository**

```java
package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 流程版本配置表 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface FlowVersionMapper {

    /**
     * 根据主键查询流程版本。
     *
     * @param id 主键
     * @return 流程版本配置
     */
    FlowVersion selectById(@Param("id") Long id);

    /**
     * 根据流程编码和版本号查询流程版本。
     *
     * @param flowCode 流程编码
     * @param version 版本号
     * @return 流程版本配置
     */
    FlowVersion selectByFlowCodeAndVersion(@Param("flowCode") String flowCode,
                                           @Param("version") Integer version);

    /**
     * 查询流程最新有效版本。
     *
     * @param flowCode 流程编码
     * @return 最新有效流程版本
     */
    FlowVersion selectLatestEffectiveVersion(@Param("flowCode") String flowCode);

    /**
     * 查询流程全部有效版本。
     *
     * @param flowCode 流程编码
     * @return 有效流程版本列表
     */
    List<FlowVersion> selectEffectiveVersionsByFlowCode(@Param("flowCode") String flowCode);
}
```

- [ ] **Step 5: 创建 XML 查询 SQL**

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper">

    <!-- 通用查询映射结果 -->
    <resultMap id="BaseResultMap"
               type="cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion">
        <id column="id" property="id"/>
        <result column="tenant_code" property="tenantCode"/>
        <result column="flow_code" property="flowCode"/>
        <result column="version" property="version"/>
        <result column="status" property="status"/>
        <result column="config_content" property="configContent"/>
        <result column="canvas_layout" property="canvasLayout"/>
        <result column="remark" property="remark"/>
        <result column="published_at" property="publishedAt"/>
        <result column="deprecated_at" property="deprecatedAt"/>
        <result column="created_by" property="createdBy"/>
        <result column="updated_by" property="updatedBy"/>
        <result column="created_at" property="createdAt"/>
        <result column="updated_at" property="updatedAt"/>
    </resultMap>

    <!-- 通用查询结果列 -->
    <sql id="Base_Column_List">
        id, tenant_code, flow_code, version, status, config_content, canvas_layout, remark,
        published_at, deprecated_at, created_by, updated_by, created_at, updated_at
    </sql>

    <select id="selectById" resultMap="BaseResultMap">
        SELECT <include refid="Base_Column_List"/>
        FROM flow_version
        WHERE id = #{id}
    </select>

    <select id="selectByFlowCodeAndVersion" resultMap="BaseResultMap">
        SELECT <include refid="Base_Column_List"/>
        FROM flow_version
        WHERE flow_code = #{flowCode}
          AND version = #{version}
    </select>

    <select id="selectLatestEffectiveVersion" resultMap="BaseResultMap">
        SELECT <include refid="Base_Column_List"/>
        FROM flow_version
        WHERE flow_code = #{flowCode}
          AND status IN ('PUBLISHED', 'GRAY', 'DRY_RUN')
        ORDER BY FIELD(status, 'GRAY', 'PUBLISHED', 'DRY_RUN'), version DESC
        LIMIT 1
    </select>

    <select id="selectEffectiveVersionsByFlowCode" resultMap="BaseResultMap">
        SELECT <include refid="Base_Column_List"/>
        FROM flow_version
        WHERE flow_code = #{flowCode}
          AND status IN ('PUBLISHED', 'GRAY', 'DRY_RUN')
        ORDER BY version DESC
    </select>
</mapper>
```

- [ ] **Step 6: 增加运行时 Mapper 必需方法**

阶段一运行时至少需要：

```java
public interface FlowInstanceMapper {
    /**
     * 新增流程实例记录。
     *
     * @param flowInstance 流程实例记录
     * @return 影响行数
     */
    int insert(FlowInstance flowInstance);

    /**
     * 根据实例编号更新流程实例状态。
     *
     * @param flowInstance 流程实例状态记录
     * @return 影响行数
     */
    int updateStatusByInstanceId(FlowInstance flowInstance);

    /**
     * 根据实例编号查询流程实例。
     *
     * @param instanceId 实例编号
     * @return 流程实例记录
     */
    FlowInstance selectByInstanceId(String instanceId);
}

public interface FlowNodeInstanceMapper {
    /**
     * 新增节点实例记录。
     *
     * @param flowNodeInstance 节点实例记录
     * @return 影响行数
     */
    int insert(FlowNodeInstance flowNodeInstance);

    /**
     * 根据节点实例编号更新节点状态。
     *
     * @param flowNodeInstance 节点状态记录
     * @return 影响行数
     */
    int updateStatusByNodeInstanceId(FlowNodeInstance flowNodeInstance);
}

public interface FlowNodeInstanceLogMapper {
    /**
     * 新增节点实例日志。
     *
     * @param flowNodeInstanceLog 节点实例日志
     * @return 影响行数
     */
    int insert(FlowNodeInstanceLog flowNodeInstanceLog);
}
```

- [ ] **Step 7: 全仓搜索确认没有 Repository**

Run:

```bash
rg "class .*Repository|interface .*Repository|repository\.repo" textengine-chat-graph
```

Expected: no output。

- [ ] **Step 8: 运行 DAO 测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowVersionMapperTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 9: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao \
        textengine-chat-graph/src/main/resources/cn/caijiajia/textengine/chat/graph/mapper \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/dao
git commit -m "feat(KFYW-0001): 初始化多轮流程引擎DAO映射层"
```

---

## Task 3: 后管最小查询 Service（流程ID + uid）

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowQueryReq.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowQueryResp.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/EffectiveFlowVersionDTO.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/ChatGraphAdminQueryService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ChatGraphAdminQueryServiceImpl.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/service/ChatGraphAdminQueryServiceTest.java`

- [ ] **Step 1: 写失败测试，锁定最小接口行为**

```java
package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryResp;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class ChatGraphAdminQueryServiceTest {

    @Autowired
    private ChatGraphAdminQueryService adminQueryService;

    @Test
    public void should_return_canvas_version_and_all_effective_versions() {
        EffectiveFlowQueryReq req = new EffectiveFlowQueryReq();
        req.setFlowId(1001L);
        req.setUid("U10001");

        EffectiveFlowQueryResp resp = adminQueryService.queryEffectiveFlow(req);

        Assert.assertEquals(Long.valueOf(2001L), resp.getCanvasFlowVersionId());
        Assert.assertEquals("vasRefundFlow", resp.getFlowCode());
        Assert.assertFalse(resp.getEffectiveVersions().isEmpty());
        Assert.assertTrue(resp.getEffectiveVersions().get(0).getCanvasJson().contains("nodes"));
        Assert.assertTrue(resp.getEffectiveVersions().get(0).getYamlContent().contains("nodes"));
    }
}
```

Expected: FAIL with Service missing。

- [ ] **Step 2: 定义查询入参**

```java
package cn.caijiajia.textengine.chat.graph.admin.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 生效流程版本查询入参。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class EffectiveFlowQueryReq {

    /**
     * 流程 ID。
     */
    @NotNull(message = "流程ID不能为空")
    private Long flowId;

    /**
     * 用户 ID。
     */
    @NotBlank(message = "uid不能为空")
    private String uid;
}
```

- [ ] **Step 3: 定义查询出参**

```java
package cn.caijiajia.textengine.chat.graph.admin.dto;

import java.util.List;
import lombok.Data;

/**
 * 生效流程版本查询结果。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class EffectiveFlowQueryResp {

    /**
     * 流程 ID。
     */
    private Long flowId;

    /**
     * 流程编码。
     */
    private String flowCode;

    /**
     * 用户 ID。
     */
    private String uid;

    /**
     * 画布流程版本 ID。
     */
    private Long canvasFlowVersionId;

    /**
     * 全部生效流程版本 ID。
     */
    private List<Long> effectiveFlowVersionIds;

    /**
     * 全部生效流程版本明细。
     */
    private List<EffectiveFlowVersionDTO> effectiveVersions;
}
```

```java
package cn.caijiajia.textengine.chat.graph.admin.dto;

import lombok.Data;

/**
 * 生效流程版本明细。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class EffectiveFlowVersionDTO {

    /**
     * 流程版本 ID。
     */
    private Long flowVersionId;

    /**
     * 版本号。
     */
    private Integer version;

    /**
     * 版本状态。
     */
    private String status;

    /**
     * 删除 position 后的执行 JSON。
     */
    private String canvasJson;

    /**
     * YAML 导出内容。
     */
    private String yamlContent;
}
```

- [ ] **Step 4: 定义 Service 接口**

```java
package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryResp;

/**
 * 多轮对话流程后管查询服务。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface ChatGraphAdminQueryService {

    /**
     * 根据流程 ID 和用户 ID 查询阶段一生效流程配置。
     *
     * @param req 查询请求
     * @return 生效流程配置响应
     */
    EffectiveFlowQueryResp queryEffectiveFlow(EffectiveFlowQueryReq req);
}
```

- [ ] **Step 5: 实现 Service，直接引用 Mapper**

```java
package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.convert.FlowYamlJsonConverter;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowVersionDTO;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 多轮对话流程后管查询服务实现。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class ChatGraphAdminQueryServiceImpl implements ChatGraphAdminQueryService {

    private final FlowMapper flowMapper;
    private final FlowVersionMapper flowVersionMapper;
    private final FlowYamlJsonConverter flowYamlJsonConverter;

    public ChatGraphAdminQueryServiceImpl(FlowMapper flowMapper,
                                              FlowVersionMapper flowVersionMapper,
                                              FlowYamlJsonConverter flowYamlJsonConverter) {
        this.flowMapper = flowMapper;
        this.flowVersionMapper = flowVersionMapper;
        this.flowYamlJsonConverter = flowYamlJsonConverter;
    }

    @Override
    public EffectiveFlowQueryResp queryEffectiveFlow(EffectiveFlowQueryReq req) {
        Flow flow = flowMapper.selectById(req.getFlowId());
        if (flow == null) {
            throw new IllegalArgumentException("流程不存在, flowId=" + req.getFlowId());
        }
        List<FlowVersion> effectiveVersions = flowVersionMapper.selectEffectiveVersionsByFlowCode(flow.getFlowCode());
        if (CollectionUtils.isEmpty(effectiveVersions)) {
            throw new IllegalStateException("流程无生效版本, flowCode=" + flow.getFlowCode());
        }

        EffectiveFlowQueryResp resp = new EffectiveFlowQueryResp();
        resp.setFlowId(req.getFlowId());
        resp.setFlowCode(flow.getFlowCode());
        resp.setUid(req.getUid());
        resp.setCanvasFlowVersionId(effectiveVersions.get(0).getId());
        resp.setEffectiveFlowVersionIds(effectiveVersions.stream().map(FlowVersion::getId).collect(Collectors.toList()));
        resp.setEffectiveVersions(effectiveVersions.stream().map(this::toDTO).collect(Collectors.toList()));
        return resp;
    }

    private EffectiveFlowVersionDTO toDTO(FlowVersion flowVersion) {
        EffectiveFlowVersionDTO dto = new EffectiveFlowVersionDTO();
        dto.setFlowVersionId(flowVersion.getId());
        dto.setVersion(flowVersion.getVersion());
        dto.setStatus(flowVersion.getStatus());
        dto.setCanvasJson(flowVersion.getConfigContent());
        dto.setYamlContent(flowYamlJsonConverter.jsonToYaml(flowVersion.getConfigContent()));
        return dto;
    }
}
```

- [ ] **Step 6: 执行测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=ChatGraphAdminQueryServiceTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 7: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin
git commit -m "feat(KFYW-0001): 增加多轮流程最小后管查询服务"
```

---

## Task 4: 管理端 JSON/YAML 双向转换

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasFlowJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasNodeJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/CanvasEdgeJson.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowYamlJsonConverter.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowCanvasJsonValidator.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/convert/FlowYamlJsonConverterTest.java`

- [ ] **Step 1: 写失败测试，验证往返语义等价**

```java
package cn.caijiajia.textengine.chat.graph.admin.convert;

import org.junit.Assert;
import org.junit.Test;

public class FlowYamlJsonConverterTest {

    private final FlowYamlJsonConverter converter = new FlowYamlJsonConverter(new FlowCanvasJsonValidator());

    @Test
    public void should_convert_json_to_yaml_and_back() {
        String yaml = converter.jsonToYaml(TestCanvasJson.MIN_FLOW_JSON);
        String json = converter.yamlToJson(yaml);

        CanvasFlowJson flowJson = converter.parseJson(json);
        Assert.assertEquals("n_start", flowJson.getStartNodeId());
        Assert.assertEquals(3, flowJson.getNodes().size());
        Assert.assertEquals(2, flowJson.getEdges().size());
    }
}
```

- [ ] **Step 2: 定义 Canvas JSON DTO**

```java
package cn.caijiajia.textengine.chat.graph.admin.convert;

import java.util.List;
import lombok.Data;

/**
 * 画布流程 JSON，参考 IVR raw_info 的 nodes + edges 分离结构。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class CanvasFlowJson {

    /**
     * Schema 版本号。
     */
    private String schemaVersion;

    /**
     * 流程编码。
     */
    private String flowCode;

    /**
     * 流程名称。
     */
    private String flowName;

    /**
     * 开始节点 ID。
     */
    private String startNodeId;

    /**
     * 节点列表。
     */
    private List<CanvasNodeJson> nodes;

    /**
     * 边列表。
     */
    private List<CanvasEdgeJson> edges;
}
```

`CanvasNodeJson` 在前端入参中可以包含：`id`、`type`、`name`、`position`、`config`；保存到 `flow_version.config_content` 前必须删除 `position`，入库执行 JSON 只保留：`id`、`type`、`name`、`config`。

`CanvasEdgeJson` 必须包含：`id`、`source`、`target`、`type`、`label`、`condition`、`userSay`。

- [ ] **Step 3: 实现 JSON 校验器**

```java
package cn.caijiajia.textengine.chat.graph.admin.convert;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 画布 JSON 静态校验器。
 *
 * @author AI
 * @date 2026-05-07
 */
public class FlowCanvasJsonValidator {

    /**
     * 校验画布 JSON 的静态结构。
     *
     * @param flowJson 画布流程 JSON
     * @throws IllegalArgumentException 画布 JSON 非法时抛出
     */
    public void validate(CanvasFlowJson flowJson) {
        if (flowJson == null) {
            throw new IllegalArgumentException("流程JSON不能为空");
        }
        if (!StringUtils.hasText(flowJson.getStartNodeId())) {
            throw new IllegalArgumentException("startNodeId不能为空");
        }
        if (CollectionUtils.isEmpty(flowJson.getNodes())) {
            throw new IllegalArgumentException("nodes不能为空");
        }
        Set<String> nodeIds = new HashSet<>();
        for (CanvasNodeJson node : flowJson.getNodes()) {
            if (!StringUtils.hasText(node.getId())) {
                throw new IllegalArgumentException("node.id不能为空");
            }
            if (!nodeIds.add(node.getId())) {
                throw new IllegalArgumentException("node.id重复, nodeId=" + node.getId());
            }
        }
        if (!nodeIds.contains(flowJson.getStartNodeId())) {
            throw new IllegalArgumentException("startNodeId不存在, startNodeId=" + flowJson.getStartNodeId());
        }
        Set<String> invalidTargets = flowJson.getEdges().stream()
                .filter(edge -> !nodeIds.contains(edge.getSource()) || !nodeIds.contains(edge.getTarget()))
                .map(CanvasEdgeJson::getId)
                .collect(Collectors.toSet());
        if (!invalidTargets.isEmpty()) {
            throw new IllegalArgumentException("edge引用不存在节点, edgeIds=" + invalidTargets);
        }
    }
}
```

- [ ] **Step 4: 实现转换器**

```java
package cn.caijiajia.textengine.chat.graph.admin.convert;

import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;

/**
 * 流程 JSON/YAML 转换器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowYamlJsonConverter {

    /**
     * 画布 JSON 校验器。
     */
    private final FlowCanvasJsonValidator validator;

    /**
     * 创建流程 JSON/YAML 转换器。
     *
     * @param validator 画布 JSON 校验器
     */
    public FlowYamlJsonConverter(FlowCanvasJsonValidator validator) {
        this.validator = validator;
    }

    /**
     * 解析并校验画布 JSON。
     *
     * @param jsonContent 画布 JSON 内容
     * @return 画布流程 JSON 对象
     */
    public CanvasFlowJson parseJson(String jsonContent) {
        CanvasFlowJson flowJson = JSON.parseObject(jsonContent, CanvasFlowJson.class);
        validator.validate(flowJson);
        return flowJson;
    }

    /**
     * 将画布 JSON 转换为 YAML。
     *
     * @param jsonContent 画布 JSON 内容
     * @return YAML 内容
     */
    public String jsonToYaml(String jsonContent) {
        CanvasFlowJson flowJson = parseJson(jsonContent);
        Map<String, Object> yamlModel = JSON.parseObject(JSON.toJSONString(flowJson));
        return new Yaml().dump(yamlModel);
    }

    /**
     * 将 YAML 转换为画布 JSON。
     *
     * @param yamlContent YAML 内容
     * @return 画布 JSON 内容
     */
    public String yamlToJson(String yamlContent) {
        Object yamlModel = new Yaml().load(yamlContent);
        String jsonContent = JSON.toJSONString(yamlModel);
        parseJson(jsonContent);
        return jsonContent;
    }
}
```

- [ ] **Step 5: 增加保存前 JSON 清洗器**

`FlowCanvasJsonSanitizer` 只服务后管入库，不服务引擎执行。它的职责是删除 `nodes[].position`，保证 `flow_version.config_content` 不保存画布坐标。

```java
package cn.caijiajia.textengine.chat.graph.admin.convert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

/**
 * 画布 JSON 入库清洗器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowCanvasJsonSanitizer {

    /**
     * 删除节点坐标并返回可入库执行 JSON。
     *
     * @param canvasJson 前端提交的画布 JSON
     * @return 已删除 position 的执行 JSON
     */
    public String sanitizeForStorage(String canvasJson) {
        JSONObject root = JSON.parseObject(canvasJson);
        JSONArray nodes = root.getJSONArray("nodes");
        if (nodes != null) {
            for (int i = 0; i < nodes.size(); i++) {
                JSONObject node = nodes.getJSONObject(i);
                node.remove("position");
            }
        }
        return root.toJSONString();
    }
}
```

- [ ] **Step 6: 执行转换测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowYamlJsonConverterTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 7: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/convert \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/convert
git commit -m "feat(KFYW-0001): 增加流程JSON与YAML转换能力"
```

---

## Task 5: 引擎 JSON 编译与内存缓存

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledFlowDefinition.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledNode.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CompiledEdge.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompiler.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowDefinitionCache.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/compile/CanvasFlowCompilerTest.java`

- [ ] **Step 1: 写失败测试，验证编译索引**

```java
package cn.caijiajia.textengine.chat.graph.engine.compile;

import cn.caijiajia.textengine.chat.graph.admin.convert.FlowCanvasJsonValidator;
import org.junit.Assert;
import org.junit.Test;

public class CanvasFlowCompilerTest {

    private final FlowCanvasJsonValidator validator = new FlowCanvasJsonValidator();
    private final CanvasFlowCompiler compiler = new CanvasFlowCompiler(validator);

    @Test
    public void should_compile_canvas_json_to_execution_indexes() {
        CompiledFlowDefinition definition = compiler.compile(2001L, TestCanvasJson.MIN_FLOW_JSON);

        Assert.assertEquals(Long.valueOf(2001L), definition.getFlowVersionId());
        Assert.assertEquals("n_start", definition.getStartNodeId());
        Assert.assertNotNull(definition.getNodeIndex().get("n_reply_welcome"));
        Assert.assertEquals(1, definition.getOutgoingEdgeIndex().get("n_start").size());
    }
}
```

- [ ] **Step 2: 定义编译后模型**

```java
package cn.caijiajia.textengine.chat.graph.engine.compile;

import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 编译后的流程定义，用于运行期快速执行。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class CompiledFlowDefinition {

    /**
     * 流程版本 ID。
     */
    private Long flowVersionId;

    /**
     * 流程编码。
     */
    private String flowCode;

    /**
     * 流程名称。
     */
    private String flowName;

    /**
     * 版本号。
     */
    private Integer version;

    /**
     * 开始节点 ID。
     */
    private String startNodeId;

    /**
     * 节点索引，key 为节点 ID。
     */
    private Map<String, CompiledNode> nodeIndex;

    /**
     * 出边索引，key 为来源节点 ID。
     */
    private Map<String, List<CompiledEdge>> outgoingEdgeIndex;

    /**
     * 根据节点 ID 获取编译后节点。
     *
     * @param nodeId 节点 ID
     * @return 编译后节点
     */
    public CompiledNode getNode(String nodeId) {
        return nodeIndex.get(nodeId);
    }

    /**
     * 根据节点 ID 获取出边列表。
     *
     * @param nodeId 节点 ID
     * @return 出边列表
     */
    public List<CompiledEdge> getOutgoingEdges(String nodeId) {
        return outgoingEdgeIndex.get(nodeId);
    }
}
```

- [ ] **Step 3: 实现编译器核心逻辑**

```java
package cn.caijiajia.textengine.chat.graph.engine.compile;

import cn.caijiajia.textengine.chat.graph.admin.convert.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.admin.convert.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.admin.convert.CanvasNodeJson;
import cn.caijiajia.textengine.chat.graph.admin.convert.FlowCanvasJsonValidator;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 画布 JSON 编译器。
 * <p>
 * 只依赖 FlowCanvasJsonValidator 和 CanvasFlowJson，不依赖 FlowYamlJsonConverter。
 * YAML 转换是管理端职责，编译器只消费 JSON。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class CanvasFlowCompiler {

    private final FlowCanvasJsonValidator flowCanvasJsonValidator;

    public CanvasFlowCompiler(FlowCanvasJsonValidator flowCanvasJsonValidator) {
        this.flowCanvasJsonValidator = flowCanvasJsonValidator;
    }

    /**
     * 将画布 JSON 字符串编译为执行结构。
     *
     * @param flowVersionId 流程版本 ID
     * @param canvasJson    画布 JSON 字符串
     * @return 编译后的流程定义
     */
    public CompiledFlowDefinition compile(Long flowVersionId, String canvasJson) {
        CanvasFlowJson flowJson = JSON.parseObject(canvasJson, CanvasFlowJson.class);
        flowCanvasJsonValidator.validate(flowJson);

        Map<String, CompiledNode> nodeIndex = flowJson.getNodes().stream()
                .map(this::compileNode)
                .collect(Collectors.toMap(CompiledNode::getNodeId, Function.identity()));
        Map<String, List<CompiledEdge>> outgoingEdgeIndex = flowJson.getEdges().stream()
                .map(this::compileEdge)
                .collect(Collectors.groupingBy(CompiledEdge::getSourceNodeId));
        validateStartEdge(flowJson.getStartNodeId(), outgoingEdgeIndex);

        CompiledFlowDefinition definition = new CompiledFlowDefinition();
        definition.setFlowVersionId(flowVersionId);
        definition.setFlowCode(flowJson.getFlowCode());
        definition.setFlowName(flowJson.getFlowName());
        definition.setStartNodeId(flowJson.getStartNodeId());
        definition.setNodeIndex(nodeIndex);
        definition.setOutgoingEdgeIndex(outgoingEdgeIndex);
        return definition;
    }

    private CompiledNode compileNode(CanvasNodeJson nodeJson) {
        CompiledNode node = new CompiledNode();
        node.setNodeId(nodeJson.getId());
        node.setNodeType(nodeJson.getType());
        node.setNodeName(nodeJson.getName());
        node.setConfig(nodeJson.getConfig());
        return node;
    }

    private CompiledEdge compileEdge(CanvasEdgeJson edgeJson) {
        CompiledEdge edge = new CompiledEdge();
        edge.setEdgeId(edgeJson.getId());
        edge.setSourceNodeId(edgeJson.getSource());
        edge.setTargetNodeId(edgeJson.getTarget());
        edge.setEdgeType(edgeJson.getType());
        edge.setLabel(edgeJson.getLabel());
        edge.setCondition(edgeJson.getCondition());
        edge.setUserSay(edgeJson.getUserSay());
        return edge;
    }

    private void validateStartEdge(String startNodeId, Map<String, List<CompiledEdge>> outgoingEdgeIndex) {
        List<CompiledEdge> startEdges = outgoingEdgeIndex.get(startNodeId);
        if (startEdges == null || startEdges.size() != 1) {
            throw new IllegalArgumentException("start节点必须有且仅有一条出边, startNodeId=" + startNodeId);
        }
    }
}
```

- [ ] **Step 4: 实现流程定义缓存（吸收加载器职责）**

`FlowDefinitionCache` 直接依赖 `ChatGraphAdminQueryService` 和 `CanvasFlowCompiler`，不再需要独立的 `FlowDefinitionLoader` 类。对外暴露 `getOrLoadEffectiveDefinition(flowId, uid, flowVersionId)` 方法。

```java
package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.dto.EffectiveFlowVersionDTO;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.engine.compile.CanvasFlowCompiler;
import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledFlowDefinition;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 流程定义内存缓存，同时承担加载职责。
 * <p>
 * 直接依赖 ChatGraphAdminQueryService 查询生效版本，依赖 CanvasFlowCompiler 编译 JSON。
 * FlowExecutionEngine 只通过本类获取流程定义，不直接访问后管服务。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowDefinitionCache {

    private final ChatGraphAdminQueryService adminQueryService;
    private final CanvasFlowCompiler canvasFlowCompiler;
    private final Map<Long, CompiledFlowDefinition> compiledDefinitionCache = new ConcurrentHashMap<>();

    public FlowDefinitionCache(ChatGraphAdminQueryService adminQueryService,
                               CanvasFlowCompiler canvasFlowCompiler) {
        this.adminQueryService = adminQueryService;
        this.canvasFlowCompiler = canvasFlowCompiler;
    }

    /**
     * 获取或加载生效的流程定义。
     * <p>
     * 如果指定了 flowVersionId 且缓存命中，直接返回缓存；
     * 否则查询后管接口获取生效版本，编译并缓存，返回编译后定义。
     *
     * @param flowId        流程 ID
     * @param uid           用户 ID（灰度/AB 场景用）
     * @param flowVersionId 指定版本 ID（可为 null，由后管决定生效版本）
     * @return 编译后的流程定义
     */
    public CompiledFlowDefinition getOrLoadEffectiveDefinition(Long flowId, String uid, Long flowVersionId) {
        if (flowVersionId != null) {
            CompiledFlowDefinition cached = compiledDefinitionCache.get(flowVersionId);
            if (cached != null) {
                return cached;
            }
        }

        EffectiveFlowQueryReq req = new EffectiveFlowQueryReq();
        req.setFlowId(flowId);
        req.setUid(uid);
        req.setFlowVersionId(flowVersionId);
        EffectiveFlowQueryResp resp = adminQueryService.queryEffectiveFlow(req);

        CompiledFlowDefinition result = null;
        for (EffectiveFlowVersionDTO versionDTO : resp.getEffectiveVersions()) {
            CompiledFlowDefinition definition = canvasFlowCompiler.compile(
                    versionDTO.getFlowVersionId(), versionDTO.getCanvasJson());
            compiledDefinitionCache.put(versionDTO.getFlowVersionId(), definition);
            if (versionDTO.getFlowVersionId().equals(resp.getCanvasFlowVersionId())) {
                result = definition;
            }
        }
        return result;
    }

    /**
     * 根据版本 ID 获取已编译定义（仅读缓存，不触发加载）。
     *
     * @param flowVersionId 流程版本 ID
     * @return 编译后定义，未命中返回 null
     */
    public CompiledFlowDefinition getCompiledDefinition(Long flowVersionId) {
        return compiledDefinitionCache.get(flowVersionId);
    }
}
```

- [ ] **Step 5: 执行编译缓存测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=CanvasFlowCompilerTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 6: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/compile \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowDefinitionCache.java \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/compile
git commit -m "feat(KFYW-0001): 增加流程JSON编译与内存缓存（FlowDefinitionCache吸收加载职责）"
```

---

## Task 6: 引擎执行编排与流程状态记录

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecutionEngine.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecutionContext.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecuteCommand.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecuteResult.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/ExecutionPointer.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core/EdgeRouter.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowExecutionStateCache.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowInstanceRecordService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowMessageRecordService.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/core/FlowExecutionEngineTest.java`

- [ ] **Step 1: 写失败测试，验证流程实例状态**

```java
package cn.caijiajia.textengine.chat.graph.engine.core;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FlowExecutionEngineTest {

    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    @Test
    public void should_execute_flow_and_record_instance_status() {
        FlowExecuteCommand command = new FlowExecuteCommand();
        command.setFlowId(1001L);
        command.setUid("U10001");
        command.setSessionId("S10001");
        command.setUserInput("你好");

        FlowExecuteResult result = flowExecutionEngine.execute(command);

        Assert.assertEquals("COMPLETED", result.getFinishReason());
        Assert.assertNotNull(result.getInstanceId());
        Assert.assertEquals("您好，请问需要咨询什么问题？", result.getReplyText());
    }
}
```

- [ ] **Step 2: 定义执行命令与结果**

```java
import lombok.Data;

/**
 * 流程执行命令。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class FlowExecuteCommand {

    /**
     * 流程 ID。
     */
    private Long flowId;

    /**
     * 指定流程版本 ID。
     */
    private Long flowVersionId;

    /**
     * 用户 ID。
     */
    private String uid;

    /**
     * 会话 ID。
     */
    private String sessionId;

    /**
     * 用户输入文本。
     */
    private String userInput;

    /**
     * 实例类型。
     */
    private String instanceType;

    /**
     * 外部透传参数。
     */
    private Map<String, Object> vendorParams;
}

/**
 * 流程执行结果。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class FlowExecuteResult {

    /**
     * 流程实例 ID。
     */
    private String instanceId;

    /**
     * 流程版本 ID。
     */
    private Long flowVersionId;

    /**
     * 结束原因。
     */
    private String finishReason;

    /**
     * 回复文本。
     */
    private String replyText;

    /**
     * 是否等待用户输入。
     */
    private boolean waitingInput;
}
```

- [ ] **Step 3: 实现 Redis 运行态缓存**

```java
package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.redis.commands.RedisCommands;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 流程执行运行态 Redis 缓存。
 * <p>
 * 引擎执行期间的实例状态、节点实例状态、变量均优先写入 Redis，
 * 异步写入数据库由 FlowExecutionAsyncWriteService 处理。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowExecutionStateCache {

    private static final String INSTANCE_KEY_PREFIX = "chat:flow:instance:";
    private static final String NODE_INSTANCE_KEY_PREFIX = "chat:flow:node_instance:";
    private static final String VARIABLE_KEY_PREFIX = "chat:flow:variable:";
    private static final long DEFAULT_TTL_SECONDS = 30 * 60;

    private final RedisCommands redisCommands;

    public FlowExecutionStateCache(RedisCommands redisCommands) {
        this.redisCommands = redisCommands;
    }

    /**
     * 保存流程实例状态到 Redis。
     */
    public void saveInstanceState(String instanceId, Map<String, String> stateMap) {
        String key = INSTANCE_KEY_PREFIX + instanceId;
        redisCommands.hmset(key, stateMap);
        redisCommands.expire(key, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 获取流程实例状态。
     */
    public Map<String, String> getInstanceState(String instanceId) {
        return redisCommands.hgetAll(INSTANCE_KEY_PREFIX + instanceId);
    }

    /**
     * 保存节点实例状态到 Redis。
     */
    public void saveNodeInstanceState(String nodeInstanceId, Map<String, String> stateMap) {
        String key = NODE_INSTANCE_KEY_PREFIX + nodeInstanceId;
        redisCommands.hmset(key, stateMap);
        redisCommands.expire(key, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 获取节点实例状态。
     */
    public Map<String, String> getNodeInstanceState(String nodeInstanceId) {
        return redisCommands.hgetAll(NODE_INSTANCE_KEY_PREFIX + nodeInstanceId);
    }

    /**
     * 保存变量到 Redis。
     */
    public void saveVariables(String instanceId, Map<String, String> variables) {
        String key = VARIABLE_KEY_PREFIX + instanceId;
        redisCommands.hmset(key, variables);
        redisCommands.expire(key, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 获取变量。
     */
    public Map<String, String> getVariables(String instanceId) {
        return redisCommands.hgetAll(VARIABLE_KEY_PREFIX + instanceId);
    }

    /**
     * 续期所有相关 Key。
     */
    public void renewTtl(String instanceId) {
        redisCommands.expire(INSTANCE_KEY_PREFIX + instanceId, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
        redisCommands.expire(VARIABLE_KEY_PREFIX + instanceId, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
    }
}
```

- [ ] **Step 4: 实现流程实例记录服务（Redis 主 + 异步写库）**

```java
package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.engine.cache.FlowExecutionStateCache;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledFlowDefinition;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 流程实例状态记录服务。
 * <p>
 * 运行态数据优先写入 Redis（FlowExecutionStateCache），
 * 通过 FlowExecutionAsyncWriteService 异步落库。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowInstanceRecordService {

    private final FlowExecutionStateCache executionStateCache;
    private final FlowExecutionAsyncWriteService asyncWriteService;

    public FlowInstanceRecordService(FlowExecutionStateCache executionStateCache,
                                     FlowExecutionAsyncWriteService asyncWriteService) {
        this.executionStateCache = executionStateCache;
        this.asyncWriteService = asyncWriteService;
    }

    /**
     * 创建执行中实例，写入 Redis 并异步写库。
     */
    public String createExecutingInstance(FlowExecuteCommand command, CompiledFlowDefinition definition) {
        String instanceId = UUID.randomUUID().toString().replace("-", "");
        Map<String, String> state = new HashMap<>();
        state.put("instanceId", instanceId);
        state.put("sessionId", command.getSessionId());
        state.put("flowCode", definition.getFlowCode());
        state.put("flowName", definition.getFlowName());
        state.put("uid", command.getUid());
        state.put("instanceStatus", "EXECUTING");
        state.put("startTime", String.valueOf(System.currentTimeMillis()));
        state.put("instanceType", command.getInstanceType() == null ? "PROD" : command.getInstanceType());
        executionStateCache.saveInstanceState(instanceId, state);
        asyncWriteService.asyncInsertFlowInstance(state);
        return instanceId;
    }

    /**
     * 更新当前节点指针（多轮节点恢复用）。
     */
    public void updateCurrentNodeInstanceId(String instanceId, String nodeInstanceId) {
        Map<String, String> update = new HashMap<>();
        update.put("currentNodeInstanceId", nodeInstanceId);
        executionStateCache.saveInstanceState(instanceId, update);
    }

    /**
     * 标记实例结束。
     */
    public void markEnded(String instanceId, String endReason) {
        Map<String, String> update = new HashMap<>();
        update.put("instanceStatus", "ENDED");
        update.put("endReason", endReason);
        update.put("endTime", String.valueOf(System.currentTimeMillis()));
        executionStateCache.saveInstanceState(instanceId, update);
        asyncWriteService.asyncUpdateFlowInstanceStatus(instanceId, "ENDED", endReason);
    }
}
```

- [ ] **Step 5: 实现消息同步记录服务**

```java
package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.dao.mapper.ChatFlowMessageMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 流程消息同步记录服务。
 * <p>
 * flow_message 在引擎内同步写入数据库，保证同一会话内查询一致。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowMessageRecordService {

    private final FlowMessageMapper flowMessageMapper;

    public FlowMessageRecordService(FlowMessageMapper flowMessageMapper) {
        this.flowMessageMapper = flowMessageMapper;
    }

    /**
     * 同步记录用户消息。
     */
    public void recordUserMessage(String instanceId, String sessionId, String nodeInstanceId,
                                  String uid, String content) {
        FlowMessage message = new FlowMessage();
        message.setInstanceId(instanceId);
        message.setSessionId(sessionId);
        message.setNodeInstanceId(nodeInstanceId);
        message.setRole("user");
        message.setContent(content);
        message.setUid(uid);
        message.setCreatedAt(new Date());
        flowMessageMapper.insert(message);
    }

    /**
     * 同步记录机器人回复消息。
     */
    public void recordBotMessage(String instanceId, String sessionId, String nodeInstanceId,
                                 String content) {
        FlowMessage message = new FlowMessage();
        message.setInstanceId(instanceId);
        message.setSessionId(sessionId);
        message.setNodeInstanceId(nodeInstanceId);
        message.setRole("assistant");
        message.setContent(content);
        message.setCreatedAt(new Date());
        flowMessageMapper.insert(message);
    }
}
```

- [ ] **Step 6: 实现执行主循环**

```java
package cn.caijiajia.textengine.chat.graph.engine.core;

import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowExecutionStateCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.node.FlowNodeExecutorRegistry;
import cn.caijiajia.textengine.chat.graph.engine.node.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.record.FlowInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.record.FlowMessageRecordService;
import org.springframework.stereotype.Service;

/**
 * 多轮对话流程执行引擎。
 * <p>
 * 只依赖 FlowDefinitionCache 获取流程定义，不直接访问后管服务。
 * 通过 FlowNodeExecutorRegistry 门面执行节点。
 * 节点返回 WAITING_INPUT 时保存指针到 Redis 并返回，不调用 EdgeRouter。
 * EdgeRouter 仅在节点终态（COMPLETED/FINISHED/TRANSFER/ESCALATE/FAIL）时调用。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowExecutionEngine {

    private final FlowDefinitionCache flowDefinitionCache;
    private final FlowExecutionStateCache executionStateCache;
    private final FlowNodeExecutorRegistry executorRegistry;
    private final FlowInstanceRecordService instanceRecordService;
    private final FlowMessageRecordService messageRecordService;
    private final EdgeRouter edgeRouter;

    public FlowExecutionEngine(FlowDefinitionCache flowDefinitionCache,
                               FlowExecutionStateCache executionStateCache,
                               FlowNodeExecutorRegistry executorRegistry,
                               FlowInstanceRecordService instanceRecordService,
                               FlowMessageRecordService messageRecordService,
                               EdgeRouter edgeRouter) {
        this.flowDefinitionCache = flowDefinitionCache;
        this.executionStateCache = executionStateCache;
        this.executorRegistry = executorRegistry;
        this.instanceRecordService = instanceRecordService;
        this.messageRecordService = messageRecordService;
        this.edgeRouter = edgeRouter;
    }

    /**
     * 执行流程。
     * <p>
     * 1. 通过 FlowDefinitionCache.getOrLoadEffectiveDefinition() 获取编译后定义
     * 2. 创建实例（写 Redis + 异步写库）
     * 3. 同步写入用户消息到 flow_message
     * 4. 主循环：executorRegistry.execute(context, node) → 判断节点结果
     *    - WAITING_INPUT：保存指针到 Redis，返回等待用户输入
     *    - 终态：调用 edgeRouter.next() 决定下一跳
     * 5. 结束时标记实例完成
     */
    public FlowExecuteResult execute(FlowExecuteCommand command) {
        CompiledFlowDefinition definition = flowDefinitionCache.getOrLoadEffectiveDefinition(
                command.getFlowId(), command.getUid(), command.getFlowVersionId());
        String instanceId = instanceRecordService.createExecutingInstance(command, definition);

        // 同步记录用户消息
        messageRecordService.recordUserMessage(instanceId, command.getSessionId(),
                null, command.getUid(), command.getUserInput());

        FlowExecutionContext context = FlowExecutionContext.create(command, definition, instanceId);
        ExecutionPointer pointer = ExecutionPointer.start(definition.getStartNodeId());

        // 续期 Redis TTL
        executionStateCache.renewTtl(instanceId);

        while (!pointer.isFinished()) {
            NodeExecuteResult nodeResult = executorRegistry.execute(
                    context, definition.getNode(pointer.getCurrentNodeId()));

            // 多轮节点处理：WAITING_INPUT 时保存指针，不经过 EdgeRouter
            if (nodeResult.isWaitingInput()) {
                instanceRecordService.updateCurrentNodeInstanceId(instanceId, nodeResult.getNodeInstanceId());
                // 同步记录机器人回复
                if (nodeResult.getReplyText() != null) {
                    messageRecordService.recordBotMessage(instanceId, command.getSessionId(),
                            nodeResult.getNodeInstanceId(), nodeResult.getReplyText());
                }
                return context.toWaitingResult(nodeResult);
            }

            // 同步记录机器人回复
            if (nodeResult.getReplyText() != null) {
                messageRecordService.recordBotMessage(instanceId, command.getSessionId(),
                        nodeResult.getNodeInstanceId(), nodeResult.getReplyText());
            }

            // 终态节点：通过 EdgeRouter 决定下一跳
            pointer = edgeRouter.next(definition, pointer, nodeResult);
        }

        instanceRecordService.markEnded(instanceId, context.getFinishReason());
        return context.toResult();
    }
}
```

- [ ] **Step 7: 执行引擎编排测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowExecutionEngineTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 8: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/core \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/cache/FlowExecutionStateCache.java \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowInstanceRecordService.java \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowMessageRecordService.java \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/core
git commit -m "feat(KFYW-0001): 实现多轮流程执行编排、Redis运行态缓存与消息同步记录"
```

---

## Task 7: 节点执行基类、各节点实现与节点状态记录

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/*.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowNodeInstanceRecordService.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/FlowNodeExecutorRegistryTest.java`

- [ ] **Step 1: 写失败测试，验证 Registry 门面能正确路由和执行**

```java
package cn.caijiajia.textengine.chat.graph.engine.node;

import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionContext;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FlowNodeExecutorRegistryTest {

    @Autowired
    private FlowNodeExecutorRegistry registry;

    @Test
    public void should_execute_via_facade_for_all_node_types() {
        // 验证所有节点类型都已注册
        String[] nodeTypes = {"start", "judgement", "reply", "callApi", "fillSlot",
                "subFlow", "return", "transferToHuman", "escalate"};
        for (String nodeType : nodeTypes) {
            Assert.assertNotNull("节点类型未注册: " + nodeType, registry.getExecutor(nodeType));
        }
    }

    @Test
    public void should_execute_start_node_via_facade() {
        CompiledNode startNode = new CompiledNode();
        startNode.setNodeId("n_start");
        startNode.setNodeType("start");
        startNode.setNodeName("开始");

        FlowExecutionContext context = FlowExecutionContext.createForTest();
        NodeExecuteResult result = registry.execute(context, startNode);

        Assert.assertEquals("start", result.getNodeType());
        Assert.assertFalse(result.isWaitingInput());
    }
}
```

- [ ] **Step 2: 定义节点执行接口与结果**

```java
package cn.caijiajia.textengine.chat.graph.engine.node;

import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionContext;

/**
 * 节点执行器接口。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface FlowNodeExecutor {

    String nodeType();

    NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node);
}
```

```java
public class NodeExecuteResult {
    private String nodeId;
    private String nodeType;
    private String nodeStatus;
    private String replyText;
    private String finishReason;
    private boolean finished;
    private boolean waitingInput;
    private String edgeLabel;
}
```

- [ ] **Step 3: 实现抽象基类，统一节点状态记录**

```java
package cn.caijiajia.textengine.chat.graph.engine.node;

import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.record.FlowNodeInstanceRecordService;

/**
 * 节点执行器抽象基类，统一处理节点实例状态记录。
 *
 * @author AI
 * @date 2026-05-07
 */
public abstract class AbstractFlowNodeExecutor implements FlowNodeExecutor {

    private final FlowNodeInstanceRecordService nodeInstanceRecordService;

    protected AbstractFlowNodeExecutor(FlowNodeInstanceRecordService nodeInstanceRecordService) {
        this.nodeInstanceRecordService = nodeInstanceRecordService;
    }

    @Override
    public NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node) {
        String nodeInstanceId = nodeInstanceRecordService.enterNode(context, node);
        try {
            NodeExecuteResult result = doExecute(context, node);
            nodeInstanceRecordService.exitNode(nodeInstanceId, result);
            return result;
        } catch (RuntimeException ex) {
            nodeInstanceRecordService.failNode(nodeInstanceId, ex);
            throw ex;
        }
    }

    protected abstract NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node);
}
```

- [ ] **Step 4: 实现节点状态记录服务（Redis 主 + 异步写库）**

`flow_node_instance.node_status` 必须按节点阶段写入：

```text
start              -> COMPLETED
judgement          -> COMPLETED / FAILED
reply              -> RENDERING_REPLY -> WAITING_INPUT 或 COMPLETED
callApi            -> COLLECTING -> CALLING_SERVICE -> COMPLETED / WAITING_INPUT / FAILED
fillSlot           -> COLLECTING -> COMPLETED / WAITING_INPUT / FAILED
subFlow            -> COMPLETED / FAILED
return             -> COMPLETED
transferToHuman    -> COMPLETED
escalate           -> COMPLETED
```

```java
package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.engine.cache.FlowExecutionStateCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.node.NodeExecuteResult;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 节点实例状态记录服务。
 * <p>
 * 运行态数据优先写入 Redis（FlowExecutionStateCache），
 * 通过 FlowExecutionAsyncWriteService 异步落库。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowNodeInstanceRecordService {

    private final FlowExecutionStateCache executionStateCache;
    private final FlowExecutionAsyncWriteService asyncWriteService;

    public FlowNodeInstanceRecordService(FlowExecutionStateCache executionStateCache,
                                         FlowExecutionAsyncWriteService asyncWriteService) {
        this.executionStateCache = executionStateCache;
        this.asyncWriteService = asyncWriteService;
    }

    /**
     * 进入节点，写入 Redis 并异步写库。
     */
    public String enterNode(FlowExecutionContext context, CompiledNode node) {
        String nodeInstanceId = UUID.randomUUID().toString().replace("-", "");
        Map<String, String> state = new HashMap<>();
        state.put("nodeInstanceId", nodeInstanceId);
        state.put("instanceId", context.getInstanceId());
        state.put("nodeCode", node.getNodeId());
        state.put("nodeName", node.getNodeName());
        state.put("nodeType", node.getNodeType());
        state.put("nodeStatus", "EXECUTING");
        state.put("enterTime", String.valueOf(System.currentTimeMillis()));
        executionStateCache.saveNodeInstanceState(nodeInstanceId, state);
        asyncWriteService.asyncInsertFlowNodeInstance(state);
        return nodeInstanceId;
    }

    /**
     * 退出节点，更新 Redis 并异步更新库。
     */
    public void exitNode(String nodeInstanceId, NodeExecuteResult result) {
        Map<String, String> update = new HashMap<>();
        update.put("nodeStatus", result.getNodeStatus());
        update.put("exitTime", String.valueOf(System.currentTimeMillis()));
        executionStateCache.saveNodeInstanceState(nodeInstanceId, update);
        asyncWriteService.asyncUpdateFlowNodeInstanceStatus(nodeInstanceId, result.getNodeStatus());
    }

    /**
     * 节点执行失败。
     */
    public void failNode(String nodeInstanceId, RuntimeException ex) {
        Map<String, String> update = new HashMap<>();
        update.put("nodeStatus", "FAILED");
        update.put("exitTime", String.valueOf(System.currentTimeMillis()));
        executionStateCache.saveNodeInstanceState(nodeInstanceId, update);
        asyncWriteService.asyncUpdateFlowNodeInstanceStatus(nodeInstanceId, "FAILED");
    }
}
```

- [ ] **Step 5: 每种节点一个实现类**

阶段一每个实现类都必须存在，即使复杂能力先做最小行为：

```java
@Component
public class StartNodeExecutor extends AbstractFlowNodeExecutor {

    public StartNodeExecutor(FlowNodeInstanceRecordService recordService) {
        super(recordService);
    }

    @Override
    public String nodeType() {
        return "start";
    }

    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        return NodeExecuteResult.completed(node.getNodeId(), node.getNodeType());
    }
}
```

```java
@Component
public class ReplyNodeExecutor extends AbstractFlowNodeExecutor {

    public ReplyNodeExecutor(FlowNodeInstanceRecordService recordService) {
        super(recordService);
    }

    @Override
    public String nodeType() {
        return "reply";
    }

    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        String replyText = String.valueOf(node.getConfig().get("replyText"));
        context.appendReply(replyText);
        return NodeExecuteResult.completedWithReply(node.getNodeId(), node.getNodeType(), replyText);
    }
}
```

```java
@Component
public class ReturnNodeExecutor extends AbstractFlowNodeExecutor {

    public ReturnNodeExecutor(FlowNodeInstanceRecordService recordService) {
        super(recordService);
    }

    @Override
    public String nodeType() {
        return "return";
    }

    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        String finishReason = String.valueOf(node.getConfig().getOrDefault("finishReason", "COMPLETED"));
        context.finish(finishReason);
        return NodeExecuteResult.finished(node.getNodeId(), node.getNodeType(), finishReason);
    }
}
```

其余节点阶段一最小实现：

```text
JudgementNodeExecutor       -> 按 condition edge 交给 EdgeRouter，不调用外部服务
CallApiNodeExecutor         -> 不真实调用 API，记录 SERVICE_CALL_SKIPPED，返回 COMPLETED
FillSlotNodeExecutor        -> 不调用 LLM，按输入直接写 slot 快照，缺参返回 WAITING_INPUT
SubFlowNodeExecutor         -> 校验 subFlowCode 存在，阶段一不进入真实子流程，返回 COMPLETED
TransferToHumanNodeExecutor -> 设置 finishReason=TRANSFER_TO_HUMAN
EscalateNodeExecutor        -> 设置 finishReason=ESCALATE
```

- [ ] **Step 6: 实现注册表门面**

```java
package cn.caijiajia.textengine.chat.graph.engine.node;

import cn.caijiajia.textengine.chat.graph.engine.compile.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 节点执行器注册表门面。
 * <p>
 * 对外暴露 execute(context, node) 方法，引擎不需要先 get 再 execute。
 * 内部根据 nodeType 路由到具体执行器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowNodeExecutorRegistry {

    private final Map<String, FlowNodeExecutor> executorMap;

    public FlowNodeExecutorRegistry(List<FlowNodeExecutor> executors) {
        this.executorMap = executors.stream()
                .collect(Collectors.toMap(FlowNodeExecutor::nodeType, Function.identity()));
    }

    /**
     * 门面方法：根据节点类型路由并执行。
     *
     * @param context 执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    public NodeExecuteResult execute(FlowExecutionContext context, CompiledNode node) {
        FlowNodeExecutor executor = getExecutor(node.getNodeType());
        return executor.execute(context, node);
    }

    /**
     * 获取指定类型的执行器（内部使用或测试验证）。
     */
    FlowNodeExecutor getExecutor(String nodeType) {
        FlowNodeExecutor executor = executorMap.get(nodeType);
        if (executor == null) {
            throw new IllegalArgumentException("不支持的节点类型, nodeType=" + nodeType);
        }
        return executor;
    }
}
```

- [ ] **Step 7: 执行节点注册测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowNodeExecutorRegistryTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 8: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowNodeInstanceRecordService.java \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node
git commit -m "feat(KFYW-0001): 增加多轮流程节点执行器体系"
```

---

## Task 8: 异步数据库落库、消息 DAO 与日志异步记录

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowExecutionAsyncWriteService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowMessageMapper.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowMessage.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/async/FlowLogAsyncProperties.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/async/FlowLogAsyncConfig.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/FlowLogEvent.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/FlowNodeInstanceLogService.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log/service/impl/FlowNodeInstanceLogServiceImpl.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/log/service/FlowNodeInstanceLogServiceTest.java`

- [ ] **Step 1: 实现 FlowMessage PO**

```java
package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 流程消息表 PO。
 * <p>
 * 引擎内同步写入，保证同一会话内查询一致。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Table(name = "flow_message")
public class FlowMessage {

    /**
     * 主键。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 流程实例 ID。
     */
    @Column(name = "instance_id")
    private String instanceId;

    /**
     * 会话 ID。
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * 节点实例 ID。
     */
    @Column(name = "node_instance_id")
    private String nodeInstanceId;

    /**
     * 角色 (user / assistant)。
     */
    @Column(name = "role")
    private String role;

    /**
     * 消息内容。
     */
    @Column(name = "content")
    private String content;

    /**
     * 用户 ID。
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 创建人。
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新人。
     */
    @Column(name = "updated_by")
    private String updatedBy;

    /**
     * 创建时间。
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 更新时间。
     */
    @Column(name = "updated_at")
    private Date updatedAt;
}
```

- [ ] **Step 2: 实现 FlowMessageMapper**

```java
package cn.caijiajia.textengine.chat.graph.dao.mapper;

/**
 * 流程消息 Mapper。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface FlowMessageMapper extends cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper<cn.caijiajia.textengine.chat.graph.dao.pojo.FlowMessage> {
}
```

- [ ] **Step 3: 实现异步数据库落库服务**

```java
package cn.caijiajia.textengine.chat.graph.engine.record;

import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowInstanceStatisticMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowInstanceVariableMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowInstance;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * 执行表异步数据库落库服务。
 * <p>
 * 负责将 Redis 运行态数据异步写入数据库。
 * 依赖: FlowInstanceMapper, FlowInstanceStatisticMapper,
 *        FlowInstanceVariableMapper, FlowNodeInstanceMapper。
 * 失败时记录 ERROR 日志并重试一次。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowExecutionAsyncWriteService {

    private static final Logger log = LoggerFactory.getLogger(FlowExecutionAsyncWriteService.class);

    private final Executor asyncExecutor;
    private final FlowInstanceMapper flowInstanceMapper;
    private final FlowInstanceStatisticMapper statisticMapper;
    private final FlowInstanceVariableMapper variableMapper;
    private final FlowNodeInstanceMapper nodeInstanceMapper;

    public FlowExecutionAsyncWriteService(@Qualifier("flowLogExecutor") Executor asyncExecutor,
                                          FlowInstanceMapper flowInstanceMapper,
                                          FlowInstanceStatisticMapper statisticMapper,
                                          FlowInstanceVariableMapper variableMapper,
                                          FlowNodeInstanceMapper nodeInstanceMapper) {
        this.asyncExecutor = asyncExecutor;
        this.flowInstanceMapper = flowInstanceMapper;
        this.statisticMapper = statisticMapper;
        this.variableMapper = variableMapper;
        this.nodeInstanceMapper = nodeInstanceMapper;
    }

    /**
     * 异步插入流程实例记录。
     */
    public void asyncInsertFlowInstance(Map<String, String> state) {
        asyncExecutor.execute(() -> {
            try {
                FlowInstance instance = new FlowInstance();
                instance.setInstanceId(state.get("instanceId"));
                instance.setSessionId(state.get("sessionId"));
                instance.setFlowCode(state.get("flowCode"));
                instance.setFlowName(state.get("flowName"));
                instance.setUid(state.get("uid"));
                instance.setInstanceStatus(state.get("instanceStatus"));
                instance.setStartTime(new Date(Long.parseLong(state.get("startTime"))));
                instance.setInstanceType(state.get("instanceType"));
                flowInstanceMapper.insert(instance);
            } catch (Exception e) {
                log.error("异步写入 flow_instance 失败, instanceId={}", state.get("instanceId"), e);
                retryInsertFlowInstance(state);
            }
        });
    }

    /**
     * 异步更新流程实例状态。
     */
    public void asyncUpdateFlowInstanceStatus(String instanceId, String status, String endReason) {
        asyncExecutor.execute(() -> {
            try {
                FlowInstance instance = new FlowInstance();
                instance.setInstanceId(instanceId);
                instance.setInstanceStatus(status);
                instance.setEndReason(endReason);
                instance.setEndTime(new Date());
                flowInstanceMapper.updateStatusByInstanceId(instance);
            } catch (Exception e) {
                log.error("异步更新 flow_instance 状态失败, instanceId={}, status={}", instanceId, status, e);
            }
        });
    }

    /**
     * 异步插入节点实例记录。
     */
    public void asyncInsertFlowNodeInstance(Map<String, String> state) {
        asyncExecutor.execute(() -> {
            try {
                FlowNodeInstance nodeInstance = new FlowNodeInstance();
                nodeInstance.setNodeInstanceId(state.get("nodeInstanceId"));
                nodeInstance.setInstanceId(state.get("instanceId"));
                nodeInstance.setNodeCode(state.get("nodeCode"));
                nodeInstance.setNodeName(state.get("nodeName"));
                nodeInstance.setNodeType(state.get("nodeType"));
                nodeInstance.setNodeStatus(state.get("nodeStatus"));
                nodeInstance.setEnterTime(new Date(Long.parseLong(state.get("enterTime"))));
                nodeInstanceMapper.insert(nodeInstance);
            } catch (Exception e) {
                log.error("异步写入 flow_node_instance 失败, nodeInstanceId={}", state.get("nodeInstanceId"), e);
            }
        });
    }

    /**
     * 异步更新节点实例状态。
     */
    public void asyncUpdateFlowNodeInstanceStatus(String nodeInstanceId, String status) {
        asyncExecutor.execute(() -> {
            try {
                FlowNodeInstance nodeInstance = new FlowNodeInstance();
                nodeInstance.setNodeInstanceId(nodeInstanceId);
                nodeInstance.setNodeStatus(status);
                nodeInstanceMapper.updateStatusByNodeInstanceId(nodeInstance);
            } catch (Exception e) {
                log.error("异步更新 flow_node_instance 状态失败, nodeInstanceId={}, status={}", nodeInstanceId, status, e);
            }
        });
    }

    private void retryInsertFlowInstance(Map<String, String> state) {
        try {
            FlowInstance instance = new FlowInstance();
            instance.setInstanceId(state.get("instanceId"));
            instance.setSessionId(state.get("sessionId"));
            instance.setFlowCode(state.get("flowCode"));
            instance.setFlowName(state.get("flowName"));
            instance.setUid(state.get("uid"));
            instance.setInstanceStatus(state.get("instanceStatus"));
            instance.setStartTime(new Date(Long.parseLong(state.get("startTime"))));
            instance.setInstanceType(state.get("instanceType"));
            flowInstanceMapper.insert(instance);
        } catch (Exception e) {
            log.error("重试写入 flow_instance 仍失败, instanceId={}", state.get("instanceId"), e);
        }
    }
}
```

- [ ] **Step 4: 写失败测试，验证异步提交不阻塞**

```java
package cn.caijiajia.textengine.chat.graph.log.service;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FlowNodeInstanceLogServiceTest {

    @Autowired
    private FlowNodeInstanceLogService logService;

    @Test
    public void should_submit_log_event_async() {
        FlowLogEvent event = new FlowLogEvent();
        event.setInstanceId("INS10001");
        event.setNodeInstanceId("NINS10001");
        event.setLogType("BOT_REPLY");
        event.setTitle("机器人回复");
        event.setLogDetail("{\"botReply\":\"您好\"}");

        boolean submitted = logService.submit(event);

        Assert.assertTrue(submitted);
    }
}
```

- [ ] **Step 5: 定义日志事件**

```java
package cn.caijiajia.textengine.chat.graph.log.service;

import lombok.Data;

/**
 * 流程节点日志事件。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
public class FlowLogEvent {

    /**
     * 流程实例 ID。
     */
    private String instanceId;

    /**
     * 节点实例 ID。
     */
    private String nodeInstanceId;

    /**
     * 日志序号。
     */
    private Integer seqNo;

    /**
     * 日志类型。
     */
    private String logType;

    /**
     * 日志标题。
     */
    private String title;

    /**
     * 耗时毫秒数。
     */
    private Integer durationMs;

    /**
     * 日志明细 JSON。
     */
    private String logDetail;
}
```

- [ ] **Step 6: 定义异步线程池**

```java
package cn.caijiajia.textengine.chat.graph.log.async;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 流程日志异步线程池配置。
 *
 * @author AI
 * @date 2026-05-07
 */
@Configuration
public class FlowLogAsyncConfig {

    @Bean("flowLogExecutor")
    public Executor flowLogExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("flow-log-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
```

- [ ] **Step 7: 实现异步日志服务**

```java
package cn.caijiajia.textengine.chat.graph.log.service.impl;

import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceLogMapper;
import cn.caijiajia.textengine.chat.graph.log.service.FlowLogEvent;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.Executor;

/**
 * 流程节点日志异步记录服务。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowNodeInstanceLogServiceImpl implements FlowNodeInstanceLogService {

    private final Executor flowLogExecutor;
    private final FlowNodeInstanceLogMapper logMapper;

    public FlowNodeInstanceLogServiceImpl(@Qualifier("flowLogExecutor") Executor flowLogExecutor,
                                          FlowNodeInstanceLogMapper logMapper) {
        this.flowLogExecutor = flowLogExecutor;
        this.logMapper = logMapper;
    }

    @Override
    public boolean submit(FlowLogEvent event) {
        flowLogExecutor.execute(() -> insertLog(event));
        return true;
    }

    private void insertLog(FlowLogEvent event) {
        FlowNodeInstanceLog log = new FlowNodeInstanceLog();
        log.setInstanceId(event.getInstanceId());
        log.setNodeInstanceId(event.getNodeInstanceId());
        log.setSeqNo(event.getSeqNo());
        log.setLogType(event.getLogType());
        log.setEventTime(new Date());
        log.setTitle(event.getTitle());
        log.setDurationMs(event.getDurationMs());
        log.setLogDetail(event.getLogDetail());
        logMapper.insert(log);
    }
}
```

- [ ] **Step 8: 在节点执行与流程编排中发出日志事件**

阶段一至少发出：

```text
USER_INPUT     -> 用户输入进入引擎时
BOT_REPLY      -> reply 节点生成回复时
EDGE_JUMP      -> EdgeRouter 选中下一节点时
VAR_CHANGE     -> vendorParam / slot 写入时
SESSION_CLOSE  -> 流程实例结束时
ERROR          -> 节点或流程异常时
```

- [ ] **Step 9: 执行日志测试**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph -Dtest=FlowNodeInstanceLogServiceTest test
```

Expected: `BUILD SUCCESS`。

- [ ] **Step 10: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/record/FlowExecutionAsyncWriteService.java \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/mapper/FlowMessageMapper.java \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/dao/pojo/FlowMessage.java \
        textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/log \
        textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/log
git commit -m "feat(KFYW-0001): 增加异步数据库落库、消息DAO与异步日志记录"
```

---

## Task 9: 主链路接入与阶段一验收

**Files:**
- Modify: `textengine/pom.xml`
- Modify: `textengine/src/main/java/cn/caijiajia/textengine/service/ChatCompletionEngineService.java`
- Create: `textengine/src/main/java/cn/caijiajia/textengine/service/executor/ChatGraphRobotExecutor.java`
- Create: `docs/cs-flow/plan/phase-1-acceptance-checklist.md`

- [ ] **Step 1: 主应用依赖多轮对话引擎模块**

`textengine/pom.xml` 增加：

```xml
<dependency>
    <groupId>cn.caijiajia</groupId>
    <artifactId>textengine-chat-graph</artifactId>
    <version>${project.version}</version>
</dependency>
```

- [ ] **Step 2: 新增 RobotExecutor 适配类**

```java
package cn.caijiajia.textengine.service.executor;

import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.domain.FlowResult;
import cn.caijiajia.textengine.common.executor.RobotExecutor;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.core.FlowExecutionEngine;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 多轮对话流程机器人执行器适配。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class ChatGraphRobotExecutor implements RobotExecutor {

    private final FlowExecutionEngine flowExecutionEngine;

    public ChatGraphRobotExecutor(FlowExecutionEngine flowExecutionEngine) {
        this.flowExecutionEngine = flowExecutionEngine;
    }

    @Override
    public Flux<FlowResult> execute(Context context) {
        FlowExecuteCommand command = buildCommand(context);
        FlowExecuteResult result = flowExecutionEngine.execute(command);
        return Flux.just(toFlowResult(result));
    }

    @Override
    public String getRobotType() {
        return "FLOW";
    }
}
```

- [ ] **Step 3: 验收清单**

`docs/cs-flow/plan/phase-1-acceptance-checklist.md` 写入：

```markdown
# 阶段一验收清单

## 工程结构
- [ ] 父 POM 已聚合 `textengine-chat-graph`。
- [ ] 模块内不存在 Repository 类，Service 直接引用 Mapper。
- [ ] DTO/PO/Domain/VO 类全部使用 Lombok，不手写 getter/setter。
- [ ] PO 层参考 `TextEngineRobot.java`，使用 Lombok + `javax.persistence` 注解，类和成员变量均有 Javadoc。
- [ ] Mapper XML 参考 `TextEngineRobotMapper.xml`，使用 `BaseResultMap` 和 `Base_Column_List`。

## 管理端查询
- [ ] 管理端可通过 `流程ID + uid` 查询画布流程版本 ID、全部生效版本 ID、JSON、YAML。
- [ ] JSON/YAML 可双向转换，节点和边语义不丢失。
- [ ] `flow_version.config_content` 存储已删除 `position` 的执行 JSON。

## 引擎加载与执行
- [ ] `FlowDefinitionCache` 直接依赖 `ChatGraphAdminQueryService` + `CanvasFlowCompiler`，不存在 FlowDefinitionLoader 类。
- [ ] `FlowExecutionEngine` 仅依赖 `FlowDefinitionCache`，不直接访问管理端查询服务。
- [ ] 引擎缓存维护 `flowVersionId -> canvasJson` 与 `flowVersionId -> CompiledFlowDefinition`。
- [ ] 引擎加载链路符合"FlowDefinitionCache 查询数据 -> CanvasFlowCompiler 编译 -> 缓存索引"。
- [ ] `CanvasFlowCompiler` 仅依赖 `FlowCanvasJsonValidator` + `CanvasFlowJson`，不依赖 `FlowYamlJsonConverter`。
- [ ] `FlowNodeExecutorRegistry` 暴露 `execute(context, node)` 门面方法，引擎不直接调用 `get(nodeType)`。
- [ ] 引擎可执行 `start -> reply -> return` 最小链路。
- [ ] 9 种节点均有独立 Executor 类。

## 多轮对话处理
- [ ] 节点返回 `WAITING_INPUT` 时，引擎保存当前指针到 Redis，不调用 EdgeRouter。
- [ ] 下一轮用户输入恢复到同一节点继续执行。
- [ ] EdgeRouter 仅在节点完成 (COMPLETED/FINISH/TRANSFER/ESCALATE/FAIL) 时被调用。

## 状态存储与持久化
- [ ] `FlowExecutionStateCache` 以 Redis 为主存储运行时状态，key 规范：`flow:inst:{instanceId}`、`flow:node:{nodeInstanceId}`、`flow:var:{instanceId}`。
- [ ] `flow_instance` 表通过 `FlowExecutionAsyncWriteService` 异步写入数据库（Redis 主 → 异步 DB）。
- [ ] `flow_node_instance` 表通过 `FlowExecutionAsyncWriteService` 异步写入数据库（Redis 主 → 异步 DB）。
- [ ] `flow_instance_variable` 表通过 `FlowExecutionAsyncWriteService` 异步写入数据库（Redis 主 → 异步 DB）。
- [ ] `flow_instance_statistic` 表仅异步写入。
- [ ] `flow_message` 表通过 `FlowMessageRecordService` **同步写入**数据库，保证会话历史一致性。
- [ ] `flow_node_instance_log` 支持异步写入 USER_INPUT/BOT_REPLY/EDGE_JUMP/SESSION_CLOSE/ERROR。
- [ ] Redis key 设置合理 TTL（建议 24h），实例结束后清理。
```

- [ ] **Step 4: 运行阶段一整体验证**

Run:

```bash
mvn -P jdk17,arch-v2,sit \
  -s /Users/zhangyefei/.m2/settings-shuhe.xml \
  -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe \
  -pl textengine-chat-graph,textengine -am test
```

Expected: `BUILD SUCCESS`。如存在与本阶段无关的历史失败，记录失败类名、失败原因和是否阻塞阶段一验收。

- [ ] **Step 5: Commit**

```bash
git add textengine/pom.xml textengine/src/main/java/cn/caijiajia/textengine/service/executor \
        docs/cs-flow/plan/phase-1-acceptance-checklist.md
git commit -m "feat(KFYW-0001): 接入多轮对话流程引擎主链路"
```

---

## 5. 阶段一自检要求

- [ ] 模块名统一为 `textengine-chat-graph`，不得再出现 `textengine-flow` 作为阶段一目标模块名。
- [ ] 包名统一为 `cn.caijiajia.textengine.chat.graph`。
- [ ] `dao` 包下只有 `pojo` 和 `mapper`，不得出现 `repo` 或 `repository` 子包。
- [ ] DTO/PO/Domain/VO 类全部使用 Lombok，默认 `@Data`，不得手写 getter/setter。
- [ ] `flow_version.config_content` 不保存 `nodes[].position`，执行 JSON 中不得出现画布坐标。
- [ ] 后管最小接口只做查询，不做新增/编辑/删除/发布。
- [ ] 后管存储和返回以 JSON 为主，YAML 由转换器动态生成。
- [ ] 引擎执行以 JSON 编译产物为准，不直接解析或执行 YAML。
- [ ] JSON 编译明确完成节点索引、出边索引、条件顺序、默认边、节点类型合法性校验。
- [ ] 每个节点类型有且仅有一个主 Executor 实现类。
- [ ] 流程实例、节点实例、节点日志分别落到 `flow_instance`、`flow_node_instance`、`flow_node_instance_log`。
- [ ] 所有 SQL 和实体字段以 `docs/cs-flow/design/database/设计_数据库表结构.md` 为准。
- [ ] 所有 Java 类、成员变量、public/protected 方法均有 Javadoc 注释。
- [ ] 不存在 `FlowDefinitionLoader` 类，加载职责由 `FlowDefinitionCache` 统一承担。
- [ ] `FlowDefinitionCache` 通过 `ChatGraphAdminQueryService` 查数据，通过 `CanvasFlowCompiler` 编译，对外暴露 `getOrLoadEffectiveDefinition(flowId, uid, flowVersionId)` 方法。
- [ ] `FlowExecutionEngine` 入口仅依赖 `FlowDefinitionCache`，不直接依赖管理端查询服务。
- [ ] `FlowNodeExecutorRegistry` 暴露 `execute(context, node)` 门面方法，引擎调用 `executorRegistry.execute()` 而非 `get()` + `execute()`。
- [ ] 节点返回 `WAITING_INPUT` 时引擎保存指针到 Redis 并返回结果，不调用 `EdgeRouter`；`EdgeRouter` 仅在节点完成/结束/转接/失败时被调用。
- [ ] `FlowExecutionStateCache` 使用 Redis 存储运行时状态，key 规范以 `flow:` 为前缀。
- [ ] `flow_instance`、`flow_node_instance`、`flow_instance_variable` 表采用 Redis 主存 → `FlowExecutionAsyncWriteService` 异步落库策略。
- [ ] `flow_message` 表通过 `FlowMessageRecordService` 同步写入数据库，确保会话历史一致性。
- [ ] `flow_instance_statistic` 表仅异步写入。
- [ ] `textengine-chat-graph/pom.xml` 包含 `cn.caijiajia:redis-starter` 依赖。
- [ ] 存在 `FlowMessageMapper` 及对应 XML，支持 `flow_message` 表的 insert 操作。
