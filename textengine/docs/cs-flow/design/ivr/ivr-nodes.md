# IVR 流程节点类型定义文档

## 概述

本文档描述当前 IVR 流程引擎已实现的节点类型和边类型的定义。

**文档范围：**
- 🟢 已实现：当前 IVR 流程已支持的节点类型（基于 `FlowNodeModuleType` 枚举）

> **注意**：本文档仅描述现有 IVR 流程的实现，不包含在线客服工作流的扩展节点。

---

## 存储结构

流程配置通过 `rawInfo` 字段以 JSON 格式存储，包含节点列表和边列表：

```json
{
  "nodes": [...],
  "edges": [...]
}
```

---

## 节点类型总览

| 节点类型 | moduleType 值 | 说明 | 状态 |
|----------|---------------|------|------|
| 开始节点 | `start` | 流程入口 | 🟢 |
| 结束节点 | `end` / `normal_end` | 流程终止 | 🟢 |
| 跳转节点 | `goto` | 跳转到其他节点 | 🟢 |
| 函数节点 | `function` | 调用后端函数 | 🟢 |
| 收号节点 | `collect_digits` | 收集用户按键输入 | 🟢 |
| 分支节点 | `branch` | 条件分支判断 | 🟢 |
| 放音节点 | `playback` | 播放语音 | 🟢 |
| 转人工节点 | `transfer` | 转接人工坐席 | 🟢 |
| 子流程节点 | `sub_flow` | 调用子流程 | 🟢 |
| 变量设置节点 | `variable_setting` | 设置流程变量 | 🟢 |

---

## 节点类型详解

### 1. START - 开始节点

流程的入口节点。

