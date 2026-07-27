-- ============================================================
-- CS Agent 数据库表结构
-- 更新日期: 2026-03-06
-- ============================================================

-- 1. CS Agent 对话消息表
CREATE TABLE `cs_agent_message` (
    `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `message_id` varchar(128) NOT NULL COMMENT '消息ID（用于关联 cs_agent_llm_trace）',
    `session_id` varchar(128) NOT NULL COMMENT '会话ID',
    `user_id` varchar(128) NOT NULL COMMENT '用户ID',
    `level` varchar(10) NOT NULL COMMENT '能力级别: L1, L2',
    `skill_name` varchar(100) DEFAULT NULL COMMENT '使用的技能名称',
    `user_message` text NOT NULL COMMENT '用户消息',
    `ai_response` text NOT NULL COMMENT 'AI 回复',
    `exec_time_ms` bigint(20) NOT NULL DEFAULT 0 COMMENT '端到端执行时间（毫秒）',
    `context` json DEFAULT NULL COMMENT '对话上下文扩展字段（可存放LLM参数、实验标识等，JSON格式）',
    `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
    `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_id` (`message_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_skill_name` (`skill_name`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CS Agent 对话消息表';

-- 2. CS Agent LLM 调用追踪表（新增）
CREATE TABLE `cs_agent_llm_trace` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `trace_id` varchar(128) NOT NULL COMMENT 'Trace业务ID（UUID）',
  `message_id` varchar(128) DEFAULT NULL COMMENT '消息ID（关联 cs_agent_message）',
  `session_id` varchar(128) NOT NULL COMMENT '会话ID',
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
  `exec_time_ms` bigint(20) NOT NULL COMMENT 'LLM执行时间（毫秒）',
  `prompt_tokens` int(11) DEFAULT NULL COMMENT 'Prompt Token数量',
  `completion_tokens` int(11) DEFAULT NULL COMMENT 'Completion Token数量',
  `total_tokens` int(11) DEFAULT NULL COMMENT '总Token数量',
  `cached_tokens` int(11) DEFAULT NULL COMMENT '命中缓存的Token数',
  `cache_creation_tokens` int(11) DEFAULT NULL COMMENT '创建缓存的Token数',

  -- 结果判断
  `is_final` tinyint(1) DEFAULT 0 COMMENT '是否为最终答案: 1-是, 0-否',
  `is_control` tinyint(1) DEFAULT 0 COMMENT '是否为控制流工具: 1-是, 0-否',
  `exit_type` varchar(20) DEFAULT NULL COMMENT '退出类型: final_answer, upgrade, to_human, out_of_scope',

  -- 错误信息
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',

  -- 审计字段
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_id` (`trace_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_message_id` (`message_id`),
  KEY `idx_react_num` (`react_num`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CS Agent LLM调用追踪表';

-- 3. CS Agent 工具调用表（修改）
CREATE TABLE `cs_agent_tool_call` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `trace_id` varchar(128) NOT NULL COMMENT 'Trace业务ID（工具调用请求ID）',
  `llm_trace_id` varchar(128) NOT NULL COMMENT 'LLM Trace ID（关联 cs_agent_llm_trace.trace_id）',
  `message_id` varchar(128) DEFAULT NULL COMMENT '消息ID（关联 cs_agent_message）',
  `session_id` varchar(128) NOT NULL COMMENT '会话ID',
  `react_num` int(11) NOT NULL COMMENT 'ReAct循环序号',

  -- 工具信息
  `tool_name` varchar(100) NOT NULL COMMENT '工具名称',
  `tool_type` varchar(20) DEFAULT 'business' COMMENT '工具类型: business, control, skill',
  `req_args` text COMMENT '工具参数（JSON格式）',

  -- 执行结果
  `resp_result` text COMMENT '执行结果',
  `success` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否成功: 1-成功, 0-失败',
  `error_code` varchar(50) DEFAULT NULL COMMENT '错误码',
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',

  -- 性能指标
  `exec_time_ms` bigint(20) NOT NULL DEFAULT 0 COMMENT '执行时间（毫秒）',
  `retry_count` int(11) DEFAULT 0 COMMENT '重试次数',

  -- 审计字段
  `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
  `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_id` (`trace_id`),
  KEY `idx_llm_trace_id` (`llm_trace_id`),
  KEY `idx_message_id` (`message_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_tool_name` (`tool_name`),
  KEY `idx_react_num` (`react_num`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CS Agent 工具调用表';
