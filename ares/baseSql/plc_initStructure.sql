-- 数禾阿瑞斯贷后催收系统初始化建表语句

-- ----------------------------
-- Table structure for batch_seq
-- ----------------------------
-- DROP TABLE IF EXISTS `batch_seq`;
CREATE TABLE `batch_seq`  (
  `seq_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '序列名称',
  `current_seq` int(11) NOT NULL COMMENT '当前值',
  PRIMARY KEY (`seq_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '序列' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for mt_batch_job_status
-- ----------------------------
-- DROP TABLE IF EXISTS `mt_batch_job_status`;
CREATE TABLE `mt_batch_job_status`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '同步状态',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '批次号',
  `day` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '完成时间',
  `created_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_batch_no`(`batch_no`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 68 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '同步数据结果中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_account_temp
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_account_temp`;
CREATE TABLE `plc_account_temp`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户编号',
  `afterm6amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期180天以上金额',
  `available_limit` decimal(20, 5) NULL DEFAULT NULL COMMENT '可用额度',
  `balance_loans` int(4) NULL DEFAULT NULL COMMENT '账户下有余额借据笔数',
  `batch_no` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `bill_date` date NULL DEFAULT NULL COMMENT '账单日',
  `capital_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '本金余额',
  `case_money` decimal(20, 5) NULL DEFAULT NULL COMMENT '账户总金额',
  `compound_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '复利余额',
  `contract_number` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授信合同号',
  `credit_limit` decimal(20, 5) NULL DEFAULT NULL COMMENT '授信额度',
  `current_limit` decimal(20, 5) NULL DEFAULT NULL COMMENT '当前额度',
  `deduction_card_bank` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扣款卡银行',
  `deduction_card_flag` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否有关联扣款卡',
  `deduction_card_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '绑定扣款卡号 多个用｜分隔',
  `default_card_number` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '绑定默认扣款卡号',
  `delay_loans` int(4) NULL DEFAULT NULL COMMENT '账户下延滞借据笔数',
  `fine_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '罚息余额',
  `firstm7months` int(3) NULL DEFAULT NULL COMMENT '转呆月份',
  `first_overduem2amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '首次逾期M2时金额',
  `first_overduem2date` datetime(0) NULL DEFAULT NULL COMMENT '首次逾期M2阶段日期',
  `first_overduem3amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '首次逾期M3时金额',
  `first_overduem3date` datetime(0) NULL DEFAULT NULL COMMENT '首次逾期M3阶段日期',
  `first_overduem7amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '首次逾期M7时金额',
  `first_overduem7date` datetime(0) NULL DEFAULT NULL COMMENT '首次逾期M7阶段日期',
  `first_use_date` datetime(0) NULL DEFAULT NULL COMMENT '首次使用日期',
  `guarantee_adress` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保人地址',
  `guarantee_id_card` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保人证件号',
  `guarantee_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保人姓名',
  `guarantee_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保人客户号',
  `guarantee_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保人联系方式',
  `guaranty` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保物',
  `guaranty_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '担保类型',
  `half_year_repay_times` int(3) NULL DEFAULT NULL COMMENT '近6个月逾期还款次数',
  `history_delay_flag` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '历史延滞标记',
  `history_max_overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '历史最高逾期阶段逾期金额',
  `history_max_overdue_days` int(4) NULL DEFAULT NULL COMMENT '账户历史逾期最大天数',
  `history_max_overdue_stage` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '历史最高逾期阶段',
  `history_max_overdue_stage_flag` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '历史最高逾期阶段标识',
  `interest_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '利息余额',
  `lately_pay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '最近一次还款金额',
  `lately_pay_date` datetime(0) NULL DEFAULT NULL COMMENT '最近一次还款日期',
  `m1amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期1-30天金额',
  `m2amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期31-60天金额',
  `m3amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期61-90天金额',
  `m4amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期91-120天金额',
  `m5amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期120-150天金额',
  `m6amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期150-180天金额',
  `min_overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期最低应还金额',
  `min_should_repay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '最低应还金额',
  `monitor_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '动账监听标记',
  `net_interest_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '纯息费标识',
  `next_bill_date` date NULL DEFAULT NULL COMMENT '下一个账单日',
  `next_pay_date` date NULL DEFAULT NULL COMMENT '下一个应还款日',
  `no_repay_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '从未还款标记',
  `other_fee_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '其他费用余额',
  `out_date_stage` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次出账日M-LEVEL',
  `out_days` int(3) NULL DEFAULT NULL COMMENT '本次出账天数',
  `overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期金额',
  `overdue_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期本金',
  `overdue_compound` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期复利',
  `overdue_date` date NULL DEFAULT NULL COMMENT '应还未还日期-用于计算逾期期数',
  `overdue_days` int(4) NULL DEFAULT NULL COMMENT '逾期天数',
  `overdue_fine` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期罚息',
  `overdue_interest` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期利息',
  `overdue_loans` int(4) NULL DEFAULT NULL COMMENT '逾期贷款笔数',
  `overdue_other_fee` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期其他费用',
  `overdue_stage` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当前逾期阶段',
  `pay_date` date NULL DEFAULT NULL COMMENT '应还款日',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户编号',
  `plan_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '账户计划余额',
  `pre_bill_date` date NULL DEFAULT NULL COMMENT '上一个账单日',
  `pre_pay_date` date NULL DEFAULT NULL COMMENT '上一个应还款日',
  `pre_risk_control_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前账户风险管控码（系统账务类）',
  `pre_risk_control_update_time` datetime(0) NULL DEFAULT NULL COMMENT '前账户风险管控码（系统账务类）维护时间',
  `product_channel` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品渠道',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品名称',
  `product_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品编号',
  `product_type` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品类型',
  `quaranty_limit` decimal(20, 5) NULL DEFAULT NULL COMMENT '担保额度',
  `reason_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER',
  `repay_rating` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '24个月还款评等',
  `replace_card_number` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '代还卡号',
  `risk_control_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户风险管控码（系统账务类）',
  `risk_control_update_time` datetime(0) NULL DEFAULT NULL COMMENT '账户风险管控码（系统账务类）维护时间',
  `risk_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户风险状态字',
  `risk_status_update_agent` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户风险状态字最近更新经办',
  `risk_status_update_date` date NULL DEFAULT NULL COMMENT '账户风险状态字最近更新日期',
  `risk_status_update_reason` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户风险状态字更新原因',
  `should_repay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '应还金额',
  `should_repay_limit_rate` int(3) NULL DEFAULT NULL COMMENT '应还额度使用率',
  `small_amount_flag` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户小金额标识',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `total_limit_rate` int(3) NULL DEFAULT NULL COMMENT '总额度使用率',
  `total_loans` int(4) NULL DEFAULT NULL COMMENT '账户下借据笔数(历史)',
  `undue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '未到期金额',
  `used_limit` decimal(20, 5) NULL DEFAULT NULL COMMENT '已用额度',
  `user_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '账户中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_agent_resource_pool
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_agent_resource_pool`;
CREATE TABLE `plc_agent_resource_pool`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '坐席号',
  `agent_ext` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分机号',
  `tel_service` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '话务商',
  `is_use` int(1) NULL DEFAULT NULL COMMENT '是否占用  0：未占用；1：已占用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '坐席分机号资源' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_allot_data_source
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_allot_data_source`;
CREATE TABLE `plc_allot_data_source`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `uid` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户ID',
  `customer_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户号（中间表）',
  `strategy_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '决策码',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码',
  `sms_template` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '短信模版',
  `law_template` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '律师函模版',
  `stop_collection_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '停催状态',
  `total_overdue_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户逾期总金额',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uid`(`uid`) USING BTREE,
  INDEX `idx_customer_no`(`customer_no`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE,
  INDEX `idx_rule_code`(`rule_code`, `updated_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分案数据源明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_allot_result_detail
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_allot_result_detail`;
CREATE TABLE `plc_allot_result_detail`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `uid` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户ID',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属机构编码',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '所属机构Id',
  `dept_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构名称',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码code',
  `rule_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收方式: ',
  `current_collector_id` bigint(20) NULL DEFAULT NULL COMMENT '普通催收员ID',
  `current_collector_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办代号',
  `current_collector_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '普通催收员真实姓名',
  `leave_due_date` date NULL DEFAULT NULL COMMENT '（指定锁定时间）',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 887 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分配结果明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_app_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_app_record`;
CREATE TABLE `plc_app_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办代号',
  `app_account` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'app账号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送内容',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `created_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `id_card` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `mobile_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `modified_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `queue_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属队列',
  `relation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人类型',
  `send_result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送状态',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'app发送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_apply_category_config
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_apply_category_config`;
CREATE TABLE `plc_apply_category_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批类型',
  `common_state` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_batch_job_status
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_batch_job_status`;
CREATE TABLE `plc_batch_job_status`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `complete_count` bigint(20) NULL DEFAULT NULL COMMENT '完成数量',
  `day` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `job_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '同步状态',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `no_account`(`batch_no`, `job_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1215 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '批处理工作状态表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_call_center
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_call_center`;
CREATE TABLE `plc_call_center`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `accepted_account` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被叫号码',
  `agent_ext` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '坐席分机',
  `agent_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '坐席工号',
  `answer_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '应答时间YYYYMMDDHHMMSS',
  `call_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通话ID',
  `call_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '呼损结束原因 0挂机（默认）、1用户挂机、2平台挂机',
  `call_type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '呼叫类型 0呼入,1呼出,2转接',
  `end_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结束时间YYYYMMDDHHMMSS',
  `inqueue_endtime` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排队结束时间YYYYMMDDHHMMSS',
  `inqueue_starttime` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排队开始时间YYYYMMDDHHMMSS',
  `is_trans` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否转出：1有转出 0无',
  `queue_length` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '排队时长-秒',
  `record_file` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '录音文件',
  `ring_length` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '振铃时长-秒',
  `ring_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '振铃时间YYYYMMDDHHMMSS',
  `send_account` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主叫号码',
  `start_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开始时间YYYYMMDDHHMMSS',
  `talk_length` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通话时长-秒',
  `case_followup_record_id` bigint(20) NULL DEFAULT NULL COMMENT '案件记录ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '呼叫中心表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_call_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_call_record`;
CREATE TABLE `plc_call_record`  (
  `id` bigint(32) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `call_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '电话流水ID，内部系统业务主键',
  `call_uuid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '亿讯录音唯一标识',
  `conn_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '亿讯外呼唯一标识',
  `case_number` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '客户号',
  `cont_id` bigint(20) NULL DEFAULT NULL COMMENT '客户联系人表ID',
  `cont_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '联系人姓名',
  `social_relations` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '社会关系',
  `call_mode` int(1) NULL DEFAULT NULL COMMENT '呼叫方式 0:人工;1:AI',
  `phone_type` varchar(25) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '联系人电话类型',
  `ani` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '主叫号码 ',
  `dnis` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '被叫号码',
  `agent_id` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '坐席工号',
  `agent_ext` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '坐席分机',
  `ringing_result` int(32) NULL DEFAULT NULL COMMENT '振铃识别结果 停机、空号等',
  `call_time` datetime(0) NULL DEFAULT NULL COMMENT '拨打时间yyyy-mm-dd hh:mm:ss',
  `answer_time` datetime(0) NULL DEFAULT NULL COMMENT '应答时间yyyy-mm-dd hh:mm:ss',
  `end_time` datetime(0) NULL DEFAULT NULL COMMENT '结束时间yyyy-mm-dd hh:mm:ss',
  `ring_length` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '振铃时长-秒',
  `talk_length` varchar(32) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '通话时长-秒',
  `record_file_url` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '录音文件地址',
  `call_type` int(1) NULL DEFAULT NULL COMMENT '0:呼出1:呼入',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '机构ID',
  `dept_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '机构名称',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间 yyyy-mm-dd hh:mm:ss',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '操作时间 yyyy-mm-dd hh:mm:ss',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_call_id`(`call_id`) USING BTREE,
  INDEX `idx_call_uuid`(`call_uuid`) USING BTREE,
  INDEX `idx_conn_id`(`conn_id`) USING BTREE,
  INDEX `idx_case_number`(`case_number`) USING BTREE,
  INDEX `idx_cont_id`(`cont_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电话流水表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_action
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_action`;
CREATE TABLE `plc_case_action`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `action_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行动码',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '行动流水表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_adjust_type
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_adjust_type`;
CREATE TABLE `plc_case_adjust_type`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `apply_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核状态',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型名称',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `reviewer_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态:ENABLED,启用;DISABLED:停用',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_apply_agent_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_apply_agent_history`;
CREATE TABLE `plc_case_apply_agent_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案件类型',
  `case_description` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请原因',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '审核状态',
  `approval_opinion` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '审核意见',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案件编号',
  `current_agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理经办人号',
  `current_agent_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理经办人姓名',
  `handler_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办人号',
  `handler_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办人姓名',
  `leave_due_date` datetime(0) NOT NULL COMMENT '代办截止时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_time` datetime(0) NOT NULL COMMENT '创建时间',
  `modified_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `case_number`(`case_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件代办人记录登记表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_apply_agent_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_apply_agent_record`;
CREATE TABLE `plc_case_apply_agent_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案件类型',
  `case_description` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请原因',
  `approval_check` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '审核检查标志',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案件编号',
  `current_agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理经办人号',
  `current_agent_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理经办人姓名',
  `handler_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办人号',
  `handler_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办人姓名',
  `leave_due_date` datetime(0) NOT NULL COMMENT '代办截止时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_time` datetime(0) NOT NULL COMMENT '创建时间',
  `modified_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `case_number`(`case_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件代办人申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_apply_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_apply_record`;
CREATE TABLE `plc_case_apply_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `case_active_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '激活类型',
  `account_adjustment` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委外调账类型',
  `address_detail` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外访协催详细地址',
  `address_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外访地址类型',
  `adjustment_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '调整金额',
  `adjustment_cause` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '调整原因',
  `apply_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请类型',
  `apply_category_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请大类',
  `apply_description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请说明',
  `apply_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人姓名',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核状态',
  `apply_time` datetime(0) NULL DEFAULT NULL COMMENT '申请时间',
  `apply_user_dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人部门编号',
  `apply_user_dept_id` bigint(20) NULL DEFAULT NULL COMMENT '申请人部门Id',
  `apply_user_dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人部门名称',
  `apply_user_id` bigint(20) NULL DEFAULT NULL COMMENT '申请人ID',
  `area_id` bigint(20) NULL DEFAULT NULL COMMENT '外访区域id',
  `assist_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外访协催类型',
  `case_halt_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '停催类型',
  `case_task_id` bigint(20) NULL DEFAULT NULL COMMENT '案件任务Id',
  `check_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `check_user_linked` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人ID链',
  `check_user_real_name_linked` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人姓名链',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `derate_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '减免金额',
  `file_ids` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件Ids',
  `leave_due_date` datetime(0) NULL DEFAULT NULL COMMENT '留案到期日期',
  `pause_due_time` datetime(0) NULL DEFAULT NULL COMMENT '停催到期时间',
  `pause_time` datetime(0) NULL DEFAULT NULL COMMENT '停催时间',
  `personal_address_id` bigint(20) NULL DEFAULT NULL COMMENT '客户地址Id',
  `personal_contract_id` bigint(20) NULL DEFAULT NULL COMMENT '客户联系人ID',
  `personal_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `relation_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联id',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `repay_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '还款金额',
  `repayment_periods` int(4) NULL DEFAULT NULL COMMENT '还款期数',
  `repayment_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '还款类型',
  `step` int(4) NULL DEFAULT NULL COMMENT '审批进度',
  `turn_goal` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转去向',
  `visit_end_date` datetime(0) NULL DEFAULT NULL COMMENT '协催到期时间',
  `case_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK5xnjgk7k6tdhdc1x082qdewx9`(`case_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_apply_record_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_apply_record_history`;
CREATE TABLE `plc_case_apply_record_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `last_approval_opinion` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一个审批意见',
  `last_approval_real_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一个审批人姓名',
  `last_approval_time` datetime(0) NULL DEFAULT NULL COMMENT '上一个审批时间',
  `last_approval_user_id` bigint(20) NULL DEFAULT NULL COMMENT '上一个审批人ID',
  `apply_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请类型',
  `apply_category_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请大类',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '申请ID',
  `apply_real_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人真实姓名',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核状态',
  `apply_time` datetime(0) NULL DEFAULT NULL COMMENT '申请时间',
  `apply_user_dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人部门编号',
  `apply_user_id` bigint(20) NULL DEFAULT NULL COMMENT '申请人ID',
  `approval_opinion` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见',
  `approval_real_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人姓名',
  `approval_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `approval_user_id` bigint(20) NULL DEFAULT NULL COMMENT '审批人ID',
  `case_task_id` bigint(20) NULL DEFAULT NULL COMMENT '案件任务Id',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `node_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id',
  `relation_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联id',
  `step` int(4) NULL DEFAULT NULL COMMENT '当前步数',
  `task_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务id',
  `case_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '案件id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKhjkesf1repksdl5md6n5mh5v6`(`case_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件申请历史表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_assist
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_assist`;
CREATE TABLE `plc_case_assist`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `address_detail` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催地址',
  `address_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址类型',
  `area_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催区域',
  `assist_close_flag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催结束标识',
  `assist_collector` bigint(20) NULL DEFAULT NULL COMMENT '协催员',
  `assist_collector_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催员名称',
  `assist_dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催机构编码',
  `assist_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催状态',
  `assist_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催方式',
  `batch_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委外诉讼协催批次号',
  `case_distribute_time` datetime(0) NULL DEFAULT NULL COMMENT '协催案件分配时间',
  `case_mark` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '打标标记',
  `company_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催公司code码',
  `current_collector_id` bigint(20) NULL DEFAULT NULL COMMENT '电催催收员ID',
  `current_collector_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电催催收员姓名',
  `depart_id` bigint(20) NULL DEFAULT NULL COMMENT '协催部门ID',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催部门名称',
  `flow_in_time` datetime(0) NULL DEFAULT NULL COMMENT '到达协催池时间',
  `follow_time` datetime(0) NULL DEFAULT NULL COMMENT '协催跟进时间',
  `followup_back` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '协催行动代码',
  `hold_days` int(4) NULL DEFAULT NULL COMMENT '协催持案天数',
  `law_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '诉讼编号',
  `lawer_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '诉讼跟进状态',
  `lawsuit_follow_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '诉讼跟进类型',
  `leave_case_flag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '留案标志',
  `leave_date` datetime(0) NULL DEFAULT NULL COMMENT '留案操作日期',
  `leave_end_date` datetime(0) NULL DEFAULT NULL COMMENT '留案到期日期',
  `overdue_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '协催时欠款金额',
  `overdue_capital` decimal(19, 2) NULL DEFAULT NULL COMMENT '协催时逾期本金',
  `overdue_days` int(4) NULL DEFAULT NULL COMMENT '协催时逾期天数',
  `overdue_period` int(4) NULL DEFAULT NULL COMMENT '协催时逾期期数',
  `survey_results` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '欺诈调查结果',
  `visit_end_date` datetime(0) NULL DEFAULT NULL COMMENT '协催结束时间',
  `case_info_record_id` bigint(20) NULL DEFAULT NULL COMMENT '任务Id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKduhsb66org8tugccwgayds24k`(`case_info_record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '协催案件表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_daycall
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_daycall`;
CREATE TABLE `plc_case_daycall`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `phone` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人手机号',
  `today_date` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当天日期',
  `today_dial` bigint(20) NULL DEFAULT NULL COMMENT '今日已拨打',
  `today_accepted` bigint(20) NULL DEFAULT NULL COMMENT '今日已接通',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '当日拨打次数记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_detail_report
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_detail_report`;
CREATE TABLE `plc_case_detail_report`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `age` int(4) NULL DEFAULT NULL COMMENT '往来月数',
  `batch_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案批次号',
  `capital_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '本金余额',
  `case_money` decimal(20, 5) NULL DEFAULT NULL COMMENT '贷款余额',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `channel_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道码',
  `city` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `current_agent_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '代理经办号',
  `current_at` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次AT',
  `current_collector_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办代号',
  `current_ct` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次CT',
  `customers_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客群代码',
  `date` date NULL DEFAULT NULL COMMENT '日期',
  `dept_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构代号',
  `education` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历',
  `entity_id` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体ID(实体标识号)',
  `entity_max_overdue_period` int(10) NULL DEFAULT NULL COMMENT '实体下最高逾期阶段',
  `id_card` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `id_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件类型',
  `interest_balance` decimal(20, 5) NULL DEFAULT NULL COMMENT '利息余额',
  `leave_due_date` datetime(0) NULL DEFAULT NULL COMMENT '（指定锁定时间）',
  `lock_time` datetime(0) NULL DEFAULT NULL COMMENT '锁定时间',
  `marital` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '婚姻状况',
  `month` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案月',
  `overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期金额',
  `overdue_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期本金',
  `overdue_compound` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期复利',
  `overdue_days` int(4) NULL DEFAULT NULL COMMENT '逾期天数',
  `overdue_fine` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期罚息',
  `overdue_interest` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期利息',
  `overdue_period` int(4) NULL DEFAULT NULL COMMENT '逾期期数',
  `pay_date` date NULL DEFAULT NULL COMMENT '应还款日',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人姓名或企业名称',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `product_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品编号',
  `province` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `reason_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入催原因码',
  `recombination_state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重组标识',
  `sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件明细报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_error_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_error_record`;
CREATE TABLE `plc_case_error_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `case_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `rule_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码code',
  `task_id` bigint(20) NULL DEFAULT NULL COMMENT '分案任务ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分案错误数据' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_flow_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_flow_record`;
CREATE TABLE `plc_case_flow_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '动作',
  `agency` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '操作时间',
  `due_date` datetime(0) NULL DEFAULT NULL COMMENT '留存到期日',
  `handle_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收员',
  `property` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '属性',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当前规则码',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件流转记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_followup_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_followup_record`;
CREATE TABLE `plc_case_followup_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `call_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '电话流水ID，内部系统业务主键',
  `case_number` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '客户号',
  `relation_ship` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '社会关系',
  `cont_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '联系人姓名',
  `target_phone` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '联系电话',
  `phone_code` varchar(64) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '电话码',
  `follow_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '承诺金额',
  `check_time` datetime(0) NULL DEFAULT NULL COMMENT '下次跟进时间',
  `follow_content` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '备注（催记描述）',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '操作人姓名',
  `operator_time` datetime(0) NULL DEFAULT NULL COMMENT '操作时间(催记记录的时间)',
  `check_at` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '电话催记记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_info
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_info`;
CREATE TABLE `plc_case_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `uid` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户ID',
  `allocated_status` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '分配状态',
  `batch_number` varchar(350) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '批次号',
  `case_number` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `total_limit` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总额度(单位:分)',
  `total_unpaid_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总欠款金额(逾期+未抛(单位:分))',
  `total_overdue_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户逾期总金额(逾期部分(单位:分))',
  `total_unpaid_principal` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总欠款本金(单位:分)',
  `total_overdue_principal` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总逾期本金(单位:分)',
  `limit_rate` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户额度使用率',
  `history_max_overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '历史最高逾期阶段逾期金额',
  `history_max_overdue_period_days` bigint(20) NULL DEFAULT NULL COMMENT '历史最高逾期天数',
  `due_date` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '应还到期日期',
  `last_repayment_time` datetime(0) NULL DEFAULT NULL COMMENT '最近一次交款日',
  `overdue_status` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '逾期状态',
  `collection_all_count` bigint(20) NULL DEFAULT NULL COMMENT '近6个月内入催次数',
  `collection_m2_count` bigint(20) NULL DEFAULT NULL COMMENT '近6个月内M2以上次数',
  `current_schedule_total_amount` decimal(26, 10) NULL DEFAULT NULL COMMENT '当期应还金额',
  `overdue_days` bigint(20) NULL DEFAULT NULL COMMENT '逾期天数',
  `customer_name` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户姓名',
  `customer_nation` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '民族',
  `education_degree` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '学历',
  `customer_city` varchar(350) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '客户所属城市',
  `id_card` varchar(350) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '证件号码',
  `outsource_id` bigint(20) NULL DEFAULT NULL COMMENT '外包机构ID',
  `outsource_name` varchar(350) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL COMMENT '外包机构名称',
  `entrust_date` date NULL DEFAULT NULL COMMENT '委案时间',
  `over_date` date NULL DEFAULT NULL COMMENT '出催时间',
  `today_money` decimal(20, 6) NULL DEFAULT NULL COMMENT '当天还款金额',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码',
  `rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码编码名称',
  `rule_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '催收方式: 电催，委外',
  `collection_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '催收状态: 入催、出催',
  `stop_collection_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '停催状态',
  `stop_over_date` date NULL DEFAULT NULL COMMENT '停催时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_batch_number`(`batch_number`) USING BTREE,
  INDEX `idx_rule_code`(`rule_code`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE,
  INDEX `idx_case_number`(`case_number`) USING BTREE,
  INDEX `idx_history_max_overdue_amount`(`history_max_overdue_amount`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1080125 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_info_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_info_record`;
CREATE TABLE `plc_case_info_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户号',
  `current_collector_id` bigint(20) NULL DEFAULT NULL COMMENT '普通催收员ID',
  `current_collector_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '普通催收员真实姓名',
  `current_collector_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '普通催收员code',
  `current_dept_id` bigint(20) NULL DEFAULT NULL COMMENT '普通催收员所属机构ID',
  `dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '普通催收员所属机构CODE',
  `case_expire_date` date NULL DEFAULT NULL COMMENT '留案到期日期',
  `assist_collector_id` bigint(20) NULL DEFAULT NULL COMMENT '协催人员ID',
  `assist_collector_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '协催人员真实姓名',
  `assist_dept_id` bigint(200) NULL DEFAULT NULL COMMENT '协催员所属机构ID',
  `assist_dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '协催员所属机构CODE',
  `assist_case_expire_date` datetime(0) NULL DEFAULT NULL COMMENT '协催到期日',
  `distribute_time` datetime(0) NULL DEFAULT NULL COMMENT '分案时间',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码code',
  `rule_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '催收方式:电催 委外',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_at` datetime(0) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL COMMENT '修改时间',
  `dept_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '普通催收员所属机构名词',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_current_collector_id`(`current_collector_id`) USING BTREE,
  INDEX `idx_case_number`(`case_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 917 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '分案表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_legal_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_legal_record`;
CREATE TABLE `plc_case_legal_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `advance_money` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '垫付资本',
  `assess_company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评估公司',
  `assess_company_tel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评估公司电话',
  `assess_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '评估费用',
  `auction_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '拍卖费用',
  `back_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '收回金额',
  `car_price` decimal(19, 2) NULL DEFAULT NULL COMMENT '车辆成交价',
  `case_belonger` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '案件归属人',
  `close_reason` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结案原因',
  `close_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结案备注',
  `cost` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '成本',
  `court` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法院/仲裁委',
  `defendant_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被告人姓名',
  `defendant_name_id` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号',
  `difference` decimal(19, 2) NULL DEFAULT NULL COMMENT '差额',
  `document_receive_day` datetime(0) NULL DEFAULT NULL COMMENT '法律文书收到日',
  `enforcement_court` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行立案法院',
  `execute_case_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行案号',
  `execute_judge_tel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行法官电话',
  `execute_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '执行费用',
  `execute_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被执行人',
  `execute_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行备注',
  `execute_subject` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行标的',
  `execute_time` datetime(0) NULL DEFAULT NULL COMMENT '执行立案时间',
  `is_close` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否结案',
  `is_execute` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否执行',
  `is_open` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否开庭',
  `is_preserve` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否保全',
  `is_register` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否立案',
  `judge_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审判法官/仲裁员',
  `judge_tel` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法官/仲裁员电话',
  `legal_archive_addr` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法务档案存放地',
  `legal_archive_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法务档案编号',
  `legal_case_num` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '案号',
  `legal_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '诉讼/保全费',
  `legal_record_addr` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法务案卷存放地',
  `legal_record_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法务案卷编号',
  `legal_stage` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '诉讼阶段',
  `notice_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '公告费',
  `open_addr` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开庭地点',
  `open_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开庭人',
  `open_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开庭备注',
  `open_time` datetime(0) NULL DEFAULT NULL COMMENT '开庭时间',
  `plaintiff_info` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原告信息',
  `prescription_date` datetime(0) NULL DEFAULT NULL COMMENT '执行时效日期',
  `preserve_money` decimal(19, 2) NULL DEFAULT NULL COMMENT '保全金额',
  `register_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '立案备注',
  `treatment_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理方式',
  `trial_result` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '庭审结果',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKdujccoyfpdq3usimpfd1roorj`(`case_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诉讼案件记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_legal_record_file
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_legal_record_file`;
CREATE TABLE `plc_case_legal_record_file`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `file_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件名称',
  `file_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件备注',
  `file_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '附件地址',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件id',
  `case_legal_record_id` bigint(20) NULL DEFAULT NULL COMMENT '诉讼案件id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKelrssdtnwfx3q917l7frr1g2k`(`case_id`) USING BTREE,
  INDEX `FKxiq2ci5xj9nas8ule01pl1ql`(`case_legal_record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诉讼案件记录附件表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_remark
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_remark`;
CREATE TABLE `plc_case_remark`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `contents` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记内容',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户注记表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_result_info
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_result_info`;
CREATE TABLE `plc_case_result_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `uid` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户ID',
  `case_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案件ID',
  `customer_no` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户号（中间表）',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '批次号',
  `strategy_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '决策码',
  `rule_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码',
  `sms_template` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '短信模版',
  `law_template` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '律师函模版',
  `created_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_case`(`case_id`) USING BTREE,
  INDEX `idx_uid`(`uid`) USING BTREE,
  INDEX `idx_customer_no`(`customer_no`) USING BTREE,
  INDEX `idx_batch_no`(`batch_no`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE,
  INDEX `idx_rule_code`(`rule_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 122148 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分案结果信息中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_tag
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_tag`;
CREATE TABLE `plc_case_tag`  (
  `case_id` bigint(20) NOT NULL COMMENT '主键ID',
  `tag_id` bigint(20) NOT NULL COMMENT '主键ID',
  PRIMARY KEY (`case_id`, `tag_id`) USING BTREE,
  INDEX `FKr9hatnn8svuab6ble54by2fid`(`tag_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_tag_adjust_apply
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_tag_adjust_apply`;
CREATE TABLE `plc_case_tag_adjust_apply`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `add_tag_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新增标签ID集合',
  `add_tag_names` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新增标签名称集合',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `apply_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `del_tag_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '释放标签ID集合',
  `del_tag_names` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '释放标签名称集合',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `is_upload` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否批量上传：YES表示是；NO表示否',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '调整注记',
  `personal_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `phone_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `reviewer_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '账户层标签调整申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_tag_type_apply
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_tag_type_apply`;
CREATE TABLE `plc_case_tag_type_apply`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `apply_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `department_id` bigint(20) NULL DEFAULT NULL COMMENT '申请人部门ID',
  `department_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请部门名称',
  `department_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请部门代码',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '调整注记',
  `personal_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户ID',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户名称',
  `phone_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `reviewer_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `type_id` bigint(20) NOT NULL COMMENT '案件类型ID',
  `type_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '案件类型名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '案件类型调整申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_tel_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_tel_record`;
CREATE TABLE `plc_case_tel_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `call_duration` int(5) NULL DEFAULT NULL COMMENT '通话时长，单位：秒',
  `call_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '呼叫类型',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件ID',
  `check_time` datetime(0) NULL DEFAULT NULL COMMENT '承诺还款时间',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `cust_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户类型',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '机构Id',
  `dept_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构名称',
  `personal_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `phone_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话状态/电话码',
  `phone_status_date` datetime(0) NULL DEFAULT NULL COMMENT '电话码时间',
  `promise_amt` decimal(19, 2) NULL DEFAULT NULL COMMENT '承诺还款金额',
  `record_end_time` datetime(0) NULL DEFAULT NULL COMMENT '录音结束时间',
  `record_out_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话录音外部ID',
  `record_out_url` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话录音外部URL',
  `record_start_time` datetime(0) NULL DEFAULT NULL COMMENT '录音开始时间',
  `relationship` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '与客户关系',
  `remark` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行动备注',
  `target_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `target_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电话记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_case_turn_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_case_turn_record`;
CREATE TABLE `plc_case_turn_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_number` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `case_turn_time` datetime(0) NULL DEFAULT NULL COMMENT '案件流转时间',
  `current_collector_id` bigint(20) NULL DEFAULT NULL COMMENT '催收员ID',
  `current_collector_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '催收员姓名',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '分配部门ID',
  `dept_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '分配部门名称',
  `turn_goal` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '流转类型',
  `turn_type` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '流转动作',
  `turn_property` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '属性：主催/协催',
  `leave_due_date` date NULL DEFAULT NULL COMMENT '留存到期日',
  `rule_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1025 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '流转记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_channel_modify_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_channel_modify_log`;
CREATE TABLE `plc_channel_modify_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '流程申请id',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `operation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型:ADD表示新增；UPDATE表示修改',
  `queue_id` bigint(20) NULL DEFAULT NULL COMMENT '队列ID',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `history_id` bigint(20) NULL DEFAULT NULL COMMENT '修改ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKiifaj0iv6vgtioug576xkqwef`(`history_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '队列修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_channel_set_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_channel_set_history`;
CREATE TABLE `plc_channel_set_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_id` bigint(20) NULL DEFAULT NULL COMMENT '渠道Id',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `days` int(4) NULL DEFAULT NULL COMMENT '天数',
  `priority` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话等级',
  `send_channel` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送渠道：SMS表示SMS；EMAIL表示EMAIL；APP表示APP；WE_CHAT表示微信',
  `send_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送时间类别：PAYDAY_BEFORE表示还款日前；PAYDAY_AFTER表示还款日后；BILL_BEFORE表示账单日前；BILL_AFTER表示账单日后',
  `sms_template_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选择的短信模板',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKhhoew7shclgduc59bti273btt`(`channel_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '渠道催收设置历史表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_channel_setting
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_channel_setting`;
CREATE TABLE `plc_channel_setting`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_id` bigint(20) NULL DEFAULT NULL COMMENT '渠道Id',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `days` int(4) NULL DEFAULT NULL COMMENT '天数',
  `priority` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话等级',
  `send_channel` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送渠道：SMS表示SMS；EMAIL表示EMAIL；APP表示APP；WE_CHAT表示微信',
  `send_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送时间类别：PAYDAY_BEFORE表示还款日前；PAYDAY_AFTER表示还款日后；BILL_BEFORE表示账单日前；BILL_AFTER表示账单日后',
  `sms_template_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '选择的短信模板',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK51j0dnhyky0141xjogqws51s6`(`channel_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '渠道催收设置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_code_config
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_code_config`;
CREATE TABLE `plc_code_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `code_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级代码标识（这个值一定不要随便改，前段要使用的）',
  `entrust_user` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委托方',
  `introduce_code` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '代码说明',
  `level` int(4) NULL DEFAULT NULL COMMENT '优先级',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '代码名称',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父级类别id',
  `parent_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级类别',
  `relevant_code` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联修饰代码',
  `status` smallint(2) NULL DEFAULT NULL COMMENT '状态',
  `sync_flag` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催记同步标志',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代码配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_collection_account
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_collection_account`;
CREATE TABLE `plc_collection_account`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account_number` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `case_mode` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方式-账户号/客户号',
  `case_state` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求状态-待请求/已入催/请求失败',
  `case_type` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求类型-出催/入催',
  `created_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `is_delete` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '删除标识，字段值为”Y“或”N“',
  `modified_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `operator_id` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_name` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `personal_name` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '大数据自定义出入催中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_collection_detail
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_collection_detail`;
CREATE TABLE `plc_collection_detail`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NULL DEFAULT NULL COMMENT '分案任务ID',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `rule_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码code',
  `case_switch` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分案开关',
  `proportion` decimal(19, 2) NULL DEFAULT NULL COMMENT '分案系数',
  `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 260 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '催收资源明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_company
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_company`;
CREATE TABLE `plc_company`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `company_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司地址',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `company_field` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备用字段',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司名字',
  `company_phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司电话',
  `company_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司状态',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公司表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_constant_config
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_constant_config`;
CREATE TABLE `plc_constant_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `param_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '常量代码',
  `param_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '常量名称',
  `param_status` int(3) NULL DEFAULT NULL COMMENT '常量状态',
  `param_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '常量值',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '常量备注',
  `parent_param_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级常量代码',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `created_at` datetime(0) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 43 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '常量配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_customer_complain
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_customer_complain`;
CREATE TABLE `plc_customer_complain`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `complain_module` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投诉模块 电催 外包 法诉 AI 轻渠道',
  `complain_person_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投诉人姓名',
  `complain_person_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投诉人类型 ALL:所有 SELF:本人 NOT_SELF:非本人',
  `complain_source` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投诉来源 ALL:所有 BANK_SUPERVISE:银监 CUST_SERVICE:客服',
  `complain_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理状态 WAIT:待处理 HANDLING:跟进中 OVER(Y):结案(接收) OVER(N):结案(不接受)',
  `complain_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投诉类型 ALL:所有 MANNER:态度类 SERVICE:服务类 CHARGE:收费类',
  `complained_person` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被投诉人员',
  `contract_phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `create_person_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `create_person_no` bigint(20) NULL DEFAULT NULL COMMENT '创建人代号',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `cust_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `cust_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `follow_up` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '跟进情况',
  `latest_handle_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最近处理人姓名',
  `latest_handle_no` bigint(20) NULL DEFAULT NULL COMMENT '最近处理人代号',
  `latest_handle_time` datetime(0) NULL DEFAULT NULL COMMENT '最近处理时间',
  `serial_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流水号',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客诉表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_customer_complain_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_customer_complain_history`;
CREATE TABLE `plc_customer_complain_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `complain_status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理状态 WAIT:待处理 HANDLING:跟进中 OVER(Y):结案(接收) OVER(N):结案(不接受)',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `customer_complain_id` bigint(20) NULL DEFAULT NULL COMMENT '客诉表主键',
  `follow_up` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '跟进情况',
  `latest_handle_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最近处理人姓名',
  `latest_handle_no` bigint(20) NULL DEFAULT NULL COMMENT '最近处理人代号',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客诉历史跟进纪录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_date_strategy
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_date_strategy`;
CREATE TABLE `plc_date_strategy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人id',
  `apply_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `apply_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `apply_time` datetime(0) NULL DEFAULT NULL COMMENT '复合时间',
  `operation_date` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所选日期',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态',
  `strategy_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略代码',
  `update_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人id',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日期策略表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_date_strategy_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_date_strategy_log`;
CREATE TABLE `plc_date_strategy_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `change_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变更类型',
  `operation_date` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所选日期',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '日期策略id',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态',
  `strategy_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略代码',
  `update_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人id',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日期策略修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_decision_engine_push_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_decision_engine_push_record`;
CREATE TABLE `plc_decision_engine_push_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案批次号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `case_tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户标签',
  `date` date NULL DEFAULT NULL COMMENT '日期',
  `entity_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体号',
  `id_card` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `id_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件类型',
  `month` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案月',
  `overdue_period` int(4) NULL DEFAULT NULL COMMENT '逾期期数',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `push_error_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '推送异常原因',
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `reason_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入催原因码',
  `recombination_state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重组标识',
  `recombine_reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重组原因',
  `recombine_result` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重组结果',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `user_tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '策略引擎推送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_department
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_department`;
CREATE TABLE `plc_department`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构code码',
  `dept_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构名称',
  `dept_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构状态',
  `dept_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构类型',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父级ID',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `operator_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKmgsnnmudxrwqidn4f64q8rp4o`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_email_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_email_record`;
CREATE TABLE `plc_email_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办代号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮件内容',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `created_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱地址',
  `id_card` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `mobile_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `modified_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `queue_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属队列',
  `relation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人类型',
  `send_result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送状态',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  `topic` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮件主题',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '邮件发送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_enterprise_info
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_enterprise_info`;
CREATE TABLE `plc_enterprise_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_city` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经营地所在城市',
  `business_scope` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经营范围',
  `core_enterprise_adress` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业地址',
  `core_enterprise_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业名称',
  `core_enterprise_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业编号',
  `credit_code` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '统一社会信用代码',
  `establishment_date` datetime(0) NULL DEFAULT NULL COMMENT '企业成立日期',
  `legal_card_number` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人银行卡号',
  `legal_id_card` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人身份证',
  `legal_mobile_no` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人手机号',
  `legal_name` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人姓名',
  `legal_sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人性别',
  `license_start_time` datetime(0) NULL DEFAULT NULL COMMENT '执照起始时间',
  `org_code` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组织机构代码',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业编号',
  `public_bank_card_number` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '对公户银行卡号',
  `public_bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '对公户开户行名称',
  `registered_capital` decimal(19, 2) NULL DEFAULT NULL COMMENT '注册资本',
  `registered_city` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注册地所在城市',
  `registration_time` datetime(0) NULL DEFAULT NULL COMMENT '工商注册时间',
  `texpayer_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '纳税人识别号',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_entity_id_strategy_config
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_entity_id_strategy_config`;
CREATE TABLE `plc_entity_id_strategy_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `approval_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人代号',
  `approval_id` bigint(20) NULL DEFAULT NULL COMMENT '审批人id',
  `approval_real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人姓名',
  `approval_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `common_state` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态：ENABLED,表示启用；DISABLED,表示停用;',
  `entity_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体编码',
  `entity_code_meaning` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体编码含义',
  `entity_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体类型：A,表示A；C,表示C,X,表示X',
  `formula_json` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略公式JSON',
  `formula_sql` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略公式sql',
  `lately_datetime` datetime(0) NULL DEFAULT NULL COMMENT '最近一次运行时间',
  `modify_operator_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编辑人代号',
  `modify_operator_id` bigint(20) NULL DEFAULT NULL COMMENT '编辑人id',
  `modify_operator_real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编辑人姓名',
  `priority_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优先级',
  `strategy_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_notes` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略注记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '实体ID策略表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_entity_id_strategy_config_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_entity_id_strategy_config_log`;
CREATE TABLE `plc_entity_id_strategy_config_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '申请ID',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `approval_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人代号',
  `approval_id` bigint(20) NULL DEFAULT NULL COMMENT '审批人id',
  `approval_real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人姓名',
  `approval_time` datetime(0) NULL DEFAULT NULL COMMENT '审批时间',
  `common_state` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态：ENABLED,表示启用；DISABLED,表示停用;',
  `entity_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体编码',
  `entity_code_meaning` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体编码含义',
  `entity_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体类型：A,表示A；C,表示C,X,表示X',
  `formula_json` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略公式JSON',
  `formula_sql` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略公式sql',
  `operate_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变更类型:CREATE,表示新增;UPDATE,表示修改',
  `priority_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优先级',
  `strategy_id` bigint(20) NULL DEFAULT NULL COMMENT '策略id',
  `strategy_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_notes` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略注记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '实体ID策略修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_flow_node
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_flow_node`;
CREATE TABLE `plc_flow_node`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `real_names` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人姓名',
  `role_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色id',
  `step` int(10) NULL DEFAULT NULL COMMENT '当前步数',
  `task_id` bigint(20) NULL DEFAULT NULL COMMENT '任务id',
  `user_ids` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批人id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK77eek03fe75m84q4rhcwldyga`(`task_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流节点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_flow_task
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_flow_task`;
CREATE TABLE `plc_flow_task`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型',
  `common_state` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `task_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_handle
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_handle`;
CREATE TABLE `plc_handle`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `rule_id` bigint(20) NULL DEFAULT NULL COMMENT '规则码ID',
  `created_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
  `created_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人姓名',
  `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人ID',
  `updated_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '修改人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_rule_id`(`rule_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 100 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '经办人表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_handle_remark
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_handle_remark`;
CREATE TABLE `plc_handle_remark`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `case_queue_id` bigint(20) NULL DEFAULT NULL COMMENT '队列Id',
  `created_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `modified_date` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '经办设置注记表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_light_channel
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_light_channel`;
CREATE TABLE `plc_light_channel`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `channel_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道类型：LIGHT_CHANNEL表示轻渠道',
  `channel_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING表示待审批；REJECT表示审批拒绝；PASS；审批通过',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `queue_apply_id` bigint(20) NULL DEFAULT NULL,
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `queue_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列名称',
  `relationship` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送对象：SELF表示本人；PARENT表示父母；SPOUSE表示配偶；CHILDREN表示子女；KINSMAN表示其他联系人；CLASSMATE表示同学；COLLEAGUE表示同事；FRIEND表示朋友；BROTHER表示兄弟姐妹；RELATIVES表示亲戚；OFFICE表示单位',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `reviewer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复合时间',
  `sms_template_id` bigint(20) NULL DEFAULT NULL COMMENT '短信模板id(plc_sms_template表Id)',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用标识:ENABLED表是开启；DISABLED表示停用',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '轻渠道实体表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_light_channel_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_light_channel_history`;
CREATE TABLE `plc_light_channel_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `channel_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道类型:LIGHT_CHANNEL表示轻渠道',
  `channel_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '渠道状态:PENDING表示待审批；REJECT表示审批拒绝；ON表示已生效；OFF表示已停用',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `queue_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列名称',
  `relationship` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送对象',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `reviewer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复合时间',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用标识:ENABLED表是开启；DISABLED表示停用',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '轻渠道实体历史表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_list_eliminate_strategy
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_list_eliminate_strategy`;
CREATE TABLE `plc_list_eliminate_strategy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `approval_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `approval_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人id',
  `approval_opinion` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除原因',
  `approval_real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `approval_time` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号（账户剔除专用）',
  `channel_json` varchar(3000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除渠道规则json',
  `customer_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `remark` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除原因',
  `strategy_state` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态:ENABLED,启用;DISABLED:停用',
  `strategy_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略类型：ACCOUNT，表示账户剔除；CUSTOMER，表示客户剔除',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '名单剔除策略表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_list_eliminate_strategy_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_list_eliminate_strategy_log`;
CREATE TABLE `plc_list_eliminate_strategy_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '申请ID',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `approval_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `approval_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人id',
  `approval_opinion` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除原因',
  `approval_real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `approval_time` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `channel_json` varchar(3000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除渠道规则json',
  `customer_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `operate_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变更类型:CREATE,表示新增;UPDATE,表示修改',
  `remark` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除原因',
  `strategy_id` bigint(20) NULL DEFAULT NULL COMMENT '策略id',
  `strategy_state` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态：PENDING,表示待审批；ALREADY_EFFECT,表示已生效;ALREADY_STOP,表示已停用;REJECT,表示审批拒绝',
  `strategy_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略类型：ACCOUNT，表示账户剔除；CUSTOMER，表示客户剔除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '名单剔除策略修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_loan_info
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_loan_info`;
CREATE TABLE `plc_loan_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `loan_no` varchar(350) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '借据号',
  `case_number` varchar(350) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `account_no` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '帐户号',
  `overdue_days` bigint(20) NULL DEFAULT NULL COMMENT '逾期天数',
  `batch_no` varchar(350) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `account_limit` decimal(26, 10) NULL DEFAULT NULL COMMENT '账户额度',
  `order_status` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单状态',
  `overdue_status` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '逾期状态',
  `crt_time` datetime(0) NULL DEFAULT NULL COMMENT '订单创建日期',
  `due_date` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '应还日期(逾期状态)',
  `account_type` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户类型',
  `order_type` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单类型',
  `order_principle` decimal(18, 6) NULL DEFAULT NULL COMMENT '订单本金(单位:分)',
  `last_repayment_time` datetime(0) NULL DEFAULT NULL COMMENT '最近一次缴款日',
  `fund_channel` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '资金渠道',
  `loan_card_bank` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '放款卡银行',
  `loan_card_no` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '放款卡银行卡号',
  `total_stage` bigint(20) NULL DEFAULT NULL COMMENT '订单总期数',
  `min_overdue_stage` bigint(20) NULL DEFAULT NULL COMMENT '入逾期数（最早逾期的期数）',
  `is_special_fund` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '是否特殊资方:Y、N',
  `order_amount` decimal(26, 10) NULL DEFAULT NULL COMMENT '订单金额',
  `over_date` datetime(0) NULL DEFAULT NULL COMMENT '出催时间',
  `collection_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '出催状态:入催、出催',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_case_number`(`case_number`) USING BTREE,
  INDEX `idx_loan_no`(`loan_no`) USING BTREE,
  INDEX `idx_batch_no`(`batch_no`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3242407 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '订单实体表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_loan_temp
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_loan_temp`;
CREATE TABLE `plc_loan_temp`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账号编号',
  `afterm6amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期180天以上金额',
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `contract_number` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授信合同号',
  `loan_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '贷款本金',
  `loan_date` date NULL DEFAULT NULL COMMENT '贷款日期',
  `loan_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '借据号',
  `loan_term` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '贷款期限',
  `m1amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期1-30天金额',
  `m2amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期31-60天金额',
  `m3amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期61-90天金额',
  `m4amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期91-120天金额',
  `m5amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期120-150天金额',
  `m6amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期150-180天金额',
  `min_overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期最低应还金额',
  `min_should_repay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '最低应还金额',
  `no_repay_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '未还本金',
  `overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期金额',
  `overdue_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期本金',
  `overdue_compound` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期复利',
  `overdue_date` date NULL DEFAULT NULL COMMENT '应还未还日期-用于计算逾期期数',
  `overdue_days` int(4) NULL DEFAULT NULL COMMENT '逾期天数',
  `overdue_fine` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期罚息',
  `overdue_interest` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期利息',
  `overdue_other_fee` decimal(20, 5) NULL DEFAULT NULL COMMENT '逾期其他费用',
  `overdue_stage` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当前逾期阶段',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户编号',
  `product_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品编号',
  `product_version` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品版本号',
  `reason_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER',
  `repaid_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '已还本金',
  `should_repay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '应还金额',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `total_periods` int(4) NULL DEFAULT NULL COMMENT '贷款总期数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '借据中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_message_send_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_message_send_record`;
CREATE TABLE `plc_message_send_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `case_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请号',
  `company_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司编码',
  `message_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '短信内容',
  `message_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送状态',
  `mobile_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `personal_contact_id` bigint(20) NULL DEFAULT NULL COMMENT '客户联系人ID',
  `personal_id` bigint(20) NULL DEFAULT NULL COMMENT '客户信息ID',
  `personal_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `relationship` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送对象',
  `send_category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送类型',
  `target_mobile_num` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送电话号码',
  `target_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送对象姓名',
  `tempelate_id` bigint(20) NULL DEFAULT NULL COMMENT '模版ID',
  `tempelate_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模版名称',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK8jh0nhe44vjoqbwv58wrx4oyl`(`case_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信发送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_month_allocated_rec
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_month_allocated_rec`;
CREATE TABLE `plc_month_allocated_rec`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_code` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码Code',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '经办ID',
  `handle_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `allocated_year` int(4) NULL DEFAULT NULL COMMENT '当前年',
  `allocated_month` int(11) NULL DEFAULT NULL COMMENT '当前月',
  `allocated_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '已分配金额',
  `allocated_number` int(11) NULL DEFAULT NULL COMMENT '已分配数量',
  `turn_property` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '案件属性：MAJOR主催；ASSIST 协催；',
  `created_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `updated_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_rule_code`(`rule_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '月度分案记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_org_out
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_org_out`;
CREATE TABLE `plc_org_out`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `operator_id` bigint(20) NULL DEFAULT NULL,
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `collection_area` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收区域',
  `contacts_area` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人地址',
  `contacts_email` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人邮箱',
  `contacts_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `contacts_phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人手机号',
  `contract_due_date` datetime(0) NULL DEFAULT NULL COMMENT '合同到期日期',
  `division_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分案代码',
  `division_status` smallint(2) NULL DEFAULT NULL COMMENT '分案状态 0:开启  1：关闭',
  `org_admin` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构管理员',
  `out_org_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外包机构名称',
  `out_org_type` int(11) NULL DEFAULT NULL COMMENT '外包机构类型1：外包催收 2：外包诉讼',
  `registration_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工商登记码',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `sign_time` datetime(0) NULL DEFAULT NULL COMMENT '签约日期',
  `status` smallint(2) NULL DEFAULT NULL COMMENT '状态0：启用 1：停用',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_real_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `update_user_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '外包机构表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal`;
CREATE TABLE `plc_personal`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户编号',
  `age` int(4) NULL DEFAULT NULL COMMENT '年龄',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `car_no` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '车牌号',
  `child_num` int(4) NULL DEFAULT NULL COMMENT '子女个数',
  `company_code` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '公司code',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `current_local_date` datetime(0) NULL DEFAULT NULL COMMENT '现居住迁入时间',
  `education` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '学历',
  `family_num` int(4) NULL DEFAULT NULL COMMENT '家庭人数',
  `house_type` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '房产情况',
  `id_card` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `id_card_address` varchar(800) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '户籍地址',
  `id_card_expiration_date` datetime(0) NULL DEFAULT NULL COMMENT '证件到期日期',
  `id_licence` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '发证机关',
  `id_type` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '证件类型',
  `license_no` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '驾照号码',
  `local_address` varchar(800) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '现住址',
  `local_home_power` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '居住房屋所有权',
  `local_phone` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '家庭座机',
  `marital` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '婚姻状况',
  `mobile_no` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '电话号码',
  `nationality` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '国家',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `personal_email` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `personal_name` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `risk_flag` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '风险客户标识',
  `risk_flag_operator_id` bigint(20) NULL DEFAULT NULL COMMENT '风险标识操作人ID',
  `risk_flag_operator_real_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '风险标识操作人姓名',
  `risk_flag_time` datetime(0) NULL DEFAULT NULL COMMENT '风险标识时间',
  `sex` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '性别',
  `company_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '单位名称',
  `company_phone` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '单位电话',
  `company_phone_area_code` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '单位电话区号',
  `company_type` varchar(60) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '单位类型',
  `delay_max_case_number` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归并延滞最大账户号',
  `delay_max_product_type` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归并延滞最大账户(产品)类型',
  `deposit_account_flag` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '储蓄户标记',
  `email_flag` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否有EMAIL',
  `english_name` varchar(60) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '英文名',
  `enrollment_time` datetime(0) NULL DEFAULT NULL COMMENT '入学时间',
  `first_date` datetime(0) NULL DEFAULT NULL COMMENT '往来年月',
  `graduate_school` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '毕业院校',
  `graduation_time` datetime(0) NULL DEFAULT NULL COMMENT '毕业时间',
  `history_max_overdue_stage` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '历史最高逾期阶段 ',
  `income` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '收入',
  `industry` varchar(60) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '行业',
  `language` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '语言',
  `lately_pay_amount` decimal(19, 2) NULL DEFAULT NULL COMMENT '最近一次还款金额',
  `lately_pay_date` date NULL DEFAULT NULL COMMENT '最近一次还款日期',
  `local_phone_area_code` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '家庭电话区号',
  `max_rank_tag` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '最高等级标签',
  `merge_accounts` int(4) NULL DEFAULT NULL COMMENT '归并账户数',
  `nation` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '民族',
  `net_interest_flag` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '纯息费标记',
  `occupation` varchar(60) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '职业等级',
  `personal_rank` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户等级',
  `personal_type` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户类型 个人｜企业',
  `total_accounts` int(4) NULL DEFAULT NULL COMMENT '总账户数',
  `up_months` int(4) NULL DEFAULT NULL COMMENT '往来月数',
  `wechat_no` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '微信号',
  `wechat_no_flag` varchar(5) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否有微信号',
  `delay_max_account_no` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归并延滞最高账户编号',
  `delay_max_account_type` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归并延滞最高账户类型',
  `email` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '邮箱 多个用｜分割',
  `ip_address` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'IP归属地',
  `mobile_no_address` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '手机号归属地',
  `online_status` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '在网状态',
  `phone` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '手机号 多个用｜分割',
  `register_phone` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '户籍电话',
  `register_phone_area_code` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '户籍电话区号',
  `wechat` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '微信号 多个用｜分隔',
  `history_max_overdue_period` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '归并历史最高逾期期数',
  `overdue_amount` decimal(20, 5) UNSIGNED NULL DEFAULT NULL COMMENT '客户归并逾期总金额',
  `overdue_period` int(4) NULL DEFAULT NULL COMMENT '客户归并延滞阶段(不带M)',
  `enterprise_id` bigint(20) NULL DEFAULT NULL COMMENT '企业信息ID',
  `case_money` decimal(20, 5) NULL DEFAULT NULL COMMENT '客户归并逾期总金额',
  `company_address_city` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '单位地址城市',
  `local_address_city` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '家庭地址城市',
  `register_address_city` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '户籍地址城市',
  `merge_gre_zero_accounts` int(4) NULL DEFAULT NULL COMMENT '归并余额大于零账户数',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKbipy3k7dibxmst03y9a0seg5`(`enterprise_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2366 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_address
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_address`;
CREATE TABLE `plc_personal_address`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `address_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址状态',
  `address_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址类型',
  `apply_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外访标识',
  `area_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地区',
  `city` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `company_code` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司code',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作单位',
  `cont_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '操作时间',
  `data_source` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据来源',
  `full_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '全地址',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `created_by` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `pause_letter` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '停催信函标记',
  `pause_letter_date` datetime(0) NULL DEFAULT NULL COMMENT '停催信函时间',
  `pause_letter_due_date` datetime(0) NULL DEFAULT NULL COMMENT '停催信函到期时间',
  `personal_id` bigint(20) NULL DEFAULT NULL COMMENT '客户信息id',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人编号或企业编号',
  `postcode` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮编',
  `province` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `relation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关系',
  `sync_flag` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催记同步标志',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '地址最后维护时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户地址信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_contact
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_contact`;
CREATE TABLE `plc_personal_contact`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sync_flag` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '催记同步标志',
  `cont_name` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `pause_phone` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '停催电话标记',
  `pause_phone_date` datetime(0) NULL DEFAULT NULL COMMENT '停催电话时间',
  `pause_phone_due_date` datetime(0) NULL DEFAULT NULL COMMENT '停催电话到期时间',
  `pause_sms` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '停催短信标记',
  `pause_sms_date` datetime(0) NULL DEFAULT NULL COMMENT '停催短信时间',
  `pause_sms_due_date` datetime(0) NULL DEFAULT NULL COMMENT '停催短信到期时间',
  `case_number` varchar(350) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `phone_type` varchar(25) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '联系人电话类型',
  `customer_name` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '客户姓名',
  `cont_value` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系信息值',
  `social_relation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '社会关系（亲属）',
  `contact_relation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '号码关系：本人、紧急联系人、一般联系人',
  `batch_no` varchar(350) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '批次号',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '号码新旧类型',
  `lately_contact_time` datetime(0) NULL DEFAULT NULL COMMENT '最近联系日期',
  `lately_answer_time` datetime(0) NULL DEFAULT NULL COMMENT '最近接通时间',
  `phone_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '最近电话码',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作人姓名',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_case_number`(`case_number`) USING BTREE,
  INDEX `idx_batch_no`(`batch_no`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_updated_at`(`updated_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4270794 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户联系人表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_contact_temp
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_contact_temp`;
CREATE TABLE `plc_personal_contact_temp`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `address_type` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址类型:家庭地址HOME;工作地址WORK;户籍地址REGIST 法人LEGAL 经营地MANAGE  送达函SEND',
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `city` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作单位',
  `company_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位电话',
  `cont_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '居住地址',
  `cont_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `cont_type` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人类型:本人SELF 父母 PARENT;配偶 SPOUSE;子女 CHILDREN;其他联系人 KINSMAN;同学 CLASSMATE;同事 COLLEAGUE;朋友 FRIEND',
  `fixed_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '固定电话',
  `full_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '全地址',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户编号',
  `phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人手机',
  `phone_rank` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人电话等级',
  `post` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职务',
  `postcode` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮编',
  `province` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '地址最后维护时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '联系人中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_tag
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_tag`;
CREATE TABLE `plc_personal_tag`  (
  `personal_id` bigint(20) NOT NULL COMMENT '客户信息id',
  `tag_id` bigint(20) NOT NULL COMMENT '主键ID',
  PRIMARY KEY (`personal_id`, `tag_id`) USING BTREE,
  INDEX `FKp29bscxewhx35akpjlv6mi2nb`(`tag_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户联系人标签' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_tag_adjust_apply
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_tag_adjust_apply`;
CREATE TABLE `plc_personal_tag_adjust_apply`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `add_tag_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新增标签ID集合',
  `add_tag_names` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新增标签名称集合',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `apply_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝',
  `del_tag_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '释放标签ID集合',
  `del_tag_names` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '释放标签名称集合',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `is_upload` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否批量上传：YES表示是；NO表示否',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '调整注记',
  `personal_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户ID',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `phone_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `reviewer_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户层标签调整表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_personal_temp
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_personal_temp`;
CREATE TABLE `plc_personal_temp`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `business_scope` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经营范围',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位名称',
  `company_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位电话',
  `company_phone_area_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位电话区号',
  `company_type` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位类型',
  `core_enterprise_adress` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业地址',
  `core_enterprise_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业名称',
  `core_enterprise_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核心企业编号',
  `credit_code` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '统一社会信用代码',
  `delay_max_account_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '归并延滞最高账户编号',
  `delay_max_account_type` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '归并延滞最高账户类型',
  `deposit_account_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '我行储蓄户标记',
  `education` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱 多个用｜分割',
  `email_flag` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否有email',
  `english_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '英文名',
  `enrollment_time` datetime(0) NULL DEFAULT NULL COMMENT '入学时间',
  `establishment_date` datetime(0) NULL DEFAULT NULL COMMENT '企业成立日期',
  `first_date` datetime(0) NULL DEFAULT NULL COMMENT '往来年月',
  `graduate_school` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '毕业院校',
  `graduation_time` datetime(0) NULL DEFAULT NULL COMMENT '毕业时间',
  `history_max_overdue_stage` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '归并历史最高逾期阶段 ',
  `house_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '住房情况',
  `id_card` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `id_card_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证归属地',
  `id_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件类型 身份证ID_CARD 企业统一码CREDIT_CODE',
  `income` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收入',
  `industry` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业',
  `ip_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP归属地',
  `language` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语言',
  `lately_pay_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '最近一次还款金额',
  `lately_pay_date` date NULL DEFAULT NULL COMMENT '最近一次还款日期',
  `legal_card_number` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人银行卡号',
  `legal_id_card` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人身份证',
  `legal_mobile_no` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人手机号',
  `legal_name` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人姓名',
  `legal_sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法人性别',
  `license_start_time` datetime(0) NULL DEFAULT NULL COMMENT '执照起始时间',
  `local_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家庭电话',
  `local_phone_area_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家庭电话区号',
  `marital` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '婚姻状况',
  `merge_accounts` int(4) NULL DEFAULT NULL COMMENT '归并账户数',
  `mobile_no_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号归属地',
  `nation` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '民族',
  `nationality` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '国籍',
  `net_interest_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '纯息费标记',
  `occupation` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职业等级',
  `online_status` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '在网状态',
  `org_code` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组织机构代码',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人姓名或企业名称',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人编号或企业编号',
  `personal_rank` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户等级',
  `personal_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户类型 个人｜企业',
  `phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号 多个用｜分割',
  `public_bank_card_number` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '对公户银行卡号',
  `public_bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '对公户开户行名称',
  `register_phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '户籍电话',
  `register_phone_area_code` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '户籍电话区号',
  `registered_capital` decimal(20, 5) NULL DEFAULT NULL COMMENT '注册资本',
  `registration_time` datetime(0) NULL DEFAULT NULL COMMENT '工商注册时间',
  `risk_flag` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '风险状态字',
  `sex` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别',
  `texpayer_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '纳税人识别号',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `total_accounts` int(4) NULL DEFAULT NULL COMMENT '总账户数',
  `up_months` int(4) NULL DEFAULT NULL COMMENT '往来月数',
  `user_id` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户编号',
  `wechat` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信号 多个用｜分隔',
  `wechat_no_flag` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否有微信号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客户中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_phone_code
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_phone_code`;
CREATE TABLE `plc_phone_code`  (
  `id` bigint(20) NOT NULL COMMENT '主键ID',
  `telephone_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话码',
  `phone_code_paraphrase` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话码释义',
  `action_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行动码',
  `action_code_paraphrase` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行动码释义',
  `is_can_contact_person` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否联系到人  YES/NO',
  `is_can_contact_self` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否联系到本人 YES/NO',
  `priority` tinyint(3) NULL DEFAULT NULL COMMENT '优先级',
  `enabled_status` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用状态    ENABLED/DISABLED',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人iD',
  `operator_real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人名称',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电话码信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_push_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_push_record`;
CREATE TABLE `plc_push_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_no` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `batch_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次类型 推送完成PUSH_FINISH 读取完成READ_FINISH',
  `batch_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次类型 日间DAY 日批NIGHT',
  `created_time` datetime(0) NULL DEFAULT NULL COMMENT '生成时间',
  `modified_time` datetime(0) NULL DEFAULT NULL COMMENT '编辑时间',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '推送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue`;
CREATE TABLE `plc_queue`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `balance_dimension` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配平维度：CURRENT表示当前应还金额；SURPLUS表示总剩余金额',
  `balance_way` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配平方式：AMOUNT表示优先配平金额，兼顾户数；NUMBER表示优先配平户数，兼顾金额',
  `change_hand_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '转手标识:FORCE表示强制转手；FIRST表示优先转手；OFF表示不设置转手；PRIOR表示分给前手',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `distribution_mode` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分配模式：NEW_AVERAGE表示本次分配平均；MONTH_AVERAGE表示月度累计均分；FIXED_RATIO表示固值+比例',
  `division_strategy_id` bigint(20) NULL DEFAULT NULL COMMENT '分案日期策略',
  `empty_the_date` datetime(0) NULL DEFAULT NULL,
  `expire_date` datetime(0) NULL DEFAULT NULL COMMENT '到期日期',
  `expire_day` int(4) NULL DEFAULT NULL COMMENT '锁定日',
  `expire_month` int(4) NULL DEFAULT NULL COMMENT '锁定月',
  `lock_end_date` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '锁定到期日期:OFF表示不锁定；NEXT表示锁定至下一个还款日；MONTH表示锁定至第X个自然月；DAY表示锁定至第X个自然日；SOME表示锁定至某个日期；MONTH_DAY表示锁定至第X月第X号',
  `queue_apply_id` bigint(20) NULL DEFAULT NULL,
  `queue_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列类型: SELF表示自催；OUTER表示外包；ROBOT表示机器人；LAWSUIT表示法诉',
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `queue_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列名称',
  `queue_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码描述',
  `queue_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING表示待审批；REJECT表示审批拒绝；PASS；审批通过',
  `review_msg` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批信息',
  `reviewer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `state` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '非延滞账户是否参与配平:YES表示是；NO表示否',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用标识:ENABLED表是开启；DISABLED表示停用',
  `strategy_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '对列表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue_allocated_rec
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue_allocated_rec`;
CREATE TABLE `plc_queue_allocated_rec`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '经办Id',
  `agent_number` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '经办代码',
  `allocated_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '已分配金额',
  `allocated_month` int(11) NULL DEFAULT NULL COMMENT '当前月',
  `allocated_number` int(11) NULL DEFAULT NULL COMMENT '已分配数量',
  `create_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `current_year` int(11) NULL DEFAULT NULL COMMENT '当前年',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `allocated_year` int(4) NULL DEFAULT NULL COMMENT '当前年',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 256 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '分案记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue_history`;
CREATE TABLE `plc_queue_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `balance_dimension` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配平维度：CURRENT表示当前应还金额；SURPLUS表示总剩余金额',
  `balance_way` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配平方式：AMOUNT表示优先配平金额，兼顾户数；NUMBER表示优先配平户数，兼顾金额',
  `change_hand_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '转手标识:FORCE表示强制转手；FIRST表示优先转手；OFF表示不设置转手；PRIOR表示分给前手',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `distribution_mode` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分配模式：NEW_AVERAGE表示本次分配平均；MONTH_AVERAGE表示月度累计均分；FIXED_RATIO表示固值+比例',
  `division_strategy_id` bigint(20) NULL DEFAULT NULL COMMENT '分案日期策略',
  `expire_date` datetime(0) NULL DEFAULT NULL COMMENT '到期日期',
  `expire_day` int(4) NULL DEFAULT NULL COMMENT '锁定日',
  `expire_month` int(4) NULL DEFAULT NULL COMMENT '锁定月',
  `lock_end_date` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '锁定到期日期:OFF表示不锁定；NEXT表示锁定至下一个还款日；MONTH表示锁定至第X个自然月；DAY表示锁定至第X个自然日；SOME表示锁定至某个日期；MONTH_DAY表示锁定至第X月第X号',
  `queue_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列类型:SELF表示自催；OUTER表示外包；ROBOT表示机器人；LAWSUIT表示法诉',
  `queue_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列代码',
  `queue_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列名称',
  `queue_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列注记',
  `queue_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING表示待审批；REJECT表示审批拒绝；PASS；审批通过',
  `review_msg` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批信息',
  `reviewer` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复合时间',
  `state` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '非延滞账户是否参与配平:YES表示是；NO表示否',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用标识:ENABLED表是开启；DISABLED表示停用',
  `strategy_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '队列修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue_log`;
CREATE TABLE `plc_queue_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_count` int(18) NULL DEFAULT NULL COMMENT '总案件数',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `is_distribute` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列是否分配：YES表示是；NO表示否',
  `queue_id` bigint(20) NULL DEFAULT NULL COMMENT '队列ID',
  `reject_count` int(18) NULL DEFAULT NULL COMMENT '剔除案件数',
  `run_case_count` int(18) NULL DEFAULT NULL COMMENT '运行分配案件数',
  `run_time` datetime(0) NULL DEFAULT NULL COMMENT '队列更新时间',
  `surpluse_case_count` int(18) NULL DEFAULT NULL COMMENT '剩余案件数',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '队列运行日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue_modify_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue_modify_log`;
CREATE TABLE `plc_queue_modify_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_id` bigint(20) NULL DEFAULT NULL,
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人',
  `operation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型:ADD表示新增；UPDATE表示修改',
  `rule_id` bigint(20) NULL DEFAULT NULL COMMENT '规则码ID',
  `history_id` bigint(20) NULL DEFAULT NULL COMMENT '修改ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKq75dg7rlrwgcdpvidvrcveyt`(`history_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '规则码修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_queue_sign_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_queue_sign_history`;
CREATE TABLE `plc_queue_sign_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `queue_id` bigint(20) NULL DEFAULT NULL COMMENT '队列ID',
  `sign_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '队列标记内容',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '队列标记历史表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_record_detail_search
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_record_detail_search`;
CREATE TABLE `plc_record_detail_search`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `batch_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案批次号',
  `case_money` decimal(20, 5) NULL DEFAULT NULL COMMENT '应还金额',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `effective_date` datetime(0) NULL DEFAULT NULL COMMENT '生效日期',
  `eliminate_channel` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除渠道',
  `eliminate_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除类型',
  `entity_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体号',
  `expiration_date` datetime(0) NULL DEFAULT NULL COMMENT '失效日期',
  `id_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `id_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件类型',
  `mobile_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `month` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案月',
  `overdue_amount` decimal(20, 5) NULL DEFAULT NULL COMMENT '应还金额',
  `overdue_period` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '逾期期数',
  `overdue_product_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品类型枚举',
  `pay_date` datetime(0) NULL DEFAULT NULL COMMENT '还款日',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `principal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委托方',
  `strategy_eliminate_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略剔除类型',
  `strategy_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略代码',
  `strategy_record_search_id` bigint(20) NULL DEFAULT NULL COMMENT '主键ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKdlriw1nqb5jb5tq3kgqw50jdf`(`strategy_record_search_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '剔除日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_red_alert
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_red_alert`;
CREATE TABLE `plc_red_alert`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `cont_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系信息值(电话号码)',
  `unit_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位名称',
  `agility_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '敏感类型',
  `from_source` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据来源',
  `cperator_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
  `created_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人ID',
  `updated_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `delete_status` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '删除状态  0：未删除；1：已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '红警名单信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_regional_config
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_regional_config`;
CREATE TABLE `plc_regional_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `area_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '大区code',
  `area_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '大区名称',
  `city_name` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地区名称',
  `update_id` bigint(32) NULL DEFAULT NULL COMMENT '修改人id',
  `update_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '地区配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_reminder_message
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_reminder_message`;
CREATE TABLE `plc_reminder_message`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件id',
  `case_info_record_id` bigint(20) NULL DEFAULT NULL COMMENT '案件任务id',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '借据号',
  `content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
  `legal_record_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '法务跟进记录id',
  `mode` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息模式',
  `remind_date` datetime(0) NULL DEFAULT NULL COMMENT '提醒时间',
  `state` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息类型',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户账号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息提醒表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_resource
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_resource`;
CREATE TABLE `plc_resource`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资源名称',
  `url` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `parent` bigint(20) NULL DEFAULT NULL COMMENT '父功能ID',
  `reso_sort` int(10) NULL DEFAULT NULL COMMENT '排序',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备用字段',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '系统创建时间',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '系统创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '系统修改时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2515 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资源表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_role
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_role`;
CREATE TABLE `plc_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `update_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人姓名',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `update_user_id` bigint(20) NULL DEFAULT NULL COMMENT '更新人ID',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名称',
  `role_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色状态',
  `operator_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '系统记录时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '系统修改时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_role_resource
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_role_resource`;
CREATE TABLE `plc_role_resource`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `reso_id` bigint(20) NOT NULL COMMENT '资源ID',
  PRIMARY KEY (`role_id`, `reso_id`) USING BTREE,
  INDEX `FKpi48w5545vj0b8ovhswe1tpy5`(`reso_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色资源中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_rule_code
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_rule_code`;
CREATE TABLE `plc_rule_code`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_code` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规则编码',
  `rule_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规则编码名称',
  `distribution_mode` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '资源填充方式',
  `lock_end_date` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '留案日期类型',
  `rule_category` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '催收方式: SELF表示电催；',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规则码状态：ENABLED 启用   DISABLED 禁用',
  `expire_date` datetime(0) NULL DEFAULT NULL COMMENT '到期日期',
  `expire_day` int(4) NULL DEFAULT NULL COMMENT '锁定日',
  `expire_month` int(4) NULL DEFAULT NULL COMMENT '锁定月',
  `empty_the_date` date NULL DEFAULT NULL COMMENT '催收资源清空日期',
  `rule_remark` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规则码注记',
  `created_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
  `created_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人姓名',
  `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人ID',
  `updated_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '修改人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 56 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '规则码信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_rule_eliminate_strategy
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_rule_eliminate_strategy`;
CREATE TABLE `plc_rule_eliminate_strategy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人id',
  `apply_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人',
  `apply_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `apply_time` datetime(0) NULL DEFAULT NULL COMMENT '复合时间',
  `channel_json` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除渠道规则',
  `formula` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收队列公式',
  `formula_json` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收队列公式JSON',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态',
  `strategy_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_no` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略代码',
  `strategy_priority` int(4) NULL DEFAULT NULL COMMENT '策略优先级',
  `update_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人id',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '规则剔除策略表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_rule_eliminate_strategy_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_rule_eliminate_strategy_log`;
CREATE TABLE `plc_rule_eliminate_strategy_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `apply_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `change_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变更类型',
  `channel_json` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除渠道规则',
  `formula` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收队列公式',
  `formula_json` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收队列公式JSON',
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '规则策略id',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注记',
  `state` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略状态',
  `strategy_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_no` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略代码',
  `strategy_priority` int(4) NULL DEFAULT NULL COMMENT '策略优先级',
  `update_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人id',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '规则剔除策略记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_rule_history
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_rule_history`;
CREATE TABLE `plc_rule_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码',
  `rule_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码名称',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '启用标识:ENABLED表是开启；DISABLED表示停用',
  `rule_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '催收类型:TEL表示电催；OUTER表示委外；',
  `distribution_mode` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资源填充方式：NUMBER_AVERAGE表示户数均分；NUMBER_WATER表示户数注水；',
  `expire_date` datetime(0) NULL DEFAULT NULL COMMENT '到期日期',
  `expire_day` int(4) NULL DEFAULT NULL COMMENT '锁定日',
  `expire_month` int(4) NULL DEFAULT NULL COMMENT '锁定月',
  `lock_end_date` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '留案到期日期:',
  `rule_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则码描述',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 87 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '规则码操作历史' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_rule_modify_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_rule_modify_log`;
CREATE TABLE `plc_rule_modify_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `operation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '操作类型:add表示新增；update表示修改',
  `rule_id` bigint(20) NULL DEFAULT NULL COMMENT '规则码id',
  `history_id` bigint(20) NULL DEFAULT NULL COMMENT '修改历史id',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_rule_id`(`rule_id`) USING BTREE COMMENT '规则码id索引'
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '规修改日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_sequence
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_sequence`;
CREATE TABLE `plc_sequence`  (
  `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '序列名称',
  `current_value` bigint(20) NOT NULL DEFAULT 0 COMMENT '当前值',
  `increment` int(11) NOT NULL DEFAULT 1 COMMENT '步进值',
  `max_value` bigint(20) NULL DEFAULT NULL COMMENT '最大值',
  `initial_value` bigint(20) NULL DEFAULT NULL COMMENT '初始值',
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '序列表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_sms_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_sms_record`;
CREATE TABLE `plc_sms_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `account_num` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `customer_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `customer_relationship` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '与客户关系',
  `error_content` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办账号',
  `hand_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办账号',
  `id_card` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `queue_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属队列',
  `sms_content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '短信内容',
  `sms_status` int(2) NULL DEFAULT NULL COMMENT '发送状态',
  `template_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信发送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_sms_template
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_sms_template`;
CREATE TABLE `plc_sms_template`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `archive` smallint(2) NULL DEFAULT NULL COMMENT '模板状态',
  `message_variable_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '短信变量类型',
  `overdue_stage` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '逾期阶段',
  `template_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板代码',
  `template_content` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板内容',
  `template_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信模板表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_state_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_state_record`;
CREATE TABLE `plc_state_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `line_state` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '签入状态（LoggedIn-签入 LoggedOut-签出）',
  `ready_state` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '就绪状态（Ready-就绪 NotReady-未就绪）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '经办人状态表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_strategy_record_search
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_strategy_record_search`;
CREATE TABLE `plc_strategy_record_search`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `batch_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '每次运行的批次号',
  `case_amount` int(20) NULL DEFAULT NULL COMMENT '案件数量',
  `eliminate_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剔除类型',
  `execute_time` datetime(0) NULL DEFAULT NULL COMMENT '运行时间',
  `strategy_id` bigint(20) NULL DEFAULT NULL COMMENT '策略Id',
  `strategy_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '运行状态',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '策略运行日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_sys_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_sys_log`;
CREATE TABLE `plc_sys_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人id',
  `user_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人登录名',
  `real_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方式',
  `params` json NULL COMMENT '传入参数',
  `ip` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ip地址',
  `time` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作意见',
  `createTime` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7343 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统操作日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_system_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_system_log`;
CREATE TABLE `plc_system_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `client_ip` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户端IP',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `exe_method` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行方法',
  `exe_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求执行时间',
  `exe_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型',
  `field` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备用字段',
  `operate_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 599 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_system_param
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_system_param`;
CREATE TABLE `plc_system_param`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `update_user_id` bigint(20) NULL DEFAULT NULL COMMENT '更新人Id',
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司CODE',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数说明',
  `param_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数Code',
  `param_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数名称',
  `param_sign` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数是否可修改',
  `param_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数状态',
  `param_value` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数值',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统参数表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_tag_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_tag_log`;
CREATE TABLE `plc_tag_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请经办代号',
  `agent_id` bigint(20) NOT NULL COMMENT '申请经办ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请经办姓名',
  `case_id` bigint(20) NULL DEFAULT NULL COMMENT '案件ID',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `current_at` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次AT',
  `current_ct` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次CT',
  `current_max_at` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次maxAT',
  `current_max_ct` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次maxCT',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `last_at` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前一次AT',
  `last_ct` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前一次CT',
  `last_max_at` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前一次maxAT',
  `last_max_ct` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前一次maxCT',
  `personal_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `phone_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `tag_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签类型：AT表示at；CT表示ct',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '标签日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_tag_report
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_tag_report`;
CREATE TABLE `plc_tag_report`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `batch_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案批次号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签代码',
  `date` date NULL DEFAULT NULL COMMENT '日期',
  `description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签描述',
  `effect_date` date NULL DEFAULT NULL COMMENT '生效时间',
  `entity_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实体号',
  `id_card` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `id_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件类型',
  `invalid_date` date NULL DEFAULT NULL COMMENT '失效时间',
  `month` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '委案月',
  `operate_time` date NULL DEFAULT NULL COMMENT '变更时间',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `tag_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签类型',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '标签报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_task_box
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_task_box`;
CREATE TABLE `plc_task_box`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '新增时间',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `operator_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人代号',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人Id',
  `operator_real_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务描述',
  `end_time` datetime(0) NULL DEFAULT NULL COMMENT '结束时间',
  `log_file_id` bigint(20) NULL DEFAULT NULL COMMENT '日志文件ID',
  `log_file_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日志文件路径',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '开始时间',
  `task_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务状态',
  `task_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务盒子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_task_log
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_task_log`;
CREATE TABLE `plc_task_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_count` int(18) NULL DEFAULT NULL COMMENT '总案件数',
  `task_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '任务类型',
  `task_status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '任务状态',
  `handle_count` bigint(20) NULL DEFAULT NULL COMMENT '催收资源数量',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 176 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '规则码分案任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_type_tag
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_type_tag`;
CREATE TABLE `plc_type_tag`  (
  `type_id` bigint(20) NOT NULL COMMENT '类型ID',
  `tag_id` bigint(20) NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`type_id`, `tag_id`) USING BTREE,
  INDEX `FKl3o9med6x4grb530kt068id1t`(`tag_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '类型新增的标签中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_type_tag_del
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_type_tag_del`;
CREATE TABLE `plc_type_tag_del`  (
  `type_id` bigint(20) NOT NULL COMMENT '类型ID',
  `tag_id` bigint(20) NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`type_id`, `tag_id`) USING BTREE,
  INDEX `FK6qdgfc0058xge1tufms3d6bxy`(`tag_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '类型释放的标签中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_upload_local_file
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_upload_local_file`;
CREATE TABLE `plc_upload_local_file`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `extension_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '扩展名',
  `file_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '文件名称',
  `original_name` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '原始文件名',
  `url` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '访问地址 相对地址',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '上传文件表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_user
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_user`;
CREATE TABLE `plc_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `user_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名(登录账号)',
  `employee_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '员工工号',
  `case_switch` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分案开关',
  `proportion` decimal(19, 2) NULL DEFAULT NULL COMMENT '分案系数',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户电话',
  `user_email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `user_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户状态',
  `is_admin` smallint(2) NULL DEFAULT NULL COMMENT '是否管理员',
  `dept_id` bigint(20) NULL DEFAULT NULL COMMENT 'department表主键ID',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人员ID',
  `operator_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人员姓名',
  `entry_time` datetime(0) NULL DEFAULT NULL COMMENT '入职时间',
  `user_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员类型',
  `job_market` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职场',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKmf82od1cs7u7drq5eua8ukyrw`(`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_user_agent_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_user_agent_record`;
CREATE TABLE `plc_user_agent_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `employee_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电工工号',
  `dept_id` bigint(20) NOT NULL COMMENT '所属机构ID',
  `agent_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '员工坐席号',
  `agent_ext` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '员工分机号',
  `tel_service` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '话务商',
  `delete_status` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '删除状态  0：未删除；1：已删除',
  `cperator_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
  `created_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建人姓名',
  `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人ID',
  `updated_real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '修改人姓名',
  `created_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 50 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '员工坐席表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_user_role
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_user_role`;
CREATE TABLE `plc_user_role`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE,
  INDEX `FKa68196081fvovjhkek5m97n3y`(`role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色中间表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_user_tag
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_user_tag`;
CREATE TABLE `plc_user_tag`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `code` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '代码编号',
  `description` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '描述',
  `expiration_date` datetime(0) NULL DEFAULT NULL COMMENT '过期日期',
  `expiration_month` int(5) NULL DEFAULT NULL COMMENT '过期自然月',
  `expire_type` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '过期日类型：FOREVER表示永久；MONTH表示自然月；DATE表示日期',
  `is_maintain` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否可维护：YES表示是；NO表示否',
  `is_system` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '是否是系统标签：YES表示是；NO表示否',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `priority` int(3) NULL DEFAULT NULL COMMENT '优先级',
  `property` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '标签性质：YES表示是；NO表示否',
  `reviewer_code` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `system_group` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '所属组别：SYSTEM表示系统组；MANUAL表示手工组',
  `tag_level` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '所属层级：AT表示at；CT表示ct',
  `tag_status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '标签状态:ENABLE,启用;DISABLE:停用',
  `apply_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝',
  `note` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标签注记',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 397 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_user_tag_apply
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_user_tag_apply`;
CREATE TABLE `plc_user_tag_apply`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `agent_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人代码',
  `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '维护经办人ID',
  `agent_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维护经办人姓名',
  `apply_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批状态：PENDING表示待审批；PASS表示审批通过；REJECT表示审批拒绝',
  `apply_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请类型：ADD表示新增；MODIFY表示修改',
  `code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '代码编号',
  `description` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `expiration_date` datetime(0) NULL DEFAULT NULL COMMENT '过期日期',
  `expiration_month` int(5) NULL DEFAULT NULL COMMENT '过期自然月',
  `expire_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '过期日类型：FOREVER表示永久；MONTH表示自然月；DATE表示日期',
  `is_maintain` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否可维护：YES表示是；NO表示否',
  `maintain_date` datetime(0) NULL DEFAULT NULL COMMENT '维护时间',
  `note` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标记注记',
  `priority` int(3) NULL DEFAULT NULL COMMENT '优先级',
  `property` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签性质：YES表示是；NO表示否',
  `reviewer_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人代号',
  `reviewer_date` datetime(0) NULL DEFAULT NULL COMMENT '复核时间',
  `reviewer_id` bigint(20) NULL DEFAULT NULL COMMENT '复核人ID',
  `reviewer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '复核人姓名',
  `system_group` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属组别：SYSTEM表示系统组；MANUAL表示手工组',
  `tag_id` bigint(20) NOT NULL COMMENT '客户标签ID',
  `tag_level` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属层级：AT表示at；CT表示ct',
  `tag_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签状态：ENABLED表示启用；DISABLED表示停用',
  `time_created` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `time_modified` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '标签申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for plc_wechat_record
-- ----------------------------
-- DROP TABLE IF EXISTS `plc_wechat_record`;
CREATE TABLE `plc_wechat_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经办代号',
  `case_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户号',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送内容',
  `create_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人姓名',
  `created_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `id_card` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证件号码',
  `mobile_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `modified_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  `personal_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户姓名',
  `personal_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户号',
  `queue_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属队列',
  `relation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人类型',
  `send_result` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送状态',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  `update_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人姓名',
  `wechat_account` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信发送记录表' ROW_FORMAT = Dynamic;

