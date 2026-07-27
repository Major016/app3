package cn.caijiajia.textengine.agent.cs.agent.extension;

import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * 会话分布式锁管理器
 *
 * <p>负责管理会话级别的分布式锁，防止同一会话的并发请求冲突</p>
 * <p>使用数禾的 distributed-lock-redis-starter 实现</p>
 *
 * <p>使用场景：</p>
 * <ul>
 *   <li>防止同一会话的并发请求导致状态不一致</li>
 *   <li>保证 ReAct 循环的串行执行</li>
 *   <li>避免对话历史的并发写入冲突</li>
 * </ul>
 *
 * <p>锁策略：</p>
 * <ul>
 *   <li>锁粒度：会话级别（sessionId）</li>
 *   <li>等待时间：5 秒（快速失败）</li>
 *   <li>锁定时间：30 秒（足够完成一次对话）</li>
 *   <li>自动释放：超时后自动释放，防止死锁</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Component
public class SessionLockManager {

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 锁 Key 前缀
     */
    private static final String LOCK_KEY_PREFIX = "cs:agent:lock:";

    /**
     * 默认等待时间（秒）
     */
    private static final long DEFAULT_WAIT_TIME_SECONDS = 5;

    /**
     * 默认锁定时间（秒）
     */
    private static final long DEFAULT_LEASE_TIME_SECONDS = 30;

    /**
     * 在分布式锁保护下执行操作
     *
     * <p>使用默认的等待时间（5秒）和锁定时间（30秒）</p>
     *
     * @param sessionId 会话ID，不能为空
     * @param action    需要执行的操作
     * @param <T>       返回值类型
     * @return 操作执行结果
     * @throws RuntimeException 如果获取锁失败或操作执行失败
     */
    public <T> T executeWithLock(String sessionId, Supplier<T> action) {
        return executeWithLock(sessionId, DEFAULT_WAIT_TIME_SECONDS, DEFAULT_LEASE_TIME_SECONDS, action);
    }

    /**
     * 在分布式锁保护下执行操作（自定义超时时间）
     *
     * @param sessionId        会话ID，不能为空
     * @param waitTimeSeconds  等待获取锁的最大时间（秒）
     * @param leaseTimeSeconds 锁的持有时间（秒），超时后自动释放
     * @param action           需要执行的操作
     * @param <T>              返回值类型
     * @return 操作执行结果
     * @throws RuntimeException 如果获取锁失败或操作执行失败
     */
    public <T> T executeWithLock(String sessionId, long waitTimeSeconds, long leaseTimeSeconds, Supplier<T> action) {
        if (!StringUtils.hasText(sessionId)) {
            throw new IllegalArgumentException("sessionId 不能为空");
        }

        if (action == null) {
            throw new IllegalArgumentException("action 不能为 null");
        }

        String lockKey = getLockKey(sessionId);
        boolean locked = false;

        try {
            // 尝试获取锁
            log.debug("尝试获取会话锁: sessionId={}, waitTime={}s, leaseTime={}s",
                    sessionId, waitTimeSeconds, leaseTimeSeconds);

            locked = distributedLock.tryLock(lockKey, waitTimeSeconds, leaseTimeSeconds);

            if (!locked) {
                log.warn("获取会话锁失败: sessionId={}, 可能有并发请求正在处理", sessionId);
                throw new RuntimeException("会话正在处理中，请稍后重试");
            }

            log.debug("获取会话锁成功: sessionId={}", sessionId);

            // 执行业务逻辑
            return action.get();

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("执行操作失败: " + e.getMessage(), e);

        } finally {
            // 释放锁
            if (locked) {
                try {
                    distributedLock.unlock(lockKey);
                    log.debug("释放会话锁成功: sessionId={}", sessionId);
                } catch (Exception e) {
                    log.error("释放会话锁失败: sessionId={}", sessionId, e);
                    // 不抛出异常，避免覆盖业务异常
                }
            }
        }
    }

    /**
     * 尝试获取锁（不阻塞）
     *
     * <p>立即返回，不等待</p>
     *
     * @param sessionId 会话ID，不能为空
     * @return 是否成功获取锁
     */
    public boolean tryLock(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法获取锁");
            return false;
        }

        try {
            String lockKey = getLockKey(sessionId);
            boolean locked = distributedLock.tryLock(lockKey);

            if (locked) {
                log.debug("快速获取会话锁成功: sessionId={}", sessionId);
            } else {
                log.debug("快速获取会话锁失败: sessionId={}", sessionId);
            }

            return locked;

        } catch (Exception e) {
            log.error("尝试获取会话锁异常: sessionId={}", sessionId, e);
            return false;
        }
    }

    /**
     * 释放锁
     *
     * @param sessionId 会话ID，不能为空
     */
    public void unlock(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法释放锁");
            return;
        }

        try {
            String lockKey = getLockKey(sessionId);
            distributedLock.unlock(lockKey);
            log.debug("释放会话锁: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("释放会话锁失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 检查会话是否被锁定
     *
     * <p>注意：此方法仅用于监控和调试，不应用于业务逻辑判断</p>
     *
     * @param sessionId 会话ID，不能为空
     * @return 是否被锁定（尝试获取锁，如果成功则立即释放）
     */
    public boolean isLocked(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            return false;
        }

        boolean locked = tryLock(sessionId);
        if (locked) {
            unlock(sessionId);
            return false;
        }
        return true;
    }

    /**
     * 获取锁 Key
     *
     * @param sessionId 会话ID
     * @return 锁 Key，格式：cs:agent:lock:{sessionId}
     */
    private String getLockKey(String sessionId) {
        return LOCK_KEY_PREFIX + sessionId;
    }
}
