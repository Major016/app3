ALTER TABLE `dx_ai_call_record`
    ADD COLUMN `robot_version_id` bigint(20) NULL COMMENT '外呼机器人版本表主键id',
    ADD COLUMN `exp1` varchar(50) NULL COMMENT '扩展字段1' AFTER `robot_version_id`,
    ADD COLUMN `exp5` varchar(100) NULL COMMENT '扩展字段5' AFTER `exp1`,
    ADD COLUMN `exp4` text NULL COMMENT '扩展字段4' AFTER `exp5`,
    ADD COLUMN `exp3` varchar(100) NULL COMMENT '扩展字段3' AFTER `exp4`,
    ADD COLUMN `exp2` varchar(50) NULL COMMENT '扩展字段2' AFTER `exp3`,
    ADD KEY `idx_robot_version_id` (`robot_version_id`) USING BTREE;