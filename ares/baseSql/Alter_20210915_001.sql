-- 规则码 plc_rule_code
ALTER TABLE plc_rule_code ADD COLUMN  out_source_way varchar(64) NULL COMMENT '委外方式 MANUAL手工委外  AUTOMATIC 自动委外';
-- 规则码历史记录 plc_rule_history
ALTER TABLE plc_rule_history ADD COLUMN  out_source_way varchar(64) NULL COMMENT '委外方式 MANUAL手工委外  AUTOMATIC 自动委外';

-- plc_case_info客户信息表新增字段 委外标识、委外到期日期、前手公司ID 陈玉虎 2021-08-17
ALTER TABLE plc_case_info ADD COLUMN  outer_sign tinyint(2) NOT NULL DEFAULT 0 COMMENT '委外标识，0可见，1不可见';
ALTER TABLE plc_case_info ADD COLUMN  entrust_end_date date NULL COMMENT '委外到期日期';
ALTER TABLE plc_case_info ADD COLUMN  pre_out_source_id bigint(20) NULL COMMENT '前手公司ID';
ALTER TABLE plc_case_info ADD COLUMN  out_source_code varchar(100) NULL COMMENT '外包机构code';

-- plc_case_info 客户信息表新增委外标识索引 陈玉虎 2021-08-17
ALTER TABLE plc_case_info ADD INDEX idx_outer_sign(`outer_sign`) USING BTREE;

-- plc_case_info_record 分案信息增加委外功能相关字段
ALTER TABLE plc_case_info_record ADD COLUMN  batch_no varchar(100) DEFAULT NULL COMMENT '委外批次号';

ALTER TABLE plc_case_info_record ADD COLUMN  hand_level varchar(150)  DEFAULT NULL COMMENT '批次手别';
ALTER TABLE plc_case_info_record ADD COLUMN  order_count int(20) DEFAULT NULL COMMENT '订单笔数';

-- 客户表
ALTER TABLE plc_case_info ADD COLUMN stop_expiration_date date DEFAULT NULL COMMENT '停催到期日期';
-- 申请记录和历史表添加申请号和批次字段，修改客户号字段  鞠鹏鹏 2021-8-4
ALTER TABLE plc_case_apply_record ADD COLUMN apply_no varchar(50) DEFAULT NULL COMMENT '申请号';
ALTER TABLE plc_case_apply_record ADD COLUMN batch_number varchar(50) DEFAULT NULL COMMENT '委外批次号';
ALTER TABLE plc_case_apply_record ADD COLUMN role_id varchar(200) DEFAULT NULL COMMENT '角色id';
ALTER TABLE plc_case_apply_record ADD COLUMN task_code varchar(50) DEFAULT NULL COMMENT '任务代码';
ALTER TABLE plc_case_apply_record_history ADD COLUMN apply_no varchar(50) DEFAULT NULL COMMENT '申请号';
ALTER TABLE plc_case_apply_record_history MODIFY COLUMN case_number varchar(350) DEFAULT NULL COMMENT '客户号';
ALTER TABLE plc_case_apply_record
DROP COLUMN personal_contract_id,
DROP COLUMN personal_name,
DROP COLUMN batch_number,
DROP COLUMN case_number,
DROP COLUMN create_time,
DROP COLUMN account_adjustment,
DROP COLUMN address_detail,
DROP COLUMN address_type,
DROP COLUMN adjustment_amount,
DROP COLUMN adjustment_cause,
DROP COLUMN apply_category_type,
DROP COLUMN apply_user_dept_code,
DROP COLUMN area_id,
DROP COLUMN assist_type,
DROP COLUMN case_halt_category,
DROP COLUMN case_task_id,
DROP COLUMN check_user_linked,
DROP COLUMN check_user_real_name_linked,
DROP COLUMN company_code,
DROP COLUMN derate_amount,
DROP COLUMN file_ids,
DROP COLUMN leave_due_date,
DROP COLUMN pause_due_time,
DROP COLUMN pause_time,
DROP COLUMN personal_address_id,
DROP COLUMN repay_amount,
DROP COLUMN repayment_periods,
DROP COLUMN repayment_type,
DROP COLUMN turn_goal,
DROP COLUMN visit_end_date,
DROP COLUMN operator_code,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN case_active_category,
DROP COLUMN relation_id;

ALTER TABLE plc_case_apply_record ADD COLUMN case_number varchar(350) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '客户号';

ALTER TABLE plc_case_apply_record_history
DROP COLUMN case_number,
DROP COLUMN node_id,
DROP COLUMN create_time,
DROP COLUMN apply_category_type,
DROP COLUMN apply_id,
DROP COLUMN case_task_id,
DROP COLUMN company_code,
DROP COLUMN task_id,
DROP COLUMN operator_code,
DROP COLUMN apply_user_dept_code,
DROP COLUMN last_approval_opinion,
DROP COLUMN last_approval_time,
DROP COLUMN last_approval_user_id,
DROP COLUMN last_approval_real_name,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN relation_id;

ALTER TABLE plc_case_apply_record_history MODIFY COLUMN approval_opinion varchar(500) DEFAULT NULL COMMENT '审批意见';

ALTER TABLE plc_flow_task
DROP COLUMN create_time,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN company_code,
DROP COLUMN operator_code;

