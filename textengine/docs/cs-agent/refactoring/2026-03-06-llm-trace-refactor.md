# LLM Trace 重构文档

**日期**: 2026-03-06
**重构类型**: 数据库表结构调整 + 代码重构
**影响范围**: textengine-agent-cs 模块

---

## 1. 重构背景

### 问题描述

原有的 `cs_agent_react_trace` 表设计存在以下问题：

1. **概念混淆**：将 ReAct 的 thought/action/observation 与 LLM 调用混为一谈
2. **缺少性能指标**：没有记录 LLM 响应时间、Token 使用量
3. **字段语义不清**：使用 `thought`、`action_name` 等字段，不够直观

### 重构目标

1. 将 `cs_agent_react_trace` 改造为 `cs_agent_llm_trace`，专注于记录 LLM 调用信息
2. 记录每次 LLM 调用的完整信息：请求、响应、性能指标
3. 通过 `llm_trace_id` 关联 LLM 调用和工具调用
4. 简化字段命名，提升可读性

---

## 2. 数据库变更

### 2.1 删除旧表，创建新表

```sql
-- 1. 备份旧数据（可选）
CREATE TABLE `cs_agent_react_trace_backup` AS SELECT * FROM `cs_agent_react_trace`;

-- 2. 删除旧表
DROP TABLE IF EXISTS `cs_agent_react_trace`;

-- 3. 创建新表 cs_agent_llm_trace
CREATE TABLE `cs_agent_llm_trace` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `trace_id` varchar(64) NOT NULL COMMENT 'Trace业务ID（UUID）',
  `message_id` varchar(64) DEFAULT NULL COMMENT '消息ID（关联 cs_agent_message）',
  `session_id` varchar(64) NOT NULL COMMENT '会话ID',
  `react_num` int(11) NOT NULL COMMENT 'ReAct循环序号（第几次循环，从1开始）',

  -- LLM 信息
  `llm_model` varchar(50) NOT NULL COMMENT 'LLM模型名称',

  -- 请求信息
  `req_msg_count` int(11) NOT NULL COMMENT '请求消息数量',
  `req_has_skill` tinyint(1) DEFAULT 0 COMMENT '是否包含SKILL: 1-是, 0-否',
  `req_skill_name` varchar(50) DEFAULT NULL COMMENT 'SKILL名称',
  `req_tools_count` int(11) DEFAULT 0 COMMENT '可用工具数量',

  -- 循环控制
  `is_last_loop` tinyint(1) DEFAULT 0 COMMENT '是否为最后一次循环: 1-是, 0-否',

  -- 响应信息
  `resp_content` text COMMENT 'LLM响应文本内容',
  `resp_has_tools` tinyint(1) DEFAULT 0 COMMENT '响应是否包含工具调用: 1-是, 0-否',
  `resp_tool_count` int(11) DEFAULT 0 COMMENT '工具调用数量',
  `resp_tool_names` varchar(500) DEFAULT NULL COMMENT '工具名称列表（逗号分隔）',

  -- 性能指标
  `resp_time_ms` bigint(20) NOT NULL COMMENT 'LLM响应时间（毫秒）',
  `prompt_tokens` int(11) DEFAULT NULL COMMENT 'Prompt Token数量',
  `completion_tokens` int(11) DEFAULT NULL COMMENT 'Completion Token数量',
  `total_tokens` int(11) DEFAULT NULL COMMENT '总Token数量',

  -- 结果判断
  `is_final` tinyint(1) DEFAULT 0 COMMENT '是否为最终答案: 1-是, 0-否',
  `is_control` tinyint(1) DEFAULT 0 COMMENT '是否为控制流工具: 1-是, 0-否',
  `exit_type` varchar(20) DEFAULT NULL COMMENT '退出类型: final_answer, upgrade, to_human, out_of_scope',

  -- 错误信息
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',

  -- 审计字段
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_id` (`trace_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_message_id` (`message_id`),
  KEY `idx_react_num` (`react_num`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent LLM调用追踪表';
```

### 2.2 修改 cs_agent_tool_call 表

```sql
-- 修改 cs_agent_tool_call 表
ALTER TABLE `cs_agent_tool_call`
  ADD COLUMN `llm_trace_id` varchar(64) NOT NULL COMMENT 'LLM Trace ID（关联 cs_agent_llm_trace.trace_id）' AFTER `trace_id`,
  ADD COLUMN `message_id` varchar(64) DEFAULT NULL COMMENT '消息ID（关联 cs_agent_message）' AFTER `llm_trace_id`,
  ADD COLUMN `react_num` int(11) NOT NULL COMMENT 'ReAct循环序号' AFTER `session_id`,
  ADD COLUMN `tool_type` varchar(20) DEFAULT 'business' COMMENT '工具类型: business, control, skill' AFTER `tool_name`,
  CHANGE COLUMN `arguments` `req_args` text COMMENT '工具参数（JSON格式）',
  CHANGE COLUMN `result` `resp_result` text COMMENT '执行结果',
  CHANGE COLUMN `error_message` `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',
  CHANGE COLUMN `execution_time_ms` `exec_time_ms` bigint(20) NOT NULL DEFAULT 0 COMMENT '执行时间（毫秒）',
  ADD COLUMN `error_code` varchar(50) DEFAULT NULL COMMENT '错误码' AFTER `success`,
  ADD COLUMN `retry_count` int(11) DEFAULT 0 COMMENT '重试次数' AFTER `exec_time_ms`,
  ADD KEY `idx_llm_trace_id` (`llm_trace_id`),
  ADD KEY `idx_message_id` (`message_id`),
  ADD KEY `idx_react_num` (`react_num`);
```

---

## 3. 代码变更

### 3.1 实体类变更

#### 新增：CsAgentLlmTrace.java

```
textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/persistence/entity/CsAgentLlmTrace.java
```

**关键字段**：
- `llmModel`: LLM 模型名称
- `reqMsgCount`: 请求消息数量
- `reqHasSkill`: 是否包含 SKILL
- `isLastLoop`: 是否为最后一次循环
- `respContent`: LLM 响应内容
- `respTimeMs`: LLM 响应时间（毫秒）
- `promptTokens`, `completionTokens`, `totalTokens`: Token 使用量

#### 修改：CsAgentToolCall.java

**新增字段**：
- `llmTraceId`: 关联 LLM Trace ID
- `messageId`: 消息 ID
- `reactNum`: ReAct 循环序号
- `toolType`: 工具类型（business/control/skill）
- `errorCode`: 错误码
- `retryCount`: 重试次数

**字段重命名**：
- `arguments` → `reqArgs`
- `result` → `respResult`
- `errorMessage` → `errorMsg`
- `executionTimeMs` → `execTimeMs`

### 3.2 CsAgentRobotExecutor 变更

#### 修改的方法

1. **callLlm()** - 新增参数和 LLM Trace 记录
   ```java
   private Response<AiMessage> callLlm(
       List<ChatMessage> messages,
       AgentContext context,
       int reactNum,
       boolean isLastLoop
   )
   ```
   - 在 LLM 调用前后记录追踪信息
   - 调用 `publishLlmTrace()` 发布事件

2. **executeTools()** - 添加 llmTraceId 关联
   - 从 context 获取 `currentLlmTraceId`
   - 构建 `CsAgentToolCall` 时关联 `llmTraceId`
   - 新增 `determineToolType()` 方法判断工具类型

3. **executeReActLoop()** - 新增 messageId 参数
   ```java
   privResult executeReActLoop(
       String messageId,
       String sessionId,
       String userMessage,
       AgentLevel level
   )
   ```
   - 在循环中设置 `currentReactNum`
   - 移除 `publishThoughtTrace()` 和 `publishFinalAnswerTrace()` 调用

4. **initContext()** - 新增 messageId 参数
   ```java
   private AgentContext initContext(
       String messageId,
       String sessionId,
       AgentLevel level
   )
   ```
   - 设置 `messageId` 到 context

#### 新增的方法

1. **publishLlmTrace()** - 发布 LLM 追踪
   ```java
   private void publishLlmTrace(
       String llmTraceId,
       AgentContext context,
       int reactNum,
       boolean isLastLoop,
       List<ChatMessage> messages,
       AiMessage aiMessage,
       long duration,
       String errorMsg
   )
   ```
   - 合并了原来的 `publishThoughtTrace()` 和 `publishFinalAnswerTrace()`
   - 记录完整的 LLM 调用信息

2. **determineToolType()** - 判断工具类型
   ```java
   private String determineToolType(String toolName)
   ```
   - 返回 `business`、`control` 或 `skill`

#### 删除的方法

- `publishThoughtTrace()`
- `publishFinalAnswerTrace()`

### 3.3 AgentContext 变更

**新增字段**：
- `messageId`: 消息 ID
- `currentLlmTraceId`: 当前 LLM Trace ID
- `currentReactNum`: 当前 ReAct 循环序号

### 3.4 AgentEventPublisher 变更

**需要修改**：
- `publishReactTrace()` → `publishLlmTrace()`
- 参数类型从 `CsAgentReactTrace` 改为 `CsAgentLlmTrace`

---

## 4. 数据示例

### 场景：用户问"我想退款"

**第 1 次循环：LLM 调用了工具**

```sql
-- LLM Trace
INSERT INTO cs_agent_llm_trace VALUES (
  1, 'llm-uuid-1', 'msg-123', 'session-123', 1,
  'deepseek-v3',
  3, 1, '退款流程', 5, 0,
  '我需要先查询用户的订单信息', 1, 1, 'queryUserOrders',
  1200, 500, 150, 650,
  0, 0, NULL, NULL,
  'SYS', 'SYS', NOW(), NOW()
);

-- Tool Call
INSERT INTO cs_agent_tool_call VALUES (
  1, 'tool-call-uuid-1', 'llm-uuid-1', 'msg-123', 'session-123', 1,
  'queryUserOrders', 'business', '{"userId": "user001"}',
  '{"orderId": "order123"}', 1, NULL, NULL, 150, 0,
  'SYS', 'SYS', NOW(), NOW()
);
```

**第 2 次循环：LLM 返回最终答案**

```sql
-- LLM Trace
INSERT INTO cs_agent_llm_trace VALUES (
  2, 'llm-uuid-2', 'msg-123', 'session-123', 2,
  'deepseek-v3',
  5, 1, '退款流程', 5, 0,
  '您好，我看到您有一笔订单可以退款...', 0, 0, NULL,
  800, 800, 200, 1000,
  1, 0, 'final_answer', NULL,
  'SYS', 'SYS', NOW(), NOW()
);
```

---

## 5. 统计分析示例

### 5.1 LLM 性能分析

```sql
-- 统计 LLM 平均响应时间
SELECT
  llm_model,
  COUNT(*) as call_count,
  AVG(resp_time_ms) as avg_resp_time,
  MAX(resp_time_ms) as max_resp_time,
  AVG(total_tokens) as avg_tokens
FROM cs_agent_llm_trace
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY llm_model;

-- 统计每次循环的 LLM 响应时间
SELECT
  react_num,
  COUNT(*) as count,
  AVG(resp_time_ms) as avg_time,
  AVG(total_tokens) as avg_tokens
FROM cs_agent_llm_trace
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY react_num
ORDER BY react_num;
```

### 5.2 工具调用分析

```sql
-- 统计工具调用频率和性能
SELECT
  tool_name,
  tool_type,
  COUNT(*) as call_count,
  AVG(exec_time_ms) as avg_time,
  SUM(CASE WHEN success = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*) as success_rate
FROM cs_agent_tool_call
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY tool_name, tool_type
ORDER BY call_count DESC;
```

### 5.3 完整循环分析

```sql
-- 统计每次会话的完整循环信息
SELECT
  l.session_id,
  l.react_num,
  l.llm_model,
  l.resp_time_ms as llm_time,
  l.resp_has_tools,
  l.resp_tool_count,
  COALESCE(SUM(t.exec_time_ms), 0) as tools_time,
  l.resp_time_ms + COALESCE(SUM(t.exec_time_ms), 0) as total_time,
  l.is_final,
  l.exit_type
FROM cs_agent_llm_trace l
LEFT JOIN cs_agent_tool_call t ON l.trace_id = t.llm_trace_id
WHERE l.session_id = 'session-123'
GROUP BY l.id, l.session_id, l.react_num, l.llm_model, l.resp_time_ms,
         l.resp_has_tools, l.resp_tool_count, l.is_final, l.exit_type
ORDER BY l.react_num;
```

---

## 6. 关键变更总结

### 6.1 表结构变更

| 变更类型 | 说明 |
|---------|------|
| 删除表 | `cs_agent_react_trace` |
| 新建表 | `cs_agent_llm_trace` |
| 修改表 | `cs_agent_tool_call`（新增字段、重命名字段） |

### 6.2 字段命名规范

| 原字段名 | 新字段名 | 说明 |
|---------|---------|------|
| `request_*` | `req_*` | 请求相关字段简化 |
| `response_*` | `resp_*` | 响应相关字段简化 |
| `arguments` | `req_args` | 工具请求参数 |
| `result` | `resp_result` | 工具响应结果 |
| `execution_time_ms` | `exec_time_ms` | 执行时间 |
| `error_message` | `error_msg` | 错误信息 |

### 6.3 核心改进

1. ✅ **概念清晰**：LLM Trace 专注于 LLM 调用，不再混淆 ReAct 概念
2. ✅ **性能指标完整**：记录响应时间、Token 使用量
3. ✅ **关联关系明确**：通过 `llm_trace_id` 关联 LLM 和工具调用
4. ✅ **字段语义清晰**：使用 `req_*`、`resp_*` 前缀，易于理解
5. ✅ **便于分析**：可以直接统计 LLM 性能、工具调用频率等

---

## 7. 后续工作

### 7.1 需要实现

- [ ] 修改 `AgentEventPublisher` 接口和实现类
- [ ] 创建或修改 Mapper 接口（如果使用 MyBatis）
- [ ] 添加单元测试
- [ ] 更新 API 文档

### 7.2 可选优化

- [ ] 从 Langchain4j 的 ChatResponse 中提取 Token 使用量
- [ ] 添加更多 LLM 相关指标（如模型版本、temperature 等）
- [ ] 实现数据归档策略

---

**重构完成时间**: 2026-03-06
**重构人员**: zhangshixi + Claude
**审核状态**: 待审核
