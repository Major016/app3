# 智能客服多轮对话 Agent - 状态管理设计

**项目**: textengine-agent-cs
**日期**: 2026-03-04

## 1. 状态管理概述

### 1.1 状态分类

| 状态类型 | 存储位置 | 生命周期 | 用途 |
|---------|---------|---------|------|
| **会话状态** | Redis | 30 分钟 | 当前 level、current SKILL |
| **对话历史** | ChatMemory + MySQL | 永久 | 用户消息、AI 回复 |
| **工具执行日志** | MySQL | 永久 | 工具调用记录、参数、结果 |
| **临时上下文** | 内存 | 单次请求 | ReAct 循环中的临时数据 |

### 1.2 设计原则

1. **短期状态用 Redis**：快速读写，自动过期
2. **长期数据用 MySQL**：持久化存储，支持查询分析
3. **异步持久化**：不阻塞主流程
4. **状态一致性**：Redis 和 MySQL 数据保持一致

## 2. Redis 状态管理

### 2.1 数据结构设计

#### 2.1.1 会话状态 (Hash)

```
Key: cs:agent:session:{sessionId}
Type: Hash
TTL: 1800 seconds (30 minutes)

Fields:
  - level: "L1" | "L2"
  - current_skill: "skill_name" | null
  - created_at: "2026-03-04T10:00:00"
  - updated_at: "2026-03-04T10:05:00"
  - user_id: "user123"
  - tenant: "default"
```

**示例**：
```redis
HSET cs:agent:session:abc123 level "L1"
HSET cs:agent:session:abc123 current_skill "退款流程"
HSET cs:agent:session:abc123 created_at "2026-03-04T10:00:00"
HSET cs:agent:session:abc123 updated_at "2026-03-04T10:05:00"
EXPIRE cs:agent:session:abc123 1800
```

#### 2.1.2 SKILL 缓存 (String)

```
Key: cs:agent:skill:{skillName}
Type: String (JSON)
TTL: 3600 seconds (1 hour)

Value: SkillDetailResponse JSON
```

**示例**：
```redis
SET cs:agent:skill:退款流程 '{"skillName":"退款流程","skillDesc":"...","tools":[...],"content":"..."}'
EXPIRE cs:agent:skill:退款流程 3600
```

### 2.2 SessionStateManager 实现

