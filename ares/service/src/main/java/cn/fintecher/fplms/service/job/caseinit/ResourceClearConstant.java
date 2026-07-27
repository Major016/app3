package cn.fintecher.fplms.service.job.caseinit;

import java.util.HashMap;
import java.util.Map;

public class ResourceClearConstant {
    /**
     * 存储日切相关数据
     */
    public static final Map<String,Long[]> resourceMap = new HashMap<>();

    /**
     * 规则码清空
     */
    public static final String LEAVE_DUE_DATERE_SOURCE  = "LEAVE_DUE_DATERE_SOURCE";
    /**
     *协催清空
     */
    public static final String ASSIST_OVER_DATE ="ASSIST_OVER_DATE";
    /**
     * 委外到期日催收资源清空
     */
    public static final String OUTER_DATE_RESOURCE ="OUTER_DATE_RESOURCE";
    /**
     * 委规则码级别的催收资源清空
     */
    public static final String RULE_CODE_RESOURCE ="RULE_CODE_RESOURCE";
    /**
     *停催解除
     */
    public static final String STOP_OVER_DUE_RESOURCE ="STOP_OVER_DUE_RESOURCE";
    /**
     *外呼停催解除
     */
    public static final String PHONE_STOP_OVER_DUE_RESOURCE ="PHONE_STOP_OVER_DUE_RESOURCE";
    /**
     *短信停催解除
     */
    public static final String SMS_STOP_OVER_DUE_RESOURCE ="SMS_STOP_OVER_DUE_RESOURCE";
    /**
     *预测外呼未接通补充流水
     */
    public static final String CASE_STOP_CALL_RECORD ="CASE_STOP_CALL_RECORD";
    /**
     *PTP状态更新
     */
    public static final String PTP_STATUS_UPDATE ="PTP_STATUS_UPDATE";
}
