# 对话流程引擎 — 调试核心接口设计文档

> 版本：1.0  
> 日期：2026-04-28  
> 状态：设计中

---

## 1. 概述

本文档定义对话流程引擎调试模块的后端接口规范。调试模块为流程开发者提供**实时会话调试**能力，包括创建调试会话、发送用户消息、轮询执行日志、关闭会话四个核心操作。

### 1.1 设计原则

| 原则 | 说明 |
|------|------|
| **接口精简** | 仅保留 4 个核心端点，移除原型中的辅助接口 |
| **长轮询日志** | 前端通过 `afterIndex` 增量拉取日志，后端 hold 请求最长 15 秒 |
| **异步聊天** | `chat` 接口立即返回，后端线程池异步执行流程，日志通过轮询获取 |
| **非空序列化** | DTO 使用 `@JsonInclude(NON_NULL)`，可选字段为 null 时不输出 |

### 1.2 接口总览

| # | 方法 | 路径 | 说明 |
|---|------|------|------|
| 1 | POST | `/session/create` | 创建调试会话，返回首轮日志与机器人回复 |
| 2 | POST | `/session/chat` | 发送用户消息（异步处理） |
| 3 | GET  | `/session/logs` | 长轮询拉取增量执行日志 |
| 4 | POST | `/session/close` | 关闭调试会话 |

---

## 2. 接口详细定义

### 2.1 创建调试会话

**POST** `/session/create`

创建一个新的调试会话实例。后端同步执行流程的首轮（START 节点 → 首个 REPLY 节点），将首轮执行日志和机器人回复一并返回。

#### 请求体 `SessionCreateReq`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `flowCode` | String | 是 | 流程编码 |
| `flowVersion` | String | 否 | 流程版本，不传则使用最新版本 |
| `vendorParams` | Map\<String, Object\> | 否 | 随路参数（模拟外部传入的业务上下文） |

```java
public class SessionCreateReq {
    @NotBlank
    private String flowCode;
    private String flowVersion;
    private Map<String, Object> vendorParams;
}
```

#### 响应体 `SessionCreateResp`

| 字段 | 类型 | 说明 |
|------|------|------|
| `instanceId` | String | 会话实例 ID（后续接口均需传入） |
| `reply` | String | 首轮机器人回复文本 |
| `logs` | List\<DebugLogDTO\> | 首轮执行日志列表 |
| `nextIndex` | Integer | 下次轮询的起始索引 |
| `finished` | Boolean | 会话是否已结束（首轮即结束的场景） |

```java
public class SessionCreateResp {
    private String instanceId;
    private String reply;
    private List<DebugLogDTO> logs;
    private Integer nextIndex;
    private Boolean finished;
}
```

---

### 2.2 发送用户消息

**POST** `/session/chat`

向指定会话发送用户消息。接口立即返回，流程在后端线程池异步执行，执行产生的日志通过 `pollSessionLogs` 接口获取。

#### 请求体 `ChatSendReq`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `instanceId` | String | 是 | 会话实例 ID |
| `message` | String | 是 | 用户输入文本 |

```java
public class ChatSendReq {
    @NotBlank
    private String instanceId;
    @NotBlank
    private String message;
}
```

#### 响应体

`ResultResp<Void>` — 无业务数据，仅返回通用成功/失败状态。

---

### 2.3 轮询执行日志

**GET** `/session/logs`

增量拉取调试会话的执行日志。采用长轮询机制：若当前无新日志且会话仍在处理中，后端 hold 请求最长 15 秒，期间有新日志立即返回。

#### 请求参数 `LogsPollReq`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `instanceId` | String | 是 | 会话实例 ID |
| `afterIndex` | Integer | 是 | 上次返回的 `nextIndex`，首次传 0 |

```java
public class LogsPollReq {
    @NotBlank
    private String instanceId;
    @NotNull
    @Min(0)
    private Integer afterIndex;
}
```

#### 响应体 `LogsPollResp`

| 字段 | 类型 | 说明 |
|------|------|------|
| `logs` | List\<DebugLogDTO\> | 增量日志列表（可能为空） |
| `nextIndex` | Integer | 下次轮询的起始索引 |
| `processing` | Boolean | 是否仍在处理中（异步执行未完成） |
| `finished` | Boolean | 会话是否已终结（不可再发消息） |
| `reply` | String | 本轮机器人回复文本（处理完成时返回） |

```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogsPollResp {
    private List<DebugLogDTO> logs;
    private Integer nextIndex;
    private Boolean processing;
    private Boolean finished;
    private String reply;
}
```

