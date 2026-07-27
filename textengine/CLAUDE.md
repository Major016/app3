# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 提供在此代码仓库中工作的指导。

## 项目概述

**TextEngine (文本引擎系统)** - 为文本机器人与语音机器人提供统一OpenAI协议接口的AI对话执行引擎。

- **开发语言**: Java 17
- **核心框架**: Spring Boot 2.7 (基于公司内部 `springboot-parent`)
- **项目结构**: Maven多模块项目
- **数据库**: textengine (MySQL)

## 构建和运行

### 构建项目
```bash
# 构建整个项目
mvn clean package -DskipTests

# 仅编译
mvn clean compile

# 构建指定模块
cd textengine && mvn clean package -DskipTests
```

### 运行应用
```bash
# 使用Maven运行
cd textengine
mvn spring-boot:run

# 运行JAR包
java -jar textengine/target/textengine.jar

# 指定环境配置
java -jar textengine/target/textengine.jar --spring.profiles.active=local
```

### 测试
```bash
# 运行测试
mvn test

# 运行指定测试类
mvn test -Dtest=ClassName
```

## Maven模块结构

```
textengine-parent/           # 父POM (version: 1.0.0.RELEASE)
│
├── textengine-common/       # 公共模块
│   ├── constants/          # 常量 (Constants, ExtendDataParams, MqConstants)
│   ├── domain/             # 领域对象 (AccessorInfo, RobotInfo, Context, ChatMessage, FlowResult)
│   ├── enums/              # 枚举 (OpenAiRoleEnum, RobotType)
│   ├── executor/           # 执行器接口 (RobotExecutor)
│   ├── req/api/            # API请求对象 (ChatCompletionReq, GreetingReq)
│   └── resp/               # API响应对象 (ChatCompletionResp, ResultResp)
│
├── textengine-feignclient/  # Feign客户端模块
│
└── textengine/              # 主应用模块
    ├── acl/                # 防腐层 - 外部服务适配
    │   ├── collectioncallservice/  # 外部对话服务ACL
    │   ├── kbcore/                 # 知识库核心ACL (KbCoreAcl, KbcoreFeignClient)
    │   ├── req/                    # ACL请求对象
    │   └── resp/                   # ACL响应对象
    │
    ├── config/             # 配置类
    │   ├── configbean/     # 配置Bean (CaffeineProperties, CollectionCallServiceConfig, KbcoreConfig)
    │   ├── web/            # Web配置 (HttpLogStreamFilter)
    │   ├── AsyncThreadPoolConfig.java
    │   ├── CaffeineConfig.java
    │   ├── Configs.java
    │   └── FilterStreamConfig.java
    │
    ├── controller/api/     # REST控制器
    │   ├── OpenAIController.java      # /openai/v1/chat/completions
    │   └── GreetingController.java
    │
    ├── converter/          # 转换器
    │   └── ChatCompletionParamsConverter.java
    │
    ├── enums/              # 枚举
    │   ├── CommonStatus.java
    │   ├── IntentionRobotScene.java
    │   └── OpenAiErrorEnum.java
    │
    ├── exp/                # 异常
    │   └── OpenAiBizException.java
    │
    ├── mq/                 # 消息队列
    │   ├── msg/            # 消息对象 (IntentionMsg, RabbitMessage)
    │   └── RabbitProduct.java
    │
    ├── repository/         # 数据访问层
    │   ├── mapper/         # MyBatis Mapper接口
    │   │   ├── TextEngineAccessorMapper.java
    │   │   ├── TextEngineAccessorRobotAuthMapper.java
    │   │   ├── TextEngineMessageMapper.java
    │   │   └── TextEngineRobotMapper.java
    │   ├── pojo/           # 数据库实体
    │   │   ├── TextEngineAccessor.java
    │   │   ├── TextEngineAccessorRobotAuth.java
    │   │   ├── TextEngineMessage.java
    │   │   └── TextEngineRobot.java
    │   ├── AccessorRepository.java
    │   ├── MessageRepository.java
    │   └── RobotRepository.java
    │
    ├── service/            # 业务服务层
    │   ├── executor/       # 执行器实现
    │   │   └── IntentionRobotExecutor.java
    │   ├── AuthService.java
    │   ├── CacheService.java
    │   ├── ChatCompletionEngine.java          # 接口
    │   ├── ChatCompletionEngineService.java   # 实现
    │   ├── ChatCompletionService.java         # 主服务
    │   ├── GreetingService.java
    │   └── MessageService.java
    │
    ├── util/               # 工具类
    │   ├── ChatParserUtil.java
    │   ├── EnumUtil.java
    │   ├── ExpUtil.java
    │   ├── HttpClientUtil.java
    │   ├── OpenAiIdGeneratorUtils.java
    │   ├── SpringContextUtil.java
    │   └── StreamResponseUtils.java
    │
    └── Application.java    # 启动类
```

## 核心技术栈

