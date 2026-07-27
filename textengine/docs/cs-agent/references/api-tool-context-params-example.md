# API 工具上下文参数注入示例

## 功能说明

在 API 工具配置中，可以通过 `contextParams` 字段从 AgentContext 中自动注入 UID 参数，无需 LLM 输出该参数。

## 支持的上下文字段

| 字段名 | 说明 | 类型 | 示例值 |
|--------|------|------|--------|
| `uid` | 用户ID | String | "user_456" |

## 配置示例

### YAML 配置格式

```yaml
cs:
  agent:
    tools:
      base-url: "http://api.example.com"
      timeout-seconds: 3
      definitions: |
        [
          {
            "name": "query_user_info",
            "description": "查询用户信息",
            "http": {
              "method": "POST",
              "path": "/api/user/info"
            },
            "contextParams": {
              "uid": "uid"
            },
            "parameters": [
              {
                "name": "query_type",
                "type": "string",
                "required": true,
                "description": "查询类型：basic（基本信息）、detail（详细信息）"
              }
            ]
          }
        ]
```

### JSON 配置格式（用于 @DynamicValue）

```json
[
  {
    "name": "query_user_info",
    "description": "查询用户信息",
    "http": {
      "method": "POST",
      "path": "/api/user/info"
    },
    "contextParams": {
      "uid": "uid"
    },
    "parameters": [
      {
        "name": "query_type",
        "type": "string",
        "required": true,
        "description": "查询类型：basic（基本信息）、detail（详细信息）"
      }
    ]
  }
]
```

## 执行流程

### 1. LLM 输出

LLM 只需要输出 `query_type` 参数：

```json
{
  "query_type": "detail"
}
```

### 2. 参数合并

ToolRegistry 会自动从 AgentContext 中提取 `userId`，并合并到请求参数中：

```json
{
  "query_type": "detail",
  "uid": "user_456"
}
```

### 3. HTTP 请求

最终发送的 HTTP 请求：

```http
POST /api/user/info HTTP/1.1
Host: api.example.com
Content-Type: application/json

{
  "query_type": "detail",
  "uid": "user_456"
}
```

## 参数优先级

参数合并的优先级（从低到高）：

1. **LLM 参数** - LLM 输出的参数
2. **上下文参数** - 从 AgentContext 注入的 UID（`contextParams`）
3. **固定参数** - YAML 配置的固定参数（`fixedParams`）

如果同名参数在多个来源中存在，后面的会覆盖前面的。

## 完整示例

### 场景：查询用户VIP信息

```json
{
  "name": "query_vip_info",
  "description": "查询用户VIP会员信息，包括等级、到期时间、权益等",
  "http": {
    "method": "POST",
    "path": "/vip/query"
  },
  "contextParams": {
    "userId": "uid"
  },
  "fixedParams": {
    "source": "cs_agent",
    "version": "1.0"
  },
  "parameters": [
    {
      "name": "include_benefits",
      "type": "boolean",
      "required": false,
      "description": "是否包含权益详情"
    }
  ]
}
```

### LLM 调用

```
用户问：我的VIP会员还有多久到期？

LLM 输出：
{
  "tool": "query_vip_info",
  "arguments": {
    "include_benefits": false
  }
}
```

### 实际 HTTP 请求

```json
{
  "include_benefits": false,
  "userId": "user_456",
  "source": "cs_agent",
  "version": "1.0"
}
```

## 注意事项

1. **上下文可用性**：确保在工具执行时 AgentContext 已通过 AgentContextHolder 设置
2. **字段名大小写**：contextParams 的值（"uid"）不区分大小写
3. **空值处理**：如果 AgentContext.userId 为空，该参数不会被注入
4. **日志记录**：注入的 UID 参数会在 DEBUG 级别日志中记录

## 错误处理

### AgentContext 未设置

```
WARN  ToolRegistry - AgentContext 未设置，无法提取上下文参数
```

此时工具仍会执行，但不会注入 UID 参数。

### userId 为空

```
WARN  ToolRegistry - AgentContext.userId 为空，无法注入 UID 参数
```

AgentContext 中 userId 为 null 时会记录警告，该参数不会被注入。

### 不支持的上下文字段

```
WARN  ToolRegistry - 不支持的上下文字段: contextField=sessionId, 仅支持 'uid'
```

配置了不支持的字段名时会记录警告，但不会影响其他参数的注入。

## 最佳实践

1. **明确参数来源**：在工具描述中说明 UID 参数由系统自动注入，避免 LLM 尝试输出该参数
2. **使用固定参数**：对于固定不变的参数（如 source、version），使用 `fixedParams` 而非 `contextParams`
3. **参数命名**：API 参数名（contextParams 的 key）应与后端接口保持一致
4. **日志监控**：关注 UID 参数注入的日志，及时发现配置问题