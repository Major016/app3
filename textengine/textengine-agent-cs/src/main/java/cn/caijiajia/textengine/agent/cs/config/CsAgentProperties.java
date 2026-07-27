package cn.caijiajia.textengine.agent.cs.config;

import cn.caijiajia.sysconfig.starter.annotation.DynamicValue;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

/**
 * CS Agent 配置属性
 *
 * <p>单 Agent 架构，支持动态切换 L1/L2 能力级别</p>
 * <p>使用 @DynamicValue 注解支持配置动态刷新</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-04
 */
@Data
@ConfigurationProperties(prefix = "cs.agent")
public class CsAgentProperties {

    private L1Config l1 = new L1Config();
    private L2Config l2 = new L2Config();
    private LlmConfig llm = new LlmConfig();
    private ApiConfig api = new ApiConfig();
    private MemoryConfig memory = new MemoryConfig();
    private RedisConfig redis = new RedisConfig();
    private PersistenceConfig persistence = new PersistenceConfig();
    private SkillCacheWarmup skillCacheWarmup = new SkillCacheWarmup();
    private ToolsConfig tools = new ToolsConfig();

    /**
     * L1 基础能力配置
     *
     * <p>包含 L1 级别的所有配置：模型、Prompt、循环次数等</p>
     */
    @Data
    public static class L1Config {
        /**
         * L1 使用的模型
         */
        @DynamicValue("${cs.agent.l1.model:pub_deepSeek-v3-latest_cloud}")
        private String model;

        /**
         * 最大 ReAct 循环次数
         */
        @DynamicValue("${cs.agent.l1.max-loops:3}")
        private Integer maxLoops;

        /**
         * 是否开启深度思考模式（阿里云 Qwen3.5/Qwen3 扩展参数）
         *
         * <p>开启后，思考内容将通过 reasoning_content 字段返回</p>
         * <p>不配置时不传给 LLM，由模型使用默认行为</p>
         */
        @DynamicValue("${cs.agent.l1.enable-thinking:#{null}}")
        private Boolean enableThinking;

        /**
         * 深度思考最大 Token 数（阿里云 Qwen3.5/Qwen3 扩展参数）
         *
         * <p>不配置时不传给 LLM，由模型使用默认最大思维链长度</p>
         */
        @DynamicValue("${cs.agent.l1.thinking-budget:#{null}}")
        private Integer thinkingBudget;
    }

    /**
     * L2 专家能力配置
     *
     * <p>包含 L2 级别的所有配置：模型、Prompt、循环次数等</p>
     */
    @Data
    public static class L2Config {
        /**
         * L2 使用的模型
         */
        @DynamicValue("${cs.agent.l2.model:pub_deepSeek-v3-latest_cloud}")
        private String model;

        /**
         * 最大 ReAct 循环次数
         */
        @DynamicValue("${cs.agent.l2.max-loops:5}")
        private Integer maxLoops;

        /**
         * 是否开启深度思考模式（阿里云 Qwen3.5/Qwen3 扩展参数）
         */
        @DynamicValue("${cs.agent.l2.enable-thinking:#{null}}")
        private Boolean enableThinking;

        /**
         * 深度思考最大 Token 数（阿里云 Qwen3.5/Qwen3 扩展参数）
         */
        @DynamicValue("${cs.agent.l2.thinking-budget:#{null}}")
        private Integer thinkingBudget;
    }

    /**
     * LLM 配置
     *
     * <p>配置外部 LLM 服务的连接参数和重试策略</p>
     */
    @Data
    public static class LlmConfig {
        /**
         * LLM 网关地址
         */
        @DynamicValue("${cs.agent.llm.base-url:http://llmgateway.apps01.ali-bj-sit03.shuheo.net}")
        private String baseUrl;

        /**
         * API Token
         */
        @DynamicValue("${cs.agent.llm.token:}")
        private String token;

        /**
         * 超时时间（毫秒）
         */
        @DynamicValue("${cs.agent.llm.timeout-ms:60000}")
        private Integer timeoutMs;

