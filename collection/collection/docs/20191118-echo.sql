CREATE TABLE IF NOT EXISTS `avaya_record_export_batch` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '自动编号',
  
  `from_time` datetime(3) DEFAULT NULL COMMENT '下载完成时段-起始时间',
  `to_time` datetime(3) DEFAULT NULL COMMENT '下载完成时段-截止时间',
  
  `num_total` int(11) unsigned DEFAULT '0' COMMENT '应当导出数',
  `num_success` int(11) unsigned DEFAULT '0' COMMENT '实际导出数',
  
  `file_path` varchar(256) DEFAULT NULL COMMENT '导出文件路径(目前为s3方式)',
  `source_id` varchar(20) DEFAULT 'avaya_dianxiao' COMMENT '录音租户id',
  
  `begin_time` datetime(3) DEFAULT NULL COMMENT '导出操作-开始时间',
  `end_time` datetime(3) DEFAULT NULL COMMENT '导出操作-完成时间',
  
  `result` varchar(8) DEFAULT 'DOWN' COMMENT '导出结果(拇指方向)：UP-成功/DOWN-失败',
  
  `deleted_flag` int(1) DEFAULT '0' COMMENT '软删除标识(0：未删除；1：已删除)',
  `deleted_at` timestamp NULL DEFAULT NULL COMMENT '删除时间',
  
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通话录音导出批次表';

alter table avaya_record_export_batch add column job_type varchar(20) default '0' comment '作业类型(0: 每日通话s3地址推送; 1: 历史通话s3地址推送)';

update avaya_record_export_batch set job_type = "DAILY"