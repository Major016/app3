# 智能客服多轮对话 Agent - 配置规范

**项目**: textengine-agent-cs
**日期**: 2026-03-04

## 1. 配置文件结构

```
src/main/resources/
├── application.properties              # 主配置文件
├── application-local.properties        # 本地环境配置
├── application-dev.properties          # 开发环境配置
├── application-test.properties         # 测试环境配置
├── application-prod.properties         # 生产环境配置
└── agent/
    └── prompts/
        ├── l1_system.md               # L1 System Prompt
        ├── l2_system.md               # L2 System Prompt
        ├── skill_router.md            # SKILL 路由规则
        └── rules.md                   # 通用业务规则
```

## 2. 完整配置项

### 2.1 application.properties

```properties
# ============================================================
# CS Agent 配置
# ============================================================

# --- Prompt 配置 ---
cs.agent.prompt.base-path=classpath:agent/prompts/
cs.agent.prompt.l1-file=l1_system.md
cs.agent.prompt.l2-file=l2_system.md
cs.agent.prompt.skill-router-file=skill_router.md
cs.agent.prompt.rules-file=rules.md

# --- L1 能力配置 ---
cs.agent.l1.max-loops=5
cs.agent.l1.enabled=true

# --- L2 能力配置 ---
cs.agent.l2.max-loops=10
cs.agent.l2.enabled=true

# --- Redis 配置 ---
cs.agent.redis.session-ttl-minutes=30
cs.agent.redis.skill-cache-ttl-minutes=60
cs.agent.redis.key-prefix=cs:agent

# --- SKILL 配置 ---
cs.agent.skill.tenant=default
cs.agent.skill.cache-enabled=true
cs.agent.skill.cache-size=100

# --- LLM 配置 ---
cs.agent.llm.model=gpt-4
cs.agent.llm.temperature=0.7
cs.agent.llm.max-tokens=2000
cs.agent.llm.timeout-seconds=30

# --- ChatMemory 配置 ---
cs.agent.memory.max-messages=20
cs.agent.memory.enabled=true

# --- 持久化配置 ---
cs.agent.persistence.enabled=true
cs.agent.persistence.async=true
cs.agent.persistence.batch-size=10

# --- 重试配置 ---
cs.agent.retry.tool.max-attempts=2
cs.agent.retry.tool.backoff-ms=1000
cs.agent.retry.llm.max-attempts=2
cs.agent.retry.llm.backoff-ms=1000

# --- 工具配置 ---
cs.agent.tool.parallel-execution=false
cs.agent.tool.timeout-seconds=10

# --- 监控配置 ---
cs.agent.monitoring.enabled=true
cs.agent.monitoring.log-llm-calls=true
cs.agent.monitoring.log-tool-calls=true

# --- 安全配置 ---
cs.agent.security.max-message-length=4000
cs.agent.security.enable-sensitive-word-filter=true
cs.agent.security.enable-data-encryption=true

# ============================================================
# Spring 配置
# ============================================================

# --- 应用配置 ---
spring.application.name=textengine-agent-cs
server.port=8080

# --- Redis 配置 ---
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=
spring.redis.database=0
spring.redis.timeout=3000
spring.redis.lettuce.pool.max-active=8
spring.redis.lettuce.pool.max-idle=8
spring.redis.lettuce.pool.min-idle=0

# --- MySQL 配置 ---
spring.datasource.url=jdbc:mysql://localhost:3306/textengine?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5

# --- MyBatis 配置 ---
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.type-aliases-package=cn.caijiajia.textengine.agent.cs.entity
mybatis.configuration.map-underscore-to-camel-case=true

# --- 异步配置 ---
spring.task.execution.pool.core-size=2
spring.task.execution.pool.max-size=5
spring.task.execution.pool.queue-capacity=100
spring.task.execution.thread-name-prefix=conversation-persistence-

# --- Feign 配置 ---
feign.client.config.default.connectTimeout=5000
feign.client.config.default.readTimeout=10000
feign.client.config.default.loggerLevel=basic

# --- 日志配置 ---
logging.level.root=INFO
logging.level.cn.caijiajia.textengine.agent.cs=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

### 2.2 application-local.properties

```properties
# 本地开发环境配置