**JSON 结构：**
```json
{
  "id": "start-node-1",
  "position": { "x": 100, "y": 50 },
  "data": {
    "moduleType": "start",
    "moduleName": "流程开始"
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`start` |
| data.moduleName | string | 是 | 节点显示名称 |

---

### 2. END / NORMAL_END - 结束节点

流程的终止节点。

**JSON 结构：**
```json
{
  "id": "end-node-1",
  "position": { "x": 100, "y": 500 },
  "data": {
    "moduleType": "normal_end",
    "moduleName": "正常结束"
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`end` 或 `normal_end` |
| data.moduleName | string | 是 | 节点显示名称 |

---

### 3. FUNCTION - 函数节点

调用后端函数。

**JSON 结构：**
```json
{
  "id": "func-node-1",
  "position": { "x": 100, "y": 150 },
  "data": {
    "moduleType": "function",
    "moduleName": "查询用户信息",
    "functionObj": {
      "functionCode": "queryUserInfo"
    },
    "inputParams": [
      {
        "key": "userId",
        "value": "${callerId}",
        "type": "CONTEXT"
      }
    ]
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`function` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.functionObj.functionCode | string | 是 | 函数编码 |
| data.inputParams | array | 否 | 输入参数列表 |
| data.inputParams[].key | string | 是 | 参数键 |
| data.inputParams[].value | string | 是 | 参数值 |
| data.inputParams[].type | string | 是 | `CONTEXT`-上下文变量 / `INPUT`-固定输入 |

---

### 4. COLLECT_DIGITS - 收号节点

收集用户按键输入（DTMF 信号）。

**JSON 结构：**
```json
{
  "id": "collect-node-1",
  "position": { "x": 100, "y": 200 },
  "data": {
    "moduleType": "collect_digits",
    "moduleName": "输入分机号",
    "timeout": 10,
    "maxDigits": 6
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`collect_digits` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.timeout | number | 否 | 超时时间（秒） |
| data.maxDigits | number | 否 | 最大收号位数 |

---

### 5. BRANCH - 分支节点

条件分支判断节点。

**JSON 结构：**
```json
{
  "id": "branch-node-1",
  "position": { "x": 100, "y": 250 },
  "data": {
    "moduleType": "branch",
    "moduleName": "VIP 判断",
    "conditions": [
      { "id": "cond-1", "text": "VIP 用户" },
      { "id": "cond-2", "text": "普通用户" }
    ]
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`branch` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.conditions | array | 是 | 条件列表 |
| data.conditions[].id | string | 是 | 条件 ID |
| data.conditions[].text | string | 是 | 条件描述 |

---

### 6. PLAYBACK - 放音节点

播放语音文件。

**JSON 结构：**
```json
{
  "id": "playback-node-1",
  "position": { "x": 100, "y": 300 },
  "data": {
    "moduleType": "playback",
    "moduleName": "播放欢迎语",
    "audioFile": "/audio/welcome.wav"
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`playback` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.audioFile | string | 是 | 音频文件路径 |

---

### 7. TRANSFER - 转人工节点

转接人工坐席。

**JSON 结构：**
```json
{
  "id": "transfer-node-1",
  "position": { "x": 100, "y": 350 },
  "data": {
    "moduleType": "transfer",
    "moduleName": "转接 VIP 队列",
    "queueId": "vip-queue-01"
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`transfer` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.queueId | string | 是 | 队列 ID |

---

### 8. SUB_FLOW - 子流程节点

调用另一个子流程。

**JSON 结构：**
```json
{
  "id": "subflow-node-1",
  "position": { "x": 100, "y": 400 },
  "data": {
    "moduleType": "sub_flow",
    "moduleName": "身份验证子流程",
    "subFlowKey": "auth-flow-001"
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`sub_flow` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.subFlowKey | string | 是 | 子流程 key |

---

### 9. VARIABLE_SETTING - 变量设置节点

设置流程变量。

**JSON 结构：**
```json
{
  "id": "var-node-1",
  "position": { "x": 100, "y": 450 },
  "data": {
    "moduleType": "variable_setting",
    "moduleName": "设置用户等级",
    "variables": [
      {
        "name": "userLevel",
        "value": "VIP",
        "type": "STRING"
      }
    ]
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 节点唯一标识 |
| position | object | 是 | 画布坐标位置 |
| data.moduleType | string | 是 | 固定值：`variable_setting` |
| data.moduleName | string | 是 | 节点显示名称 |
| data.variables | array | 是 | 变量列表 |
| data.variables[].name | string | 是 | 变量名 |
| data.variables[].value | string | 是 | 变量值 |
| data.variables[].type | string | 是 | 变量类型 |

---

## 边定义 (Edge)

### 1. 无条件边

无条件连接两个节点。

**JSON 结构：**
```json
{
  "source": { "cell": "node-a" },
  "target": { "cell": "node-b" },
  "data": {}
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| source.cell | string | 是 | 源节点 ID |
| target.cell | string | 是 | 目标节点 ID |

---

### 2. 条件边

基于条件评估结果决定是否跳转。

**JSON 结构：**
```json
{
  "source": { "cell": "branch-node-1" },
  "target": { "cell": "node-b" },
  "data": {
    "sourcePortData": {
      "moduleType": "branch",
      "conditionType": "custom",
      "text": "VIP 用户",
      "leftParam": {
        "paramSource": "CONTEXT",
        "paramCode": "userLevel"
      },
      "middleSymbol": "==",
      "rightParam": {
        "paramSource": "CONSTANT",
        "paramCode": "VIP"
      }
    }
  }
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| source.cell | string | 是 | 源节点 ID |
| target.cell | string | 是 | 目标节点 ID |
| data.sourcePortData.moduleType | string | 是 | 固定值：`branch` |
| data.sourcePortData.conditionType | string | 是 | `custom`-自定义条件 / `default`-默认分支 |
| data.sourcePortData.text | string | 是 | 条件描述 |
| data.sourcePortData.leftParam | object | 否 | 左操作数 |
| data.sourcePortData.leftParam.paramSource | string | 是 | `CONTEXT`-上下文 / `CONSTANT`-常量 |
| data.sourcePortData.leftParam.paramCode | string | 是 | 参数编码 |
| data.sourcePortData.middleSymbol | string | 否 | 操作符：`==`, `!=`, `>`, `<` 等 |
| data.sourcePortData.rightParam | object | 否 | 右操作数 |

---

## 数据库映射

节点数据存储在 `ivr_flow_nodes` 表中：

| 表字段 | 对应 JSON 路径 | 说明 |
|--------|---------------|------|
| node_key | id | 节点唯一标识 |
| node_name | data.moduleName | 节点名称 |
| type | data.moduleType | 节点类型 |
| position | position | 画布坐标 |
| basic_param | data | 节点基础参数（JSON 字符串） |
| action | action | 节点动作配置（JSON 字符串） |

**action 字段说明：**
- 存储节点的条件分支配置
- 格式为嵌套 JSON：`{conditionText: {field, value, operator, next_node, priority}}`
- 由边定义中的条件信息聚合生成

**basic_param 字段说明：**
- 存储节点特定的配置参数
- 如 `collect_digits` 的 `timeout`、`maxDigits`
- 如 `playback` 的 `audioFile`
- 如 `transfer` 的 `queueId`

---

## 附录：枚举定义

**FlowNodeModuleType 枚举** (cn.caijiajia.callcenterivr.common.enums)

```java
START("start", "开始"),
END("end", "结束"),
GOTO("goto", "跳转"),
NORMAL_END("normal_end", "结束"),
FUNCTION("function", "函数"),
COLLECT_DIGITS("collect_digits", "收号"),
BRANCH("branch", "分支"),
PLAYBACK("playback", "放音"),
SUB_FLOW("sub_flow", "子流程"),
TRANSFER("transfer", "转人工"),
VARIABLE_SETTING("variable_setting", "变量设置");
```