        /**
         * Temperature 参数（控制输出随机性，0-2）
         */
        @DynamicValue("${cs.agent.llm.temperature:1.3}")
        private Double temperature;

        /**
         * 最大 Token 数
         */
        @DynamicValue("${cs.agent.llm.max-tokens:2000}")
        private Integer maxTokens;

        /**
         * HTTP 连接池配置
         *
         * <p>对应配置前缀: cs.agent.llm.pool.*</p>
         * <p>由 @ConfigurationProperties 通过嵌套对象自动绑定</p>
         */
        private PoolConfig pool = new PoolConfig();

        /**
         * 是否启用 LLM 显式缓存（自动识别 Qwen 模型注入 cache_control）
         *
         * <p>开启后，NettyLangchainHttpClient 会对 Qwen 模型请求注入 cache_control 标记</p>
         * <p>支持运行时热更新，关闭后所有请求不注入缓存标记</p>
         */
        @DynamicValue("${cs.agent.llm.cache-enabled:false}")
        private Boolean cacheEnabled;

    }

    /**
     * Reactor Netty HTTP 连接池配置
     *
     * <p>对应配置前缀: cs.agent.llm.pool.*</p>
     */
    @Data
    public static class PoolConfig {
        /**
         * 最大连接数（HTTP/1.1下等于并发上限）
         */
        @DynamicValue("${cs.agent.llm.pool.max-connections:100}")
        private Integer maxConnections;

        /**
         * 连接建立超时（毫秒）
         */
        @DynamicValue("${cs.agent.llm.pool.connect-timeout-ms:5000}")
        private Integer connectTimeoutMs;

        /**
         * 空闲连接超时（秒）
         */
        @DynamicValue("${cs.agent.llm.pool.max-idle-seconds:300}")
        private Integer maxIdleSeconds;

        /**
         * 连接最大生命周期（秒）
         */
        @DynamicValue("${cs.agent.llm.pool.max-life-seconds:1800}")
        private Integer maxLifeSeconds;

        /**
         * 获取连接超时（秒）
         */
        @DynamicValue("${cs.agent.llm.pool.pending-acquire-timeout-seconds:45}")
        private Integer pendingAcquireTimeoutSeconds;
    }

    /**
     * API 配置
     *
     * <p>预留用于未来扩展的 API 配置</p>
     */
    @Data
    public static class ApiConfig {
        // 预留配置类，暂无配置项
    }

    /**
     * ChatMemory 配置
     *
     * <p>配置对话历史的存储和管理</p>
     */
    @Data
    public static class MemoryConfig {
        /**
         * 最大消息数（超过后自动截断）
         */
        @DynamicValue("${cs.agent.memory.max-messages:20}")
        private Integer maxMessages;

        /**
         * 会话过期时间（分钟）
         */
        @DynamicValue("${cs.agent.memory.expire-minutes:30}")
        private Integer expireMinutes;
    }

    /**
     * Redis 配置
     *
     * <p>配置 Redis 连接、缓存的 TTL 和 Key 前缀</p>
     */
    @Data
    public static class RedisConfig {
        /**
         * Redis 主机地址
         */
        @DynamicValue("${cs.agent.redis.host:redis01.redis.ali-bj-dev01.shuheo.net}")
        private String host;

        /**
         * Redis 端口
         */
        @DynamicValue("${cs.agent.redis.port:6379}")
        private Integer port;

        /**
         * Redis 数据库索引
         */
        @DynamicValue("${cs.agent.redis.database:10}")
        private Integer database;

        /**
         * Redis 密码（可选）
         */
        @DynamicValue("${cs.agent.redis.password:}")
        private String password;

        /**
         * 会话状态 TTL（分钟）
         */
        @DynamicValue("${cs.agent.redis.session-ttl-minutes:30}")
        private Integer sessionTtlMinutes;

        /**
         * SKILL 缓存 TTL（分钟）
         */
        @DynamicValue("${cs.agent.redis.skill-cache-ttl-minutes:60}")
        private Integer skillCacheTtlMinutes;

