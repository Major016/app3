# TextEngine API设计文档

> 基于实际代码生成 - 最后更新: 2026-03-05

## 一、API概述

TextEngine提供OpenAI协议兼容的REST API接口，支持流式和非流式对话完成。

**基础路径**: `/openai/v1/`  
**认证方式**: Bearer Token (API Key)  
**内容类型**: `application/json`  
**流式类型**: `text/event-stream`

## 二、认证

### 2.1 API Key格式

```
格式: sk-{accessor_code}_{random}
示例: sk-myaccessor_a1b2c3d4e5f6g7h8
```

### 2.2 请求头

```http
Authorization: Bearer {api_key}
Content-Type: application/json
```

### 2.3 认证流程

```
1. 从Header提取API Key (去除"Bearer "前缀)
2. AuthService.authenticateByApiKey(accessorCode, apiKey)
   - 从CacheService获取AccessorInfo
   - 校验apiKey是否匹配
3. AuthService.checkModelAuth(accessorCode, robotUuid)
   - 检查接入方是否有该模型(robot)的授权
```

## 三、核心API

### 3.1 聊天完成 (Chat Completions)

#### 接口信息

```
POST /openai/v1/chat/completions
Controller: OpenAIController.chatCompletions()
```

#### 请求参数 (ChatCompletionReq)

```json
{
  "model": "robot-uuid-001",
  "messages": [
    {
      "role": "system",
      "content": "你是一个智能助手"
    },
    {
      "role": "user",
      "content": "你好"
    }
  ],
  "stream": false,
  "extendData": {
    "sessionId": "sess-123",
    "messageId": "msg-456",
    "userData": {
      "customField": "value"
    }
  }
}
```

**参数说明:**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|-----|------|
| model | String | 是 | 机器人UUID (对应robotUuid) |
| messages | Array | 是 | 消息列表 (role: system/user/assistant) |
| stream | Boolean | 否 | 是否流式返回 (默认false) |
| extendData | JSON | 否 | 扩展数据 (包含sessionId, messageId等) |

**消息对象 (Message):**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|-----|------|
| role | String | 是 | 角色: system/user/assistant |
| content | String | 是 | 消息内容 |
| name | String | 否 | 消息名称 (可选) |

#### 非流式响应 (stream=false)

```json
{
  "id": "chatcmpl-550e8400-e29b",
  "object": "chat.completion",
  "created": 1709622000,
  "model": "robot-uuid-001",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "你好！我是AI助手，有什么可以帮您的吗？"
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 20,
    "completion_tokens": 15,
    "total_tokens": 35
  }
}
```

**响应字段:**

| 字段 | 类型 | 说明 |
|-----|------|------|
| id | String | 响应ID (robotChatUuid) |
| object | String | "chat.completion" |
| created | Long | Unix时间戳 (秒) |
| model | String | 使用的模型ID |
| choices[].message | Object | 完整的助手消息 |
| choices[].finish_reason | String | "stop" (正常结束) |
| usage | Object | Token使用统计 (可选) |

#### 流式响应 (stream=true)

**Content-Type**: `text/event-stream`

**响应格式 (SSE):**

```
data: {"id":"chatcmpl-xxx","object":"chat.completion.chunk","created":1709622000,"model":"robot-uuid-001","choices":[{"index":0,"delta":{"role":"assistant","content":"你"},"finish_reason":null}]}

data: {"id":"chatcmpl-xxx","object":"chat.completion.chunk","created":1709622000,"model":"robot-uuid-001","choices":[{"index":0,"delta":{"content":"好"},"finish_reason":null}]}

data: {"id":"chatcmpl-xxx","object":"chat.completion.chunk","created":1709622000,"model":"robot-uuid-001","choices":[{"index":0,"delta":{"content":"！"},"finish_reason":null}]}

data: {"id":"chatcmpl-xxx","object":"chat.completion.chunk","created":1709622000,"model":"robot-uuid-001","choices":[{"index":0,"delta":{"content":""},"finish_reason":"stop"}]}

data: [DONE]
```

**流式分片字段:**

| 字段 | 类型 | 说明 |
|-----|------|------|
| object | String | "chat.completion.chunk" |
| choices[].delta | Object | 增量内容 (非完整message) |
| choices[].finish_reason | String | null (进行中) / "stop" (最后一个分片) |

**特殊处理:**
- 第一个分片: 包含`role: "assistant"`
- 中间分片: 仅包含`content`增量
- 最后分片: `content: ""`, `finish_reason: "stop"`
- 完成标记: `data: [DONE]`

**情绪模板 (第一个分片):**
```
如果检测到情绪, 第一个分片的content格式为:
"{{emotion=happy}}你好！"
```

### 3.2 开场白生成 (Greeting)

#### 接口信息

```
POST /openai/v1/greeting/generate
Controller: GreetingController.generate()
```

#### 请求参数 (GreetingReq)

```json
{
  "scene": "INTENTION",
  "queue": "queue-001",
  "historyCommunication": "[{\"role\":\"user\",\"content\":\"历史消息\"}]",
  "customerInformation": "{\"name\":\"张三\",\"phone\":\"138xxx\"}",
  "isApi": "Y"
}
```

**参数说明:**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|-----|------|
| scene | String | 是 | 场景类型 (对应IntentionRobotScene枚举) |
| queue | String | 是 | 队列标识 |
| historyCommunication | String | 否 | 历史对话JSON数组字符串 |
| customerInformation | String | 否 | 客户信息JSON字符串 |
| isApi | String | 否 | 是否API调用 (Y/N) |

