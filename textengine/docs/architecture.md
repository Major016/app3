# TextEngine 系统架构文档

> 基于实际代码生成 - 最后更新: 2026-03-05

## 一、系统概述

TextEngine 是一个提供OpenAI协议兼容接口的AI对话执行引擎，支持多租户接入和流式/非流式响应。

**核心特性:**
- OpenAI协议兼容的 `/openai/v1/chat/completions` 接口
- SSE流式响应 + 传统JSON响应
- 基于API Key的多租户认证
- 可扩展的机器人执行器架构
- 消息持久化和会话管理
- 情绪识别和意图检测

**技术栈:**
- Java 17 + Spring Boot 2.7
- Project Reactor (Flux流式处理)
- MyBatis + MySQL
- Caffeine (本地缓存) + Redis (分布式缓存)
- RabbitMQ + OpenFeign
- FastJSON 1.2.83

## 二、Maven模块结构

```
textengine-parent/
├── textengine-common/      # 公共模块
│   ├── constants/          # 常量
│   ├── domain/            # Context, ChatMessage, FlowResult等
│   ├── enums/             # OpenAiRoleEnum, RobotType
│   ├── executor/          # RobotExecutor接口
│   ├── req/api/           # ChatCompletionReq, GreetingReq
│   └── resp/              # ChatCompletionResp, ResultResp
├── textengine-feignclient/ # Feign客户端
└── textengine/            # 主应用
    ├── acl/               # 防腐层 (CollectionCallService, KbCore)
    ├── config/            # 配置类
    ├── controller/api/    # REST控制器
    ├── repository/        # 数据访问 (Mapper, POJO, Repository)
    ├── service/           # 业务服务 + executor实现
    └── util/              # 工具类
```

## 三、核心流程

### 3.1 聊天完成请求链路

```
POST /openai/v1/chat/completions
  │
  ├─> OpenAIController.chatCompletions()
  │     ├─> 提取accessorCode (ParameterThreadLocal)
  │     └─> ChatCompletionService.chatCompletion()
  │
  ├─> AuthService认证
  │     ├─> authenticateByApiKey()  # 校验API Key
  │     └─> checkModelAuth()        # 校验模型授权
  │
  ├─> ChatCompletionEngineService.execute()
  │     ├─> 初始化Context (accessorCode, robotUuid, sessionId)
  │     ├─> MessageService.chatContent()  # 保存当前消息, 获取历史
  │     ├─> 构建对话上下文 (hisChatMessageList)
  │     ├─> CacheService.getRobotConfigCache()  # 获取机器人配置
  │     ├─> getRobotExecutor()      # 根据robotType选择执行器
  │     └─> RobotExecutor.execute() → Flux<FlowResult>
  │
  └─> 转换响应
        ├─> 流式: convertStream() → 逐块推送 → 异步保存DB
        └─> 非流式: convertNonStream() → 收集完整内容 → 更新DB
```

### 3.2 机器人执行器模式

```java
// 接口定义
public interface RobotExecutor {
    Flux<FlowResult> execute(Context context);
    String getRobotType();
}

// 初始化 (@PostConstruct)
robotExecutorMap = robotExecutorList.stream()
    .collect(toMap(RobotExecutor::getRobotType, identity()));

// 运行时选择
RobotExecutor executor = robotExecutorMap.get(robotType);
Flux<FlowResult> result = executor.execute(context);
```

**现有实现**: `IntentionRobotExecutor` (意图识别机器人)

### 3.3 流式响应实现 (ChatCompletionService.handleStreamRequest)

**核心机制:**
```java
// 1. 创建SseEmitter (5秒超时)
SseEmitter emitter = new SseEmitter(5_000L);

// 2. 状态管理 (原子变量)
AtomicBoolean isEmitterCompleted/isEmitterTimeout/isEmitterError
AtomicReference<StringBuilder> fullContentBuilder
AtomicReference<Disposable> disposableRef

// 3. 订阅Flux推送
flowResultFlux
  .map(flowResult -> {
      // 累积完整内容
      fullContentBuilder.get().append(rawContent);
      
      // 第一个分片添加情绪模板
      if (index == 0 && emotion != null) {
          content = String.format(EMOTION_TPL, emotion, content);
      }
      
      // 构建SSE分片
      ChatCompletionResp chunk = buildChunk(content);
      return chunk;
  })
  .concatWith(buildFinalChunk("stop"))  // 添加finish_reason=stop
  .subscribe(
      chunk -> emitter.send(chunk),
      error -> emitter.send(buildErrorChunk(error)),
      () -> {
          emitter.send("[DONE]");
          saveFullContentToStorage(context, fullContent);  // 异步保存
      }
  );

// 4. 设置SSE响应头
Content-Type: text/event-stream;charset=UTF-8
Cache-Control: no-cache, no-store, must-revalidate
Connection: keep-alive
```

**客户端断连检测:**
```java
catch (IOException e) {
    if (e.getMessage().contains("broken pipe") || 
        e.getMessage().contains("connection reset")) {
        // 客户端断开，停止推送
        safeComplete(emitter);
    }
}
```

## 四、数据模型

### 4.1 数据库表

| 表名 | 实体类 | 说明 |
|-----|-------|------|
| `text_engine_accessor` | TextEngineAccessor | 接入方 (accessorCode, apiKey, status) |
| `text_engine_accessor_robot_auth` | TextEngineAccessorRobotAuth | 授权关系 (accessorCode↔robotUuid) |
| `text_engine_robot` | TextEngineRobot | 机器人配置 (robotUuid, robotType) |
| `text_engine_message` | TextEngineMessage | 消息记录 (详见下文) |

