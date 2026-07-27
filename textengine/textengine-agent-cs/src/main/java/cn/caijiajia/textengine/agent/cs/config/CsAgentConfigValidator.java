package cn.caijiajia.textengine.agent.cs.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * CS Agent 配置验证器
 *
 * <p>在应用启动时验证配置的有效性，确保必要的配置项已正确设置</p>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Component
public class CsAgentConfigValidator implements InitializingBean {

    @Autowired
    private CsAgentProperties properties;

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("开始验证 CS Agent 配置...");

        validateLlmConfig();
        validateL1Config();
        validateL2Config();
        validateMemoryConfig();
        validateRedisConfig();
        validatePersistenceConfig();

        log.info("CS Agent 配置验证通过");
    }

    /**
     * 验证 LLM 配置
     */
    private void validateLlmConfig() {
        CsAgentProperties.LlmConfig llm = properties.getLlm();

        if (!StringUtils.hasText(llm.getBaseUrl())) {
            throw new IllegalArgumentException("cs.agent.llm.base-url 不能为空");
        }

        if (!StringUtils.hasText(llm.getToken())) {
            log.warn("cs.agent.llm.token 未配置，可能导致 LLM 调用失败");
        }

        if (llm.getTimeoutMs() <= 0) {
            throw new IllegalArgumentException("cs.agent.llm.timeout-ms 必须大于 0");
        }

        if (llm.getTemperature() < 0 || llm.getTemperature() > 2) {
            throw new IllegalArgumentException("cs.agent.llm.temperature 必须在 0-2 之间");
        }

        if (llm.getMaxTokens() <= 0) {
            throw new IllegalArgumentException("cs.agent.llm.max-tokens 必须大于 0");
        }

        log.info("LLM 配置验证通过: baseUrl={}, timeoutMs={}",
                llm.getBaseUrl(), llm.getTimeoutMs());
    }

    /**
     * 验证 L1 配置
     */
    private void validateL1Config() {
        CsAgentProperties.L1Config l1 = properties.getL1();

        if (!StringUtils.hasText(l1.getModel())) {
            throw new IllegalArgumentException("cs.agent.l1.model 不能为空");
        }

        if (l1.getMaxLoops() <= 0) {
            throw new IllegalArgumentException("cs.agent.l1.max-loops 必须大于 0");
        }

        log.info("L1 配置验证通过: model={}, maxLoops={}", l1.getModel(), l1.getMaxLoops());
    }

    /**
     * 验证 L2 配置
     */
    private void validateL2Config() {
        CsAgentProperties.L2Config l2 = properties.getL2();

        if (!StringUtils.hasText(l2.getModel())) {
            throw new IllegalArgumentException("cs.agent.l2.model 不能为空");
        }

        if (l2.getMaxLoops() <= 0) {
            throw new IllegalArgumentException("cs.agent.l2.max-loops 必须大于 0");
        }

        log.info("L2 配置验证通过: model={}, maxLoops={}", l2.getModel(), l2.getMaxLoops());
    }

    /**
     * 验证 Memory 配置
     */
    private void validateMemoryConfig() {
        CsAgentProperties.MemoryConfig memory = properties.getMemory();

        if (memory.getMaxMessages() <= 0) {
            throw new IllegalArgumentException("cs.agent.memory.max-messages 必须大于 0");
        }

        if (memory.getExpireMinutes() <= 0) {
            throw new IllegalArgumentException("cs.agent.memory.expire-minutes 必须大于 0");
        }

        log.info("Memory 配置验证通过: maxMessages={}, expireMinutes={}",
                memory.getMaxMessages(), memory.getExpireMinutes());
    }

    /**
     * 验证 Redis 配置
     */
    private void validateRedisConfig() {
        CsAgentProperties.RedisConfig redis = properties.getRedis();

        if (redis.getSessionTtlMinutes() <= 0) {
            throw new IllegalArgumentException("cs.agent.redis.session-ttl-minutes 必须大于 0");
        }

        if (redis.getSkillCacheTtlMinutes() <= 0) {
            throw new IllegalArgumentException("cs.agent.redis.skill-cache-ttl-minutes 必须大于 0");
        }

        if (!StringUtils.hasText(redis.getKeyPrefix())) {
            throw new IllegalArgumentException("cs.agent.redis.key-prefix 不能为空");
        }

        log.info("Redis 配置验证通过: keyPrefix={}, sessionTtlMinutes={}",
                redis.getKeyPrefix(), redis.getSessionTtlMinutes());
    }

    /**
     * 验证持久化配置
     */
    private void validatePersistenceConfig() {
        CsAgentProperties.PersistenceConfig persistence = properties.getPersistence();

        if (persistence.getEnabled() && persistence.getAsync()) {
            if (persistence.getThreadPoolSize() <= 0) {
                throw new IllegalArgumentException("cs.agent.persistence.thread-pool-size 必须大于 0");
            }

            if (persistence.getQueueSize() <= 0) {
                throw new IllegalArgumentException("cs.agent.persistence.queue-size 必须大于 0");
            }
        }

        log.info("持久化配置验证通过: enabled={}, async={}, threadPoolSize={}",
                persistence.getEnabled(), persistence.getAsync(), persistence.getThreadPoolSize());
    }
}
