CREATE TABLE `aibot_task_test_report` (
    `id` bigint(20) unsigned NOT NULL auto_increment COMMENT '自增主键',
    `ai_robot_id` varchar(50) NOT NULL DEFAULT '' COMMENT '机器人id',
    `task_record_no` varchar(50) NOT NULL DEFAULT '' COMMENT '任务明细流水号',
    `test_report` varchar(500) NOT NULL DEFAULT '' COMMENT '测试报告',
    `test_result` tinyint(4) NOT NULL DEFAULT '0' COMMENT '测试结论：1通过，2不通过',
    `ai_robot_version` int(10) NOT NULL DEFAULT '0' COMMENT '机器人版本号',
    `tenant` varchar(20) NOT NULL DEFAULT '' COMMENT '租户',
    `created_by` varchar(45) NULL COMMENT '创建人',
    `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` varchar(45) NULL COMMENT '更新人',
    `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_updated_at` (`updated_at`) USING BTREE,
    KEY `idx_task_record_no` (`task_record_no`) USING BTREE,
    KEY `idx_ai_robot_id_version` (`ai_robot_id`,`ai_robot_version`) USING BTREE
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='外呼任务测试报告';
