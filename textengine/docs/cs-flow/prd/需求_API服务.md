# API 服务需求

## 概述

API 服务不做状态管理，YAML 配置始终可编辑。修改和删除为危险操作，需二次确认。

## YAML 配置结构

```yaml
code: <服务唯一标识>             # 必填，全局唯一，创建后不可修改；命名规范见下
desc: <服务描述>                 # 必填
appName: <应用标识>              # 必填，网关路由标识；完整调用地址 = http://<gateway>/<appName>/<url>
method: GET | POST               # 必填，HTTP 请求方法
url: <接口地址>                  # 必填
timeout: <超时毫秒>              # 可选，默认 3000

input:                           # 入参列表，可为空
  - name: <参数名>               # 必填
    type: <类型>                 # 必填，见「字段类型」
    required: true | false       # 必填，是否必传参数
    desc: <描述>                 # 必填，辅助 LLM 理解语义

output:                          # 出参定义，可为空；支持字段列表或顶层响应体 schema
  - name: <字段名>               # 必填
    type: <类型>                 # 必填
    desc: <描述>                 # 必填
    items:                       # 仅 array 类型时填写，描述数组元素结构
      type: object
      properties:
        - name: <字段名>
          type: <类型>
          desc: <描述>
    properties:                  # 仅 object 类型时填写，描述对象字段结构
      - name: <字段名>
        type: <类型>
        desc: <描述>
```

当接口响应 JSON Body 顶层就是数组或对象，而不是具名字段对象时，`output` 可直接写成单个响应体 schema：

```yaml
output:
  type: array
  desc: <响应体描述>
  items:
    type: object
    properties:
      - name: <字段名>
        type: <类型>
        desc: <描述>
```

顶层响应体 schema 不填写 `name`。运行时直接写入 `svc.{service}.output`，数组元素通过下标访问，例如 `svc.rCmnUserTags.output[0].tagValue`。

### 字段类型

| 类型 | 说明 |
|---|---|
| `string` | 字符串 |
| `number` | 数值 |
| `boolean` | 布尔值 |
| `array` | 数组，需配合 `items` 描述元素结构 |
| `object` | 对象，需配合 `properties` 描述字段结构 |

### 字段命名规范

所有字段名（含 input/output 字段列表中的 `name`）统一使用 **camelCase**（小驼峰），例如 `orderNo`、`refundAmount`、`orderList`。顶层响应体 schema 不需要 `name`。

**array 示例**（元素为对象）：

```yaml
output:
  - name: orderList
    type: array
    desc: 订单列表
    items:
      type: object
      properties:
        - name: orderNo
          type: string
          desc: 订单号
        - name: payAmount
          type: number
          desc: 支付金额
```

**顶层 array 响应体示例**（接口响应 Body 直接是数组）：

```yaml
output:
  type: array
  desc: 用户标签特征列表
  items:
    type: object
    properties:
      - name: tagName
        type: string
        desc: 查询的特征名称
      - name: tagValue
        type: string
        desc: 对应的特征值
```

对应变量路径示例：

```text
svc.rCmnUserTags.output[0].tagValue
```

**object 示例**：

```yaml
output:
  - name: userInfo
    type: object
    desc: 用户信息
    properties:
      - name: name
        type: string
        desc: 姓名
      - name: level
        type: number
        desc: 会员等级
```

### 命名规范

| 前缀 | 含义 | 示例 |
|---|---|---|
| `r` | 读服务（查询类，不修改数据） | `rVasOrderList` |
| `w` | 写服务（写入类，会修改数据） | `wVasSubmitRefund` |

服务编码使用 **camelCase**（小驼峰），以 `r` 或 `w` 开头，后接业务域编码首字母大写形式，例如 `rVasOrderList`、`wVasSubmitRefund`。

## 请求方式与参数

- **GET** 请求：参数通过 URL Query 传递
- **POST** 请求：参数通过 Request Body（JSON）传递
- **响应**：统一返回 JSON Body，由 output 定义字段结构；output 可描述具名字段对象，也可描述顶层 object / array 响应体

## 保存校验

- YAML 格式解析失败时不允许保存，提示语法错误
- `code` 不能为空，且不可修改（与原值不一致则拦截）
- `method` 必须为 GET 或 POST
- `url` 不能为空
- `output` 为字段列表时，每个字段必须填写 `name`
- `output` 为顶层响应体 schema 时，不填写 `name`，仅允许单个 schema 对象
- 新建时 code 不允许与已有服务重复

## 操作

| 操作 | 二次确认 | 确认提示 |
|---|---|---|
| 新建 | 否 | — |
| 修改（保存） | 是 | 修改后将影响引用该服务的流程，确认保存？ |
| 删除 | 是 | 删除后不可恢复，确认删除？ |

新建服务时仅填写服务编码；服务描述、应用名、请求方法、接口地址、超时、入参、出参等字段在 YAML 配置中继续维护。

## 页面展示

### API 服务列表

列表展示字段：

| 字段 | 说明 |
|---|---|
| 服务名称 | 服务 code |
| 服务描述 | YAML 中的 `desc` |
| 业务域 | 根据服务 code 的业务域前缀识别 |
| 关联流程数 | 引用该服务的流程数量 |
| 操作人 | 最近一次操作人 |
| 操作时间 | 最近一次操作时间 |

列表支持按服务名称或服务描述搜索，支持按业务域筛选。

### API 服务详情

- 面包屑展示当前位置：`Flow Engine / API 服务 / {服务名}`。
- 详情页不额外展示页面标题，避免与面包屑和 YAML 配置重复。
- 主体展示 YAML 配置编辑区和保存操作。
- 侧栏展示关联流程列表。
- 不单独展示“基本信息”面板；`appName`、`method`、`url`、`timeout` 等基础信息以 YAML 配置为准。

## 关联流程

### 数据来源

扫描所有流程的**生效版本**（非已废弃状态的版本）YAML，提取 `callApi` 节点中的 `service` 字段，建立服务 → 流程的引用关系。
