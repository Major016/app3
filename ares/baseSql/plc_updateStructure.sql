-- 表结构变更语句统一维护脚本
-- 语句提交请加上注释说明，包括简要说明、提交人姓名和日期，样例格式如 ：坐席分机号资源更新-陈玉虎-2021-06-25
-- 订单表字段长度调整与数禾中间表一致-韩军令-2021-07-02
alter table plc_loan_info modify `account_limit` decimal(18,6) DEFAULT NULL COMMENT '账户额度(单位:分)';
alter table plc_loan_info modify `crt_time`  timestamp  DEFAULT NULL COMMENT '订单创建日期';
alter table plc_loan_info modify `order_amount` decimal(18,6) DEFAULT NULL COMMENT '订单本金(单位:分)';
-- 案件表字段长度调整与数禾中间表一致-韩军令-2021-07-02
alter table plc_case_info modify `history_max_overdue_amount` decimal(18,6) DEFAULT NULL COMMENT '历史最大逾期金额(单位:分)';
alter table plc_case_info modify `current_schedule_total_amount` decimal(18,6) DEFAULT NULL COMMENT '当期应还金额(单位:分)';
-- 电话码表id改为自增 -韩军令-2021-07-07
alter  table plc_phone_code modify column id  bigint(20) NOT NULL auto_increment COMMENT 'id';

-- 催记表电话码长度调整 唐曾龙 2021-07-08 PM
alter table plc_case_followup_record modify column phone_code varchar(100);

