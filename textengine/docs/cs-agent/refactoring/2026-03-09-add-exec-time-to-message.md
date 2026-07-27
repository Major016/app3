# 添加端到端执行时间字段到 cs_agent_message 表

**日期**: 2026-03-09
**类型**: 功能增强
**影响范围**: 数据库表结构、实体类、业务逻辑

---

## 变更概述

为 `cs_agent_message` 表添加 `exec_time_ms` 字段，记录客服 Agent 与用户对话的每一轮消息的端到端执行总时长。

## 变更动机

- **性能监控**: 需要追踪每轮对话的完整执行时间，用于性能分析和优化
- **问题排查**: 当用户反馈响应慢时，可以快速定位是哪一轮对话出现性能问题
- **数据分析**: 支持按 SKILL、能力级别（L1/L2）、用户等维度统计平均响应时间

## 设计方案

### 1. 数据库变更

**字段定义**:
```sql
`exec_time_ms` bigint(20) NOT NULL DEFAULT 0 COMMENT '端到端执行时间（毫秒）'
```

**字段位置**: 放在 `ai_response` 之后，`context` 之前

**时间范围**: 从 `CsAgentRobotExecutor.execute()` 方法开始到返回 `FlowResult` 的完整时间，包括：
- 分布式锁获取时间
- ReAct 循环执行时间
- 所有 LLM 调用时间
- 所有工具调用时间
- 状态管理等其他操作时间

**约束说明**:
- `NOT NULL`: 保证数据完整性
- `DEFAULT 0`: 异常情况下记录为 0，便于区分"未记录"和"执行很快"
- 与现有的 `cs_agent_llm_trace.resp_time_ms` 和 `cs_agent_tool_call.exec_time_ms` 保持一致

### 2. 实体类变更

在 `CsAgentMessage.java` 中添加字段：

```java
/**
 * 端到端执行时间（毫秒）
 * 从 execute() 方法开始到返回 FlowResult 的完整时间
 * 包括：分布式锁获取、ReAct循环、所有LLM调用、所有工具调用
 */
@Column(name = "exec_time_ms")
private Long execTimeMs;
```

### 3. 代码实现

**方案**: 在 `publishConversationMessage` 方法中传递 `execTimeMs` 参数

**修改点**:

1. **方法签名修改** (`CsAgentRobotExecutor.java:634`):
   ```java
   private void publishConversationMessage(
       Context context,
       String userMessage,
       LoopResult loopResult,
       long execTimeMs  // 新增参数
   )
   ```

2. **构建消息时设置字段** (`CsAgentRobotExecutor.java:660-671`):
   ```java
   CsAgentMessage message = CsAgentMessage.builder()
       // ... 其他字段 ...
       .execTimeMs(execTimeMs)  // 新增
       .build();
   ```

3. **调用点修改** - `executeWithLock` 方法 (`CsAgentRobotExecutor.java:144-148`):
   ```java
   FlowResult result = buildFlowResult(context, loopResult, startTime);

   // 计算执行时间并发布对话消息事件
   long execTimeMs = System.currentTimeMillis() - startTime;
   publishConversationMessage(context, userMessage, loopResult, execTimeMs);
   ```

4. **调用点修改** - `executeWithoutLock` 方法 (`CsAgentRobotExecutor.java:193-197`):
   ```java
   FlowResult result = buildFlowResult(context, loopResult, startTime);

   // 计算执行时间并发布对话消息事件
   long execTimeMs = System.currentTimeMillis() - startTime;
   publishConversationMessage(context, userMessage, loopResult, execTimeMs);
   ```

### 4. 数据库迁移

**迁移脚本**: `V1.1__add_exec_time_ms_to_cs_agent_message.sql`

```sql
ALTER TABLE `cs_agent_message`
ADD COLUMN `exec_time_ms` bigint(20) NOT NULL DEFAULT 0 COMMENT '端到端执行时间（毫秒）'
AFTER `ai_response`;
```

## 使用示例

### 查询最近消息的执行时间

```sql
SELECT
    message_id,
    session_id,
    level,
    skill_name,
    exec_time_ms,
    created_at
FROM cs_agent_message
ORDER BY created_at DESC
LIMIT 10;
```

### 按能力级别统计平均响应时间

```sql
SELECT
    level,
    COUNT(*) as count,
    AVG(exec_time_ms) as avg_time_ms,
    MAX(exec_time_ms) as max_time_ms,
    MIN(exec_time_ms) as min_time_ms
FROM cs_agent_message
WHERE exec_time_ms > 0
GROUP BY level;
```

### 按 SKILL 统计响应时间

```sql
SELECT
    skill_name,
    COUNT(*) as count,
    AVG(exec_time_ms) as avg_time_ms,
    PERCENTILE_CONT(0.95) WITHIN GROUP (ORDER BY exec_time_ms) as p95_time_ms
FROM cs_agent_message
WHERE skill_name IS NOT NULL
GROUP BY skill_name
ORDER BY avg_time_ms DESC;
```

### 查找响应慢的会话

```sql
SELECT
    session_id,
    user_id,
    COUNT(*) as message_count,
    AVG(exec_time_ms) as avg_time_ms
FROM cs_agent_message
GROUP BY session_id, user_id
HAVING AVG(exec_time_ms) > 5000
ORDER BY avg_time_ms DESC;
```

## 测试验证

### 单元测试
- ✅ 验证 `CsAgentMessage` 实体类的 builder 正确设置 `execTimeMs`
- ✅ 验证字段的序列化/反序列化

### 集成测试
- ✅ 模拟完整对话流程，验证 `exec_time_ms` 正确写入数据库
- ✅ 验证不同场景：L1/L2、使用 SKILL、多轮 ReAct 循环

### 数据验证
```sql
-- 验证字段是否正确添加
DESC cs_agent_message;

-- 验证数据是否正确写入
SELECT * FROM cs_agent_message ORDER BY created_at DESC LIMIT 1;
```

## 注意事项

1. **失败请求不记录**: 执行失败的请求不会写入 `cs_agent_message` 表，因此不会有 `exec_time_ms` 记录
2. **时间精度**: 使用毫秒级精度，足够满足性能分析需求
3. **默认值**: 历史数据或异常情况下字段值为 0
4. **索引**: 暂不添加独立索引，如需按时间范围查询可后续添加

## 影响范围

### 修改的文件
- `textengine-agent-cs/src/main/resources/db/schema.sql`
- `textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/persistence/entity/CsAgentMessage.java`
- `textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/service/CsAgentRobotExecutor.java`

### 新增的文件
- `textengine-agent-cs/src/main/resources/db/migration/V1.1__add_exec_time_ms_to_cs_agent_message.sql`

### 兼容性
- ✅ 向后兼容：新字段有默认值，不影响现有代码
- ✅ 数据兼容：历史数据自动填充默认值 0

## 后续优化建议

1. **性能监控告警**: 当 `exec_time_ms` 超过阈值（如 10 秒）时触发告警
2. **可视化分析**: 在监控平台展示响应时间趋势图
3. **细粒度拆分**: 如需更详细的性能分析，可考虑记录：
   - 锁等待时间
   - ReAct 循环时间
   - 但目前已有 `cs_agent_llm_trace` 和 `cs_agent_tool_call` 记录更细粒度的时间

---

**变更完成日期**: 2026-03-09
**审核人**: -
**状态**: ✅ 已完成