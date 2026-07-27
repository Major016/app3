package cn.caijiajia.aresplus.dto.common;

/**
 * 常量
 *
 * @author shijianpeng
 */
public interface Constants {
    String ARESPLUS = "aresplus";
    /**
     * THEMIS
     */
    String THEMIS = "themis";
    /**
     * yyyy-MM-dd HH:mm:ss
     */
    String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    /**
     * X-UserToken
     */
    String X_USER_TOKEN = "X-UserToken";
    /**
     * 其他
     */
    String OTHER = "OTHER";
    /**
     * 分号
     */
    String SEMICOLON_EN = ";";
    /**
     * 逗号
     */
    String COMMA_EN = ",";
    /**
     * 空格
     */
    String SPACE = " ";
    /**
     * 短横
     */
    String CONNECT = "-";
    /**
     * 最大字符长度500
     */
    Integer MAX_LENGTH_500 = 500;

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * system
     */
    public static final String SYSTEM_STR = "system";
    /**
     * system
     */
    public static final Long SYSTEM_ID =0L;
    String HUAN_BEI = "huanbei";

    /**
     * 默认短信发送Uid
     */
    public static final String DEFAULT_SMS_SEND_UID = "00000000-0000-0000-0000-000000000000";

    public static final String TMP_ZIP_FOLDER ="/tmp/notary";
    /**
     * 临时文件地址
     */
    String TMP_FOLDER = "/tmp/";

    /**
     * 催单文件临时地址
     */
    String TMP_FOLDER_ORDER_URGE = "workorderurge/tmp/";

    String SUYUAN_FOLDER_NAME = "aresplus/suyuan";
    /**
     * 协商还款文件目录
     */
    String NEGOTIATE_FOLDER_NAME = "aresplus/negotiate";
    /**
     * 审批文件地址目录
     */
    String APPROVAL_FOLDER_NAME = "aresplus/approval";
    /**
     * 用户头像地址
     */
    String USER_ID_PHOTO_FOLDER_NAME = "aresplus/user/id/photo";

    String SUCCESS = "SUCCESS";

    String FAIL = "FAIL";

    String PART_SUCCESS = "PART_SUCCESS";

    String SUYUAN_FOLDER_IDCARD_NAME = "aresplus/suyuan/idcard";

    String SUCCESS_CODE = "200";

    String POINT = ".";

    /**
     * 冒号
     */
    String COLON_EN = ":";

    String NO = "NO";

    String NOTARY_SMS_SEND_SUCCESS = "赋强公证通知消息补发成功！";

    String DEFAULT_ERROR = "D#999";

    Integer TWO = 2;

    Integer HUNDRED = 100;

    Integer ZERO = 0;

    String SEPARATOR = "/";

    String PDF = ".pdf";
    /**
     * 重试次数
     */
    int DEFAULT_RETRY_TIMES = 3;
    /**
     * 协商还款前缀
     */
    String NEGOTIATE_NO_PREFIX = "ZQ";

    /**
     * 协议快照ID
     */
    String SNAPSHOT_ID = "snapshotId";

    String OVERDUE = "过期";
    String BPM_OVERDUE = "BPM审批过期";

    /**
     * aresplus协议获取监控key
     */
    String ARESPLUS_UPLOAD_SIGN_KEY = "aresplus_upload_sign_key";
    /**
     * aresplus撤销监控key
     */
    String ARESPLUS_NOTARY_CANCEL_KEY = "aresplus_notary_cancel_key";

    /**
     * aresplus协商还款状态异常监控key
     */
    String ARESPLUS_NEGOTIATE_STATUS_ERROR_KEY = "aresplus_negotiate_status_error_key";
    /**
     * 父级
     */
    String PARENT = "PARENT";
    /**
     * 子级
     */
    String CHILD = "CHILD";

    /**
     * 消息内容格式(%s 客户号)
     */
    public static final String MSG_FORMAT = "{%s}";
    /**
     * 审批消息模板
     */
    String APPROVAL_MSG_CONTENT_TEMPLATE = "%s发起%s，申请号：%s，审批结果：%s%s。请及时查收！";

    /**
     * 模块
     */
    String MODULE_FILED_CODE = "module";
    /**
     * 分案情况
     */
    String CASE_DISCOUNT_CODE = "caseDiscount";
    /**
     * 人员类型
     */
    String PERSONNEL_TYPE_CODE = "personnelType";
    /**
     * 擅长领域
     */
    String EXPERTISE_AREAS_CODE = "expertiseAreas";
    /**
     * 作业标签
     */
    String JLB_CODE = "jlb";
    /**
     * 呼入
     */
    String inboundTagDay = "inboundTagDay";

