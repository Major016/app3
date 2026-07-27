# CsAgent API 调用文档

## 概述

本文档描述如何调用 TextEngine 的 OpenAI 兼容接口，使请求路由到 `CsAgentRobotExecutor` 执行器，实现基于 Langchain4j 的客服 Agent 对话功能。

---

## 接口信息

### 基本信息

| 项目 | 内容 |
|------|------|
| **接口路径** | `/openai/v1/chat/completions` |
| **请求方法** | POST |
| **Content-Type** | `application/json` |
| **响应格式** | JSON（非流式）或 SSE（流式） |

在接口路径上拼接参数 ?r_c=SH_CHAT_BOT_FLOW 作为 accessor_code 参数传递

### 请求头

| Header 名称 | 类型 | 必填 | 说明 | 示例值 |
|------------|------|------|------|--------|
| `api-key` | String | 是 | API 密钥，用于身份认证 | `your-api-key-here` |
| `Content-Type` | String | 是 | 请求体格式 | `application/json` |

---

## 请求参数

### 请求体结构

```json
{
  "model": "cs-agent-robot",
  "messages": [
    {
      "role": "user",
      "content": "你好，我想咨询一下产品信息"
    }
  ],
  "stream": false,
  "extend_data": {
    "instanceId": "session-12345",
    "sentenceId": "msg-67890",
    "userData": {
      "uid": "dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09"
    }
  }
}
```

### 参数说明

#### 核心参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| `model` | String | 是 | 机器人模型标识（robotUuid），需在数据库中配置且 `robot_type` 为 `INNER_AGENT` |
| `messages` | Array | 是 | 对话消息列表，至少包含一条消息 |
| `stream` | Boolean | 否 | 是否流式返回，默认 `false` |
| `extend_data` | Object | 是 | 扩展数据，包含会话信息和用户数据 |

#### messages 数组元素

| 字段 | 类型 | 必填 | 说明 | 可选值 |
|------|------|------|------|--------|
| `role` | String | 是 | 消息角色 | `system`、`user`、`assistant` |
| `content` | String | 是 | 消息内容 | 任意文本 |
| `name` | String | 否 | 消息发送者名称 | 任意字符串 |

#### extend_data 扩展数据（ALI_ICE 接入方）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `instanceId` | String | 是 | 会话实例ID，用于标识唯一会话（映射为 `sessionId`） |
| `sentenceId` | String | 是 | 消息句子ID，用于标识唯一消息（映射为 `messageId`） |
| `userData` | Object | 是 | 用户自定义数据 |
| `userData.uid` | String | 是 | 用户唯一标识，固定值：`dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09` |

---

## 路由配置

### 数据库配置

为了让请求路由到 `CsAgentRobotExecutor`，需要在 `text_engine_robot` 表中配置机器人信息：

```sql
INSERT INTO text_engine_robot (
    robot_name,
    robot_uuid,
    robot_type,
    status,
    remark,
    is_deleted,
    created_by,
    updated_by,
    created_at,
    updated_at
) VALUES (
    '客服Agent机器人',                    -- 机器人名称
    'cs-agent-robot',                    -- 机器人UUID（对应请求中的 model 参数）
    'INNER_AGENT',                       -- 机器人类型（关键：必须为 INNER_AGENT）
    'ENABLED',                           -- 状态：启用
    '基于Langchain4j的客服Agent',        -- 备注
    0,                                   -- 未删除
    'admin',                             -- 创建人
    'admin',                             -- 修改人
    NOW(),                               -- 创建时间
    NOW()                                -- 更新时间
);
```

### 接入方授权配置

需要在 `text_engine_accessor` 和 `text_engine_accessor_robot_auth` 表中配置接入方和授权关系：

```sql
-- 1. 配置接入方（如果不存在）
INSERT INTO text_engine_accessor (
    accessor_code,
    accessor_name,
    api_key,
    status,
    is_deleted,
    created_by,
    updated_by,
    created_at,
    updated_at
) VALUES (
    'ALI_ICE',                           -- 接入方代码
    '阿里智能语音',                       -- 接入方名称
    'your-api-key-here',                 -- API密钥（对应请求头中的 api-key）
    'ENABLED',                           -- 状态：启用
    0,                                   -- 未删除
    'admin',                             -- 创建人
    'admin',                             -- 修改人
    NOW(),                               -- 创建时间
    NOW()                                -- 更新时间
);

-- 2. 配置接入方与机器人的授权关系
INSERT INTO text_engine_accessor_robot_auth (
    accessor_id,                         -- 接入方ID（从上面查询）
    accessor_code,                       -- 接入方代码
    robot_uuid,                          -- 机器人UUID
    is_deleted,
    created_by,
    updated_by,
    created_at,
    updated_at
) VALUES (
    1,                                   -- 接入方ID（需要根据实际情况调整）
    'ALI_ICE',                           -- 接入方代码
    'cs-agent-robot',                    -- 机器人UUID
    0,                                   -- 未删除
    'admin',                             -- 创建人
    'admin',                             -- 修改人
    NOW(),                               -- 创建时间
    NOW()                                -- 更新时间
);
```