```java
@Component
public class SessionStateManager {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CsAgentProperties properties;

    private static final String SESSION_KEY_PREFIX = "cs:agent:session:";

    /**
     * 获取当前能力级别
     */
    public AgentLevel getLevel(String sessionId) {
        try {
            String level = (String) redisTemplate.opsForHash()
                .get(getSessionKey(sessionId), "level");

            if (level == null) {
                // 默认 L1
                return AgentLevel.L1;
            }

            return AgentLevel.valueOf(level);

        } catch (Exception e) {
            log.error("获取 level 失败: sessionId={}", sessionId, e);
            // 降级：返回默认值
            return AgentLevel.L1;
        }
    }

    /**
     * 设置能力级别
     */
    public void setLevel(String sessionId, AgentLevel level) {
        try {
            String key = getSessionKey(sessionId);
            redisTemplate.opsForHash().put(key, "level", level.name());
            redisTemplate.opsForHash().put(key, "updated_at",
                LocalDateTime.now().toString());

            // 刷新 TTL
            refreshSession(sessionId);

        } catch (Exception e) {
            log.error("设置 level 失败: sessionId={}, level={}",
                sessionId, level, e);
            // 不抛出异常，允许继续执行
        }
    }

    /**
     * 获取当前 SKILL
     */
    public String getCurrentSkill(String sessionId) {
        try {
            return (String) redisTemplate.opsForHash()
                .get(getSessionKey(sessionId), "current_skill");

        } catch (Exception e) {
            log.error("获取 current_skill 失败: sessionId={}", sessionId, e);
            return null;
        }
    }

    /**
     * 设置当前 SKILL
     */
    public void setCurrentSkill(String sessionId, String skillName) {
        try {
            String key = getSessionKey(sessionId);
            redisTemplate.opsForHash().put(key, "current_skill", skillName);
            redisTemplate.opsForHash().put(key, "updated_at",
                LocalDateTime.now().toString());

            // 刷新 TTL
            refreshSession(sessionId);

            log.info("设置 current_skill: sessionId={}, skill={}",
                sessionId, skillName);

        } catch (Exception e) {
            log.error("设置 current_skill 失败: sessionId={}, skill={}",
                sessionId, skillName, e);
        }
    }

    /**
     * 清除当前 SKILL
     */
    public void clearCurrentSkill(String sessionId) {
        try {
            String key = getSessionKey(sessionId);
            redisTemplate.opsForHash().delete(key, "current_skill");
            redisTemplate.opsForHash().put(key, "updated_at",
                LocalDateTime.now().toString());

            log.info("清除 current_skill: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("清除 current_skill 失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 刷新会话 TTL
     */
    public void refreshSession(String sessionId) {
        try {
            String key = getSessionKey(sessionId);
            long ttl = properties.getRedis().getSessionTtlMinutes() * 60;
            redisTemplate.expire(key, ttl, TimeUnit.SECONDS);

        } catch (Exception e) {
            log.error("刷新 TTL 失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 初始化会话
     */
    public void initSession(String sessionId, String userId, String tenant) {
        try {
            String key = getSessionKey(sessionId);

            Map<String, String> session = new HashMap<>();
            session.put("level", AgentLevel.L1.name());
            session.put("created_at", LocalDateTime.now().toString());
            session.put("updated_at", LocalDateTime.now().toString());
            session.put("user_id", userId);
            session.put("tenant", tenant);

            redisTemplate.opsForHash().putAll(key, session);

            // 设置 TTL
            refreshSession(sessionId);

            log.info("初始化会话: sessionId={}, userId={}, tenant={}",
                sessionId, userId, tenant);

        } catch (Exception e) {
            log.error("初始化会话失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 获取完整会话状态
     */
    public SessionState getSessionState(String sessionId) {
        try {
            String key = getSessionKey(sessionId);
            Map<Object, Object> data = redisTemplate.opsForHash().entries(key);

            if (data.isEmpty()) {
                return null;
            }

            SessionState state = new SessionState();
            state.setSessionId(sessionId);
            state.setLevel(AgentLevel.valueOf((String) data.get("level")));
            state.setCurrentSkill((String) data.get("current_skill"));
            state.setCreatedAt(LocalDateTime.parse((String) data.get("created_at")));
            state.setUpdatedAt(LocalDateTime.parse((String) data.get("updated_at")));
            state.setUserId((String) data.get("user_id"));
            state.setTenant((String) data.get("tenant"));

            return state;

        } catch (Exception e) {
            log.error("获取会话状态失败: sessionId={}", sessionId, e);
            return null;
        }
    }

    /**
     * 删除会话
     */
    public void deleteSession(String sessionId) {
        try {
            String key = getSessionKey(sessionId);
            redisTemplate.delete(key);

            log.info("删除会话: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("删除会话失败: sessionId={}", sessionId, e);
        }
    }

    private String getSessionKey(String sessionId) {
        return SESSION_KEY_PREFIX + sessionId;
    }
}
```

### 2.3 SessionState 数据模型

```java
@Data
public class SessionState {
    private String sessionId;
    private AgentLevel level;
    private String currentSkill;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String userId;
    private String tenant;
}
```

## 3. ChatMemory 管理

### 3.1 ChatMemory 策略

#### 3.1.1 保存内容

**保存**：
- 用户消息 (UserMessage)
- 最终 AI 回复 (AiMessage，不包含 tool_calls)

**不保存**：
- System Prompt（每次动态生成）
- 工具执行过程（AiMessage with tool_calls、ToolExecutionResultMessage）
- 中间推理过程

#### 3.1.2 保存时机

- 请求结束后一次性保存
- 只保存用户消息和最终 AI 回复

#### 3.1.3 数量限制

- 最多保存最近 20 条消息（10 轮对话）
- 超出部分自动删除最旧的消息

### 3.2 ChatMemoryStore 实现

