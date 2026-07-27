package cn.fintecher.fplms.common.utils;

/**
 * @Author: jian.li
 * @Description: 系统参数key
 * @Date 2018/10/11
 */
public class SystemParamKey {

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "sysParam.defaultPassword";
    public static final String DEFAULT_OVERDUE_MONTH = "sysParam.defaultOverdueMonth";
    public static final String LEAVE_DUE_DATE = "sysParam.leaveDueDate";
    public static final String PROCESSING_TIME_MANUAL_DEDUCT = "processingTimeManualDeduct";
    public static final String PROCESSING_TIME_STRATEGIC_DEDUCT = "processingTimeStrategicDeduct";
    public static final String PROCESSING_TIME_BATCH_DEDUCT = "processingTimeBatchDeduct";
    /**
     * //无效跟进天数
     */
    public static final String INVALIED_FOLLOWBACK_DAYS = "sysParam.invalidFollowBackDays";
    /**
     * //信修到期日
     */
    public static final String INVALIED_FOLLOWBACK_END_DAYS = "sysParam.invalidFollowBackEndDays";

    /**
     * 策略任务
     */
    public static final String STRATEGY_JOB = "sysParam.strategyJob";


    /**
     * 定时任务通知用户
     */
    public static final String JOB_NOTICE_USER = "sysParam.jobNoticeUser";


    /**
     * 晚间批量
     */
    public static final String SYSTEM_PARAM_OVER_NIGHT_BATCH = "sysParam.overNightBatch";

    /**
     * 未跟进提醒天数 默认1天
     */
    public static final String SYSTEM_PARAM_UNFOLLOWUPDAYS = "sysParam.unFollowupDays";

    /**
     * 所有的到期提醒 默认提前1天提醒
     */
    public static final String SYSTEM_PARAM_DUEDATEREMINDER = "sysParam.dueDateReminder";

    /**
     * 案件信息更新时间
     */
    public static final String SYSTEM_PARAM_OVERDUE_CASE_UPDATE = "sysParam.overdueCaseUpdate";

    /**
     * 案件金额更新时间
     */
    public static final String SYSTEM_PARAM_OVERDUE_AMOUNT_UPDATE = "sysParam.overdueAmountUpdate";

    /**
     * 电催催收天数
     */
    public static final String SYSTEM_PARAM_TEL_COLLECTION_DAYS = "sysParam.telCollectionDays";

    /**
     * 外访催收天数
     */
    public static final String SYSTEM_PARAM_VISIT_COLLECTION_DAYS = "sysParam.visitCollectionDays";

    /**
     * 法务催收天数
     */
    public static final String SYSTEM_PARAM_LEGAL_COLLECTION_DAYS = "sysParam.legalUrgeCollectionDays";

    /**
     * 案件附件上传时间
     */
    public static final String SYSTEM_PARAM_CASE_FILE_UPLOAD_TIME = "sysParam.caseFileUploadTime";

    /**
     *客服电话
     */
    public static final String SYSTEM_PARAM_CUSTOMER_PHONE = "sysParam.customerTelphone";

    /**
     * 经办电话
     */
    public static final String SYSTEM_PARAM_HAND_PHONE = "sysParam.handPhone";
    /**
     * 客户当日人工扣款次数限制
     */
    public static final String DEDUCTION_LIMITS = "DeductionLimits";
}
