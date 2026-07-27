CREATE TABLE `ai_robot_bpm_log` (
    `id` bigint(20) unsigned NOT NULL auto_increment COMMENT '主键',
    `ai_robot_id` varchar(50) NOT NULL DEFAULT '' COMMENT '机器人唯一ID',
    `version` int(20) NOT NULL DEFAULT '0' COMMENT '版本号',
    `status` int(10) NOT NULL DEFAULT '0' COMMENT '状态3:审批中|4:审批失败|5:审批成功',
    `bpm_process_no` varchar(100) NOT NULL COMMENT 'BPM工单号',
    `created_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '创建人',
    `updated_by` varchar(150) NOT NULL DEFAULT 'SYS' COMMENT '更新人',
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_ai_robot_id` (`ai_robot_id`) USING BTREE,
    KEY `idx_created_at` (`created_at`) USING BTREE,
    KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='BPM审批流水号';
