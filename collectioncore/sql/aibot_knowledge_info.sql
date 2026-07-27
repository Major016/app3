CREATE TABLE `aibot_knowledge_info` (
    `id` bigint(20) unsigned NOT NULL auto_increment COMMENT '自增主键',
    `ai_robot_id` varchar(50) NOT NULL DEFAULT '' COMMENT '机器人id',
    `knowledge_code` varchar(50) NOT NULL DEFAULT '' COMMENT '知识code',
    `tenant` varchar(20) NOT NULL DEFAULT '' COMMENT '租户 DH:贷后|DX:电销|KF:客服',
    `created_by` varchar(45) NULL COMMENT '创建人',
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` varchar(45) NULL COMMENT '更新人',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_updated_at` (`updated_at`) USING BTREE,
    KEY `idx_ai_robot_id` (`ai_robot_id`) USING BTREE,
    KEY `idx_created_at` (`created_at`) USING BTREE
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='机器人知识信息表';