### 4.2 TextEngineMessage 字段

```java
- id, sessionId, messageId
- robotUuid, greetingUuid, robotChatUuid
- userContent (用户输入)
- modelContent (模型原始输出)
- robotContent (最终回复内容)
- emotion, intention  # 情绪和意图
- accessorCode, uid
- extendedData (JSON扩展数据)
- isDeleted, createdAt, updatedAt
```

### 4.3 核心领域对象

**Context (执行上下文):**
```java
- accessorCode, robotUuid (即model字段)
- sessionId, messageId, stream
- userCurrChatMessage  # 当前用户消息
- hisChatMessageList   # 历史消息列表
- extendData: Map<String, Object>
```

**FlowResult (执行结果):**
```java
- content: String  # 内容片段
// 由RobotExecutor.execute()返回Flux<FlowResult>流式生成
```

## 五、外部服务集成 (ACL层)

### 5.1 CollectionCallServiceAcl

**功能:**
1. `generateGreeting(GreetingGenerateReq)` - 生成开场白 (返回content+emotion)
2. `recognizeIntent(IntentRecognizeReq)` - 意图识���
3. `generateDialogue(DialogueGenerateReq)` - 对话生成

**配置类**: `CollectionCallServiceConfig`

### 5.2 KbCoreAcl (Feign)

**功能:**
- `searchKnowledgeResource(KnowledgeResourceSearchReq)` - 知识库搜索

**Feign接口**: `KbcoreFeignClient`  
**配置类**: `KbcoreConfig`

## 六、缓存策略

**CacheService (基于Caffeine):**
```java
// 1. 接入方缓存
AccessorInfo getAccessorCache(String accessorCode)
  → AccessorRepository.findByAccessorCode()

// 2. 授权缓存
AccessorRobotAuthInfo getAccessorAuthCache(String accessorCode, String robotUuid)
  → AccessorRepository.findAuthByAccessorCode()

// 3. 机器人配置缓存
RobotInfo getRobotConfigCache(String robotUuid)
  → RobotRepository
```

**配置**: `CaffeineConfig` + `CaffeineProperties`

## 七、错误处理

### 7.1 OpenAiBizException

```java
- errorEnum: OpenAiErrorEnum
  - INVALID_API_KEY
  - INSUFFICIENT_PERMISSIONS
  - MISSING_PARAM
  - INTERNAL_SERVER_ERROR
```

### 7.2 错误响应格式

**标准响应:**
```json
{
  "error": {
    "message": "错误描述",
    "type": "invalid_request_error",
    "code": "invalid_api_key"
  }
}
```

**流式错误块:**
```json
{
  "choices": [{
    "delta": {"content": "[系统错误] 详细信息"},
    "finish_reason": "error"
  }]
}
```

## 八、配置文件

| 文件 | 说明 |
|-----|------|
| `application.properties` | 数据库、MyBatis配置 |
| `application-local.properties` | 本地环境 (dataSource.model=DEFAULT) |
| `applicationContext.xml` | Spring XML (@ImportResource) |
| `logback-spring.xml` | 日志配置 |

**关键配置:**
```properties
caijiajia.db.database.dataSource.url=jdbc:mysql://${mysql.address.textengine}/textengine
caijiajia.db.database.mybatis.basePackage=cn.caijiajia.textengine.repository.mapper
caijiajia.db.database.transaction.beanName=textengineTransactionManager
```

## 九、公司内部依赖

**父POM**: `cn.caijiajia:springboot-parent:1.0.0.RELEASE`

**Starters:**
- `mybatis-starter`, `redis-starter`, `rabbitmq-starter`
- `bizconfig-starter`, `schedulerplus-starter`

**工具类:**
- `ParameterThreadLocal` - 线程上下文
- `CjjServerException` - 异常基类
- `Condition<T>` - MyBatis条件构建器

## 十、扩展开发

### 10.1 添加机器人执行器

```java
@Component
public class CustomRobotExecutor implements RobotExecutor {
    
    @Override
    public Flux<FlowResult> execute(Context context) {
        // 实现执行逻辑, 返回Flux流
    }
    
    @Override
    public String getRobotType() {
        return "custom_robot";  // 对应robot表的robotType字段
    }
}
// Spring自动注入到robotExecutorList, @PostConstruct时加入Map
```

### 10.2 添加ACL适配器

1. 创建 `acl/{service}/XxxAcl.java`
2. 定义 `acl/req/{service}/XxxReq.java`
3. 定义 `acl/resp/{service}/XxxResp.java`
4. (可选) 创建Feign接口
5. 添加配置类 `config/configbean/XxxConfig.java`

## 十一、关键注意事项

1. **流式响应**: `ChatCompletionService.handleStreamRequest()` 逻辑复杂，涉及原子变量、资源清理，修改需谨慎
2. **异步保存**: 流式模式下消息保存是异步的 (`saveFullContentToStorage`)，不阻塞推送
3. **情绪模板**: 第一个分片会添加情绪模板 `Constants.ROBOT_EMOTION_CONTENT_TPL`
4. **依赖冲突**: 项目排除了多处`spring-retry`后单独引入1.3.0版本
5. **线程安全**: 大量使用AtomicBoolean/AtomicReference确保并发安全
