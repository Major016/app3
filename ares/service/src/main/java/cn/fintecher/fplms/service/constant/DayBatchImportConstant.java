package cn.fintecher.fplms.service.constant;

public class DayBatchImportConstant {
    /**
     * 催收订单信息中间表统计
     */
    public static final String REDIS_ORDER_INFO_COUNT ="orderInfoImportJobCount";
    /**
     * 分案结果信息表
     */
    public static final String CASE_RESULT_INFO_JOB ="CASE_RESULT_INFO_JOB";
    /**
     * 催收客户联系人信息表
     */
    public static final String PERSONAL_CONTACT_INFO_JOB ="PERSONAL_CONTACT_INFO_JOB";
    /**
     * 日切任务
     */
    public static final String DAY_CLEAR_JOB ="DAY_CLEAR_JOB";
    /**
     * 催收案件表
     */
    public static final String CASE_INFO_JOB ="CASE_INFO_JOB";
    /**
     * 催收订单信息中间表
     */
    public static final String LONE_INFO_JOB ="LONE_INFO_JOB";
    /**
     * 出催信息中间表
     */
    public static final String OUT_COLLECTION_JOB ="OUT_COLLECTION_JOB";
    /**
     * 状态完成
     */
    public static final String DONE ="DONE";
    /**
     * 跑批正在进行
     */
    public static final String RUN_ING="RUN_ING";
    /**
     * 分案
     */
    public static final String CASE_DISTRIBUTE_JOB = "CASE_DISTRIBUTE_JOB";
    /**
    /**
     * 更新plc_case_info的规则码信息
     */
    public static final String UPDATE_RULE_CODE = "UPDATE_RULE_CODE";
    /**
     * 委外案件自动外包job更新数量统计
     */
    public static final String REDIS_AUTO_OUT_CASE_COUNT ="autoOutCase";
    /**
     * 委外案件自动分配外包公司job名称
     */
    public static final String AUTO_OUT_CASE_JOB = "AUTO_OUT_CASE_JOB";
    /**
     * 客户标签同步job
     */
    public static final String SYNC_CUST_TAGS_JOB ="SYNC_CUST_TAGS_JOB";
    /**
     * 人案匹配结果同步job
     */
    public static final String MODEL_DECISION_RESULT_JOB ="MODEL_DECISION_RESULT_JOB";
    /**
     * 人案匹配job
     */
    public static final String CASE_HANDLE_MATCH_JOB ="CASE_HANDLE_MATCH_JOB";
    /**
     * 跑批暂停
     */
    public static final String PAUSED="PAUSED";
}
