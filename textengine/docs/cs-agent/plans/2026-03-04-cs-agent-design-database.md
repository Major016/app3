# 智能客服多轮对话 Agent - 数据库设计

**项目**: textengine-agent-cs
**日期**: 2026-03-04

## 1. 数据库表设计

### 1.1 conversation_history (对话历史表)

**用途**：记录用户与 Agent 的对话历史

```sql
CREATE TABLE `conversation_history` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `user_id` varchar(64) NOT NULL COMMENT '用户ID',
  `tenant` varchar(32) NOT NULL DEFAULT 'default' COMMENT '租户',
  `level` varchar(10) NOT NULL COMMENT '能力级别: L1, L2',
  `user_message` text NOT NULL COMMENT '用户消息',
  `ai_response` text NOT NULL COMMENT 'AI 回复',
  `metadata` json DEFAULT NULL COMMENT '元数据（JSON格式）',
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话历史表';
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键，自增 |
| session_id | varchar(64) | 会话ID，用于关联同一会话的多轮对话 |
| user_id | varchar(64) | 用户ID |
| tenant | varchar(32) | 租户标识，支持多租户 |
| level | varchar(10) | 当前能力级别（L1/L2） |
| user_message | text | 用户发送的消息 |
| ai_response | text | AI 的回复 |
| metadata | json | 元数据，如：当前SKILL、工具调用次数等 |

**索引说明**：
- `idx_session_id`：按会话ID查询对话历史
- `idx_user_id`：按用户ID查询对话历史
- `idx_created_at`：按时间范围查询

**示例数据**：
```sql
INSERT INTO conversation_history (
  session_id, user_id, tenant, level,
  user_message, ai_response, metadata
) VALUES (
  'abc123', 'user001', 'default', 'L1',
  '我想退款',
  '您好，我看到您有一笔订单可以退款。请问您要退款的原因是什么？',
  '{"current_skill": "退款流程", "tool_calls": 2}'
);
```

### 1.2 tool_execution_log (工具执行日志表)

**用途**：记录工具调用的详细信息

```sql
CREATE TABLE `tool_execution_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `tool_name` varchar(100) NOT NULL COMMENT '工具名称',
  `arguments` text COMMENT '工具参数（JSON格式）',
  `result` text COMMENT '执行结果',
  `success` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否成功: 1-成功, 0-失败',
  `error_message` text COMMENT '错误信息',
  `execution_time_ms` bigint(20) NOT NULL DEFAULT '0' COMMENT '执行时间（毫秒）',
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_tool_name` (`tool_name`),
  KEY `idx_success` (`success`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工具执行日志表';
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键，自增 |
| session_id | varchar(64) | 会话ID |
| tool_name | varchar(100) | 工具名称 |
| arguments | text | 工具参数（JSON格式） |
| result | text | 执行结果 |
| success | tinyint | 是否成功（1-成功，0-失败） |
| error_message | text | 错误信息（失败时记录） |
| execution_time_ms | bigint | 执行时间（毫秒） |

**索引说明**：
- `idx_session_id`：按会话ID查询工具调用记录
- `idx_tool_name`：按工具名称统计调用情况
- `idx_success`：按成功/失败统计
- `idx_created_at`：按时间范围查询

**示例数据**：
```sql
INSERT INTO tool_execution_log (
  session_id, tool_name, arguments, result,
  success, execution_time_ms
) VALUES (
  'abc123', 'queryUser', '{"userId": "user001"}',
  '{"orderId": "order123", "status": "completed"}',
  1, 150
);
```

### 1.3 agent_session (会话元数据表)

**用途**：记录会话的元数据信息

```sql
CREATE TABLE `agent_session` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `user_id` varchar(64) NOT NULL COMMENT '用户ID',
  `tenant` varchar(32) NOT NULL DEFAULT 'default' COMMENT '租户',
  `initial_level` varchar(10) NOT NULL COMMENT '初始能力级别',
  `final_level` varchar(10) NOT NULL COMMENT '最终能力级别',
  `total_messages` int(11) NOT NULL DEFAULT '0' COMMENT '总消息数',
  `total_tool_calls` int(11) NOT NULL DEFAULT '0' COMMENT '总工具调用次数',
  `skills_used` json DEFAULT NULL COMMENT '使用的SKILL列表',
  `exit_reason` varchar(50) DEFAULT NULL COMMENT '退出原因: final_answer, to_human, out_of_scope',
  `started_at` timestamp NOT NULL COMMENT '会话开始时间',
  `ended_at` timestamp NULL DEFAULT NULL COMMENT '会话结束时间',
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_id` (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_started_at` (`started_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话元数据表';
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键，自增 |
| session_id | varchar(64) | 会话ID（唯一） |
| user_id | varchar(64) | 用户ID |
| tenant | varchar(32) | 租户标识 |
| initial_level | varchar(10) | 初始能力级别 |
| final_level | varchar(10) | 最终能力级别 |
| total_messages | int | 总消息数 |
| total_tool_calls | int | 总工具调用次数 |
| skills_used | json | 使用的SKILL列表 |
| exit_reason | varchar(50) | 退出原因 |
| started_at | timestamp | 会话开始时间 |
| ended_at | timestamp | 会话结束时间 |

**示例数据**：
```sql
INSERT INTO agent_session (
  session_id, user_id, tenant,
  initial_level, final_level,
  total_messages, total_tool_calls,
  skills_used, exit_reason,
  started_at, ended_at
) VALUES (
  'abc123', 'user001', 'default',
  'L1', 'L2',
  5, 8,
  '["退款流程", "订单查询"]',
  'final_answer',
  '2026-03-04 10:00:00',
  '2026-03-04 10:05:00'
);
```

## 2. MyBatis Mapper 接口

### 2.1 ConversationHistoryMapper

```java
@Mapper
public interface ConversationHistoryMapper {

    /**
     * 插入对话记录
     */
    @Insert("INSERT INTO conversation_history " +
            "(session_id, user_id, tenant, level, user_message, ai_response, metadata) " +
            "VALUES (#{sessionId}, #{userId}, #{tenant}, #{level}, #{userMessage}, #{aiResponse}, #{metadata})")
    int insert(ConversationHistory record);

    /**
     * 根据会话ID查询对话历史
     */
    @Select("SELECT * FROM conversation_history " +
            "WHERE session_id = #{sessionId} " +
            "ORDER BY created_at ASC")
    List<ConversationHistory> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据用户ID查询对话历史
     */
    @Select("SELECT * FROM conversation_history " +
            "WHERE user_id = #{userId} " +
            "ORDER BY created_at DESC " +
            "LIMIT #{limit}")
    List<ConversationHistory> selectByUserId(
        @Param("userId") String userId,
        @Param("limit") int limit
    );

    /**
     * 根据时间范围查询对话历史
     */
    @Select("SELECT * FROM conversation_history " +
            "WHERE created_at BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY created_at DESC")
    List<ConversationHistory> selectByTimeRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
```

### 2.2 ToolExecutionLogMapper

```java
@Mapper
public interface ToolExecutionLogMapper {

    /**
     * 插入工具执行日志
     */
    @Insert("INSERT INTO tool_execution_log " +
            "(session_id, tool_name, arguments, result, success, error_message, execution_time_ms) " +
            "VALUES (#{sessionId}, #{toolName}, #{arguments}, #{result}, #{success}, #{errorMessage}, #{executionTimeMs})")
    int insert(ToolExecutionLog record);

    /**
     * 根据会话ID查询工具执行日志
     */
    @Select("SELECT * FROM tool_execution_log " +
            "WHERE session_id = #{sessionId} " +
            "ORDER BY created_at ASC")
    List<ToolExecutionLog> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 统计工具调用次数
     */
    @Select("SELECT tool_name, COUNT(*) as count " +
            "FROM tool_execution_log " +
            "WHERE created_at BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY tool_name " +
            "ORDER BY count DESC")
    List<Map<String, Object>> countByToolName(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计工具成功率
     */
    @Select("SELECT tool_name, " +
            "SUM(CASE WHEN success = 1 THEN 1 ELSE 0 END) as success_count, " +
            "COUNT(*) as total_count " +
            "FROM tool_execution_log " +
            "WHERE created_at BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY tool_name")
    List<Map<String, Object>> calculateSuccessRate(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
```

### 2.3 AgentSessionMapper

```java
@Mapper
public interface AgentSessionMapper {

    /**
     * 插入会话记录
     */
    @Insert("INSERT INTO agent_session " +
            "(session_id, user_id, tenant, initial_level, final_level, " +
            "total_messages, total_tool_calls, skills_used, exit_reason, started_at, ended_at) " +
            "VALUES (#{sessionId}, #{userId}, #{tenant}, #{initialLevel}, #{finalLevel}, " +
            "#{totalMessages}, #{totalToolCalls}, #{skillsUsed}, #{exitReason}, #{startedAt}, #{endedAt})")
    int insert(AgentSession record);

    /**
     * 更新会话记录
     */
    @Update("UPDATE agent_session SET " +
            "final_level = #{finalLevel}, " +
            "total_messages = #{totalMessages}, " +
            "total_tool_calls = #{totalToolCalls}, " +
            "skills_used = #{skillsUsed}, " +
            "exit_reason = #{exitReason}, " +
            "ended_at = #{endedAt} " +
            "WHERE session_id = #{sessionId}")
    int update(AgentSession record);

    /**
     * 根据会话ID查询
     */
    @Select("SELECT * FROM agent_session WHERE session_id = #{sessionId}")
    AgentSession selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 统计升级率
     */
    @Select("SELECT " +
            "SUM(CASE WHEN final_level = 'L2' THEN 1 ELSE 0 END) as upgraded_count, " +
            "COUNT(*) as total_count " +
            "FROM agent_session " +
            "WHERE started_at BETWEEN #{startTime} AND #{endTime}")
    Map<String, Object> calculateUpgradeRate(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
```

## 3. 实体类定义

### 3.1 ConversationHistory

```java
@Data
public class ConversationHistory {
    private Long id;
    private String sessionId;
    private String userId;
    private String tenant;
    private String level;
    private String userMessage;
    private String aiResponse;
    private String metadata;  // JSON string
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 3.2 ToolExecutionLog

```java
@Data
public class ToolExecutionLog {
    private Long id;
    private String sessionId;
    private String toolName;
    private String arguments;  // JSON string
    private String result;
    private Boolean success;
    private String errorMessage;
    private Long executionTimeMs;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 3.3 AgentSession

```java
@Data
public class AgentSession {
    private Long id;
    private String sessionId;
    private String userId;
    private String tenant;
    private String initialLevel;
    private String finalLevel;
    private Integer totalMessages;
    private Integer totalToolCalls;
    private String skillsUsed;  // JSON string
    private String exitReason;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

## 4. 数据查询示例

### 4.1 查询会话的完整对话历史

```java
public SessionDetail getSessionDetail(String sessionId) {
    // 1. 查询会话元数据
    AgentSession session = agentSessionMapper.selectBySessionId(sessionId);

    // 2. 查询对话历史
    List<ConversationHistory> conversations =
        conversationHistoryMapper.selectBySessionId(sessionId);

    // 3. 查询工具执行日志
    List<ToolExecutionLog> toolLogs =
        toolExecutionLogMapper.selectBySessionId(sessionId);

    // 4. 组装返回
    SessionDetail detail = new SessionDetail();
    detail.setSession(session);
    detail.setConversations(conversations);
    detail.setToolLogs(toolLogs);

    return detail;
}
```

### 4.2 统计工具调用情况

```java
public ToolStatistics getToolStatistics(LocalDateTime startTime, LocalDateTime endTime) {
    // 1. 统计调用次数
    List<Map<String, Object>> callCounts =
        toolExecutionLogMapper.countByToolName(startTime, endTime);

    // 2. 统计成功率
    List<Map<String, Object>> successRates =
        toolExecutionLogMapper.calculateSuccessRate(startTime, endTime);

    // 3. 组装返回
    ToolStatistics statistics = new ToolStatistics();
    statistics.setCallCounts(callCounts);
    statistics.setSuccessRates(successRates);

    return statistics;
}
```

### 4.3 统计升级率

```java
public UpgradeStatistics getUpgradeStatistics(LocalDateTime startTime, LocalDateTime endTime) {
    Map<String, Object> data =
        agentSessionMapper.calculateUpgradeRate(startTime, endTime);

    long upgradedCount = (Long) data.get("upgraded_count");
    long totalCount = (Long) data.get("total_count");

    double upgradeRate = totalCount > 0
        ? (double) upgradedCount / totalCount * 100
        : 0.0;

    UpgradeStatistics statistics = new UpgradeStatistics();
    statistics.setUpgradedCount(upgradedCount);
    statistics.setTotalCount(totalCount);
    statistics.setUpgradeRate(upgradeRate);

    return statistics;
}
```

## 5. 数据归档策略

### 5.1 归档规则

- **对话历史**：保留 90 天，超过 90 天的数据归档到历史表
- **工具执行日志**：保留 30 天，超过 30 天的数据归档
- **会话元数据**：保留 180 天

### 5.2 归档表结构

```sql
-- 对话历史归档表
CREATE TABLE `conversation_history_archive` LIKE `conversation_history`;

-- 工具执行日志归档表
CREATE TABLE `tool_execution_log_archive` LIKE `tool_execution_log`;

-- 会话元数据归档表
CREATE TABLE `agent_session_archive` LIKE `agent_session`;
```

### 5.3 归档脚本

```sql
-- 归档对话历史（90天前）
INSERT INTO conversation_history_archive
SELECT * FROM conversation_history
WHERE created_at < DATE_SUB(NOW(), INTERVAL 90 DAY);

DELETE FROM conversation_history
WHERE created_at < DATE_SUB(NOW(), INTERVAL 90 DAY);

-- 归档工具执行日志（30天前）
INSERT INTO tool_execution_log_archive
SELECT * FROM tool_execution_log
WHERE created_at < DATE_SUB(NOW(), INTERVAL 30 DAY);

DELETE FROM tool_execution_log
WHERE created_at < DATE_SUB(NOW(), INTERVAL 30 DAY);

-- 归档会话元数据（180天前）
INSERT INTO agent_session_archive
SELECT * FROM agent_session
WHERE started_at < DATE_SUB(NOW(), INTERVAL 180 DAY);

DELETE FROM agent_session
WHERE started_at < DATE_SUB(NOW(), INTERVAL 180 DAY);
```

## 6. 性能优化

### 6.1 分区表

对于数据量大的表，可以使用分区表：

```sql
-- 按月分区
ALTER TABLE conversation_history
PARTITION BY RANGE (TO_DAYS(created_at)) (
    PARTITION p202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
    PARTITION p202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
    PARTITION p202605 VALUES LESS THAN (TO_DAYS('2026-06-01')),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

### 6.2 索引优化

- 定期分析慢查询日志
- 根据查询模式添加复合索引
- 避免全表扫描

### 6.3 批量插入

```java
// 批量插入对话记录
@Insert("<script>" +
        "INSERT INTO conversation_history " +
        "(session_id, user_id, tenant, level, user_message, ai_response, metadata) " +
        "VALUES " +
        "<foreach collection='list' item='item' separator=','>" +
        "(#{item.sessionId}, #{item.userId}, #{item.tenant}, #{item.level}, " +
        "#{item.userMessage}, #{item.aiResponse}, #{item.metadata})" +
        "</foreach>" +
        "</script>")
int batchInsert(@Param("list") List<ConversationHistory> records);
```

## 7. 数据安全

### 7.1 敏感数据加密

对于包含敏感信息的字段，使用加密存储：

```java
@Component
public class DataEncryptor {

    @Autowired
    private SecurityService securityService;

    public String encrypt(String plainText) {
        return securityService.encrypt(plainText);
    }

    public String decrypt(String cipherText) {
        return securityService.decrypt(cipherText);
    }
}
```

### 7.2 数据脱敏

在日志和监控中，对敏感数据进行脱敏：

```java
public String maskSensitiveData(String data) {
    // 手机号脱敏：138****1234
    // 身份证脱敏：110***********1234
    // 等等
    return maskedData;
}
```

## 8. 监控指标

### 8.1 数据库监控

- 连接池使用率
- 慢查询数量
- 表大小增长趋势
- 索引使用情况

### 8.2 业务监控

- 每日对话数量
- 平均对话轮次
- 工具调用分布
- 升级率趋势