ALTER TABLE plc_flow_node
DROP COLUMN task_id,
DROP COLUMN user_ids,
DROP COLUMN create_time,
DROP COLUMN time_created,
DROP COLUMN time_modified,
DROP COLUMN real_names,
DROP COLUMN operator_code;

ALTER TABLE plc_flow_task ADD COLUMN task_code varchar(50) DEFAULT NULL COMMENT '任务代码';
ALTER TABLE plc_flow_node ADD COLUMN node_code varchar(50) DEFAULT NULL COMMENT '节点代码';
ALTER TABLE plc_flow_node ADD COLUMN task_code varchar(50) DEFAULT NULL COMMENT '任务代码';
ALTER TABLE plc_case_apply_record_history ADD COLUMN task_code varchar(50) DEFAULT NULL COMMENT '任务代码';


ALTER TABLE plc_case_adjust_type CHANGE time_created created_at datetime NOT NULL COMMENT '创建时间';
ALTER TABLE plc_case_adjust_type CHANGE time_modified updated_at datetime NOT NULL COMMENT '修改时间';

ALTER TABLE plc_tag_log CHANGE time_created created_at datetime NOT NULL COMMENT '创建时间';
ALTER TABLE plc_tag_log CHANGE time_modified updated_at datetime NOT NULL COMMENT '修改时间';
ALTER TABLE plc_tag_log DROP column update_time;
ALTER TABLE plc_tag_log CHANGE personal_name customer_name varchar(350) DEFAULT NULL COMMENT '客户姓名';

ALTER TABLE plc_user_tag CHANGE time_created created_at datetime NOT NULL COMMENT '创建时间';
ALTER TABLE plc_user_tag CHANGE time_modified updated_at datetime NOT NULL COMMENT '修改时间';

ALTER TABLE plc_case_tag_type_apply CHANGE time_created created_at datetime NOT NULL COMMENT '创建时间';
ALTER TABLE plc_case_tag_type_apply CHANGE time_modified updated_at datetime NOT NULL COMMENT '修改时间';ALTER TABLE plc_case_tag_type_apply add COLUMN apply_no varchar(100) DEFAULT NULL COMMENT '申请号' after agent_name;ALTER TABLE plc_case_tag_type_apply MODIFY personal_id varchar(100) DEFAULT NULL COMMENT '客户ID';ALTER TABLE plc_case_tag_adjust_apply CHANGE personal_name customer_name varchar(350) DEFAULT NULL COMMENT '客户姓名';

ALTER TABLE plc_case_tag_adjust_apply CHANGE time_created created_at datetime NOT NULL COMMENT '创建时间';
ALTER TABLE plc_case_tag_adjust_apply CHANGE time_modified updated_at datetime NOT NULL COMMENT '修改时间';ALTER TABLE plc_case_tag_adjust_apply add COLUMN apply_no varchar(100) DEFAULT NULL COMMENT '申请号' after agent_name;


ALTER TABLE plc_case_info_record ADD COLUMN ptp_code varchar(10) DEFAULT 'normal' COMMENT 'ptp电话码';
ALTER TABLE plc_case_info_record ADD COLUMN ptp_updated_at datetime NULL DEFAULT NULL COMMENT 'ptp修改时间';


ALTER TABLE plc_case_info ADD COLUMN  strategy_code varchar(50) NULL COMMENT '决策码';

ALTER TABLE plc_case_info_record ADD COLUMN handwork_code varchar(100) DEFAULT NULL COMMENT '手工标识';

ALTER TABLE plc_case_info DROP COLUMN stop_collection_status;

ALTER TABLE plc_case_info ADD COLUMN `stop_collection_status` varchar(30) DEFAULT 'NO' COMMENT '停催状态 YES是 NO否';

-- 2021/09/15 虎子
ALTER TABLE `plc_out_source_company`
    ADD COLUMN `dept_code` varchar(100) COMMENT 'dept_code' AFTER `dept_name`;

-- 2021/09/15 鹏鹏
ALTER TABLE plc_case_info ADD COLUMN stop_expire_date date DEFAULT NULL COMMENT '停催到期日';

-- 2021/09/17 李威
ALTER TABLE plc_case_tag_type_apply CHANGE personal_name customer_name varchar(350) COMMENT '客户名称';

-- 2021/09/18 李威
alter table `plc_msg_notice` add index idx_user_id(`user_id`);
alter table `plc_user_tag` add index idx_code(`code`);
alter table `plc_user_tag` add index idx_description(`description`);
alter table `plc_user_tag` add index idx_priority(`priority`);
alter table `plc_case_tag_adjust_apply` add index idx_apply_no(`apply_no`);
alter table `plc_case_tag_adjust_apply` add index idx_case_number(`case_number`);
alter table `plc_case_tag_type_apply` add index idx_apply_no(`apply_no`);
alter table `plc_case_tag_type_apply` add index idx_case_number(`case_number`);
alter table `plc_tag_log` add index idx_case_number(`case_number`);


-- 2021/09/18 陈玉虎
ALTER TABLE plc_out_source_batch_record_temp ADD COLUMN  status varchar(64) DEFAULT NULL COMMENT '审批状态';

-- 2021/09/24 陈玉虎
ALTER TABLE plc_case_info ADD COLUMN  pre_out_source_name varchar(100) DEFAULT NULL COMMENT '前手外包公司名称';
