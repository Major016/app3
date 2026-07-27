package cn.caijiajia.textengine.agent.cs.agent.extension.hengine;

import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HEngine 规则结果管理器
 *
 * <p>负责管理 HEngine 规则执行结果的缓存</p>
 * <p>使用 Redis String 存储 JSON 数组，自动过期</p>
 *
 * <p>Redis 数据结构：</p>
 * <pre>
 * 规则结果（按 sessionId）：
 * Key: {prefix}:hengine:rules:{sessionId}
 * Type: String
 * TTL: 30 分钟
 * Value: JSON Array，如 ["rule1", "rule2"]
 *
 * Tags（按 messageId）：
 * Key: {prefix}:hengine:tags:msg:{messageId}
 * Type: String
 * TTL: 30 分钟
 * Value: JSON Array，如 ["tag1", "tag2"]
 *
 * Tags（按 sessionId 去重汇总）：
 * Key: {prefix}:hengine:tags:session:{sessionId}
 * Type: String
 * TTL: 30 分钟
 * Value: JSON Array（跨 messageId 去重），如 ["tag1", "tag2", "tag3"]
 * </pre>
 *
 * <p>功能特性：</p>
 * <ul>
 *   <li>支持追加规则结果，自动去重</li>
 *   <li>每次操作自动刷新过期时间为 30 分钟</li>
 *   <li>规则结果按插入顺序保存</li>
 *   <li>tags 按 messageId 独立存储，同时汇总到 sessionId 维度并去重</li>
 * </ul>
 *
 * @author claude
 * @date 2026-03-18
 */
@Slf4j
@Component
public class RuleResultCacheManager {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CsAgentProperties properties;

    /**
     * HEngine 规则结果的过期时间
     */
    private static final int RULE_RESULT_TTL_MINUTES = 30;

    /**
     * 保存 规则执行结果 到 Redis（同时按 messageId 和 sessionId 两个维度保存）
     *
     * <p>功能：</p>
     * <ol>
     *   <li>按 messageId 维度保存：直接保存当前 resultJson 的值</li>
     *   <li>按 sessionId 维度保存：遍历 resultJson，如果缓存已存在当前 key，则保留之前的缓存值；如果当前 key 不存在且值不为空，则将当前 key 存入缓存</li>
     * </ol>
     *
     * @param sessionId 会话ID，不能为空
     * @param messageId 消息ID，不能为空
     * @param resultJson 规则执行结果
     */
    public void saveRuleResult(String sessionId, String messageId, JSONObject resultJson) {
        if (StringUtils.isBlank(sessionId)) {
            log.warn("sessionId 为空，无法保存规则执行结果");
            return;
        }
        if (StringUtils.isBlank(messageId)) {
            log.warn("messageId 为空，无法保存规则执行结果");
            return;
        }
        if (MapUtils.isEmpty(resultJson)) {
            log.debug("规则执行结果为空，跳过保存: sessionId={}, messageId={}", sessionId, messageId);
            return;
        }

        try {
            // 1. 按 messageId 维度保存：直接保存当前 map 的值
            String messageKey = getMessageKey(messageId);
            String resultJsonStr = JSON.toJSONString(resultJson);
            redisTemplate.opsForValue().set(messageKey, resultJsonStr, RULE_RESULT_TTL_MINUTES, TimeUnit.MINUTES);
            log.info("保存规则结果成功（按 messageId）: messageId={}, keys={}", messageId, resultJson.keySet());

            // 2. 按 sessionId 维度保存：遍历 resultJson，保留已存在的 key，添加新的非空 key
            String sessionKey = getSessionKey(sessionId);

            // 获取现有的 session 级别缓存
            Map<String, String> existingSessionData = getCacheBySession(sessionId);

            // 遍历当前 resultJson
            for (Map.Entry<String, Object> entry : resultJson.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                // 如果缓存已存在当前 key，则保留之前的缓存值（不覆盖）
                if (existingSessionData.containsKey(key)) {
                    log.debug("保留已存在的缓存值: sessionId={}, key={}", sessionId, key);
                    continue;
                }

                // 如果当前 key 不存在且值不为空，则将当前 key 存入缓存
                if (value != null && StringUtils.isNotBlank(value.toString())) {
                    existingSessionData.put(key, value.toString());
                    log.debug("添加新的缓存值: sessionId={}, key={}, value={}", sessionId, key, value);
                }
            }

            // 保存合并后的数据
            String mergedDataJson = JSON.toJSONString(existingSessionData);
            redisTemplate.opsForValue().set(sessionKey, mergedDataJson, RULE_RESULT_TTL_MINUTES, TimeUnit.MINUTES);
            log.info("保存规则结果成功（按 sessionId）: sessionId={}, totalKeys={}", sessionId, existingSessionData.size());

        } catch (Exception e) {
            log.warn("保存规则结果失败: sessionId={}, messageId={}, resultJson={}", sessionId, messageId, resultJson, e);
        }
    }

