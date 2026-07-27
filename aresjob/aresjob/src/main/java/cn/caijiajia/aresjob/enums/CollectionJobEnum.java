package cn.caijiajia.aresjob.enums;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CollectionJobEnum
 *
 * @author: feiyang.duan
 * @date: 2022/11/4 3:58 PM
 * @description: 入催链路job枚举
 */
public enum CollectionJobEnum {

    /**
     * 水平越权job
     */
    TENANT_CASE_AUTH_JOB,

    /**
     * 数禾水平越权job
     */
    CASE_AUTH_JOB,

    /**
     * 自动委外
     */
    TENANT_AUTO_OUT_CASE_JOB,

    /**
     * 更新规则码job
     */
    TENANT_UPDATE_RULE_CODE_JOB,
    /**
     * ares分案job
     */
    TENANT_CASE_DISTRIBUTE_JOB,
    /**
     * 案件信息导入job
     */
    TENANT_CASE_INFO_JOB,
    /**
     * 订单信息导入job
     */
    TENANT_LONE_INFO_JOB,
    /**
     * 联系人信息导入job
     */
    TENANT_PERSONAL_CONTACT_INFO_JOB,
    /**
     * 分案结果导入job
     */
    TENANT_CASE_RESULT_INFO_JOB,
    /**
     * 出催job
     */
    TENANT_OUT_COLLECTION_JOB,
    /**
     * 批量换取uid任务
     */
    TENANT_BATCH_UPDATE_UID_JOB,
    /**
     * 日切job
     */
    DAY_CLEAR_JOB,

    /**
     * 规则码资源清空job
     */
    RULE_CODE_RESOURCE_CLEAR_JOB,
    /**
     * 扩展信息同步任务
     */
    TENANT_EXT_INFO_SYNC_JOB,

    /**
     * 数禾-案件信息导入job
     */
    CASE_INFO_JOB,

    /**
     * 数禾-ares分案job
     */
    CASE_DISTRIBUTE_JOB,

    /**
     * 数和出催中间表数据
     */
    OUT_COLLECTION_JOB,
    /**
     * ares自动退出
     */
    ARES_AUTO_LOGOUT_JOB,
    /**
     * 扣款申请记录补偿Job
     */
    TENANT_DEDUCT_RESULT_JOB,
    /**
     * shuhe 更新规则码job
     */
    UPDATE_RULE_CODE,

    /**
     * shuhe 分案结果导入job
     */
    CASE_RESULT_INFO_JOB,

    /**
     * shuhe AI案件流转流水job
     */
    AI_CASE_TURN_RECORD,

    /**
     * AI转人工案件日终清理
     */
    AI_CASE_DAY_CLEAR,

    /**
     * AI转人工分案
     */
    AI_CASE_DISTRIBUTE,

    /**
     * 分案结果导入
     */
    CASE_DECISION_RESULT_JOB,

    /**
     * 短信文件生成
     */
    CASE_NEED_SEND_SMS_GENERATE,

    /**
     * 违规信息导入
     */
    VIOLATION_IMPORT_JOB,

    /**
     * 数禾链路监控Job
     */
    COLLECTION_MONITOR_JOB,
    /**
     * 催收达成
     */
    COLLECTION_ACHIEVE_JOB,
    /**
     * 催收客户联系人信息表
     */
    PERSONAL_CONTACT_INFO_JOB,
    /**
     * 分案job
     */
    CASE_DECISION_JOB,
    /**
     * 订单信息job
     */
    LONE_INFO_JOB,
    /**
     * 租户案件协催分案Job
     */
    TENANT_CASE_ASSIST_DISTRIBUTE_JOB,
    /**
     * 违规用户锁止账号Job
     */
    VIOLATION_USER_LOCK_JOB,
    /**
     * 委外催记回传Job
     */
    OUTER_FOLLOWUP_CALLBACK_JOB;
}