```java
@Component
public class ChatMemoryStore {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CsAgentProperties properties;

    private static final String MEMORY_KEY_PREFIX = "cs:agent:memory:";

    /**
     * 获取历史消息
     */
    public List<ChatMessage> getMessages(String sessionId, int limit) {
        try {
            String key = getMemoryKey(sessionId);
            List<String> jsonList = redisTemplate.opsForList()
                .range(key, -limit, -1);

            if (jsonList == null || jsonList.isEmpty()) {
                return new ArrayList<>();
            }

            return jsonList.stream()
                .map(this::deserializeMessage)
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取历史消息失败: sessionId={}", sessionId, e);
            return new ArrayList<>();
        }
    }

    /**
     * 添加消息
     */
    public void addMessage(String sessionId, ChatMessage message) {
        try {
            String key = getMemoryKey(sessionId);
            String json = serializeMessage(message);

            redisTemplate.opsForList().rightPush(key, json);

            // 限制数量
            int maxMessages = properties.getMemory().getMaxMessages();
            redisTemplate.opsForList().trim(key, -maxMessages, -1);

            // 设置 TTL（与会话 TTL 一致）
            long ttl = properties.getRedis().getSessionTtlMinutes() * 60;
            redisTemplate.expire(key, ttl, TimeUnit.SECONDS);

        } catch (Exception e) {
            log.error("添加消息失败: sessionId={}", sessionId, e);
        }
    }

    /**
     * 批量添加消息
     */
    public void addMessages(String sessionId, List<ChatMessage> messages) {
        for (ChatMessage message : messages) {
            addMessage(sessionId, message);
        }
    }

    /**
     * 清空历史消息
     */
    public void clearMessages(String sessionId) {
        try {
            String key = getMemoryKey(sessionId);
            redisTemplate.delete(key);

            log.info("清空历史消息: sessionId={}", sessionId);

        } catch (Exception e) {
            log.error("清空历史消息失败: sessionId={}", sessionId, e);
        }
    }

    private String getMemoryKey(String sessionId) {
        return MEMORY_KEY_PREFIX + sessionId;
    }

    private String serializeMessage(ChatMessage message) {
        // 简化序列化，只保存必要信息
        Map<String, Object> data = new HashMap<>();
        data.put("type", message.type().toString());

        if (message instanceof UserMessage) {
            data.put("text", ((UserMessage) message).singleText());
        } else if (message instanceof AiMessage) {
            data.put("text", ((AiMessage) message).text());
        }

        return JSON.toJSONString(data);
    }

    private ChatMessage deserializeMessage(String json) {
        Map<String, Object> data = JSON.parseObject(json, Map.class);
        String type = (String) data.get("type");
        String text = (String) data.get("text");

        if ("USER".equals(type)) {
            return UserMessage.from(text);
        } else if ("AI".equals(type)) {
            return AiMessage.from(text);
        }

        throw new IllegalArgumentException("Unknown message type: " + type);
    }
}
```

### 3.3 ChatMemory 使用示例

```java
// 1. 加载历史消息
List<ChatMessage> history = chatMemoryStore.getMessages(sessionId, 20);

// 2. 构建消息列表
List<ChatMessage> messages = new ArrayList<>();
messages.add(SystemMessage.from(systemPrompt));
messages.addAll(history);
messages.add(UserMessage.from(userMessage));

// 3. 执行 ReAct 循环
// ...

// 4. 保存新消息
chatMemoryStore.addMessage(sessionId, UserMessage.from(userMessage));
chatMemoryStore.addMessage(sessionId, AiMessage.from(finalAnswer));
```

## 4. 异步持久化

### 4.1 事件驱动架构

```
CsAgentRobotExecutor
    ↓ (发布事件)
ApplicationEventPublisher
    ↓ (异步处理)
ConversationPersistenceListener
    ↓ (写入数据库)
MySQL
```

### 4.2 事件定义

#### 4.2.1 ConversationMessageEvent

```java
@Data
@AllArgsConstructor
public class ConversationMessageEvent {
    private String sessionId;
    private String userId;
    private String tenant;
    private AgentLevel level;
    private String userMessage;
    private String aiResponse;
    private LocalDateTime timestamp;
    private Map<String, Object> metadata;
}
```

#### 4.2.2 ToolExecutionEvent

```java
@Data
@AllArgsConstructor
public class ToolExecutionEvent {
    private String sessionId;
    private String toolName;
    private String arguments;
    private String result;
    private boolean success;
    private String errorMessage;
    private long executionTimeMs;
    private LocalDateTime timestamp;
}
```

### 4.3 事件发布

```java
@Component
public class AgentEventPublisher {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public void publishConversationMessage(
        String sessionId,
        String userId,
        String tenant,
        AgentLevel level,
        String userMessage,
        String aiResponse
    ) {
        ConversationMessageEvent event = new ConversationMessageEvent(
            sessionId,
            userId,
            tenant,
            level,
            userMessage,
            aiResponse,
            LocalDateTime.now(),
            new HashMap<>()
        );

        eventPublisher.publishEvent(event);
    }

    public void publishToolExecution(
        String sessionId,
        String toolName,
        String arguments,
        String result,
        boolean success,
        String errorMessage,
        long executionTimeMs
    ) {
        ToolExecutionEvent event = new ToolExecutionEvent(
            sessionId,
            toolName,
            arguments,
            result,
            success,
            errorMessage,
            executionTimeMs,
            LocalDateTime.now()
        );

        eventPublisher.publishEvent(event);
    }
}
```

### 4.4 事件监听器

