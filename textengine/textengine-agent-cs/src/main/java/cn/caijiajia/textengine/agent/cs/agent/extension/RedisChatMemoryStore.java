package cn.caijiajia.textengine.agent.cs.agent.extension;

import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 基于 Redis 的对话历史存储管理器（实现 Langchain4j 的 ChatMemoryStore 接口）
 *
 * <p>负责管理对话历史消息的读写</p>
 * <p>使用 Redis List 存储，自动限制数量</p>
 *
 * <p>Redis 数据结构：</p>
 * <pre>
 * Key: cs:agent:memory:{sessionId}
 * Type: List
 * TTL: 1800 seconds (30 minutes)
 *
 * Value: JSON 格式的消息
 * {
 *   "type": "USER" | "AI" | "AI_TOOL_CALL" | "TOOL_RESULT",
 *   "text": "消息内容"
 * }
 * </pre>
 *
 * <p>保存策略：</p>
 * <ul>
 *   <li>保存用户消息（UserMessage）和最终 AI 回复（AiMessage）</li>
 *   <li>保存业务工具调用请求（AiMessage with toolExecutionRequests）和工具执行结果（ToolExecutionResultMessage）</li>
 *   <li>不保存 System Prompt、中间推理过程</li>
 *   <li>最多保存最近 N 条消息（配置项：cs.agent.memory.max-messages）</li>
 *   <li>超出部分自动删除最旧的消息</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @date 2026-03-05
 */
@Slf4j
@Component
public class RedisChatMemoryStore implements ChatMemoryStore {

    private static final String TYPE_USER = "USER";
    private static final String TYPE_AI = "AI";
    private static final String TYPE_AI_TOOL_CALL = "AI_TOOL_CALL";
    private static final String TYPE_TOOL_RESULT = "TOOL_RESULT";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CsAgentProperties properties;

    /**
     * 获取历史消息（实现 Langchain4j 接口）
     *
     * @param memoryId 会话ID（对应 sessionId）
     * @return 历史消息列表，按时间顺序排列（最旧的在前）
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String sessionId = memoryId.toString();
        int limit = properties.getMemory().getMaxMessages();

        return getMessages(sessionId, limit);
    }

    /**
     * 更新历史消息（实现 Langchain4j 接口）
     *
     * <p>Langchain4j 会在每次对话后调用此方法更新历史</p>
     * <p>注意：不要清空历史，而是增量更新，保留工具调用失败的记忆</p>
     *
     * @param memoryId 会话ID（对应 sessionId）
     * @param messages 新的消息列表（包含所有历史消息）
     */
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String sessionId = memoryId.toString();

        if (messages == null || messages.isEmpty()) {
            log.debug("消息列表为空，跳过更新: sessionId={}", sessionId);
            return;
        }

