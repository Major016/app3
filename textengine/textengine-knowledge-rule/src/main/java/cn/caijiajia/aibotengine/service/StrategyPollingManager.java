package cn.caijiajia.aibotengine.service;

import cn.caijiajia.aibotengine.constant.TextRobotStrategyConstants;
import cn.caijiajia.aibotengine.pojo.dto.PollingPosition;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Title: 话术轮询管理器
 * Description: 管理用户在特定ACD策略下的话术轮询位置,使用Redis存储
 * 职责:
 * - 获取当前轮询位置
 * - 更新轮询位置(循环递增)
 * - 初始化轮询位置
 * - 重置轮询位置(话术更新时)
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
@Slf4j
@Component
public class StrategyPollingManager {

    @Resource(name = "textengine")
    private RedisClient redisClient;

    /**
     * 获取轮询位置
     *
     * @param sessionId 会话ID
     * @param acdCode ACD编码
     * @return 轮询位置,不存在返回null
     */
    public PollingPosition getPosition(String sessionId, String acdCode) {
        String key = buildPollingKey(sessionId, acdCode);
        try {
            String json = redisClient.get(key);
            if (json != null) {
                PollingPosition position = JSON.parseObject(json, PollingPosition.class);
                log.debug("获取轮询位置成功, sessionId={}, acdCode={}, currentIndex={}",
                        sessionId, acdCode, position.getCurrentIndex());
                return position;
            }
        } catch (Exception e) {
            log.warn("获取轮询位置失败, sessionId={}, acdCode={}, error={}",
                    sessionId, acdCode, e.getMessage());
        }
        return null;
    }

    /**
     * 初始化轮询位置
     * 场景: 用户首次命中某个ACD策略
     *
     * @param sessionId 会话ID
     * @param acdCode ACD编码
     * @param totalScripts 话术总数
     * @return 初始化的轮询位置
     */
    public PollingPosition initPosition(String sessionId, String acdCode, int totalScripts) {
        PollingPosition position = PollingPosition.builder()
                .sessionId(sessionId)
                .acdCode(acdCode)
                .currentIndex(0)
                .totalScripts(totalScripts)
                .lastScriptCode(null)
                .pollingCount(0L)
                .lastUpdatedTime(System.currentTimeMillis())
                .build();

        String key = buildPollingKey(sessionId, acdCode);
        try {
            String json = JSON.toJSONString(position);
            redisClient.getRedisOps().opsForValue().set(
                    key,
                    json,
                    TextRobotStrategyConstants.POLLING_CACHE_TTL,
                    TimeUnit.SECONDS
            );
            log.info("初始化轮询位置成功, sessionId={}, acdCode={}, totalScripts={}",
                    sessionId, acdCode, totalScripts);
        } catch (Exception e) {
            log.error("初始化轮询位置失败, sessionId={}, acdCode={}, error={}",
                    sessionId, acdCode, e.getMessage(), e);
        }

        return position;
    }

    /**
     * 更新轮询位置
     * 场景: 返回话术后,将位置移动到下一条(循环)
     *
     * @param sessionId 会话ID
     * @param acdCode ACD编码
     * @param nextIndex 下一个位置索引
     * @param lastScriptCode 本次返回的话术编码
     */
    public void updatePosition(String sessionId, String acdCode, int nextIndex, String lastScriptCode) {
        PollingPosition position = getPosition(sessionId, acdCode);
        if (position == null) {
            log.warn("轮询位置不存在,无法更新, sessionId={}, acdCode={}", sessionId, acdCode);
            return;
        }

        // 更新轮询信息
        position.setCurrentIndex(nextIndex);
        position.setLastScriptCode(lastScriptCode);
        position.setPollingCount(position.getPollingCount() + 1);
        position.setLastUpdatedTime(System.currentTimeMillis());

        String key = buildPollingKey(sessionId, acdCode);
        try {
            String json = JSON.toJSONString(position);
            redisClient.getRedisOps().opsForValue().set(
                    key,
                    json,
                    TextRobotStrategyConstants.POLLING_CACHE_TTL,
                    TimeUnit.SECONDS
            );
            log.info("更新轮询位置成功, sessionId={}, acdCode={}, nextIndex={}, lastScriptCode={}, pollingCount={}",
                    sessionId, acdCode, nextIndex, lastScriptCode, position.getPollingCount());
        } catch (Exception e) {
            log.error("更新轮询位置失败, sessionId={}, acdCode={}, error={}",
                    sessionId, acdCode, e.getMessage(), e);
        }
    }

    /**
     * 重置轮询位置
     * 场景: 话术列表更新(增删改)后,重置所有会话的轮询位置
     * 注意: 由于sessionId不可枚举,此方法只能在有会话上下文时调用
     *
     * @param sessionId 会话ID
     * @param acdCode ACD编码
     * @param totalScripts 新的话术总数
     * @return 重置后的轮询位置
     */
    public PollingPosition resetPosition(String sessionId, String acdCode, int totalScripts) {
        log.info("重置轮询位置, sessionId={}, acdCode={}, totalScripts={}", sessionId, acdCode, totalScripts);

        // 删除旧的轮询位置
        String key = buildPollingKey(sessionId, acdCode);
        try {
            redisClient.delete(key);
        } catch (Exception e) {
            log.warn("删除旧轮询位置失败, sessionId={}, acdCode={}, error={}",
                    sessionId, acdCode, e.getMessage());
        }

        // 重新初始化
        return initPosition(sessionId, acdCode, totalScripts);
    }

    /**
     * 构建轮询位置Redis Key
     * 格式: strategy:polling:{sessionId}:{acdCode}
     *
     * @param sessionId 会话ID
     * @param acdCode ACD编码
     * @return Redis Key
     */
    private String buildPollingKey(String sessionId, String acdCode) {
        return TextRobotStrategyConstants.REDIS_POLLING_KEY_PREFIX + sessionId + ":" + acdCode;
    }
}
