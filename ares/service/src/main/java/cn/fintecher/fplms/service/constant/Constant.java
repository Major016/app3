package cn.fintecher.fplms.service.constant;

/**
 * @author shijianpeng
 */
public final class Constant {
    private Constant() {
    }

    /**
     *oss上传下载路径
     */
    public static final String OSS_PATH ="/ares/upload/";

    public static final String WORK_PHONE_PATH ="/ares/workphone/";

    /**
     *经办今日回款总额指标
     */
    public static final String CAL_COL_REPAY_AMOUN_ID="cal_col_repay_amoun_id";

    /**
     *部门今日回款总额最高指标
     */
    public static final String CAL_COL_REPAY_AMOUNT_DEPT = "cal_col_repay_amount_dept";
    /**
     * 催收记录类别描述
     */
    public static final String COLLECTION_TYPE_DESC = "语音";
    /**
     * 完成状态
     */
    public static final String DONE_STATUS_CODE = "DONE";
    public static final String CONNECT_EN = "-";
    public static final String COMMA_EN = ",";
    public static final String SEMICOLON_EN = ";";
    public static final String OTHER = "其他";
    public static final String GET = "get";

    /**
     * 资信号码标签key
     */
    public static final String CL_QUERY_MOBILE_STATUS_BASIC = "CL_QUERY_MOBILE_STATUS_BASIC";

    /**
     * 开关
     */
    public static final String ONE = "1";

    /**
     * 第一
     */
    public static final Integer FIRST = 1;

    /**
     * 开关
     */
    public static final String ZERO = "0";

    /**
     * 消息内容格式(%s 客户号)
     */
    public static final String MSG_FORMAT = "{%s}";

    /**
     * 资信号码标签key
     */
    public static final String JITUI_SECOND_ELEMENT_CHECK = "JITUI_SECOND_ELEMENT_CHECK";
    /**
     * SYSTEM_JOB
     */
    public static final String SYSTEM_JOB = "system-job";

    /**
     * ares脱敏监控key
     */
    public static final String ARES_SENSITIVE_METRIC_KEY = "ares_sensitive_metric_key";

    /**
     * ares委外文件sftp上传监控key
     */
    public static final String ARES_OUT_SOURCE_SFTP_KEY = "ares_out_source_sftp_key";

    public static final String PAY_OFF = "PAY_OFF";

    /**
     * AI案件虚拟经办id
     */
    public static final Long AI_CURRENT_COLLECTOR_ID = -999L;

    /**
     * AI案件虚拟经办名
     */
    public static final String AI = "AI";

    /**
     * N
     */
    public static final String N = "N";

    /**
     * PING
     */
    public static final String PING = "PING";

    /**
     * 呼叫中心返回结果码
     */
    public static final String CALL_CENTER_RESULT_CODE = "000";

    /**
     * 呼叫中心租户
     */
    public static final String CALL_TENANT = "DH";

    /**
     * 呼叫中心session名称
     */
    public static final String SESSION_NAME = "ContactSession";

    /**
     * 呼叫中心session类型
     */
    public static final String SESSION_TYPE = "voice";


    /**
     * 未总结的电话码的code
     */
    public static final String WZJ="WZJ";

    /**
     * case_number
     */
    public static final String CASE_NUMBER = "case_number";

    /**
     * cont_id
     */
    public static final String  CONT_ID="cont_id";

    /**
     *经办今日回款总额指标
     */
    public static final String CAL_COL_REPAY_OVERDUE_AMOUN_ID="cal_col_repay_overdue_amount_id";

    /**
     *部门今日回款总额最高指标
     */
    public static final String CAL_COL_REPAY_OVERDUE_AMOUNT_DEPT = "cal_col_repay_overdue_amount_dept";

    /**
     * 奥创
     */
    public static final String AOCHUANG = "AOCHUANG";

    /**
     * 奥创云手机
     */
    public static final String AOCHUANG_CLOUD = "AOCHUANG_CLOUD";
}