---

## 响应格式

### 非流式响应（stream=false）

```json
{
  "id": "robot-chat-uuid-12345",
  "object": "chat.completion",
  "created": 1709481600,
  "model": "cs-agent-robot",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "您好！我是客服助手，很高兴为您服务。请问您想了解哪方面的产品信息呢？"
      },
      "finish_reason": "stop"
    }
  ]
}
```

### 流式响应（stream=true）

流式响应使用 Server-Sent Events (SSE) 格式，每个事件包含一个增量数据块：

```
event: message
data: {"id":"robot-chat-uuid-12345","object":"chat.completion.chunk","created":1709481600,"model":"cs-agent-robot","choices":[{"index":0,"delta":{"role":"assistant","content":"您好"},"finish_reason":null}]}

event: message
data: {"id":"robot-chat-uuid-12345","object":"chat.completion.chunk","created":1709481600,"model":"cs-agent-robot","choices":[{"index":0,"delta":{"role":"assistant","content":"！"},"finish_reason":null}]}

event: message
data: {"id":"robot-chat-uuid-12345","object":"chat.completion.chunk","created":1709481600,"model":"cs-agent-robot","choices":[{"index":0,"delta":{"role":"assistant","content":"我是客服助手"},"finish_reason":"stop"}]}

event: done
data: [DONE]
```

### 响应字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | String | 对话记录UUID |
| `object` | String | 对象类型：`chat.completion`（非流式）或 `chat.completion.chunk`（流式） |
| `created` | Long | 创建时间戳（秒） |
| `model` | String | 使用的模型标识 |
| `choices` | Array | 响应选项列表 |
| `choices[].index` | Integer | 选项索引 |
| `choices[].message` | Object | 完整消息（非流式） |
| `choices[].delta` | Object | 增量消息（流式） |
| `choices[].finish_reason` | String | 结束原因：`stop`（正常结束）、`null`（未结束） |

---

## 错误响应

### 错误格式

```json
{
  "error": {
    "message": "错误描述信息",
    "type": "invalid_request_error",
    "code": "invalid_api_key"
  }
}
```

### 常见错误码

| HTTP 状态码 | error.code | error.type | 说明 |
|------------|------------|------------|------|
| 400 | `missing_param` | `invalid_request_error` | 缺少必传参数（model、messages） |
| 401 | `invalid_api_key` | `authentication_error` | API Key 无效或未携带 |
| 403 | `insufficient_permissions` | `permission_error` | 模型未授权 |
| 500 | `internal_error` | `server_error` | 服务端内部错误 |

---

## 调用示例

### cURL 示例（非流式）

```bash
curl -X POST 'http://localhost:8080/openai/v1/chat/completions' \
  -H 'Content-Type: application/json' \
  -H 'api-key: your-api-key-here' \
  -d '{
    "model": "cs-agent-robot",
    "messages": [
      {
        "role": "user",
        "content": "你好，我想咨询一下产品信息"
      }
    ],
    "stream": false,
    "extend_data": {
      "instanceId": "session-12345",
      "sentenceId": "msg-67890",
      "userData": {
        "uid": "dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09"
      }
    }
  }'
```

### cURL 示例（流式）

```bash
curl -X POST 'http://localhost:8080/openai/v1/chat/completions' \
  -H 'Content-Type: application/json' \
  -H 'api-key: your-api-key-here' \
  -H 'Accept: text/event-stream' \
  -d '{
    "model": "cs-agent-robot",
    "messages": [
      {
        "role": "user",
        "content": "你好，我想咨询一下产品信息"
      }
    ],
    "stream": true,
    "extend_data": {
      "instanceId": "session-12345",
      "sentenceId": "msg-67890",
      "userData": {
        "uid": "dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09"
      }
    }
  }'
```

### Java 示例（使用 OkHttp）

```java
import okhttp3.*;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;

public class CsAgentApiExample {

    private static final String API_URL = "http://localhost:8080/openai/v1/chat/completions";
    private static final String API_KEY = "your-api-key-here";

    public static void main(String[] args) throws Exception {
        OkHttpClient client = new OkHttpClient();

        // 构建请求体
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "cs-agent-robot");
        requestBody.put("stream", false);

        // 构建消息列表
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", "你好，我想咨询一下产品信息");
        messages.add(message);
        requestBody.put("messages", messages);

        // 构建扩展数据
        JSONObject extendData = new JSONObject();
        extendData.put("instanceId", "session-12345");
        extendData.put("sentenceId", "msg-67890");

        JSONObject userData = new JSONObject();
        userData.put("uid", "dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09");
        extendData.put("userData", userData);

        requestBody.put("extend_data", extendData);

        // 构建请求
        RequestBody body = RequestBody.create(
            requestBody.toJSONString(),
            MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
            .url(API_URL)
            .addHeader("api-key", API_KEY)
            .post(body)
            .build();

        // 发送请求
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                System.out.println("响应: " + responseBody);
            } else {
                System.err.println("请求失败: " + response.code());
                System.err.println("错误信息: " + response.body().string());
            }
        }
    }
}
```

