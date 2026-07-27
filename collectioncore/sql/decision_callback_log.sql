CREATE TABLE `decision_callback_log` (
    `id` bigint(20) unsigned NOT NULL auto_increment COMMENT '主键',
    `case_id` varchar(32) NOT NULL COMMENT '案件号',
    `action_serial` varchar(100) NULL COMMENT '模型实时响应唯一流水号',
    `response_json` mediumtext NULL COMMENT '响应体 JSON（含 actions[]、next_wakeup_at、stop 等信号）',
    `resp_code` int(11) NULL COMMENT '异步消息响应码',
    `resp_msg` varchar(100) NULL COMMENT '异步响应信息',
    `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
    `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_case_trigger` (`case_id`,`action_serial`,`created_at`) USING BTREE,
    KEY `idx_created_at` (`created_at`) USING BTREE,
    KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='模型决策异步回调流水表';