        try {
            // 获取当前历史消息数量
            long currentCount = getMessageCount(sessionId);

            // 只添加新增的消息（避免重复添加）
            if (messages.size() > currentCount) {
                List<ChatMessage> newMessages = messages.subList((int) currentCount, messages.size());
                addMessages(sessionId, newMessages);
                log.debug("增量更新消息: sessionId={}, 新增={}, 总数={}",
                        sessionId, newMessages.size(), messages.size());
            } else {
                log.debug("无新消息需要更新: sessionId={}, 当前={}, 传入={}",
                        sessionId, currentCount, messages.size());
            }

        } catch (Exception e) {
            log.error("更新消息失败: sessionId={}, count={}", sessionId, messages.size(), e);
        }
    }

    /**
     * 删除历史消息（实现 Langchain4j 接口）
     *
     * @param memoryId 会话ID（对应 sessionId）
     */
    @Override
    public void deleteMessages(Object memoryId) {
        String sessionId = memoryId.toString();
        clearMessages(sessionId);
    }

    /**
     * 获取历史消息
     *
     * @param sessionId 会话ID，不能为空
     * @param limit     获取的最大消息数量，必须 > 0
     * @return 历史消息列表，按时间顺序排列（最旧的在前）
     */
    public List<ChatMessage> getMessages(String sessionId, int limit) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法获取历史消息");
            return new ArrayList<>();
        }

        if (limit <= 0) {
            log.warn("limit 必须大于 0: sessionId={}, limit={}", sessionId, limit);
            return new ArrayList<>();
        }

        try {
            String key = getMemoryKey(sessionId);

            // 获取最近 limit 条消息（从右侧获取）
            List<Object> jsonList = redisTemplate.opsForList().range(key, -limit, -1);

            if (jsonList == null || jsonList.isEmpty()) {
                log.debug("历史消息为空: sessionId={}", sessionId);
                return new ArrayList<>();
            }

            // 反序列化消息
            List<ChatMessage> messages = jsonList.stream()
                    .map(obj -> deserializeMessage(obj.toString()))
                    .filter(msg -> msg != null)
                    .collect(Collectors.toList());

            log.debug("获取历史消息成功: sessionId={}, count={}", sessionId, messages.size());
            return messages;

        } catch (Exception e) {
            log.error("获取历史消息失败: sessionId={}, limit={}", sessionId, limit, e);
            // 降级：返回空列表
            return new ArrayList<>();
        }
    }

    /**
     * 添加单条消息
     *
     * @param sessionId 会话ID，不能为空
     * @param message   消息对象，不能为 null
     */
    public void addMessage(String sessionId, ChatMessage message) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法添加消息");
            return;
        }

        if (message == null) {
            log.warn("message 为 null，无法添加: sessionId={}", sessionId);
            return;
        }

        // 只保存 UserMessage、AiMessage 和 ToolExecutionResultMessage
        if (!(message instanceof UserMessage) && !(message instanceof AiMessage)
                && !(message instanceof ToolExecutionResultMessage)) {
            log.debug("跳过不支持的消息类型: sessionId={}, type={}", sessionId, message.type());
            return;
        }

        try {
            String key = getMemoryKey(sessionId);
            String json = serializeMessage(message);

            // 添加到列表右侧（最新的消息）
            redisTemplate.opsForList().rightPush(key, json);

            // 限制列表长度，保留最近的 N 条消息
            int maxMessages = properties.getMemory().getMaxMessages();
            redisTemplate.opsForList().trim(key, -maxMessages, -1);

            // 设置 TTL（与会话 TTL 一致）
            long ttl = properties.getRedis().getSessionTtlMinutes() * 60;
            redisTemplate.expire(key, ttl, TimeUnit.SECONDS);

            log.debug("添加消息成功: sessionId={}, type={}", sessionId, message.type());

        } catch (Exception e) {
            log.error("添加消息失败: sessionId={}, type={}", sessionId, message.type(), e);
        }
    }

    /**
     * 批量添加消息
     *
     * @param sessionId 会话ID，不能为空
     * @param messages  消息列表，不能为 null
     */
    public void addMessages(String sessionId, List<ChatMessage> messages) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法批量添加消息");
            return;
        }

        if (messages == null || messages.isEmpty()) {
            log.debug("消息列表为空，跳过添加: sessionId={}", sessionId);
            return;
        }

        try {
            // 逐条添加消息
            for (ChatMessage message : messages) {
                addMessage(sessionId, message);
            }

            log.debug("批量添加消息成功: sessionId={}, count={}", sessionId, messages.size());

        } catch (Exception e) {
            log.error("批量添加消息失败: sessionId={}, count={}", sessionId, messages.size(), e);
        }
    }

    /**
     * 清空历史消息
     *
     * @param sessionId 会话ID，不能为空
     */
    public void clearMessages(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法清空历史消息");
            return;
        }

        try {
            String key = getMemoryKey(sessionId);
            Boolean deleted = redisTemplate.delete(key);

            if (Boolean.TRUE.equals(deleted)) {
                log.info("清空历史消息成功: sessionId={}", sessionId);
            } else {
                log.debug("历史消息不存在或已清空: sessionId={}", sessionId);
            }

        } catch (Exception e) {
            log.error("清空历史消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 清空指定 session 中所有工具相关的消息（AI_TOOL_CALL + TOOL_RESULT）
     *
     * <p>保留纯文本的 USER 和 AI 消息，清除业务工具缓存</p>
     * <p>用于操作类工具执行后或 SKILL 切换时清空前序工具结果缓存</p>
     *
     * @param sessionId 会话ID，不能为空
     */
    public void clearToolResultMessages(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法清空工具缓存");
            return;
        }

        try {
            String key = getMemoryKey(sessionId);

            // 1. 读取 Redis List 所有消息
            List<Object> jsonList = redisTemplate.opsForList().range(key, 0, -1);
            if (jsonList == null || jsonList.isEmpty()) {
                log.debug("历史消息为空，无需清空工具缓存: sessionId={}", sessionId);
                return;
            }

            // 2. 过滤掉 AI_TOOL_CALL 和 TOOL_RESULT 类型的消息
            List<String> retained = new ArrayList<>();
            int removedCount = 0;
            for (Object obj : jsonList) {
                String json = obj.toString();
                try {
                    JSONObject data = JSON.parseObject(json);
                    String type = data.getString("type");
                    if (TYPE_AI_TOOL_CALL.equals(type) || TYPE_TOOL_RESULT.equals(type)) {
                        removedCount++;
                        continue;
                    }
                } catch (Exception e) {
                    log.warn("解析消息类型失败，保留该消息: json={}", json, e);
                }
                retained.add(json);
            }

            if (removedCount == 0) {
                log.debug("无工具缓存消息需要清空: sessionId={}", sessionId);
                return;
            }

            // 3. 获取当前 TTL（用于恢复）
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);

            // 4. 重写 Redis List（delete + rightPushAll）
            redisTemplate.delete(key);
            if (!retained.isEmpty()) {
                redisTemplate.opsForList().rightPushAll(key, retained.toArray());
            }

            // 5. 恢复 TTL
            if (ttl != null && ttl > 0 && !retained.isEmpty()) {
                redisTemplate.expire(key, ttl, TimeUnit.SECONDS);
            }

            log.info("清空工具缓存消息成功: sessionId={}, removed={}, retained={}",
                    sessionId, removedCount, retained.size());

        } catch (Exception e) {
            log.error("清空工具缓存消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取历史消息数量
     *
     * @param sessionId 会话ID，不能为空
     * @return 消息数量，失败时返回 0
     */
    public long getMessageCount(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            log.warn("sessionId 为空，无法获取消息数量");
            return 0;
        }

        try {
            String key = getMemoryKey(sessionId);
            Long size = redisTemplate.opsForList().size(key);
            return size != null ? size : 0;

        } catch (Exception e) {
            log.error("获取消息数量失败: sessionId={}", sessionId, e);
            return 0;
        }
    }

    /**
     * 获取内存 Redis Key
     *
     * @param sessionId 会话ID
     * @return Redis Key，格式：{keyPrefix}:memory:{sessionId}
     */
    private String getMemoryKey(String sessionId) {
        return properties.getRedis().getKeyPrefix() + ":memory:" + sessionId;
    }

    /**
     * 序列化消息为 JSON
     *
     * <p>支持 4 种消息类型：</p>
     * <ul>
     *   <li>USER — 用户消息</li>
     *   <li>AI — 纯文本 AI 回复</li>
     *   <li>AI_TOOL_CALL — 含工具调用请求的 AI 消息</li>
     *   <li>TOOL_RESULT — 工具执行结果</li>
     * </ul>
     *
     * @param message 消息对象
     * @return JSON 字符串
     */
    private String serializeMessage(ChatMessage message) {
        JSONObject data = new JSONObject();

        if (message instanceof UserMessage userMsg) {
            data.put("type", TYPE_USER);
            data.put("text", userMsg.singleText());
        } else if (message instanceof AiMessage aiMsg) {
            if (aiMsg.hasToolExecutionRequests()) {
                data.put("type", TYPE_AI_TOOL_CALL);
                JSONArray toolRequests = new JSONArray();
                for (ToolExecutionRequest req : aiMsg.toolExecutionRequests()) {
                    JSONObject reqObj = new JSONObject();
                    reqObj.put("id", req.id());
                    reqObj.put("name", req.name());
                    reqObj.put("arguments", req.arguments());
                    toolRequests.add(reqObj);
                }
                data.put("toolRequests", toolRequests);
            } else {
                data.put("type", TYPE_AI);
                data.put("text", aiMsg.text());
            }
        } else if (message instanceof ToolExecutionResultMessage toolMsg) {
            data.put("type", TYPE_TOOL_RESULT);
            data.put("id", toolMsg.id());
            data.put("toolName", toolMsg.toolName());
            data.put("text", toolMsg.text());
        }

        return data.toJSONString();
    }

    /**
     * 反序列化 JSON 为消息对象
     *
     * <p>支持 4 种消息类型，向后兼容旧格式（USER/AI）</p>
     *
     * @param json JSON 字符串
     * @return ChatMessage 对象，解析失败返回 null
     */
    private ChatMessage deserializeMessage(String json) {
        try {
            JSONObject data = JSON.parseObject(json);
            String type = data.getString("type");

            return switch (type) {
                case TYPE_USER -> {
                    String text = data.getString("text");
                    if (text == null) {
                        log.warn("USER 消息文本为空，跳过: json={}", json);
                        yield null;
                    }
                    yield UserMessage.from(text);
                }
                case TYPE_AI -> {
                    String text = data.getString("text");
                    if (text == null) {
                        log.warn("AI 消息文本为空，跳过: json={}", json);
                        yield null;
                    }
                    yield AiMessage.from(text);
                }
                case TYPE_AI_TOOL_CALL -> {
                    JSONArray toolRequests = data.getJSONArray("toolRequests");
                    if (toolRequests == null || toolRequests.isEmpty()) {
                        log.warn("AI_TOOL_CALL 无工具请求，跳过: json={}", json);
                        yield null;
                    }
                    List<ToolExecutionRequest> requests = new ArrayList<>();
                    for (int i = 0; i < toolRequests.size(); i++) {
                        JSONObject reqObj = toolRequests.getJSONObject(i);
                        requests.add(ToolExecutionRequest.builder()
                                .id(reqObj.getString("id"))
                                .name(reqObj.getString("name"))
                                .arguments(reqObj.getString("arguments"))
                                .build());
                    }
                    yield AiMessage.from(requests);
                }
                case TYPE_TOOL_RESULT -> {
                    String id = data.getString("id");
                    String toolName = data.getString("toolName");
                    String text = data.getString("text");
                    yield ToolExecutionResultMessage.from(id, toolName, text);
                }
                default -> {
                    log.warn("未知的消息类型: type={}, json={}", type, json);
                    yield null;
                }
            };

        } catch (Exception e) {
            log.error("反序列化消息失败: json={}", json, e);
            return null;
        }
    }
}