    /**
     * 获取指定 messageId 的规则结果
     *
     * @param messageId 消息ID，不能为空
     * @return 规则结果 Map，如果不存在返回空 Map
     */
    public Map<String, String> getCacheByMessage(String messageId) {
        if (StringUtils.isBlank(messageId)) {
            log.warn("messageId 为空，无法获取规则结果");
            return new HashMap<>();
        }

        try {
            String key = getMessageKey(messageId);
            Object resultObj = redisTemplate.opsForValue().get(key);

            if (resultObj == null) {
                log.debug("规则结果不存在（按 messageId）: messageId={}", messageId);
                return new HashMap<>();
            }

            // 从 JSON 字符串反序列化为 Map
            String resultJson = resultObj.toString();
            Map<String, String> resultMap = JSON.parseObject(resultJson, new TypeReference<Map<String, String>>() {});

            if (resultMap == null) {
                log.debug("规则结果反序列化为 null（按 messageId）: messageId={}", messageId);
                return new HashMap<>();
            }

            log.debug("获取规则结果成功（按 messageId）: messageId={}, keys={}", messageId, resultMap.keySet());
            return resultMap;

        } catch (Exception e) {
            log.warn("获取规则结果失败（按 messageId）: messageId={}", messageId, e);
            return new HashMap<>();
        }
    }

    /**
     * 获取指定 sessionId 的规则结果
     *
     * @param sessionId 会话ID，不能为空
     * @return 规则结果 Map，如果不存在返回空 Map
     */
    public Map<String, String> getCacheBySession(String sessionId) {
        if (StringUtils.isBlank(sessionId)) {
            log.warn("sessionId 为空，无法获取规则结果");
            return new HashMap<>();
        }

        try {
            String key = getSessionKey(sessionId);
            Object resultObj = redisTemplate.opsForValue().get(key);

            if (resultObj == null) {
                log.debug("规则结果不存在（按 sessionId）: sessionId={}", sessionId);
                return new HashMap<>();
            }

            // 从 JSON 字符串反序列化为 Map
            String resultJson = resultObj.toString();
            Map<String, String> resultMap = JSON.parseObject(resultJson, new TypeReference<>() {});

            if (resultMap == null) {
                log.debug("规则结果反序列化为 null（按 sessionId）: sessionId={}", sessionId);
                return new HashMap<>();
            }

            log.debug("获取规则结果成功（按 sessionId）: sessionId={}, keys={}", sessionId, resultMap.keySet());
            return resultMap;

        } catch (Exception e) {
            log.warn("获取规则结果失败（按 sessionId）: sessionId={}", sessionId, e);
            return new HashMap<>();
        }
    }

    /**
     * 获取 tags 的 Redis Key（按 messageId）
     *
     * @param messageId 消息ID
     * @return Redis Key，格式：{keyPrefix}:hengine:tags:msg:{messageId}
     */
    private String getMessageKey(String messageId) {
        return properties.getRedis().getKeyPrefix() + ":tags:msg:" + messageId;
    }

    /**
     * 获取 tags 的 Redis Key（按 sessionId）
     *
     * @param sessionId 会话ID
     * @return Redis Key，格式：{keyPrefix}:hengine:tags:session:{sessionId}
     */
    private String getSessionKey(String sessionId) {
        return properties.getRedis().getKeyPrefix() + ":tags:session:" + sessionId;
    }
}