-- 字段case_number编码类型plc_case_info_record与plc_case_info表保持一致 鞠鹏鹏 2021-07-08 PM
ALTER TABLE plc_case_info_record CHANGE case_number case_number VARCHAR(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
ALTER TABLE plc_case_info CHANGE case_number case_number VARCHAR(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 规修改日志表增加操作人ID，操作人姓名  陈玉虎 2021-07-14
ALTER TABLE plc_rule_modify_log ADD COLUMN created_id bigint(20) DEFAULT NULL COMMENT '操作人ID';
ALTER TABLE plc_rule_modify_log ADD COLUMN created_real_name varchar(35) DEFAULT NULL COMMENT '操作人姓名',

-- 客户信息表添加停催原因 唐增龙 2021-7-19
-- ALTER TABLE plc_case_info ADD COLUMN stop_rging_reason varchar(255) DEFAULT NULL COMMENT '停催原因'
-- 客户信息表添加停催天数  唐增龙 2021-7-19
-- ALTER TABLE plc_case_info ADD COLUMN stop_rush_days int(64) DEFAULT NULL COMMENT '停催天数'
-- 客户信息表添加申请状态   唐增龙 2021-7-19
-- ALTER TABLE plc_case_info ADD COLUMN application_status int(2) DEFAULT NULL COMMENT '申请状态0未申请1审批中2审批拒绝'
-- 客户信息表添加申请人  唐增龙 2021-7-19
-- ALTER TABLE plc_case_info ADD COLUMN proposer_advocator VARCHAR(100) DEFAULT NULL COMMENT '申请人'
-- 客户信息表添加停催到期日期  唐增龙 2021-7-19
ALTER TABLE plc_case_info ADD COLUMN stop_expiration_date date DEFAULT NULL COMMENT '停催到期日期'
-- 客户信息分案表添加ptp字段  鞠鹏鹏 2021-7-21
ALTER TABLE plc_case_info_record ADD COLUMN ptp_code varchar(10) DEFAULT 'normal' COMMENT 'ptp电话码';
ALTER TABLE plc_case_info_record ADD COLUMN ptp_updated_at datetime NULL DEFAULT NULL COMMENT 'ptp修改时间';
-- 短信记录表添加发送状态  鞠鹏鹏 2021-7-23
alter table plc_sms_record add `status` int(2) DEFAULT NULL COMMENT '发送成功状态:1 成功 2失败';
--创建当天短信发送次数表 鞠鹏鹏 2021-7-29
CREATE TABLE `plc_sms_day` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(100) DEFAULT NULL COMMENT '客户号',
  `template_id` bigint(20) NOT NULL COMMENT '短信模板ID',
  `num` int(10) DEFAULT NULL COMMENT '发送次数',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_case_number` (`case_number`) USING BTREE,
  KEY `idx_template_id` (`template_id`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='当天短信发送次数';
--当日实时还款记录表
CREATE TABLE `plc_repay_result_record` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
   `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '案件号',
   `order_no` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单号',
   `uid` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户的UID',
   `deduct_bill_no` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '扣款流水号',
   `repay_amount` decimal(18,6) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '实际入账金额',
   `record_ended_at` datetime COLLATE utf8mb4_bin DEFAULT NULL COMMENT '入账结束时间',
   `created_at` datetime  DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `updated_at` datetime  DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `idx_case_number` (`case_number`) USING BTREE,
   KEY `idx_created_at` (`created_at`) USING BTREE,
   KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='发送流水记录表';

--发送流水记录表
CREATE TABLE `plc_msg_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '案件编号',
  `cont_name` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系人姓名',
  `social_relation` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '社会关系（亲属）',
  `phone` varchar(120) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号',
  `sms_template` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模版号',
  `sms_template_title` varchar(150) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模版标题',
  `sms_content` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '发送内容',
  `sms_status` int(2) DEFAULT NULL COMMENT '发送状态',
  `lawyer_letter_serial` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '律师函流水号',
  `req_serial` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '请求流水号',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  `uid` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户的UID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_case_number` (`case_number`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='发送流水记录表';

-- 修改联系人表中联系人姓名字段类型为utf8mb4 柏振宁 2021-07-09 15:59
ALTER TABLE plc_personal_contact MODIFY COLUMN cont_name varchar(100) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '联系人姓名' AFTER sync_flag;

-- 清空联系人 柏振宁 2021-07-09 16:05
delete from plc_personal_contact where id>0;

-- 修改联系人表中联系人姓名字段长度为350 柏振宁 2021-07-09 16:06
ALTER TABLE plc_personal_contact MODIFY COLUMN cont_name varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '联系人姓名' AFTER sync_flag;

-- 电话码表增加字段 -韩军令-2021-07-12
alter table plc_phone_code add `money_time_require` varchar(10) DEFAULT NULL COMMENT '承诺金额与复核时间是否必填';

-- 电话流水表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_call_record MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER conn_id;
-- 客户注记表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_case_remark MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER id;
-- 流转记录表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_case_turn_record MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER id;
-- 分配结果明细修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_allot_result_detail MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER uid;
-- 行动流水表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_case_action MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER id;
-- 当日拨打次数记录表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_case_daycall MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER id;
-- 电话催记记录表修改客户号长度 -czp-2021-07-13
ALTER TABLE plc_case_followup_record MODIFY COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号' AFTER call_id;

-- 电话流水表修改联系人姓名长度 -czp-2021-07-13
ALTER TABLE plc_call_record MODIFY COLUMN cont_name varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '联系人姓名' AFTER cont_id;
-- 电话催记记录表修改联系人姓名长度 -czp-2021-07-13
ALTER TABLE plc_case_followup_record MODIFY COLUMN cont_name varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '联系人姓名' AFTER relation_ship;

-- 红警名单表新增联系信息值索引 -czp-2021-07-13
ALTER  TABLE  plc_red_alert  ADD  INDEX index_cont_value (cont_value);
-- 红警名单表新增单位名称索引 -czp-2021-07-13
ALTER  TABLE  plc_red_alert  ADD  INDEX index_unit_name (unit_name);

-- 用户表新增员工工号索引 -唐曾龙-2021-07-13
ALTER  TABLE  plc_user  ADD  INDEX idx_employee_number (employee_number);
-- 用户坐席表新增员工工号索引 -唐曾龙-2021-07-13
ALTER  TABLE  plc_user_agent_record  ADD  INDEX idx_employee_number (employee_number);
-- 用户坐席表新增坐席号索引 -唐曾龙-2021-07-13
ALTER  TABLE  plc_user_agent_record  ADD  INDEX idx_agent_id (agent_id);
-- 用户坐席表新增删除状态索引 -唐曾龙-2021-07-13
ALTER  TABLE  plc_user_agent_record  ADD  INDEX idx_delete_status (delete_status);

-- 分案表添加case_number注释 -czp-2021-07-13
ALTER TABLE plc_case_info_record MODIFY COLUMN case_number varchar(350) COMMENT '客户号';
-- 客户信息表添加case_number注释 -czp-2021-07-13
ALTER TABLE plc_case_info MODIFY COLUMN case_number varchar(350) COMMENT '客户号';
-- 月度分案记录表添加handle_code注释 -czp-2021-07-13
ALTER TABLE plc_month_allocated_rec MODIFY COLUMN handle_code varchar(64) COMMENT '经办code';
-- 催记总结表添加phone_code注释 -czp-2021-07-13
ALTER TABLE plc_case_followup_record MODIFY COLUMN phone_code varchar(100) COMMENT '电话码';
-- 订单表修改应还日期字段为字符串型 -鞠鹏鹏-2021-07-13
ALTER TABLE plc_loan_info MODIFY COLUMN due_date varchar(350) COMMENT '应还日期(逾期状态)';
-- 行动流水添加行动释义字段 -鞠鹏鹏-2021-07-14
ALTER TABLE `plc_case_action` ADD COLUMN action_code_paraphrase varchar(100) DEFAULT NULL COMMENT '行动码释义' AFTER action_code;

-- 批处理工作状态子表 -韩军令 -2021-07-14 PM
CREATE TABLE `plc_batch_job_status_child` (
      `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
      `batch_no` varchar(50) DEFAULT NULL COMMENT '批次号',
      `complete_count` bigint(20) DEFAULT NULL COMMENT '完成数量',
      `day` datetime DEFAULT NULL COMMENT '完成时间',
      `job_type` varchar(64) DEFAULT NULL COMMENT 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB',
      `sharding_item` varchar(50) DEFAULT NULL COMMENT '当前分片',
      `status` varchar(50) DEFAULT NULL COMMENT '运行状态',
      `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
      `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
      PRIMARY KEY (`id`) USING BTREE,
      KEY `idx_job_type` (`job_type`) USING BTREE,
      KEY `idx_batch_no` (`batch_no`) USING BTREE,
      KEY `sharding_item` (`sharding_item`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1353 DEFAULT CHARSET=utf8mb4 COMMENT='批处理工作状态子表';

-- 更改plc_sys_log表中user_name 和 real_name 数据长度 柏振宁 2021-07-20
ALTER TABLE `plc_sys_log`
    MODIFY COLUMN `user_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作人登录名' AFTER `user_id`,
    MODIFY COLUMN `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '操作人姓名' AFTER `user_name`;
ALTER TABLE `plc_rule_modify_log`
    MODIFY COLUMN `created_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作人姓名' AFTER `created_id`;

-- 催记表添加索引 -鞠鹏鹏-2021-07-21
alter table `plc_case_followup_record` add index idx_case_number(`case_number`);
alter table `plc_case_followup_record` add index idx_created_at(`created_at`);
alter table `plc_case_followup_record` add index idx_phone_code(`phone_code`);
-- 电话码表索引 -鞠鹏鹏-2021-07-21
alter table `plc_phone_code` add index idx_telephone_code(`telephone_code`);
-- 行动码表索引 -鞠鹏鹏-2021-07-21
alter table `plc_case_action` add index idx_case_number(`case_number`);

-- SIT库 规则码信息表:催收资源清空日期 -柏振宁 -2021-07-21
ALTER TABLE `plc_rule_code` MODIFY COLUMN `empty_the_date` date DEFAULT NULL COMMENT '催收资源清空日期' AFTER `expire_month`;

--发送流水记录表
CREATE TABLE `plc_msg_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '案件编号',
  `cont_name` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系人姓名',
  `social_relation` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '社会关系（亲属）',
  `phone` varchar(120) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号',
  `sms_template` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模版号',
  `sms_template_title` varchar(150) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '模版标题',
  `sms_content` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '发送内容',
  `sms_status` int(2) DEFAULT NULL COMMENT '发送状态',
  `lawyer_letter_serial` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '律师函流水号',
  `req_serial` varchar(512) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '请求流水号',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  `uid` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户的UID',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_case_number` (`case_number`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='发送流水记录表';
--短信流水表添加短信代码和可调整金额字段 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record ADD COLUMN template_code varchar(32) DEFAULT NULL COMMENT '模板代码';
ALTER TABLE plc_sms_record ADD COLUMN adjustable_amount decimal(18,6) DEFAULT NULL COMMENT '可调整金额';
--短信流水表删除没用字段 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record
DROP COLUMN create_time,
DROP COLUMN operator_code,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN account_num,
DROP COLUMN error_content,
DROP COLUMN hand_code,
DROP COLUMN id_card,
DROP COLUMN status,
DROP COLUMN queue_name;
--短信流水表添加错误原因 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record ADD COLUMN error_content varchar(500) DEFAULT NULL COMMENT '错误原因';
--短信流水表修改字段长度 鞠鹏鹏 2021-7-30
ALTER TABLE plc_sms_record MODIFY COLUMN `customer_name` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户姓名';
ALTER TABLE plc_sms_record MODIFY COLUMN `phone` varchar(120) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号';


-- 当日实时还款记录表
CREATE TABLE `plc_repay_result_record` (
   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
   `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '案件号',
   `order_no` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单号',
   `uid` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户的UID',
   `deduct_bill_no` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '扣款流水号',
   `repay_amount` decimal(18,6) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '实际入账金额',
   `record_ended_at` datetime COLLATE utf8mb4_bin DEFAULT NULL COMMENT '入账结束时间',
   `status` varchar(2) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '更新状态0：未更新 1：更新成功，2：更新失败',
   `created_at` datetime  DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `updated_at` datetime  DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   PRIMARY KEY (`id`) USING BTREE,
   KEY `idx_case_number` (`case_number`) USING BTREE,
   KEY `idx_created_at` (`created_at`) USING BTREE,
   KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='当日实时还款记录表';


-- 电话流水表新增call_id索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_call_id (call_id);
-- 电话流水表新增case_number索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_case_number (case_number);
-- 电话流水表新增cont_id索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_cont_id (cont_id);
-- 电话流水表新增call_uuid索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_call_uuid (call_uuid);
-- 电话流水表新增updated_at索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_updated_at (updated_at);
-- 电话流水表新增record_file_url索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_call_record  ADD  INDEX idx_record_file_url (record_file_url);
-- 案件流转流水表新增case_number索引 -唐增龙-2021-07-13
ALTER  TABLE  plc_case_turn_record  ADD  INDEX idx_case_number (case_number);

-- 电话流水表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_call_record` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间  yyyy-mm-dd hh:mm:ss';
ALTER TABLE `plc_call_record` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间  yyyy-mm-dd hh:mm:ss';
-- 总结催记表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_case_followup_record` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_case_followup_record` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 客户表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_case_info` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_case_info` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 案件表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_case_info_record` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_case_info_record` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 客户注记表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_case_remark` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_case_remark` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 行动码表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_case_action` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_case_action` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 客户联系人表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_personal_contact` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_personal_contact` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 订单表新增创建和更新时间默认值 - czp -2021-07-27 PM
ALTER TABLE `plc_loan_info` MODIFY COLUMN  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `plc_loan_info` MODIFY COLUMN `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 分案信息表增加协催部门名称，陈玉虎 2021年7月30日
ALTER TABLE plc_case_info_record ADD COLUMN assist_dept_name varchar(100) DEFAULT NULL COMMENT '协催机构名称';
--短信流水表添加短信代码和可调整金额字段 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record ADD COLUMN template_code varchar(32) DEFAULT NULL COMMENT '模板代码';
ALTER TABLE plc_sms_record ADD COLUMN adjustable_amount decimal(18,6) DEFAULT NULL COMMENT '可调整金额';
--短信流水表删除没用字段 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record
DROP COLUMN create_time,
DROP COLUMN operator_code,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN account_num,
DROP COLUMN error_content,
DROP COLUMN hand_code,
DROP COLUMN id_card,
DROP COLUMN queue_name;
--短信流水表添加错误原因 鞠鹏鹏 2021-7-29
ALTER TABLE plc_sms_record ADD COLUMN error_content varchar(500) DEFAULT NULL COMMENT '错误原因';
--短信流水表修改字段长度 鞠鹏鹏 2021-7-30
ALTER TABLE plc_sms_record MODIFY COLUMN `customer_name` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户姓名';
ALTER TABLE plc_sms_record MODIFY COLUMN `phone` varchar(120) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手机号';
--分案表添加手工标识字段 鞠鹏鹏 2021-7-31
ALTER TABLE plc_case_info_record ADD COLUMN handwork_code varchar(100) DEFAULT NULL COMMENT '手工标识';
-- 分案任务表增加试跑规则码字段，2021年7月30日
ALTER TABLE plc_task_log ADD COLUMN rule_codes varchar(2000) DEFAULT NULL COMMENT '规则码信息';
-- 分案任务表增加试跑失败原因，2021年7月30日
ALTER TABLE plc_task_log ADD COLUMN fail_reason varchar(2000) DEFAULT NULL COMMENT '失败原因';
-- 分案任务表增加创建人ID，2021年7月30日
ALTER TABLE plc_task_log ADD COLUMN created_id BIGINT(20) DEFAULT NULL COMMENT '创建人ID';
-- 分案任务表增加创建人姓名，2021年7月30日
ALTER TABLE plc_task_log ADD COLUMN created_real_name varchar(150) DEFAULT NULL COMMENT '创建人姓名';

-- 规则码表增加委外方式  陈玉虎 2021-08-02
ALTER TABLE plc_rule_code ADD COLUMN out_source_way varchar(64) DEFAULT NULL COMMENT '委外方式';
-- 规则码操作历史增加委外方式  陈玉虎 2021-08-02
ALTER TABLE plc_rule_history ADD COLUMN out_source_way varchar(64) DEFAULT NULL COMMENT '委外方式';
--短信模板字段=tzl2021/8/2
ALTER TABLE plc_sms_template DROP COLUMN create_time
ALTER TABLE plc_sms_template DROP COLUMN operator_code
ALTER TABLE plc_sms_template DROP COLUMN time_created
ALTER TABLE plc_sms_template DROP COLUMN time_modified
ALTER TABLE plc_sms_template DROP COLUMN message_variable_type
ALTER TABLE plc_sms_template DROP COLUMN overdue_stage
ALTER TABLE plc_sms_template ADD COLUMN updated_id BIGINT(20) DEFAULT NULL COMMENT '修改人ID'
ALTER TABLE plc_sms_template ADD COLUMN updated_real_name VARCHAR(100) DEFAULT NULL COMMENT '修改人姓名'
ALTER TABLE plc_sms_template ADD COLUMN template_type VARCHAR(100) DEFAULT NULL COMMENT '模板类型'
ALTER TABLE plc_sms_template ADD COLUMN confined_number int(100) DEFAULT NULL COMMENT '限发次数'
ALTER TABLE plc_sms_template ADD COLUMN start_overdue int(100) DEFAULT NULL COMMENT '逾期天数始'
ALTER TABLE plc_sms_template ADD COLUMN end_overdue int(100) DEFAULT NULL COMMENT '逾期天数末'
ALTER TABLE plc_sms_template ADD COLUMN delete_status int(10) DEFAULT NULL COMMENT '删除状态  0：未删除 1：已删除'
INSERT INTO `ares`.`plc_resource`(`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (25145, NULL, '模板管理', '/template-manage', NULL, NULL, 'DIRECTORY', NULL, 1, 'superadmin', '超级管理员', '2021-07-28 14:00:44', '2021-07-28 14:00:48', NULL, '2021-07-28 14:00:55', NULL);
INSERT INTO `ares`.`plc_resource`(`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (25146, NULL, '短信模板', '/template-manage/message-template', 25145, 1, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-07-28 14:02:30', '2021-07-28 14:02:34', NULL, '2021-07-28 14:02:37', NULL);
INSERT INTO `ares`.`plc_role_resource`(`role_id`, `reso_id`) VALUES (1, 25145);
INSERT INTO `ares`.`plc_role_resource`(`role_id`, `reso_id`) VALUES (1, 25146);

-- 机构更改索引字 -柏振宁 -2021-08-04
ALTER TABLE `plc_department`
    RENAME INDEX `FKmgsnnmudxrwqidn4f64q8rp4o` TO `idx_parent_id`,
    ADD UNIQUE INDEX `uk_parent_code`(`dept_code`) USING BTREE;

-- 用户表加逻辑删除 -柏振宁 -2021-08-04
ALTER TABLE `plc_user`
    ADD COLUMN `is_del` int(255) DEFAULT 1 COMMENT '是否删除（1:正常 2:已删除)' AFTER `job_market`,
ADD INDEX `uk_is_del`(`is_del`) USING BTREE;

-- 用户角色表用户ID加索引 -柏振宁 -2021-08-04
ALTER TABLE `ares`.`plc_user_role`
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE COMMENT '用户角角表用户ID索引';

-- 用户角角表角色ID索引 -柏振宁 -2021-08-04
ALTER TABLE `plc_user_role`
DROP INDEX `FKa68196081fvovjhkek5m97n3y`,
ADD INDEX `idx_role_id`(`role_id`) USING BTREE COMMENT '用户角角表角色ID索引';

-- p0 用户名下存量案件金额  user_id索引 -陈玉虎 -2021-08-04  p0
ALTER TABLE `plc_handle_stock_case_info` ADD INDEX `idx_user_id`(`user_id`) USING BTREE;

-- p0 试跑 经办名下存量案件金额 陈玉虎 -2021-08-05
CREATE TABLE `plc_handle_stock_case_info` (
`id` bigint(20) NOT NULL COMMENT '主键ID',
`stock_over_due_money` decimal(18, 6) NULL DEFAULT NULL COMMENT '存量案件逾期总金额',
`user_id` bigint(20) NULL DEFAULT NULL COMMENT '经办Id',
`created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
`updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '经办存量案件信息' ROW_FORMAT = Dynamic;

-- p0 试跑菜单 陈玉虎 -2021-08-05
INSERT INTO `plc_resource` VALUES (25147, NULL, '试跑任务列表', '/division-manage/test-run', 2510, 3, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-05 10:08:32', '2021-08-05 10:08:32', NULL, '2021-08-05 10:08:32', '2021-08-05 10:08:32');
INSERT INTO `plc_resource` VALUES (25148, NULL, '试跑', NULL, 25147, NULL, 'CONTROL', NULL, 1, 'superadmin', '超级管理员', '2021-08-05 10:08:35', '2021-08-05 10:08:32', NULL, '2021-08-05 10:08:35', '2021-08-05 10:08:32');
--  p0 试跑 角色资源 陈玉虎 -2021-08-05
INSERT into plc_role_resource (role_id,reso_id) VALUES (1,25147);
INSERT into plc_role_resource (role_id,reso_id) VALUES (1,25148);

-- p0 试跑任务列表 增加字段batch 2021-08-09 15:28
ALTER TABLE plc_task_log ADD COLUMN batch_no varchar(100) DEFAULT NULL COMMENT '任务批次号';

-- 关联：试跑任务 催收名下存量案件 增加索引  2021-08-10
ALTER TABLE plc_handle_stock_case_info ADD INDEX `idx_user_id`(`user_id`) USING BTREE;



-- 客户表添加催记相关字段
ALTER TABLE plc_case_info ADD COLUMN `lately_followup_time` datetime DEFAULT NULL COMMENT '最近电话码时间';
ALTER TABLE plc_case_info ADD COLUMN `phone_code` varchar(64) DEFAULT NULL COMMENT '最近电话码';
ALTER TABLE plc_case_info ADD COLUMN `followup_status` varchar(30) DEFAULT 'NO' COMMENT '当日跟进状态 YES是 NO否';
ALTER TABLE plc_personal_contact MODIFY COLUMN `phone_code` varchar(100) DEFAULT NULL COMMENT '最近电话码';
ALTER TABLE plc_case_info MODIFY COLUMN `phone_code` varchar(100) DEFAULT NULL COMMENT '最近电话码';

-- plc_case_info 增加前手公司名称-页面查询需要  2021年9月24日
ALTER TABLE plc_case_info ADD COLUMN  pre_out_source_name varchar(100) DEFAULT NULL COMMENT '前手外包公司名称';










-- plc_phone_code 增加是否是ptp  2021年10月11日
ALTER TABLE plc_phone_code ADD COLUMN `ptp_status` varchar(30) DEFAULT 'NO' COMMENT '是否是ptp YES是 NO否';