ALTER TABLE `ai_robot_version_info`
    MODIFY COLUMN `ai_robot_character` text NOT NULL COMMENT '角色特点',
    MODIFY COLUMN `ai_robot_dialogue_process` text NOT NULL COMMENT '对话流程或规则',
    MODIFY COLUMN `status` int(10) NOT NULL DEFAULT '0' COMMENT '1:初始化|2:测试中|3:审批中|4:审批失败|5:生效中|6:已下线|7:灰度中',
    ADD COLUMN `gray_ratio_before` decimal(5,2) NULL COMMENT '调整前比例' AFTER `updater_name`,
    ADD COLUMN `gray_ratio_after` decimal(5,2) NULL COMMENT '调整后比例' AFTER `gray_ratio_before`,
    ADD COLUMN `agent_id` varchar(60) NULL COMMENT '智能体Id' AFTER `gray_ratio_after`,
    ADD COLUMN `ai_robot_dialogue_limit` text NULL COMMENT '对话限制' AFTER `agent_id`,
    ADD COLUMN `ai_robot_special_scene` text NULL COMMENT '特殊场景' AFTER `ai_robot_dialogue_limit`,
    ADD COLUMN `summary_id` varchar(60) NULL COMMENT '总结模型Id' AFTER `ai_robot_special_scene`,
    ADD COLUMN `llm_id` varchar(60) NULL COMMENT '模型Id' AFTER `summary_id`,
    ADD COLUMN `platform` varchar(20) NULL COMMENT '智能体归属平台 AL:阿里' AFTER `llm_id`,
    ADD COLUMN `user_data` text NULL COMMENT '用户信息自定义字段' AFTER `platform`;