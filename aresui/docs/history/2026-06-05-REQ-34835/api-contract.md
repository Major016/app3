# REQ-34835 API Contract（接口定义）

> 由 api-parse 生成
> 数据来源：API Center — TASK-202606010001（DR-6123）
> 生成日期：2026-06-05

---

## 接口概览

| # | 接口名称 | 方法 | 路径 | 状态 |
|---|----------|------|------|------|
| 1 | 运营商配置列表查询 | GET | `/ares/api/workPhone/carrier/configs` | DESIGN |
| 2 | 运营商电话查询发起 | POST | `/ares/api/workPhone/carrier/call` | DESIGN |
| 3 | 运营商短信查询发起 | POST | `/ares/api/workPhone/carrier/sms` | DESIGN |

---

## 接口详情

### 1. 运营商配置列表查询

| 属性 | 值 |
|------|----|
| 路径 | `/ares/api/workPhone/carrier/configs` |
| 方法 | `GET` |
| 接口 ID | `190b0871` |
| 版本 | V0.1 |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| channel | string | 是 | 渠道类型：`CALL`（电话查询）或 `SMS`（短信查询） |

**响应体（HTTP 200）**

返回数组，每项结构如下：

| 参数名 | 类型 | 说明 |
|--------|------|------|
| carrierCode | string | 运营商编码，如 `CMCC`、`CU` |
| carrierName | string | 运营商名称，如 `中国移动`、`中国联通` |

**响应示例**
```json
[
    {
        "carrierCode": "CMCC",
        "carrierName": "中国移动"
    },
    {
        "carrierCode": "CU",
        "carrierName": "中国联通"
    }
]
```

---

### 2. 运营商电话查询发起

| 属性 | 值 |
|------|----|
| 路径 | `/ares/api/workPhone/carrier/call` |
| 方法 | `POST` |
| 接口 ID | `d4fdb4bc` |
| 版本 | V0.1 |

**请求体（application/json）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| carrierCode | string | 是 | 运营商编码，来自接口 1 返回的 `carrierCode` |

**请求示例**
```json
{
  "carrierCode": "CMCC"
}
```

**响应体（HTTP 200）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| requestId | string | 请求流水号 |

**响应示例**
```json
{
    "requestId": "8c6a6d92-7db5-4f7f-8a2a-2f8a3f67f001"
}
```

---

### 3. 运营商短信查询发起

| 属性 | 值 |
|------|----|
| 路径 | `/ares/api/workPhone/carrier/sms` |
| 方法 | `POST` |
| 接口 ID | `514843fe` |
| 版本 | V0.1 |

**请求体（application/json）**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| carrierCode | string | 是 | 运营商编码，来自接口 1 返回的 `carrierCode` |
| content | string | 是 | 短信查询内容，如 `CXYE`、余额、流量等；最多 200 字 |

**请求示例**
```json
{
  "carrierCode": "CMCC",
  "content": "CXYE"
}
```

**响应体（HTTP 200）**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| requestId | string | 请求流水号 |

**响应示例**
```json
{
    "requestId": "6a5ccf6a-2f5d-49f2-b6ff-1f6e3c9e8801"
}
```

---

## 备注

- 三个接口均属于 `ares` context，需经过统一 HTTP 收口（`src/utils/net.service.ts`）调用。
- 接口 1 的 `channel` 参数决定返回哪个渠道的运营商列表，电话查询和短信查询各自传对应值，两个 tab 复用同一接口。
- 接口 2、3 的 `reqBody` 在 API Center 中以 schema description 示例 JSON 形式定义，未录入结构化字段，字段定义以示例 JSON 为准。