#### 响应

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "content": "{{emotion=neutral}}您好，请问有什么可以帮您？"
  }
}
```

**说明**: 返回的content包含情绪模板，格式同流式响应的第一个分片。

## 四、错误处理

### 4.1 错误响应格式

**OpenAI兼容格式:**

```json
{
  "error": {
    "message": "API Key无效",
    "type": "invalid_request_error",
    "code": "invalid_api_key"
  }
}
```

### 4.2 错误码列表

| HTTP状态码 | 错误码 | 说明 | 原因 |
|-----------|-------|------|------|
| 400 | MISSING_PARAM | 缺少必填参数 | model或messages为空 |
| 401 | INVALID_API_KEY | API Key无效 | 认证失败 |
| 403 | INSUFFICIENT_PERMISSIONS | 权限不足 | 模型未授权 |
| 500 | INTERNAL_SERVER_ERROR | 服务器内部错误 | 系统异常 |

### 4.3 流式错误响应

```json
{
  "id": "chatcmpl-xxx",
  "object": "chat.completion.chunk",
  "choices": [{
    "index": 0,
    "delta": {
      "role": "assistant",
      "content": "[系统错误] CjjServerException: 详细错误信息 [ChatCompletionEngineService.convertStream:362]"
    },
    "finish_reason": "error"
  }]
}
```

## 五、扩展数据 (extendData)

### 5.1 标准字段

**请求时可携带:**
```json
{
  "extendData": {
    "sessionId": "自定义会话ID",
    "messageId": "自定义消息ID",
    "userData": {
      "任意自定义字段": "值"
    }
  }
}
```

**说明:**
- `sessionId`: 如果不传，系统自动生成
- `messageId`: 如果不传，系统自动生成
- `userData`: 自定义数据，会保存到TextEngineMessage.extendedData字段

### 5.2 Context内部扩展字段

**系统内部使用 (ExtendDataParams常量):**

| 字段 | 类型 | 说明 |
|-----|------|------|
| CURR_MSG_DB | TextEngineMessage | 当前消息DB对象 |
| EMOTION | String | 检测到的情绪 |
| INTENTION | String | 检测到的意图 |
| HANGUP_FLAG | Boolean | 挂断标志 |

## 六、调用示例

### 6.1 Java (OkHttp)

```java
OkHttpClient client = new OkHttpClient();

String json = """
{
  "model": "robot-001",
  "messages": [
    {"role": "user", "content": "你好"}
  ],
  "stream": false
}
""";

Request request = new Request.Builder()
    .url("http://localhost:8080/openai/v1/chat/completions")
    .header("Authorization", "Bearer sk-accessor_apikey123")
    .post(RequestBody.create(json, MediaType.parse("application/json")))
    .build();

try (Response response = client.newCall(request).execute()) {
    System.out.println(response.body().string());
}
```

### 6.2 curl (非流式)

```bash
curl -X POST http://localhost:8080/openai/v1/chat/completions \
  -H "Authorization: Bearer sk-accessor_apikey123" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "robot-001",
    "messages": [
      {"role": "user", "content": "你好"}
    ],
    "stream": false
  }'
```

### 6.3 curl (流式)

```bash
curl -N -X POST http://localhost:8080/openai/v1/chat/completions \
  -H "Authorization: Bearer sk-accessor_apikey123" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "robot-001",
    "messages": [
      {"role": "user", "content": "你好"}
    ],
    "stream": true
  }'
```

**注意**: `-N` 参数禁用缓冲，实时输出SSE事件。

### 6.4 Python

```python
import requests
import json

url = "http://localhost:8080/openai/v1/chat/completions"
headers = {
    "Authorization": "Bearer sk-accessor_apikey123",
    "Content-Type": "application/json"
}
data = {
    "model": "robot-001",
    "messages": [
        {"role": "user", "content": "你好"}
    ],
    "stream": False
}

response = requests.post(url, headers=headers, json=data)
print(response.json())
```

**流式示例:**
```python
response = requests.post(url, headers=headers, json=data, stream=True)
for line in response.iter_lines():
    if line:
        print(line.decode('utf-8'))
```

## 七、注意事项

1. **model字段**: 实际对应数据库中的`robotUuid`字段，不是传统的模型名称
2. **sessionId**: 用于会话管理，相同sessionId的请求会关联历史消息
3. **流式超时**: SseEmitter超时时间为5秒，长时间无响应会自动关闭
4. **情绪模板**: 格式为`{{emotion=xxx}}内容`，客户端需要解析处理
5. **异步保存**: 流式模式下，完整内容是异步保存到数据库的
6. **客户端断开**: 服务端会检测"broken pipe"和"connection reset"错误，自动停止推送
7. **并发控制**: 每个accessor有单独的认证和授权配置，需提前在数据库配置

## 八、与OpenAI官方API的差异

| 特性 | OpenAI官方 | TextEngine |
|-----|-----------|-----------|
| model字段 | 模型名称 (gpt-3.5-turbo) | 机器人UUID |
| 认证 | 固定API Key | accessor_code + API Key |
| 流式完成标记 | data: [DONE] | data: [DONE] (兼容) |
| 扩展字段 | 无 | extendData (sessionId, userData等) |
| 情绪识别 | 无 | 支持 (emotion字段和模板) |
| 意图识别 | 无 | 支持 (intention字段) |
| 使用统计 | usage字段 | usage字段 (可选) |

## 九、最佳实践

1. **会话管理**: 使用相同sessionId维护多轮对话上下文
2. **错误重试**: 遇到5xx错误可以重试，4xx错误需要修正请求参数
3. **流式处理**: 客户端需要正确处理SSE事件流，逐行读取
4. **超时设置**: 建议客户端设置合理的超时时间 (30-60秒)
5. **日志追踪**: 可通过extendData.messageId进行问题排查
6. **认证缓存**: 接入方信息会被Caffeine缓存，修改后可能有延迟