# Redis
spring.redis.host=localhost
spring.redis.port=6379

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/textengine_local?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=root

# LLM
cs.agent.llm.model=gpt-4
cs.agent.llm.api-key=${OPENAI_API_KEY}
cs.agent.llm.base-url=https://api.openai.com/v1

# 日志
logging.level.cn.caijiajia.textengine.agent.cs=DEBUG
logging.level.dev.langchain4j=DEBUG

# 监控
cs.agent.monitoring.log-llm-calls=true
cs.agent.monitoring.log-tool-calls=true
```

### 2.3 application-prod.properties

```properties
# 生产环境配置

# Redis
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}

# MySQL
spring.datasource.url=${MYSQL_URL}
spring.datasource.username=${MYSQL_USERNAME}
spring.datasource.password=${MYSQL_PASSWORD}

# LLM
cs.agent.llm.model=gpt-4
cs.agent.llm.api-key=${OPENAI_API_KEY}
cs.agent.llm.base-url=${OPENAI_BASE_URL}

# 日志
logging.level.root=INFO
logging.level.cn.caijiajia.textengine.agent.cs=INFO

# 监控
cs.agent.monitoring.log-llm-calls=false
cs.agent.monitoring.log-tool-calls=true

# 安全
cs.agent.security.enable-data-encryption=true
```

## 3. 配置类定义

### 3.1 CsAgentProperties

```java
@Data
@Component
@ConfigurationProperties(prefix = "cs.agent")
public class CsAgentProperties {

    private PromptConfig prompt = new PromptConfig();
    private LevelConfig l1 = new LevelConfig();
    private LevelConfig l2 = new LevelConfig();
    private RedisConfig redis = new RedisConfig();
    private SkillConfig skill = new SkillConfig();
    private LlmConfig llm = new LlmConfig();
    private MemoryConfig memory = new MemoryConfig();
    private PersistenceConfig persistence = new PersistenceConfig();
    private RetryConfig retry = new RetryConfig();
    private ToolConfig tool = new ToolConfig();
    private MonitoringConfig monitoring = new MonitoringConfig();
    private SecurityConfig security = new SecurityConfig();

    @Data
    public static class PromptConfig {
        private String basePath = "classpath:agent/prompts/";
        private String l1File = "l1_system.md";
        private String l2File = "l2_system.md";
        private String skillRouterFile = "skill_router.md";
        private String rulesFile = "rules.md";
    }

    @Data
    public static class LevelConfig {
        private int maxLoops = 5;
        private boolean enabled = true;
    }

    @Data
    public static class RedisConfig {
        private int sessionTtlMinutes = 30;
        private int skillCacheTtlMinutes = 60;
        private String keyPrefix = "cs:agent";
    }

    @Data
    public static class SkillConfig {
        private String tenant = "default";
        private boolean cacheEnabled = true;
        private int cacheSize = 100;
    }

    @Data
    public static class LlmConfig {
        private String model = "gpt-4";
        private double temperature = 0.7;
        private int maxTokens = 2000;
        private int timeoutSeconds = 30;
        private String apiKey;
        private String baseUrl;
    }

    @Data
    public static class MemoryConfig {
        private int maxMessages = 20;
        private boolean enabled = true;
    }

    @Data
    public static class PersistenceConfig {
        private boolean enabled = true;
        private boolean async = true;
        private int batchSize = 10;
    }

    @Data
    public static class RetryConfig {
        private ToolRetryConfig tool = new ToolRetryConfig();
        private LlmRetryConfig llm = new LlmRetryConfig();

        @Data
        public static class ToolRetryConfig {
            private int maxAttempts = 2;
            private long backoffMs = 1000;
        }

        @Data
        public static class LlmRetryConfig {
            private int maxAttempts = 2;
            private long backoffMs = 1000;
        }
    }

    @Data
    public static class ToolConfig {
        private boolean parallelExecution = false;
        private int timeoutSeconds = 10;
    }

