package cn.caijiajia.textengine.agent.cs.config;

import cn.caijiajia.textengine.agent.cs.http.NettyLangchainHttpClientBuilder;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * CS Agent 配置类
 *
 * <p>配置 ChatMemory、ChatModel、异步线程池等核心组件</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(CsAgentProperties.class)
@MapperScan("cn.caijiajia.textengine.agent.cs.persistence.mapper")
@Slf4j
public class CsAgentConfiguration {

    /**
     * 配置 RedisTemplate for ChatMemoryStore
     *
     * <p>使用 cs.agent.redis 配置创建独立的 RedisTemplate</p>
     * <p>配置来源: application-local.properties</p>
     * <ul>
     *   <li>cs.agent.redis.host (默认: redis01.redis.ali-bj-dev01.shuheo.net)</li>
     *   <li>cs.agent.redis.port (默认: 6379)</li>
     *   <li>cs.agent.redis.database (默认: 10)</li>
     *   <li>cs.agent.redis.password (可选)</li>
     * </ul>
     *
     * @param properties CS Agent 配置属性
     * @return 配置好的 RedisTemplate 实例
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(CsAgentProperties properties) {
        CsAgentProperties.RedisConfig redisConfig = properties.getRedis();

        log.info("初始化 RedisTemplate for ChatMemoryStore: host={}, port={}, database={}",
                redisConfig.getHost(), redisConfig.getPort(), redisConfig.getDatabase());

        // 配置 Redis 连接
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisConfig.getHost());
        config.setPort(redisConfig.getPort());
        config.setDatabase(redisConfig.getDatabase());

        // 设置密码（如果配置了）
        if (redisConfig.getPassword() != null && !redisConfig.getPassword().isEmpty()) {
            config.setPassword(org.springframework.data.redis.connection.RedisPassword.of(redisConfig.getPassword()));
        }

        JedisConnectionFactory factory = new JedisConnectionFactory(config);
        factory.afterPropertiesSet();

        // 创建 RedisTemplate
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key 序列化：使用 String
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Value 序列化：使用 JSON
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        log.info("RedisTemplate 初始化完成");

        return template;
    }

    /**
     * 配置 ChatMemoryProvider（管理多会话的 ChatMemory）
     *
     * <p>使用自定义的 Redis-based ChatMemoryStore</p>
     *
     * @param store      ChatMemoryStore 实例（由 Spring 自动注入 RedisChatMemoryStore）
     * @param properties CS Agent 配置属性
     * @return ChatMemoryProvider 实例
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider(ChatMemoryStore store, CsAgentProperties properties) {
        log.info("初始化 ChatMemoryProvider，最大消息数: {}", properties.getMemory().getMaxMessages());

        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(properties.getMemory().getMaxMessages())
                .chatMemoryStore(store)
                .build();
    }

    /**
     * 配置 OpenAiChatModel（连接数禾大模型网关）
     *
     * <p>使用 Reactor Netty 作为底层HTTP客户端，通过自定义 Langchain4j HttpClient SPI 接入</p>
     * <p>核心优化：</p>
     * <ul>
     *   <li>非阻塞IO：Netty EventLoop 不因等待LLM响应而阻塞线程</li>
     *   <li>精细连接池：支持 maxConnections、maxIdleTime、maxLifeTime 等完整参数</li>
     *   <li>后台维护：自动清理空闲连接、连接健康检查</li>
     * </ul>
     *
     * <p>仅配置连接参数，modelName 和 customParameters 由 LlmCaller 按 L1/L2 级别动态覆盖</p>
     *
     * @param properties CS Agent 配置属性
     * @return ChatModel 实例
     * @see <a href="https://docs.langchain4j.dev/tutorials/customizable-http-client/">Langchain4j Customizable HTTP Client</a>
     */
    @Bean
    public ChatModel chatModel(CsAgentProperties properties) {
        CsAgentProperties.LlmConfig llmConfig = properties.getLlm();
        CsAgentProperties.PoolConfig poolConfig = llmConfig.getPool();

        // 1. 配置 Reactor Netty 连接池
        ConnectionProvider connectionProvider = ConnectionProvider.builder("llm-pool")
                .maxConnections(poolConfig.getMaxConnections())
                .maxIdleTime(Duration.ofSeconds(poolConfig.getMaxIdleSeconds()))
                .maxLifeTime(Duration.ofSeconds(poolConfig.getMaxLifeSeconds()))
                .pendingAcquireTimeout(Duration.ofSeconds(poolConfig.getPendingAcquireTimeoutSeconds()))
                .evictInBackground(Duration.ofSeconds(120))
                .metrics(true)
                .build();

        // 2. 构建 Langchain4j HttpClientBuilder（Reactor Netty 实现）
        NettyLangchainHttpClientBuilder httpClientBuilder = NettyLangchainHttpClientBuilder.builder()
                .connectionProvider(connectionProvider)
                .connectTimeout(Duration.ofMillis(poolConfig.getConnectTimeoutMs()))
                .readTimeout(Duration.ofMillis(llmConfig.getTimeoutMs()))
                .cacheEnabled(() -> Boolean.TRUE.equals(llmConfig.getCacheEnabled()));

        log.info("初始化 ChatModel（Reactor Netty），baseUrl: {}, maxConnections: {}, connectTimeout: {}ms, readTimeout: {}ms",
                llmConfig.getBaseUrl(), poolConfig.getMaxConnections(),
                poolConfig.getConnectTimeoutMs(), llmConfig.getTimeoutMs());

        // 3. 构建 OpenAiChatModel，注入自定义 HTTP 客户端
        return OpenAiChatModel.builder()
                .httpClientBuilder(httpClientBuilder)
                .baseUrl(llmConfig.getBaseUrl())
                .apiKey(llmConfig.getToken())
                .timeout(Duration.ofMillis(llmConfig.getTimeoutMs()))
                .temperature(llmConfig.getTemperature())
                .maxTokens(llmConfig.getMaxTokens())
                .returnThinking(true)
                .build();
    }

    /**
     * 对话持久化异步线程池
     *
     * <p>用于异步持久化对话消息、ReAct 思考过程和工具调用记录</p>
     *
     * @param properties CS Agent 配置属性
     * @return 配置好的线程池执行器
     */
    @Bean("csAgentPersistenceExecutor")
    public Executor csAgentPersistenceExecutor(CsAgentProperties properties) {
        CsAgentProperties.PersistenceConfig persistence = properties.getPersistence();

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 核心线程数
        executor.setCorePoolSize(persistence.getThreadPoolSize());

        // 最大线程数
        executor.setMaxPoolSize(persistence.getThreadPoolSize() * 2);

        // 队列容量
        executor.setQueueCapacity(persistence.getQueueSize());

        // 线程名称前缀
        executor.setThreadNamePrefix("cs-agent-persistence-");

        // 拒绝策略：调用者运行策略（在调用线程中执行）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);

        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();

        log.info("CS Agent 持久化线程池初始化完成: corePoolSize={}, maxPoolSize={}, queueCapacity={}",
                persistence.getThreadPoolSize(),
                persistence.getThreadPoolSize() * 2,
                persistence.getQueueSize());

        return executor;
    }
}