        /**
         * Redis Key 前缀
         */
        @DynamicValue("${cs.agent.redis.key-prefix:cs:agent}")
        private String keyPrefix;
    }

    /**
     * 持久化配置
     *
     * <p>配置对话记录的异步持久化到数据库</p>
     * <p>用途：将对话消息、ReAct 思考过程、工具调用记录异步写入数据库，用于数据分析和审计</p>
     */
    @Data
    public static class PersistenceConfig {
        /**
         * 是否启用持久化
         */
        @DynamicValue("${cs.agent.persistence.enabled:true}")
        private Boolean enabled;

        /**
         * 是否异步持久化（推荐开启，避免阻塞主流程）
         */
        @DynamicValue("${cs.agent.persistence.async:true}")
        private Boolean async;

        /**
         * 异步线程池大小
         */
        @DynamicValue("${cs.agent.persistence.thread-pool-size:2}")
        private Integer threadPoolSize;

        /**
         * 异步队列大小
         */
        @DynamicValue("${cs.agent.persistence.queue-size:1000}")
        private Integer queueSize;
    }

    /**
     * Skill缓存预热配置
     *
     * <p>配置应用启动时的Skill缓存预热行为</p>
     */
    @Data
    public static class SkillCacheWarmup {
        /**
         * 是否启用缓存预热
         */
        @DynamicValue("${cs.agent.skill-cache-warmup.enabled:true}")
        private Boolean enabled;

        /**
         * 批量加载详情时的批次大小
         */
        @DynamicValue("${cs.agent.skill-cache-warmup.batch-size:50}")
        private Integer batchSize;
    }

    /**
     * Api 工具配置
     *
     * <p>配置声明式 Api 工具的全局默认参数和工具定义列表</p>
     * <p>工具定义使用 JSON 字符串存储，支持 @DynamicValue 动态刷新</p>
     */
    @Data
    public static class ToolsConfig {
        /**
         * 工具定义列表（JSON 格式，支持动态刷新）
         *
         * <p>JSON 数组格式，每个元素对应一个 {@link ToolDef}</p>
         */
        @DynamicValue("${cs.agent.tools.definitions:[]}")
        private String definitions;
    }

    /**
     * 单个 API 工具定义
     *
     * @author shijianpeng + claude
     */
    @Data
    public static class ToolDef {

        /**
         * 工具名称（唯一标识）
         */
        private String name;

        /**
         * 工具描述（LLM 用于判断何时调用）
         */
        private String description;

        /**
         * HTTP 请求配置
         */
        private HttpDef http;

        /**
         * 固定 URL 参数，LLM 不感知
         */
        private Map<String, String> fixedUrlParams;

        /**
         * 固定参数，自动注入到请求中，LLM 不感知
         */
        private Map<String, String> fixedParams;

        /**
         * 上下文参数映射，从 AgentContext 中提取 UID 并注入到请求中
         *
         * <p>格式：Map&lt;参数名, "uid"&gt;</p>
         * <p>示例：{"uid": "uid"} 表示将 AgentContext.userId 注入为参数 uid</p>
         */
        private Map<String, String> contextParams;

        /**
         * 参数定义列表
         */
        private List<ParamDef> params;
    }

    /**
     * HTTP 请求配置
     */
    @Data
    public static class HttpDef {

        /**
         * 服务注册名（用于服务发现和负载均衡）
         */
        private String serviceId;

        /**
         * HTTP 方法：GET / POST
         */
        private String method;

        /**
         * 请求路径（相对路径）
         */
        private String path;

        /**
         * 自定义请求头
         */
        private Map<String, String> headers;
    }

    /**
     * 工具参数定义
     */
    @Data
    public static class ParamDef {

        /**
         * 参数名称
         */
        private String name;

        /**
         * 参数类型：string / integer / number / boolean / array / object
         */
        private String type;

        /**
         * 是否必填
         */
        private boolean required;

        /**
         * 参数描述（用于 LLM 理解参数含义）
         */
        private String description;
    }
}