    @Data
    public static class MonitoringConfig {
        private boolean enabled = true;
        private boolean logLlmCalls = true;
        private boolean logToolCalls = true;
    }

    @Data
    public static class SecurityConfig {
        private int maxMessageLength = 4000;
        private boolean enableSensitiveWordFilter = true;
        private boolean enableDataEncryption = true;
    }
}
```

### 3.2 AgentLevel 枚举

```java
public enum AgentLevel {
    L1(5, "l1_system.md"),
    L2(10, "l2_system.md");

    private final int maxLoops;
    private final String promptFile;

    AgentLevel(int maxLoops, String promptFile) {
        this.maxLoops = maxLoops;
        this.promptFile = promptFile;
    }

    public int getMaxLoops() {
        return maxLoops;
    }

    public String getPromptFile() {
        return promptFile;
    }
}
```

## 4. 配置使用示例

### 4.1 注入配置

```java
@Service
public class CsAgentRobotExecutor {

    @Autowired
    private CsAgentProperties properties;

    public void execute() {
        // 使用配置
        int maxLoops = properties.getL1().getMaxLoops();
        String promptFile = properties.getPrompt().getL1File();
        boolean cacheEnabled = properties.getSkill().isCacheEnabled();

        // ...
    }
}
```

### 4.2 动态配置

```java
@Component
public class DynamicConfigManager {

    @Autowired
    private CsAgentProperties properties;

    /**
     * 动态调整 L1 最大循环次数
     */
    public void adjustL1MaxLoops(int maxLoops) {
        properties.getL1().setMaxLoops(maxLoops);
        log.info("L1 max loops adjusted to: {}", maxLoops);
    }

    /**
     * 动态开启/关闭 SKILL 缓存
     */
    public void toggleSkillCache(boolean enabled) {
        properties.getSkill().setCacheEnabled(enabled);
        log.info("SKILL cache enabled: {}", enabled);
    }
}
```

## 5. 环境变量配置

### 5.1 Docker 环境变量

```dockerfile
ENV REDIS_HOST=redis-server
ENV REDIS_PORT=6379
ENV REDIS_PASSWORD=secret

ENV MYSQL_URL=jdbc:mysql://mysql-server:3306/textengine
ENV MYSQL_USERNAME=app_user
ENV MYSQL_PASSWORD=secret

ENV OPENAI_API_KEY=sk-xxx
ENV OPENAI_BASE_URL=https://api.openai.com/v1

ENV CS_AGENT_L1_MAX_LOOPS=5
ENV CS_AGENT_L2_MAX_LOOPS=10
```

### 5.2 Kubernetes ConfigMap

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: cs-agent-config
data:
  application.properties: |
    cs.agent.l1.max-loops=5
    cs.agent.l2.max-loops=10
    cs.agent.redis.session-ttl-minutes=30
    cs.agent.skill.tenant=default
    cs.agent.llm.model=gpt-4
    cs.agent.memory.max-messages=20
```

## 6. 配置验证

### 6.1 配置验证器

```java
@Component
public class ConfigValidator implements InitializingBean {

    @Autowired
    private CsAgentProperties properties;

    @Override
    public void afterPropertiesSet() throws Exception {
        validatePromptConfig();
        validateLevelConfig();
        validateRedisConfig();
        validateLlmConfig();

        log.info("配置验证通过");
    }

    private void validatePromptConfig() {
        PromptConfig prompt = properties.getPrompt();
        Assert.hasText(prompt.getBasePath(), "Prompt base path 不能为空");
        Assert.hasText(prompt.getL1File(), "L1 prompt file 不能为空");
        Assert.hasText(prompt.getL2File(), "L2 prompt file 不能为空");
    }

    private void validateLevelConfig() {
        LevelConfig l1 = properties.getL1();
        LevelConfig l2 = properties.getL2();

        Assert.isTrue(l1.getMaxLoops() > 0, "L1 max loops 必须大于 0");
        Assert.isTrue(l2.getMaxLoops() > 0, "L2 max loops 必须大于 0");
        Assert.isTrue(l2.getMaxLoops() >= l1.getMaxLoops(),
            "L2 max loops 应该大于等于 L1 max loops");
    }

    private void validateRedisConfig() {
        RedisConfig redis = properties.getRedis();
        Assert.isTrue(redis.getSessionTtlMinutes() > 0,
            "Session TTL 必须大于 0");
        Assert.hasText(redis.getKeyPrefix(), "Redis key prefix 不能为空");
    }

    private void validateLlmConfig() {
        LlmConfig llm = properties.getLlm();
        Assert.hasText(llm.getModel(), "LLM model 不能为空");
        Assert.isTrue(llm.getTemperature() >= 0 && llm.getTemperature() <= 2,
            "Temperature 必须在 0-2 之间");
        Assert.isTrue(llm.getMaxTokens() > 0, "Max tokens 必须大于 0");
    }
}
```