    String CHANNEL_HB = "HB";

    /**
     * 人员类型type
     */
    String PERSONNEL_TYPE = "personnelType";

    /**
     * The constant PERSONNEL_TYPE_34.
     */
    String PERSONNEL_TYPE_34 = "34";

    public static final double ZERO_POINT_THREE = 0.3;

    public static final double ZERO_POINT_FOUR = 0.4;

    public static final String OUTPUT = "OUTPUT";

    public static final String Y = "Y";

    String WORK_PLACE_SIMILARITY_PHOTO = "影像资料查看";
    //兜底成功
    String SUCCESS_NOTARY = "兜底成功";

    public interface NotaryTimeLineEvent{
        String REPLENISH_FILE = "补充上传材料";
        String NOTARY_SMS_SEND = "补发短信";
        String APPLY_EVENT="申请";
        String APPLY_SUCCESS_EVENT="发起成功";
        String APPLY_INTENTION_EVENT="意愿视频校验成功";
        String APPLY_INTENTION_FAIL_EVENT="意愿视频校验失败";
        String APPLY_FAIL_EVENT="发起失败";
        String UPLOAD_IDCARD_FRONT="上传身份证正面";
        String UPLOAD_IDCARD_BACK="上传身份证反面";
        String EXECUTE_EVENT="执行";
        String EXECUTE_SUCCESS_EVENT="执行成功";
        String EXECUTE_FAIL_EVENT="执行失败";
        String CREATE_EBILL="生成电子账单";
        String UPLOAD_FACE="意愿人脸";
        String UPLOAD_LIVENESS_DATA="意愿视频";

    }

    interface NotaryTimeLineMsg{
        String REPLENISH_FILE = "补充上传材料";
        String NOTARY_SMS_SEND = "补发短信";
        String SUCCESS = "成功";
        String APPLY_FAIL_MSG="发起失败-异常";
        String EBILL_MSG="电子账单";
    }

    interface NotaryProtocolTypes{
        String LOAN_NAME = "借款类-消费贷款合同";
        String GUARANTEE_NAME = "担保类-委托担保合同";
    }

    public interface NotaryFile{
        String NOTARY_NAME = "公证书";
        String NOTARY_APPLY_NAME = "申请公证书";
        String AGREEMENT_NAME = "还款协议";
        String PROMISE_NAME = "承诺书";
    }

    public interface ReductionNotaryApplyResultEvent{
        String ORDER_IS_NOT_EXIST = "订单不存在";
        String ORDER_RUNNING = "订单处于赋强公证中";

    }

    /**
     * 系统参数Code
     */
    String SYS_PARAM_DEFAULT_OVERDUE_MONTH = "sysParam.defaultOverdueMonth";
    String SYS_PARAM_DEFAULT_PASSWORD = "sysParam.defaultPassword";
    String PROCESSING_TIME_BATCH_DEDUCT = "processingTimeBatchDeduct";
    String NEGOTIATE_RETRY_TIMES = "negotiateRetryTimes";
    String SMS_RETRY_TIMES = "smsRetryTimes";
    /**
     * 经办当日全量扣款次数限制
     */
    String FULL_DEDUCTION_LIMITS = "FullDeductionLimits";
    /**
     * 全量扣款最小扣款金额
     */
    String FULL_DEDUCTION_MIN_AMOUNT = "FullDeductionMinAmount";
    /**
     * 全量扣款最大扣款金额
     */
    String FULL_DEDUCTION_MAX_AMOUNT = "FullDeductionMaxAmount";

    public interface AiAssistInfo{
        String AI_ASSIST_CALL_TIME_LIMIT  ="callTimeAiAssist";

        String QUEUE_CODE="queue_code";
        String id="id";

        String USE_SCENE="AI_CALL";

        String SYSTEM_NAME="aresplus";

        String DEFAULT_TENANT_CODE="shuhe";

        String FACT_UID="uid";
        String FACT_HENGINE_CODE="hengine_code";
        String FACT_PHONE="phone";

        String DEFAULT_APPLY_TIME="00:00";

        String AI_ASSIST_CALL_NOTICE="AI_ASSIST_CALL_NOTICE";

        String IS_ALLOW_CALL="is_allow_call";

    }
}