```java
@Component
@Slf4j
public class ConversationPersistenceListener {

    @Autowired
    private ConversationHistoryMapper conversationHistoryMapper;

    @Autowired
    private ToolExecutionLogMapper toolExecutionLogMapper;

    /**
     * 处理对话消息事件
     */
    @Async("conversationPersistenceExecutor")
    @EventListener
    @Transactional
    public void handleConversationMessage(ConversationMessageEvent event) {
        try {
            ConversationHistory record = new ConversationHistory();
            record.setSessionId(event.getSessionId());
            record.setUserId(event.getUserId());
            record.setTenant(event.getTenant());
            record.setLevel(event.getLevel().name());
            record.setUserMessage(event.getUserMessage());
            record.setAiResponse(event.getAiResponse());
            record.setCreatedAt(event.getTimestamp());

            conversationHistoryMapper.insert(record);

            log.info("对话消息已持久化: sessionId={}", event.getSessionId());

        } catch (Exception e) {
            log.error("对话消息持久化失败: sessionId={}",
                event.getSessionId(), e);
            // 不抛出异常，避免影响主流程
        }
    }

    /**
     * 处理工具执行事件
     */
    @Async("conversationPersistenceExecutor")
    @EventListener
    @Transactional
    public void handleToolExecution(ToolExecutionEvent event) {
        try {
            ToolExecutionLog record = new ToolExecutionLog();
            record.setSessionId(event.getSessionId());
            record.setToolName(event.getToolName());
            record.setArguments(event.getArguments());
            record.setResult(event.getResult());
            record.setSuccess(event.isSuccess());
            record.setErrorMessage(event.getErrorMessage());
            record.setExecutionTimeMs(event.getExecutionTimeMs());
            record.setCreatedAt(event.getTimestamp());

            toolExecutionLogMapper.insert(record);

            log.info("工具执行日志已持久化: sessionId={}, tool={}",
                event.getSessionId(), event.getToolName());

        } catch (Exception e) {
            log.error("工具执行日志持久化失败: sessionId={}, tool={}",
                event.getSessionId(), event.getToolName(), e);
        }
    }
}
```

### 4.5 异步线程池配置

```java
@Configuration
@EnableAsync
public class AsyncConfiguration {

    @Bean("conversationPersistenceExecutor")
    public Executor conversationPersistenceExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("conversation-persistence-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
```

## 5. 状态一致性保证

### 5.1 Redis 与 MySQL 一致性

**策略**：
- Redis 作为主要数据源（实时状态）
- MySQL 作为备份数据源（历史记录）
- 异步持久化，允许短暂不一致

**恢复机制**：
- 如果 Redis 数据丢失，从 MySQL 恢复最近状态
- 定期同步 Redis 和 MySQL 数据

### 5.2 并发控制

**问题**：同一会话的并发请求可能导致状态不一致

**解决方案**：
```java
@Component
public class SessionLockManager {

    @Autowired
    private RedissonClient redissonClient;

    public <T> T executeWithLock(String sessionId, Supplier<T> action) {
        String lockKey = "cs:agent:lock:" + sessionId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，最多等待 5 秒，锁定 30 秒
            if (lock.tryLock(5, 30, TimeUnit.SECONDS)) {
                try {
                    return action.get();
                } finally {
                    lock.unlock();
                }
            } else {
                throw new RuntimeException("获取会话锁失败: " + sessionId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取会话锁被中断: " + sessionId, e);
        }
    }
}
```

**使用示例**：
```java
return sessionLockManager.executeWithLock(sessionId, () -> {
    // 执行 ReAct 循环
    return executeReActLoop(sessionId, userMessage, level);
});
```

## 6. 监控与告警

### 6.1 关键指标

- Redis 连接数
- Redis 命令执行时间
- Redis 内存使用率
- MySQL 写入延迟
- 异步队列长度
- 持久化失败次数

### 6.2 告警规则

- Redis 连接失败 > 10 次/分钟
- MySQL 写入延迟 > 1 秒
- 异步队列积压 > 100 条
- 持久化失败率 > 5%

## 7. 故障恢复

### 7.1 Redis 故障

**现象**：Redis 连接失败

**处理**：
1. 降级到默认状态（L1, no SKILL）
2. 记录日志
3. 继续执行请求
4. 不保存状态

### 7.2 MySQL 故障

**现象**：MySQL 写入失败

**处理**：
1. 记录日志
2. 不影响主流程
3. 数据暂存 Redis（如果可用）
4. 故障恢复后补写

### 7.3 数据恢复

**场景**：Redis 数据丢失

**恢复步骤**：
1. 从 MySQL 查询最近的会话状态
2. 重建 Redis 数据
3. 设置合适的 TTL