### 6.2 配置打印

```java
@Component
public class ConfigPrinter implements ApplicationRunner {

    @Autowired
    private CsAgentProperties properties;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("========== CS Agent 配置 ==========");
        log.info("L1 max loops: {}", properties.getL1().getMaxLoops());
        log.info("L2 max loops: {}", properties.getL2().getMaxLoops());
        log.info("Redis session TTL: {} minutes",
            properties.getRedis().getSessionTtlMinutes());
        log.info("SKILL tenant: {}", properties.getSkill().getTenant());
        log.info("LLM model: {}", properties.getLlm().getModel());
        log.info("ChatMemory max messages: {}",
            properties.getMemory().getMaxMessages());
        log.info("Persistence enabled: {}",
            properties.getPersistence().isEnabled());
        log.info("===================================");
    }
}
```

## 7. 配置最佳实践

### 7.1 敏感信息管理

- 使用环境变量存储敏感信息（API Key、密码等）
- 不要将敏感信息提交到版本控制系统
- 使用配置中心（如 Apollo、Nacos）管理生产环境配置

### 7.2 配置分层

- **默认配置**：application.properties
- **环境配置**：application-{env}.properties
- **运行时配置**：环境变量、配置中心

### 7.3 配置热更新

```java
@Component
@RefreshScope
public class DynamicConfigBean {

    @Value("${cs.agent.l1.max-loops}")
    private int l1MaxLoops;

    // 配置更新后自动刷新
}
```

### 7.4 配置文档化

- 为每个配置项添加注释
- 说明配置项的作用、默认值、取值范围
- 提供配置示例

## 8. 配置监控

### 8.1 配置变更监控

```java
@Component
public class ConfigChangeListener {

    @EventListener
    public void onConfigChange(EnvironmentChangeEvent event) {
        log.info("配置发生变更: {}", event.getKeys());

        // 记录配置变更日志
        // 发送告警通知
    }
}
```

### 8.2 配置审计

```java
@Component
public class ConfigAuditor {

    public void auditConfigChange(String key, String oldValue, String newValue) {
        ConfigAuditLog log = new ConfigAuditLog();
        log.setConfigKey(key);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setChangedBy(getCurrentUser());
        log.setChangedAt(LocalDateTime.now());

        // 保存到数据库
        configAuditLogMapper.insert(log);
    }
}
```

## 9. 配置故障排查

### 9.1 配置加载失败

**问题**：应用启动时配置加载失败

**排查步骤**：
1. 检查配置文件路径是否正确
2. 检查配置文件格式是否正确
3. 检查配置项名称是否拼写错误
4. 检查配置值类型是否匹配

### 9.2 配置不生效

**问题**：修改配置后不生效

**排查步骤**：
1. 检查是否重启应用
2. 检查是否使用了正确的环境配置
3. 检查配置优先级（环境变量 > 配置文件）
4. 检查是否使用了 @RefreshScope

### 9.3 配置冲突

**问题**：多个配置文件中有相同的配置项

**解决方案**：
- 明确配置优先级
- 使用 spring.profiles.active 指定激活的配置
- 避免在多个配置文件中定义相同的配置项