**轮询状态判断逻辑**：

| `processing` | `finished` | 含义 | 前端行为 |
|:---:|:---:|------|---------|
| true | false | 流程异步执行中 | 继续轮询 |
| false | false | 本轮处理完成，会话未结束 | 停止轮询，等待用户输入 |
| false | true | 会话已终结 | 停止轮询，禁用输入框 |

---

### 2.4 关闭调试会话

**POST** `/session/close`

主动关闭调试会话，释放后端资源。

#### 请求体 `SessionCloseReq`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `instanceId` | String | 是 | 会话实例 ID |

```java
public class SessionCloseReq {
    @NotBlank
    private String instanceId;
}
```

#### 响应体

`ResultResp<Void>` — 无业务数据。

---

## 3. 日志数据结构

### 3.1 日志类型枚举 `DebugLogType`

```java
public enum DebugLogType {
    EDGE_JUMP,           // 边跳转
    LLM_CALL,            // LLM 调用
    SERVICE_CALL,        // 服务/API 调用
    VAR_CHANGE,          // 参数变更
    INTENT_MATCH,        // 意图匹配
    CONDITION_EVAL,      // 条件求值
    SUB_FLOW_ENTER,      // 进入子流程
    SUB_FLOW_RETURN,     // 返回主流程
    TRANSFER_TO_HUMAN,   // 转人工
    ESCALATE,            // 升级到其他流程
    VENDOR_PARAM,        // 随路参数
    START_INPUT,         // 起始入参
    USER_INPUT,          // 用户输入
    BOT_REPLY,           // 机器人回复
    SESSION_CLOSE,       // 会话关闭
    ERROR                // 异常
}
```

### 3.2 日志 DTO `DebugLogDTO`

所有字段采用 `@JsonInclude(NON_NULL)` 策略，可选字段为 null 时不序列化输出。

```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DebugLogDTO {

    // ──────────── 基础字段（所有日志类型均输出） ────────────

    /** 时间戳（毫秒） */
    private Long ts;

    /** 日志类型，取值见 DebugLogType 枚举 */
    private String type;

    /** 日志标题/摘要 */
    private String title;

    /** 当前节点编码 */
    private String nodeCode;

    /** 当前节点名称 */
    private String nodeName;

    /** 节点指令类型（START / REPLY / CALL_API / JUDGEMENT 等），用于前端图标 */
    private String nodeType;

    /** 当前流程编码 */
    private String flowCode;

    /** 当前流程名称 */
    private String flowName;

    // ──────────── 可选字段（按日志类型按需输出） ────────────

    /** 耗时（毫秒），适用：LLM_CALL, SERVICE_CALL */
    private Long durationMs;

    /** 请求内容，适用：LLM_CALL, SERVICE_CALL */
    private String request;

    /** 响应内容，适用：LLM_CALL, SERVICE_CALL */
    private String response;

    /** LLM 调用用途，适用：LLM_CALL */
    private String purpose;

    /** 边类型（DEFAULT / LLM_INTENT / CONDITION 等），适用：EDGE_JUMP */
    private String edgeType;

    /** 跳转目标节点编码，适用：EDGE_JUMP */
    private String targetNodeCode;

    /** 跳转目标节点名称，适用：EDGE_JUMP */
    private String targetNodeName;

    /** 匹配级别（EXACT / NONE），适用：INTENT_MATCH, CONDITION_EVAL */
    private String matchLevel;

    /** 变更前值，适用：VAR_CHANGE */
    private String oldValue;

    /** 变更后值，适用：VAR_CHANGE */
    private String newValue;

    /** 子流程编码，适用：SUB_FLOW_ENTER */
    private String subFlowCode;

    /** 子流程名称，适用：SUB_FLOW_ENTER */
    private String subFlowName;

    /** 转人工/升级原因，适用：TRANSFER_TO_HUMAN, ESCALATE */
    private String transferReason;

    /** 升级目标流程，适用：ESCALATE */
    private String escalateTarget;

    /** 附加参数，适用：TRANSFER_TO_HUMAN, ESCALATE */
    private Map<String, Object> params;

    /** 会话关闭原因编码，适用：SESSION_CLOSE */
    private String sessionCloseReason;

    /** 异常类型编码，适用：ERROR */
    private String errorType;

    /** 异常详细信息，适用：ERROR */
    private String errorMessage;
}
```

### 3.3 字段与日志类型对照表