| 组件类型 | 技术选型 | 说明 |
|---------|---------|------|
| **基础框架** | Spring Boot 2.7 | 应用框架 |
| **服务发现** | Spring Cloud (`@EnableDiscoveryClient`) | 微服务注册 |
| **Web框架** | Spring MVC | REST API |
| **响应式编程** | Reactor (Flux) | 流式响应处理 |
| **WebFlux** | Spring Boot Starter WebFlux | SSE流式输出 |
| **数据库** | MySQL | 持久化存储 |
| **ORM** | MyBatis + 公司内部mybatis-starter | 数据访问 |
| **本地缓存** | Caffeine | 本地缓存 |
| **分布式缓存** | Redis (redis-starter) | 分布式缓存 |
| **消息队列** | RabbitMQ (rabbitmq-starter) | 异步消息 |
| **远程调用** | Spring Cloud OpenFeign | 服务间调用 |
| **重试机制** | Spring Retry (`@EnableRetry`) | 容错重试 |
| **定时任务** | schedulerplus-starter | 定时调度 |
| **JSON处理** | FastJSON | JSON序列化 |
| **工具���** | Apache Commons Lang3, Collections4, Guava | 通用工具 |
| **文档** | Swagger (io.swagger.annotations) | API文档 |
| **参数校验** | Hibernate Validator | Bean校验 |

## 核心流程架构

### OpenAI协议兼容接口

**主入口**: `OpenAIController.chatCompletions()`
- **路径**: `POST /openai/v1/chat/completions`
- **认证**: 从 `Authorization` header提取API Key
- **请求体**: `ChatCompletionReq` (包含model、messages、stream等字段)
- **响应**: 根据 `stream` 参数返回JSON或SSE流

**执行链路**:
```
OpenAIController
  ├─→ 提取 accessorCode (从 ParameterThreadLocal)
  └─→ ChatCompletionService.chatCompletion()
      ├─→ ChatParserUtil.parseApiKeyFromHeader() - 解析API Key
      ├─→ AuthService.authenticateByApiKey() - 认证
      ├─→ AuthService.checkModelAuth() - 模型授权检查
      └─→ ChatCompletionEngine.execute() - 返回 Flux<ChatCompletionResp>
          ├─→ 非流式: blockFirst() 阻塞获取完整响应
          └─→ 流式: handleStreamRequest() 返回 SseEmitter
```

### 认证服务 (AuthService)

- 根据 `accessorCode` 和 `apiKey` 验证接入方身份
- 检查模��访问权限 (`checkModelAuth`)
- 数据源: `AccessorRepository` (查询 `TextEngineAccessor` 和 `TextEngineAccessorRobotAuth`)

### 流式响应实现 (ChatCompletionService.handleStreamRequest)

**关键实现细节**:
1. 创建 `SseEmitter`，超时时间5秒
2. 使用原子标志位跟踪状态 (`AtomicBoolean`)：
   - `isEmitterCompleted` - 连接完成
   - `isEmitterTimeout` - 连接超时
   - `isEmitterError` - 连接错误
3. 订阅 `Flux<ChatCompletionResp>` 推送数据块
4. 客户端断连检测：识别 "broken pipe"、"connection reset" 错误
5. 错误处理：构建OpenAI格式错误块 (`buildErrorChunk`)，包含 `finishReason: "error"`
6. 完成标记：发送 `[DONE]` 事件
7. 资源清理：使用 `AtomicReference<Disposable>` 避免空指针

**设置的HTTP响应头**:
```
Content-Type: text/event-stream;charset=UTF-8
Cache-Control: no-cache, no-store, must-revalidate
Pragma: no-cache
Expires: 0
Connection: keep-alive
```

### 数据访问层模式

**Repository层封装**:
- `AccessorRepository` - 接入方查询 (按accessorCode查询，包含状态和删除标记过滤)
- `MessageRepository` - 消息持久化
- `RobotRepository` - 机器人信息查询

**使用公司内部MyBatis增强**:
- `Condition<T>` API 构建查询条件
- Mapper继承公司基础Mapper，支持通用CRUD

### 外部服务集成 (ACL防腐层)

**CollectionCallService集成** (`CollectionCallServiceAcl`):
- 对话生成 (`DialogueGenerateReq`)
- 问候语生成 (`GreetingGenerateReq`)
- 意图识别 (`IntentRecognizeReq`)

**KbCore知识库集成** (`KbCoreAcl`, `KbcoreFeignClient`):
- 知识资源搜索 (`KnowledgeResourceSearchReq`)
- 使用Feign声明式HTTP客户端

**配置类**: `CollectionCallServiceConfig`, `KbcoreConfig`

## 数据库表

基于实际代码中的Entity：

| 表名 | 实体类 | 说明 |
|-----|-------|------|
| `text_engine_accessor` | TextEngineAccessor | 接入方信息表 (accessorCode, apiKey, status) |
| `text_engine_accessor_robot_auth` | TextEngineAccessorRobotAuth | 接入方机器人授权表 (accessorCode, robotUuid, status) |
| `text_engine_robot` | TextEngineRobot | 机器人配置表 (robotUuid, robotType) |
| `text_engine_message` | TextEngineMessage | 消息记录表 (userContent, modelContent, robotContent, emotion, intention) |

