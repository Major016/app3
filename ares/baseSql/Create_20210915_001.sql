-- 系统登录日志表  韩军令 2021-08-05
CREATE TABLE `plc_system_login_log` (
                                        `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                        `client_ip` varchar(100) DEFAULT NULL COMMENT '客户端IP',
                                        `login_status` varchar(20) DEFAULT NULL COMMENT '登录状态 0成功，1失败',
                                        `failure_reason` varchar(20) DEFAULT NULL COMMENT '失败原因（帐号不存在/帐号或密码错误)',
                                        `field` varchar(200) DEFAULT NULL COMMENT '备用字段',
                                        `operator` varchar(100) DEFAULT NULL COMMENT '操作人',
                                        `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
                                        `remark` varchar(500) DEFAULT NULL COMMENT '描述',
                                        `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                        `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=285 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统登录日志表';

CREATE TABLE `plc_user_password_log` (
                                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                         `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
                                         `last_update_time` datetime DEFAULT NULL COMMENT '最近修改时间',
                                         `old_password` varchar(100) DEFAULT NULL COMMENT '旧密码',
                                         `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                         `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                         PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=178 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用户密码修改记录表';



CREATE TABLE `plc_user_scheduling` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                       `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
                                       `scheduling_date` date DEFAULT NULL COMMENT '排班日期',
                                       `part_scheduling` varchar(4)  DEFAULT NULL COMMENT '是否参与分案',
                                       `scheduling` varchar(50)  DEFAULT NULL COMMENT '排班',
                                       `scheduling_rest` varchar(50)  DEFAULT NULL COMMENT '排休',
                                       `annual_leave` varchar(50)  DEFAULT NULL COMMENT '年假',
                                       `compassionate_leave` varchar(50)  DEFAULT NULL COMMENT '事假',
                                       `sick_leave` varchar(50)  DEFAULT NULL COMMENT '病假',
                                       `scheduling_other` varchar(50) DEFAULT NULL COMMENT '其他',
                                       `remake` varchar(350)  DEFAULT NULL COMMENT '备注',
                                       `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       KEY `idx_user_id` (`user_id`) USING BTREE,
                                       KEY `idx_created_at` (`created_at`) USING BTREE,
                                       KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='人员排班表';

CREATE TABLE `plc_day_job_log` (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                   `begin_time` datetime DEFAULT NULL COMMENT '开始时间',
                                   `end_time` datetime DEFAULT NULL COMMENT '结束时间',
                                   `run_duration` varchar(100) DEFAULT NULL COMMENT 'job运行耗时',
                                   `job_name` varchar(200) DEFAULT NULL COMMENT '处理环节',
                                   `batch_no` varchar(350) DEFAULT NULL COMMENT '批次号',
                                   `run_job_status` varchar(200) DEFAULT NULL COMMENT '任务处理状态',
                                   `run_job_log` varchar(500) DEFAULT NULL COMMENT '处理日志',
                                   `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=178 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='日批运行日志表';


-- 批处理手动 韩军令 2021-8-19
CREATE TABLE `plc_batch_job_status_log` (
                                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                            `batch_no` varchar(50) DEFAULT NULL COMMENT '批次号',
                                            `complete_count` bigint(20) DEFAULT NULL COMMENT '完成数量',
                                            `day` datetime DEFAULT NULL COMMENT '完成时间',
                                            `job_type` varchar(64) DEFAULT NULL COMMENT 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB',
                                            `status` varchar(50) DEFAULT NULL COMMENT '同步状态',
                                            `repetition_run_count` varchar(50) DEFAULT NULL COMMENT '重跑次数',
                                            `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                            `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                            PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='批处理工作状态重跑记录表';


CREATE TABLE `plc_manual_day_job_log` (
                                          `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                          `operator_real_name` varchar(255) CHARACTER SET utf8 DEFAULT NULL COMMENT '操作人姓名',
                                          `operator_time` datetime DEFAULT NULL COMMENT '操作时间',
                                          `operator_type` varchar(100) DEFAULT NULL COMMENT '操作类型',
                                          `job_status` varchar(10) DEFAULT NULL COMMENT '任务处理状态',
                                          `job_log` varchar(200) DEFAULT NULL COMMENT '任务处理日志',
                                          `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                          PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=178 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='日批手动处理操作日志';





-- 委外公司
CREATE TABLE `plc_out_source_company`  (
                                           `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                           `company_name` varchar(100)  NOT NULL COMMENT '公司名字',
                                           `company_code` varchar(64)  NOT NULL COMMENT '公司代码',
                                           `company_status` varchar(50)  NOT NULL COMMENT '公司状态 ENABLED启用   DISABLED 禁用',
                                           `contact_name` varchar(120)  NOT NULL COMMENT '联系人姓名',
                                           `contact_phone` varchar(120)  NOT NULL COMMENT '联系人电话',
                                           `contact_email` varchar(120)  NOT NULL COMMENT '联系邮箱',
                                           `start_work` datetime NULL DEFAULT NULL COMMENT '开始作业时间',
                                           `hand_level` varchar(100)  NULL DEFAULT NULL COMMENT '适用手别',
                                           `remark` varchar(255)  NULL DEFAULT NULL COMMENT '备注',
                                           `collection_area_id` bigint(20) NULL DEFAULT NULL COMMENT '催收区域',
                                           `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '组织机构ID',
                                           `dept_name` varchar(100)  NULL DEFAULT NULL COMMENT '组织机构名称',
                                           `contract_date` date NULL DEFAULT NULL COMMENT '签约日期',
                                           `contract_due_date` date NULL DEFAULT NULL COMMENT '合同到期日期',
                                           `sftp_host` varchar(100)  NOT NULL COMMENT 'Sftp地址',
                                           `sftp_port` varchar(100)  NOT NULL COMMENT 'Sftp端口',
                                           `sftp_account` varchar(100)  NOT NULL COMMENT 'Sftp账号',
                                           `sftp_path` varchar(100)  NOT NULL COMMENT 'Sftp路径',
                                           `sftp_password` varchar(100)  NOT NULL COMMENT 'Sftp密码',
                                           `daily_switch` varchar(64)  NULL DEFAULT NULL COMMENT '日更开关：ENABLED启用  DISABLED 禁用',
                                           `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
                                           `created_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
                                           `created_real_name` varchar(150) NULL DEFAULT NULL COMMENT '创建人姓名',
                                           `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                           `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '修改人ID',
                                           `updated_real_name` varchar(32)  NULL DEFAULT NULL COMMENT '修改人姓名',
                                           `archive` tinyint(2) NULL DEFAULT 0 COMMENT '删除标记 默认0：未删除  1.删除',
                                           `case_file` varchar(2000)  NOT NULL COMMENT '案件字段',
                                           `order_file` varchar(2000)  NOT NULL COMMENT '订单字段',
                                           PRIMARY KEY (`id`) USING BTREE,
                                           UNIQUE INDEX `uk_company_code`(`company_code`) USING BTREE,
                                           INDEX `idx_hand_level`(`hand_level`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '委外公司表' ROW_FORMAT = Compact;

-- 委外批次列表
CREATE TABLE `plc_out_source_batch_record`  (
                                                `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
                                                `batch_no` varchar(100)  NOT NULL COMMENT '委外批次号',
                                                `apply_no` varchar(50)  NOT NULL COMMENT '申请号',
                                                `company_id` bigint(20) NOT NULL COMMENT '委外公司ID',
                                                `company_name` varchar(150)  NOT NULL COMMENT '委外公司名称',
                                                `company_code` varchar(150)  NOT NULL COMMENT '委外公司code',
                                                `status` varchar(64)  NOT NULL COMMENT '批次状态 ',
                                                `hand_level` varchar(64)  NOT NULL COMMENT '批次手别',
                                                `case_amount` int(20) NOT NULL COMMENT '案件数量',
                                                `total_overdue_amount` decimal(18, 6) NOT NULL COMMENT '逾期总金额',
                                                `total_unpaid_amount` decimal(18, 6) NOT NULL COMMENT '欠款总金额',
                                                `entrust_start_date` date NULL DEFAULT NULL COMMENT '委外开始时间',
                                                `entrust_end_date` date NULL DEFAULT NULL COMMENT '委外到期时间',
                                                `manual_flag` varchar(255)  NOT NULL COMMENT '人工标识',
                                                `approval_at` date NULL DEFAULT NULL COMMENT '审批时间',
                                                `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                `created_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
                                                `created_real_name` varchar(150)  NULL DEFAULT NULL COMMENT '创建人姓名',
                                                `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '更新人ID',
                                                `updated_real_name` varchar(150)  NULL DEFAULT NULL COMMENT '更新人姓名',
                                                PRIMARY KEY (`id`) USING BTREE,
                                                INDEX `idx_batch_no`(`batch_no`) USING BTREE COMMENT '委外批次号',
                                                INDEX `idx_apply_no`(`apply_no`) USING BTREE COMMENT '申请号'
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '委外批次列表' ROW_FORMAT = Dynamic;

-- 委外批次列表- 临时
CREATE TABLE `plc_out_source_batch_record_temp`  (
                                                     `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
                                                     `batch_no` varchar(100)  NOT NULL COMMENT '委外批次号',
                                                     `apply_no` varchar(50)  NOT NULL COMMENT '申请号',
                                                     `company_id` bigint(20) NOT NULL COMMENT '委外公司ID',
                                                     `company_name` varchar(150)  NOT NULL COMMENT '委外公司名称',
                                                     `company_code` varchar(150)  NOT NULL COMMENT '委外公司code',
                                                     `hand_level` varchar(64) NOT NULL COMMENT '批次手别',
                                                     `case_amount` int(20) NOT NULL COMMENT '案件数量',
                                                     `total_overdue_amount` decimal(18, 6) NOT NULL COMMENT '逾期总金额',
                                                     `total_unpaid_amount` decimal(18, 6) NOT NULL COMMENT '欠款总金额',
                                                     `entrust_end_date` date NULL DEFAULT NULL COMMENT '委外到期时间',
                                                     `manual_flag` varchar(255)  NOT NULL COMMENT '人工标识',
                                                     `approval_at` date NULL DEFAULT NULL COMMENT '审批时间',
                                                     `created_at` datetime NOT NULL COMMENT '创建时间',
                                                     `created_id` bigint(20) NULL DEFAULT NULL COMMENT '创建人ID',
                                                     `created_real_name` varchar(150)  NULL DEFAULT NULL COMMENT '创建人姓名',
                                                     `updated_at` datetime NOT NULL COMMENT '更新时间',
                                                     PRIMARY KEY (`id`) USING BTREE,
                                                     INDEX `idx_batch`(`batch_no`) USING BTREE COMMENT '委外批次号',
                                                     INDEX `idx_apply_no`(`apply_no`) USING BTREE COMMENT '申请号'
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '委外批次列表-临时表' ROW_FORMAT = Dynamic;

-- 委外客户
CREATE TABLE `plc_out_source_customer`  (
                                            `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                            `batch_no` varchar(100)  NOT NULL COMMENT '委外批次号',
                                            `uid` varchar(350) NULL DEFAULT NULL COMMENT '用户ID',
                                            `customer_name` varchar(100)  NULL DEFAULT NULL COMMENT '客户姓名',
                                            `case_number` varchar(350)  NOT NULL COMMENT '客户号',
                                            `order_count` int(20) NOT NULL COMMENT '订单笔数',
                                            `total_unpaid_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总欠款金额',
                                            `total_overdue_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户逾期总金额',
                                            `overdue_days` bigint(20) NULL DEFAULT NULL COMMENT '逾期天数',
                                            `overdue_status` varchar(64)  NULL DEFAULT NULL COMMENT '逾期阶段',
                                            `reality_recycle_date` date NULL DEFAULT NULL COMMENT '实际回收时间',
                                            `customer_status` varchar(64)  NULL DEFAULT NULL COMMENT '客户状态 IN_TEH_OUTSOURCING委外中 LEAVE_A_CASE已留案 RECOVERED已收回',
                                            `rule_code` varchar(150)  NULL DEFAULT NULL COMMENT '规则码code',
                                            `rule_name` varchar(64)  NULL DEFAULT NULL COMMENT '规则码名称',
                                            `rule_category` varchar(64)  NULL DEFAULT NULL COMMENT '催收方式 OUTER委外',
                                            `entrust_start_date` date NULL DEFAULT NULL COMMENT '委外开始时间',
                                            `entrust_end_date` date NULL DEFAULT NULL COMMENT '委外到期时间',
                                            `company_name` varchar(150)  NULL DEFAULT NULL COMMENT '委外公司',
                                            `company_code` varchar(150)  NULL DEFAULT NULL COMMENT '委外公司code',
                                            `hand_level` varchar(100)  NULL DEFAULT NULL COMMENT '批次手别',
                                            `manual_flag` varchar(150) NULL DEFAULT NULL COMMENT '人工标识',
                                            `approval_at` date NULL DEFAULT NULL COMMENT '审批时间',
                                            `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                            `created_id` bigint(20) NOT NULL COMMENT '创建人ID',
                                            `created_real_name` varchar(150)  NOT NULL COMMENT '创建人姓名',
                                            `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                            `updated_id` bigint(20) NULL DEFAULT NULL COMMENT '更新人ID',
                                            `updated_real_name` varchar(150)  NULL DEFAULT NULL COMMENT '更新人姓名',
                                            PRIMARY KEY (`id`) USING BTREE,
                                            INDEX `idx_case_number`(`case_number`) USING BTREE COMMENT '客户号',
                                            INDEX `idx_batch_no`(`batch_no`) USING BTREE COMMENT '委外批次号'
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '委外客户信息' ROW_FORMAT = Dynamic;

-- 委外客户信息-临时表
CREATE TABLE `plc_out_source_customer_temp`  (
                                                 `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                 `customer_name` varchar(100) NOT NULL COMMENT '客户姓名',
                                                 `case_number` varchar(350) NOT NULL COMMENT '客户号',
                                                 `uid` varchar(350) NULL DEFAULT NULL COMMENT '用户ID',
                                                 `batch_no` varchar(100) NOT NULL COMMENT '委外批次号',
                                                 `entrust_end_date` date NULL DEFAULT NULL COMMENT '委外到期日期',
                                                 `order_count` int(20) NULL DEFAULT NULL COMMENT '订单笔数',
                                                 `overdue_days` bigint(20) NULL DEFAULT NULL COMMENT '逾期天数',
                                                 `overdue_status` varchar(20) NULL DEFAULT NULL COMMENT '逾期阶段',
                                                 `total_unpaid_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户总欠款金额',
                                                 `total_overdue_amount` decimal(18, 6) NULL DEFAULT NULL COMMENT '客户逾期总金额',
                                                 `rule_code` varchar(150) NULL DEFAULT NULL COMMENT '规则码code',
                                                 `rule_category` varchar(64) NULL DEFAULT NULL COMMENT '催收方式',
                                                 `company_code` varchar(150) NULL DEFAULT NULL COMMENT '委外公司code',
                                                 `company_name` varchar(150) NULL DEFAULT NULL COMMENT '委外公司名称',
                                                 `hand_level` varchar(100)  NULL DEFAULT NULL COMMENT '批次手别',
                                                 `rule_name` varchar(64) NULL DEFAULT NULL COMMENT '规则码名称',
                                                 `manual_flag` varchar(150) NULL DEFAULT NULL COMMENT '人工标识',
                                                 `created_at` datetime NOT NULL COMMENT '创建时间',
                                                 `created_id` bigint(20) NOT NULL COMMENT '创建人ID',
                                                 `created_real_name` varchar(150) NOT NULL COMMENT '创建人姓名',
                                                 `updated_at` datetime NOT NULL COMMENT '更新时间',
                                                 PRIMARY KEY (`id`) USING BTREE,
                                                 INDEX `idx_case_number`(`case_number`) USING BTREE COMMENT '客户号',
                                                 INDEX `idx_batch_no`(`batch_no`) USING BTREE COMMENT '委外批次号'
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '委外客户信息-临时' ROW_FORMAT = Dynamic;

CREATE TABLE plc_manual_deduct (
                                   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                   `hand_code` varchar(100) DEFAULT NULL COMMENT '经办代号',
                                   `manual_count` int(8) DEFAULT NULL COMMENT '划扣次数',
                                   `manual_date` date DEFAULT NULL COMMENT '日期',
                                   `created_at` datetime DEFAULT NULL COMMENT '创建时间',
                                   `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='划扣信息记录表';


CREATE TABLE `plc_msg_notice` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `uid` varchar(350) DEFAULT NULL COMMENT 'uid',
                                  `notice_type` varchar(32) DEFAULT NULL COMMENT '通知类型：TASK 任务流程通知，BUSINESS 业务跟进类通知',
                                  `case_number` varchar(100) DEFAULT NULL COMMENT '客户号',
                                  `customer_name` varchar(350) DEFAULT NULL COMMENT '客户名称',
                                  `msg_type` varchar(64) DEFAULT NULL COMMENT '消息类型:APPROVE 审批类, CASE_TURN 案件流出,REPAY_APPOINTMENT 预约还款,NEXT_FOLLOW_UP 下次跟进,APP_LOGIN APP登录',
                                  `msg_name` varchar(64) DEFAULT NULL COMMENT '消息名称:PAUSE_CASE 案件停催,PAUSE_CASE_ACTIVE 案件停催解除,CASE_TURN 案件流出,REPAY_APPOINTMENT 预约还款通知,NEXT_FOLLOW_UP 下次跟进通知,APP_LOGIN 客户登录APP通知',
                                  `msg_content` varchar(512) DEFAULT NULL COMMENT '消息内容',
                                  `msg_status` varchar(32) DEFAULT NULL COMMENT '消息状态 : read 已读 ,unread 未读,all 全部,del 删除',
                                  `notice_time` datetime DEFAULT NULL COMMENT '通知时间',
                                  `user_id` bigint(20) DEFAULT NULL COMMENT '通知对象',
                                  `created_at` datetime NOT NULL COMMENT '创建时间，默认当前时间yyyy-mm-dd hh:mm:ss',
                                  `updated_at` datetime NOT NULL COMMENT '修改时间,yyyy-mm-dd hh:mm:ss',
                                  `is_delete` int(1) DEFAULT NULL COMMENT '是否删除 0：未删除 1：已删除',
                                  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

CREATE TABLE `plc_system_notice` (
                                     `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                     `uid` varchar(350) DEFAULT NULL COMMENT 'uid',
                                     `notice_content` varchar(512) DEFAULT NULL COMMENT '广播内容',
                                     `publish_status` varchar(32) DEFAULT NULL COMMENT '发布状态：NOT_PUBLISH 未发布，PUBLISHING 发布中，INVALID 终止',
                                     `update_id` bigint(20) DEFAULT NULL COMMENT '发布人Id',
                                     `update_real_name` varchar(255) DEFAULT NULL COMMENT '发布人姓名',
                                     `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
                                     `notice_due_time` datetime DEFAULT NULL COMMENT '消息失效时间',
                                     `created_real_name` varchar(255) DEFAULT NULL COMMENT '创建人姓名',
                                     `created_id` bigint(20) DEFAULT NULL COMMENT '创建人Id',
                                     `created_at` datetime NOT NULL COMMENT '创建时间',
                                     `updated_at` datetime NOT NULL COMMENT '修改时间',
                                     `is_delete` int(1) DEFAULT NULL COMMENT '是否删除：0 未删除，1 已删除',
                                     PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='系统广播表';

CREATE TABLE `plc_case_info_bak` (

                                     `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',

                                     `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户号',

                                     `entrust_date` date DEFAULT NULL COMMENT '委案时间',

                                     `rule_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规则码',

                                     `rule_name` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规则码编码名称',

                                     `created_at` datetime DEFAULT NULL COMMENT '创建时间',

                                     `updated_at` datetime DEFAULT NULL COMMENT '修改时间',

                                     PRIMARY KEY (`id`) USING BTREE,

                                     KEY `idx_rule_code` (`rule_code`) USING BTREE,

                                     KEY `idx_created_at` (`created_at`) USING BTREE,

                                     KEY `idx_updated_at` (`updated_at`) USING BTREE,

                                     KEY `idx_case_number` (`case_number`) USING BTREE

) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='客户信息备份';


CREATE TABLE `plc_case_info_record_bak` (

                                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',

                                            `case_number` varchar(350) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户号',

                                            `current_collector_id` bigint(20) DEFAULT NULL COMMENT '普通催收员ID',

                                            `current_collector_real_name` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '普通催收员真实姓名',

                                            `current_collector_code` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '普通催收员code',

                                            `current_dept_id` bigint(20) DEFAULT NULL COMMENT '普通催收员所属机构ID',

                                            `dept_code` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '普通催收员所属机构CODE',

                                            `case_expire_date` date DEFAULT NULL COMMENT '留案到期日期',

                                            `assist_collector_id` bigint(20) DEFAULT NULL COMMENT '协催人员ID',

                                            `assist_collector_real_name` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '协催人员真实姓名',

                                            `assist_dept_id` bigint(200) DEFAULT NULL COMMENT '协催员所属机构ID',

                                            `assist_dept_code` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '协催员所属机构CODE',

                                            `assist_case_expire_date` datetime DEFAULT NULL COMMENT '协催到期日',

                                            `distribute_time` datetime DEFAULT NULL COMMENT '分案时间',

                                            `rule_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规则码code',

                                            `rule_category` varchar(32) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '催收方式:电催 委外',

                                            `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',

                                            `operator_real_name` varchar(30) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '操作人姓名',

                                            `created_at` datetime NOT NULL COMMENT '创建时间',

                                            `updated_at` datetime NOT NULL COMMENT '修改时间',

                                            `dept_name` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '普通催收员所属机构名词',

                                            `ptp_code` varchar(10) COLLATE utf8mb4_bin DEFAULT 'normal' COMMENT 'ptp电话码',

                                            `ptp_updated_at` datetime DEFAULT NULL COMMENT 'ptp修改时间',

                                            `assist_dept_name` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '协催机构名称',

                                            `handwork_code` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '手工标识',

                                            `batch_no` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '委外批次号',

                                            `hand_level` varchar(150) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '批次手别',

                                            `order_count` int(20) DEFAULT NULL COMMENT '订单笔数',

                                            PRIMARY KEY (`id`) USING BTREE,

                                            KEY `idx_current_collector_id` (`current_collector_id`) USING BTREE,

                                            KEY `idx_dept_code` (`dept_code`) USING BTREE,

                                            KEY `idx_case_number` (`case_number`) USING BTREE

) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='分案备份表';


CREATE TABLE `plc_month_allocated_rec_bak` (

                                               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',

                                               `rule_code` varchar(150) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规则码Code',

                                               `user_id` bigint(20) DEFAULT NULL COMMENT '经办ID',

                                               `handle_code` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '经办code',

                                               `allocated_year` int(4) DEFAULT NULL COMMENT '当前年',

                                               `allocated_month` int(11) DEFAULT NULL COMMENT '当前月',

                                               `allocated_amount` decimal(20,5) DEFAULT NULL COMMENT '已分配金额',

                                               `allocated_number` int(11) DEFAULT NULL COMMENT '已分配数量',

                                               `turn_property` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '案件属性：MAJOR主催；ASSIST 协催；',

                                               `created_name` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '创建人姓名',

                                               `updated_name` varchar(64) CHARACTER SET utf8 DEFAULT NULL COMMENT '修改人姓名',

                                               `created_at` datetime DEFAULT NULL COMMENT '创建时间',

                                               `updated_at` datetime DEFAULT NULL COMMENT '修改时间',

                                               PRIMARY KEY (`id`) USING BTREE,

                                               KEY `idx_rule_code` (`rule_code`) USING BTREE,

                                               KEY `idx_user_id` (`user_id`) USING BTREE

) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='月度分案记录备份表';