| 字段 | EDGE_JUMP | LLM_CALL | SERVICE_CALL | VAR_CHANGE | INTENT_MATCH | CONDITION_EVAL | SUB_FLOW_ENTER | SUB_FLOW_RETURN | TRANSFER_TO_HUMAN | ESCALATE | VENDOR_PARAM | START_INPUT | USER_INPUT | BOT_REPLY | SESSION_CLOSE | ERROR |
|------|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| ts | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| type | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| title | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| nodeCode | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| nodeName | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| nodeType | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| flowCode | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| flowName | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● | ● |
| durationMs | | ● | ● | | | | | | | | | | | | | |
| request | | ● | ● | | | | | | | | | | | | | |
| response | | ● | ● | | | | | | | | | | | | | |
| purpose | | ● | | | | | | | | | | | | | | |
| edgeType | ● | | | | | | | | | | | | | | | |
| targetNodeCode | ● | | | | | | | | | | | | | | | |
| targetNodeName | ● | | | | | | | | | | | | | | | |
| matchLevel | | | | | ● | ● | | | | | | | | | | |
| oldValue | | | | ● | | | | | | | | | | | | |
| newValue | | | | ● | | | | | | | | | | | | |
| subFlowCode | | | | | | | ● | | | | | | | | | |
| subFlowName | | | | | | | ● | | | | | | | | | |
| transferReason | | | | | | | | | ● | ● | | | | | | |
| escalateTarget | | | | | | | | | | ● | | | | | | |
| params | | | | | | | | | ● | ● | | | | | | |
| sessionCloseReason | | | | | | | | | | | | | | | ● | |
| errorType | | | | | | | | | | | | | | | | ● |
| errorMessage | | | | | | | | | | | | | | | | ● |

---

## 4. JSONL 持久化格式

调试日志以 JSONL 格式持久化到文件系统，每行一条 JSON 记录。

### 4.1 文件命名

```
{yyyyMMdd_HHmmss}_{flowCode}_{instanceId}.debug.jsonl
{yyyyMMdd_HHmmss}_{flowCode}_{instanceId}.chat.jsonl
```

- `.debug.jsonl`：完整执行日志（所有 DebugLogType）
- `.chat.jsonl`：精简对话记录（仅 userInput / botReply）

### 4.2 debug.jsonl 行结构

每行为一个 JSON 对象，包含 `DebugLogDTO` 的所有非空字段，额外增加 `step` 字段标识轮次序号。

```json
{"ts":1714300000000,"step":1,"type":"VENDOR_PARAM","title":"随路参数创建","nodeCode":"sessionStart","nodeName":"会话开始","nodeType":"SESSION_START","flowCode":"main","flowName":"主流程"}
{"ts":1714300000001,"step":1,"type":"VAR_CHANGE","title":"vendorParam.userId","newValue":"U12345","nodeCode":"sessionStart","nodeName":"会话开始","nodeType":"SESSION_START","flowCode":"main","flowName":"主流程"}
{"ts":1714300000100,"step":1,"type":"EDGE_JUMP","title":"默认 -> 欢迎语","edgeType":"DEFAULT","targetNodeCode":"node_welcome","targetNodeName":"欢迎语","nodeCode":"node_start","nodeName":"开始","nodeType":"START","flowCode":"main","flowName":"主流程"}
{"ts":1714300000200,"step":1,"type":"BOT_REPLY","title":"您好，请问有什么可以帮您？","nodeCode":"node_welcome","nodeName":"欢迎语","nodeType":"REPLY","flowCode":"main","flowName":"主流程"}
```

### 4.3 chat.jsonl 行结构

```json
{"ts":1714300000000,"step":1,"botReply":"您好，请问有什么可以帮您？"}
{"ts":1714300005000,"step":2,"userInput":"我想查询余额","botReply":"正在为您查询..."}
```

### 4.4 会话结束追加

会话结束时在 `.debug.jsonl` 末尾追加一条 `SESSION_CLOSE` 记录，包含汇总信息：

```json
{"ts":1714300060000,"step":-1,"type":"SESSION_CLOSE","title":"正常完成","sessionCloseReason":"COMPLETED","turnCount":5,"totalDurationMs":60000,"instanceId":"inst_abc123","sessionId":"sess_xyz789"}
```

---

## 5. 前端渲染映射

前端 `debug-ui.js` 将扁平日志列表聚合为**节点卡片**结构进行渲染。

### 5.1 聚合逻辑

1. 按 `nodeCode` 对连续日志分组，形成节点卡片
2. `SUB_FLOW_ENTER` 开始嵌套层级，`SUB_FLOW_RETURN` 结束嵌套
3. 每个节点卡片显示：节点图标（基于 `nodeType`）、节点名称、耗时汇总、子日志列表

