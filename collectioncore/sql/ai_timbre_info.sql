ALTER TABLE `ai_timbre_info`
    ADD COLUMN `timbre_mode` varchar(50) NULL COMMENT '音色模型' AFTER `creator_name`,
    ADD COLUMN `platform` varchar(40) NULL COMMENT '音色使用平台' AFTER `timbre_mode`;