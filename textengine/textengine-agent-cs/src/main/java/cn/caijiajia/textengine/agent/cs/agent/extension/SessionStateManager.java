package cn.caijiajia.textengine.agent.cs.agent.extension;

import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.agent.context.SessionState;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 会话状态管理器
 *
 * <p>负责管理会话状态（level、current_skill）的读写</p>
 * <p>使用 Redis Hash 存储，自动过期</p>
 *
 * <p>Redis 数据结构：</p>
 * <pre>
 * Key: cs:agent:session:{sessionId}
 * Type: Hash
 * TTL: 1800 seconds (30 minutes)
 *
 * Fields:
 *   - level: "L1" | "L2"
 *   - current_skill: "skill_name" | null
 *   - created_at: "2026-03-05T10:00:00"
 *   - updated_at: "2026-03-05T10:05:00"
 *   - user_id: "user123"
 * </pre>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Component
public class SessionStateManager {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CsAgentProperties properties;

    /**
     * 获取当前能力级别
     *
     * @param sessionId 会话ID，不能为空
     * @return 能力级别，如果 Redis 中不存在则返回默认值 L1
     */
    public AgentLevel getLevel(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，返回默认 level: L1");
            return AgentLevel.L1;
        }

        try {
            String key = getSessionKey(sessionId);
            Object levelObj = redisTemplate.opsForHash().get(key, "level");

            if (levelObj == null) {
                log.debug("会话不存在或 level 未设置: sessionId={}, 返回默认 L1", sessionId);
                return AgentLevel.L1;
            }

            String level = levelObj.toString();
            return AgentLevel.valueOf(level);

        } catch (IllegalArgumentException e) {
            log.error("level 值非法: sessionId={}", sessionId, e);
            return AgentLevel.L1;
        } catch (Exception e) {
            log.error("获取 level 失败: sessionId={}", sessionId, e);
            // 降级：返回默认值
            return AgentLevel.L1;
        }
    }

    /**
     * 设置能力级别
     *
     * @param sessionId 会话ID，不能为空
     * @param level     能力级别，不能为 null
     */
    public void setLevel(String sessionId, AgentLevel level) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法设置 level");
            return;
        }

        if (level == null) {
            log.warn("level 为 null，无法设置: sessionId={}", sessionId);
            return;
        }

        try {
            String key = getSessionKey(sessionId);
            redisTemplate.opsForHash().put(key, "level", level.name());
            redisTemplate.opsForHash().put(key, "updated_at", LocalDateTime.now().toString());

            // 刷新 TTL
            refreshSession(sessionId);

            log.info("设置 level 成功: sessionId={}, level={}", sessionId, level);

        } catch (Exception e) {
            log.error("设置 level 失败: sessionId={}, level={}", sessionId, level, e);
            // 不抛出异常，允许继续执行
        }
    }

    /**
     * 获取当前激活的 SKILLS
     *
     * @param sessionId 会话ID，不能为空
     * @return SKILLS 集合（Key: SKILL名称，Value: Reference列表），如果未设置或不存在返回空 Map
     */
    public Map<String, List<String>> getActiveSkills(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法获取 active_skills");
            return new HashMap<>();
        }

        try {
            String key = getSessionKey(sessionId);
            Object skillsObj = redisTemplate.opsForHash().get(key, "active_skills");

            if (skillsObj == null) {
                log.debug("active_skills 未设置: sessionId={}", sessionId);
                return new HashMap<>();
            }

            // 从 JSON 字符串反序列化为 Map
            String skillsJson = skillsObj.toString();
            Map<String, List<String>> activeSkills = JSON.parseObject(
                    skillsJson,
                    new TypeReference<Map<String, List<String>>>() {}
            );

            if (activeSkills == null) {
                log.debug("active_skills 反序列化结果为 null: sessionId={}", sessionId);
                return new HashMap<>();
            }

            log.debug("获取 active_skills 成功: sessionId={}, skills={}", sessionId, activeSkills.keySet());
            return activeSkills;

        } catch (Exception e) {
            log.error("获取 active_skills 失败: sessionId={}", sessionId, e);
            return new HashMap<>();
        }
    }

    /**
     * 设置当前激活的 SKILLS（替换模式）
     *
     * @param sessionId    会话ID，不能为空
     * @param activeSkills SKILLS 集合（Key: SKILL名称，Value: Reference列表），不能为空
     */
    public void setActiveSkills(String sessionId, Map<String, List<String>> activeSkills) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法设置 active_skills");
            return;
        }

        if (activeSkills == null || activeSkills.isEmpty()) {
            log.warn("activeSkills 为空，无法设置: sessionId={}", sessionId);
            return;
        }

        try {
            String key = getSessionKey(sessionId);

            // 序列化为 JSON 字符串
            String skillsJson = JSON.toJSONString(activeSkills);
            redisTemplate.opsForHash().put(key, "active_skills", skillsJson);
            redisTemplate.opsForHash().put(key, "updated_at", LocalDateTime.now().toString());

            // 刷新 TTL
            refreshSession(sessionId);

            log.info("设置 active_skills 成功: sessionId={}, skills={}", sessionId, activeSkills.keySet());

        } catch (Exception e) {
            log.error("设置 active_skills 失败: sessionId={}, skills={}", sessionId, activeSkills.keySet(), e);
        }
    }

    /**
     * 清除当前激活的 SKILLS
     *
     * @param sessionId 会话ID，不能为空
     */
    public void clearActiveSkills(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法清除 active_skills");
            return;
        }

        try {
            String key = getSessionKey(sessionId);
            redisTemplate.opsForHash().delete(key, "active_skills");
            redisTemplate.opsForHash().put(key, "updated_at", LocalDateTime.now().toString());

            log.info("清除 active_skills 成功: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("清除 active_skills 失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 刷新会话 TTL
     *
     * <p>将会话的过期时间重置为配置的 TTL 值</p>
     *
     * @param sessionId 会话ID，不能为空
     */
    public void refreshSession(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法刷新 TTL");
            return;
        }

        try {
            String key = getSessionKey(sessionId);
            long ttl = properties.getRedis().getSessionTtlMinutes() * 60;
            redisTemplate.expire(key, ttl, TimeUnit.SECONDS);

            log.debug("刷新 TTL 成功: sessionId={}, ttl={}秒", sessionId, ttl);

        } catch (Exception e) {
            log.error("刷新 TTL 失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 初始化会话
     *
     * <p>创建新会话，设置初始状态（level=L1, no SKILL）</p>
     *
     * @param sessionId 会话ID，不能为空
     * @param userId    用户ID，不能为空
     */
    public void initSession(String sessionId, String userId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法初始化会话");
            return;
        }

        if (!StringUtils.hasText(userId)) {
            log.warn("userId 为空，无法初始化会话: sessionId={}", sessionId);
            return;
        }

        try {
            String key = getSessionKey(sessionId);

            // 检查会话是否已存在
            Boolean exists = redisTemplate.hasKey(key);
            if (Boolean.TRUE.equals(exists)) {
                log.info("会话已存在，刷新 TTL: sessionId={}", sessionId);
                refreshSession(sessionId);
                return;
            }

            // 创建新会话
            Map<String, String> session = new HashMap<>();
            session.put("level", AgentLevel.L1.name());
            session.put("created_at", LocalDateTime.now().toString());
            session.put("updated_at", LocalDateTime.now().toString());
            session.put("user_id", userId);

            redisTemplate.opsForHash().putAll(key, session);

            // 设置 TTL
            refreshSession(sessionId);

            log.info("初始化会话成功: sessionId={}, userId={}", sessionId, userId);

        } catch (Exception e) {
            log.error("初始化会话失败: sessionId={}, userId={}", sessionId, userId, e);
        }
    }

    /**
     * 获取完整会话状态
     *
     * @param sessionId 会话ID，不能为空
     * @return 会话状态，如果会话不存在返回 null
     */
    public SessionState getSessionState(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法获取会话状态");
            return null;
        }

        try {
            String key = getSessionKey(sessionId);
            Map<Object, Object> data = redisTemplate.opsForHash().entries(key);

            if (data == null || data.isEmpty()) {
                log.debug("会话不存在: sessionId={}", sessionId);
                return null;
            }

            SessionState state = new SessionState();
            state.setSessionId(sessionId);

            // 安全地解析各个字段
            Object levelObj = data.get("level");
            if (levelObj != null) {
                state.setLevel(AgentLevel.valueOf(levelObj.toString()));
            }

            Object skillsObj = data.get("active_skills");
            if (skillsObj != null) {
                try {
                    Map<String, List<String>> activeSkills = JSON.parseObject(
                            skillsObj.toString(),
                            new TypeReference<Map<String, List<String>>>() {}
                    );
                    state.setActiveSkills(activeSkills);
                } catch (Exception e) {
                    log.warn("解析 active_skills 失败: sessionId={}", sessionId, e);
                }
            }

            Object createdAtObj = data.get("created_at");
            if (createdAtObj != null) {
                state.setCreatedAt(LocalDateTime.parse(createdAtObj.toString()));
            }

            Object updatedAtObj = data.get("updated_at");
            if (updatedAtObj != null) {
                state.setUpdatedAt(LocalDateTime.parse(updatedAtObj.toString()));
            }

            Object userIdObj = data.get("user_id");
            if (userIdObj != null) {
                state.setUserId(userIdObj.toString());
            }

            return state;

        } catch (Exception e) {
            log.error("获取会话状态失败: sessionId={}", sessionId, e);
            return null;
        }
    }

    /**
     * 删除会话
     *
     * <p>从 Redis 中删除会话数据</p>
     *
     * @param sessionId 会话ID，不能为空
     */
    public void deleteSession(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法删除会话");
            return;
        }

        try {
            String key = getSessionKey(sessionId);
            Boolean deleted = redisTemplate.delete(key);

            if (Boolean.TRUE.equals(deleted)) {
                log.info("删除会话成功: sessionId={}", sessionId);
            } else {
                log.warn("会话不存在或已删除: sessionId={}", sessionId);
            }

        } catch (Exception e) {
            log.error("删除会话失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取会话 Redis Key
     *
     * @param sessionId 会话ID
     * @return Redis Key，格式：{keyPrefix}:session:{sessionId}
     */
    private String getSessionKey(String sessionId) {
        return properties.getRedis().getKeyPrefix() + ":session:" + sessionId;
    }
}