### 5.2 日志类型 → 前端展示

| 日志类型 | Badge 颜色 | 展示内容 |
|---------|-----------|---------|
| EDGE_JUMP | 蓝色 | `title`（含目标节点）+ `edgeType` 标签 |
| LLM_CALL | 紫色 | `title` + `purpose` + `durationMs` + 可展开 `request`/`response` |
| SERVICE_CALL | 橙色 | `title` + `durationMs` + 可展开 `request`/`response` |
| VAR_CHANGE | 灰色 | `title` + `oldValue` → `newValue` |
| INTENT_MATCH | 绿色 | `title` + `matchLevel` 标签 |
| CONDITION_EVAL | 青色 | `title` + 匹配结果（EXACT/NONE） |
| SUB_FLOW_ENTER | 蓝色 | `subFlowName` + 缩进嵌套 |
| SUB_FLOW_RETURN | 蓝色 | 结束嵌套 |
| TRANSFER_TO_HUMAN | 红色 | `title` + `transferReason` + `params` |
| ESCALATE | 红色 | `title` + `escalateTarget` + `transferReason` |
| VENDOR_PARAM | 灰色 | 参数列表 |
| START_INPUT | 灰色 | 起始入参 |
| USER_INPUT | 绿色 | 用户消息气泡 |
| BOT_REPLY | 蓝色 | 机器人回复气泡 |
| SESSION_CLOSE | 灰色 | 关闭原因标签 |
| ERROR | 红色 | `errorType` + `errorMessage` |

---

## 6. 时序图

### 6.1 创建会话 + 首轮对话

```
前端                          后端
 │                             │
 │── POST /session/create ────▶│
 │                             │── 初始化会话实例
 │                             │── 同步执行首轮（START→REPLY）
 │◀── SessionCreateResp ──────│
 │   (instanceId, reply,       │
 │    logs[], nextIndex)        │
 │                             │
```

### 6.2 后续轮次对话

```
前端                          后端
 │                             │
 │── POST /session/chat ──────▶│
 │◀── 200 OK (Void) ─────────│── 提交到线程池异步执行
 │                             │
 │── GET /session/logs ───────▶│── hold 请求（长轮询）
 │   (afterIndex=N)            │
 │                             │── 流程执行中，产生日志...
 │◀── LogsPollResp ───────────│
 │   (logs[], nextIndex,       │
 │    processing=true)         │
 │                             │
 │── GET /session/logs ───────▶│── hold 请求
 │   (afterIndex=M)            │
 │                             │── 流程执行完成
 │◀── LogsPollResp ───────────│
 │   (logs[], nextIndex,       │
 │    processing=false,        │
 │    reply="查询结果...")       │
 │                             │
```

### 6.3 关闭会话

```
前端                          后端
 │                             │
 │── POST /session/close ─────▶│
 │                             │── 释放会话资源
 │                             │── 追加 SESSION_CLOSE 到 JSONL
 │◀── 200 OK (Void) ─────────│
 │                             │
```

---

## 7. 会话关闭原因枚举

| 编码 | 中文标签 | 触发场景 |
|------|---------|---------|
| `COMPLETED` | 正常完成 | 流程正常走到 Return 节点 |
| `TRANSFER_TO_HUMAN` | 转人工 | TransferToHuman 节点触发 |
| `ESCALATE` | 升级 | Escalate 节点触发 |
| `ERROR` | 异常转人工 | 流程执行异常，兜底转人工 |
| `USER_CLOSED` | 用户关闭 | 前端主动调用 close 接口 |
| `STAY_COUNT_EXCEEDED` | 收集超限退出 | FillSlot 节点重试超限 |
| `SESSION_TIMEOUT` | 会话超时 | 会话空闲超时 |

---

## 8. 异常类型枚举

| 编码 | 中文标签 |
|------|---------|
| `LLM_FAILED` | LLM 调用失败 |
| `SERVICE_FAILED` | 服务调用失败 |
| `TEMPLATE_RENDER_FAILED` | 模板解析失败 |
| `JUDGEMENT_NO_MATCH` | 条件分支无匹配 |
| `CALL_API_NO_MATCH` | API 条件无匹配 |
| `FILL_SLOT_NO_MATCH` | 槽位条件无匹配 |
| `FLOW_ERROR` | 流程执行错误 |
| `SUB_FLOW_NOT_FOUND` | 子流程不存在 |
| `ESCALATE_TARGET_NOT_FOUND` | 升级目标不存在 |
| `CONDITION_EVAL_ERROR` | 条件求值异常 |
| `SYSTEM_ERROR` | 系统异常 |