## 配置文件

- `application.properties` - 主配置
  - MyBatis mapper包路径: `cn.caijiajia.textengine.repository.mapper`
  - 数据库: `textengine`
  - 事务管理器: `textengineTransactionManager`

- `application-local.properties` - 本地环境配置
  - 数据库连接URL
  - 数据源模型: DEFAULT (本地) / VAULT (生产)

- `applicationContext.xml` - Spring XML配置 (通过 `@ImportResource` 导入)

- `logback-spring.xml` - 日志配置

## 错误处理

**自定义异常**: `OpenAiBizException`
- 包含 `OpenAiErrorEnum` 枚举
- 常见错误码：
  - `INVALID_API_KEY` - API Key无效
  - `INSUFFICIENT_PERMISSIONS` - 权限不足
  - `MISSING_PARAM` - 缺少参数
  - `INTERNAL_SERVER_ERROR` - 服务器内部错误

**错误响应格式**:
```json
{
  "error": {
    "message": "错误描述",
    "type": "invalid_request_error",
    "code": "invalid_api_key"
  }
}
```

## 常见开发任务

### 添加新的Controller接口
1. 在 `controller/api/` 创建Controller类
2. 定义请求/响应DTO（在 `textengine-common/req|resp/api/`）
3. 注入对应的Service
4. 添加Swagger注解 (`@Api`, `@ApiOperation`)

### 添加新的Repository
1. 在 `repository/pojo/` 创建实体类
2. 在 `repository/mapper/` 创建Mapper接口
3. 创建对应的XML映射文件 (如需要)
4. 在 `repository/` 创建Repository类，封装查询逻辑
5. 使用 `Condition<T>` API构建条件查询

### 添加新的ACL适配器
1. 在 `acl/{service_name}/` 创建ACL类
2. 定义请求/响应DTO (`acl/req/`, `acl/resp/`)
3. 创建Feign接口 (如需要)
4. 在 `config/configbean/` 添加配置类

### 添加新的机器人执行器
1. 在 `textengine-common/executor/` 或 `textengine/service/executor/` 实现 `RobotExecutor` 接口
2. 实现方法:
   ```java
   @Component
   public class CustomRobotExecutor implements RobotExecutor {
       @Override
       public Flux<FlowResult> execute(Context context) {
           // 实现执行逻辑，返回Flux流
       }
       
       @Override
       public String getRobotType() {
           return "custom_robot";
       }
   }
   ```
3. Spring自动注入到 `robotExecutorList`，`@PostConstruct`时加入Map

## 公司内部依赖

本项目依赖公司 `cn.caijiajia` 内部组件：

**父POM**:
- `springboot-parent` (1.0.0.RELEASE)

**Starters**:
- `springboot-service-dependencies` - 服务依赖集合
- `mybatis-starter` - MyBatis集成
- `redis-starter` - Redis集成
- `rabbitmq-starter` - RabbitMQ集成
- `bizconfig-starter` - 业务配置
- `schedulerplus-starter` - 定时任务

**工具库**:
- `cn.caijiajia.framework.threadlocal.ParameterThreadLocal` - 线程上下文
- `cn.caijiajia.mvc.exceptions.CjjServerException` - 异常基类
- `cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition` - 查询条件构建器

## 文档参考

项目 `docs/` 目录包含基于实际代码生成的详细设计文档：

- **`architecture.md`** - 系统架构设计
  - Maven模块结构、分层架构
  - 核心流程设计 (聊天完成、认证授权、机器人执行器模式)
  - 流式响应SSE实现细节
  - 缓存策略、外部服务集成(ACL层)
  - 配置管理、扩展开发指南

- **`api-design.md`** - API接口规范
  - OpenAI兼容接口 (`/openai/v1/chat/completions`)
  - 非流式/流式响应格式
  - 开场白生成接口
  - 错误处理和错误码列表
  - 调用示例 (Java, Python, curl)
  - 与OpenAI官方API的差异对比

- **`database-design.md`** - 数据库设计
  - 4张核心表DDL (text_engine_accessor, text_engine_robot, text_engine_accessor_robot_auth, text_engine_message)
  - 字段说明和索引设计
  - 查询模式和缓存策略
  - 数据初始化SQL示例
  - 性能优化建议

## 注意事项

1. **Java版本**: POM中配置为Java 17
2. **数据库名称**: 实际使用 `textengine`
3. **配置文件**: 使用Spring Boot的profiles机制，local环境配置在 `application-local.properties`
4. **依赖冲突**: 项目中多处排除了 `spring-retry` 依赖，然后单独引入1.3.0版本
5. **流式响应**: `ChatCompletionService.handleStreamRequest()` 方法实现复杂，修改时需谨慎
6. **线程安全**: 流式响应使用大量原子变量确保线程安全
7. **异步保存**: 流式模式下消息保存到DB是异步的，不阻塞流式返回