### Python 示例（使用 requests）

```python
import requests
import json

API_URL = "http://localhost:8080/openai/v1/chat/completions"
API_KEY = "your-api-key-here"

def call_cs_agent_api():
    headers = {
        "Content-Type": "application/json",
        "api-key": API_KEY
    }

    payload = {
        "model": "cs-agent-robot",
        "messages": [
            {
                "role": "user",
                "content": "你好，我想咨询一下产品信息"
            }
        ],
        "stream": False,
        "extend_data": {
            "instanceId": "session-12345",
            "sentenceId": "msg-67890",
            "userData": {
                "uid": "dc5b52e1-f6fd-48a8-bcc7-859e4b99ac09"
            }
        }
    }

    response = requests.post(API_URL, headers=headers, json=payload)

    if response.status_code == 200:
        result = response.json()
        print("响应:", json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(f"请求失败: {response.status_code}")
        print(f"错误信息: {response.text}")

if __name__ == "__main__":
    call_cs_agent_api()
```

---

## 路由验证

### 验证步骤

1. **检查数据库配置**
   ```sql
   -- 验证机器人配置
   SELECT * FROM text_engine_robot
   WHERE robot_uuid = 'cs-agent-robot'
     AND robot_type = 'INNER_AGENT'
     AND status = 'ENABLED';

   -- 验证接入方配置
   SELECT * FROM text_engine_accessor
   WHERE accessor_code = 'ALI_ICE'
     AND status = 'ENABLED';

   -- 验证授权关系
   SELECT * FROM text_engine_accessor_robot_auth
   WHERE accessor_code = 'ALI_ICE'
     AND robot_uuid = 'cs-agent-robot';
   ```

2. **检查启动日志**

   应用启动时应该看到以下日志：
   ```
   初始化 CsAgentRobotExecutor
   CsAgentRobotExecutor 初始化完成
   ```

3. **调试路由逻辑**

   在 `ChatCompletionEngineService.getRobotExecutor()` 方法中添加日志：
   ```java
   private RobotExecutor getRobotExecutor(String robotType) {
       log.info("获取 RobotExecutor, robotType={}, 可用执行器={}",
                robotType, robotExecutorMap.keySet());
       return Objects.requireNonNull(robotExecutorMap.get(robotType),
                                     String.format("[%s]不支持", robotType));
   }
   ```

4. **验证请求日志**

   成功路由到 `CsAgentRobotExecutor` 时应该看到：
   ```
   CsAgent 开始执行, sessionId=session-12345, message=你好，我想咨询一下产品信息
   CsAgent 执行成功, sessionId=session-12345, reply=...
   ```

---

## 注意事项

1. **接入方代码固定**：当前实现中，`extend_data` 的解析逻辑仅支持 `ALI_ICE` 接入方，其他接入方需要在 `ChatCompletionParamsConverter` 中添加对应的解析逻辑。

2. **robotType 必须匹配**：数据库中的 `robot_type` 字段必须为 `INNER_AGENT`，否则无法路由到 `CsAgentRobotExecutor`。

3. **uid 参数位置**：uid 参数需要放在 `extend_data.userData.uid` 中，会被解析到 `Context.extendData` 中，可以通过 `ExtendDataParams.UID` 常量访问。

4. **会话管理**：`instanceId` 会被映射为 `sessionId`，用于 Langchain4j 的 ChatMemory 管理，相同 `sessionId` 的请求会共享对话历史。

5. **API Key 管理**：请妥善保管 API Key，不要在代码中硬编码，建议使用环境变量或配置中心管理。

6. **错误处理**：建议在客户端实现重试机制，处理网络超时和服务端错误。

---

## 附录

### 相关代码文件

| 文件路径 | 说明 |
|---------|------|
| `textengine/src/main/java/cn/caijiajia/textengine/controller/api/OpenAIController.java` | API 控制器 |
| `textengine/src/main/java/cn/caijiajia/textengine/service/ChatCompletionService.java` | 业务服务层 |
| `textengine/src/main/java/cn/caijiajia/textengine/service/ChatCompletionEngineService.java` | 引擎服务层（路由逻辑） |
| `textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/executor/CsAgentRobotExecutor.java` | CsAgent 执行器 |
| `textengine-common/src/main/java/cn/caijiajia/textengine/common/executor/RobotExecutor.java` | 执行器接口 |
| `textengine-common/src/main/java/cn/caijiajia/textengine/common/enums/RobotType.java` | 机器人类型枚举 |

### 数据库表结构

| 表名 | 说明 |
|------|------|
| `text_engine_robot` | 机器人配置表 |
| `text_engine_accessor` | 接入方配置表 |
| `text_engine_accessor_robot_auth` | 接入方与机器人授权关系表 |
| `text_engine_message` | 对话消息记录表 |

---

## 更新日志

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2026-03-03 | 初始版本，支持 CsAgent 路由和调用 |
