package cn.caijiajia.aresjob.enums;

/**
 * @Author: qijigui
 * @Date: 2018-09-11 16:24
 * @Description:e
 */
public interface Constants {

    public static final int TOKEN_EXPIRE_HOUR = 3;

    public static final int TOKEN_EXPIRE_MINUTES = 30;

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    public static final String ROLE_RESOURCE_REDIS = "roleResourceHash:hashcode";

    public static final String ROLE_RESOURCES_REDIS = "roleResources:";
    public static final String DATA_DICT_REIDS = "dataDict:hashcode";
    /**
     * 晚间批量任务名称
     */
    public static final String SYSTEM_PARAM_OVERNIGHTJOB = "overNightJob_";
    /**
     * 短信模板参数
     */
    public static final String CUSTOMER_PARAMS = "${personal_name}";
    public static final String OVERDUE_DAYS_PARAMS = "${overdue_days}";
    public static final String OVERDUE_AMOUNT_PARAMS = "${overdue_amount}";
    /**
     * 策略分析id
     */
    public static final String ANALYSE_ID = "distribute:analyse:";
    public static final Integer ELASTICSEARCH_MAX = 1000000;

    /**
     * 用户信息
     */
    public static final String USER_MODEL_LIST = "userModelList";
	/**
     * 案件信息定时任务名称
     */
    public static final String SYSTEM_PARAM_OVERDUECASEUPDATEJOB = "overdueCaseUpdateJob_";
    /**
     * 案件金额更新定时任务名称
     */
    public static final String SYSTEM_PARAM_OVERDUEAMOUNTPDATEJOB = "overdueAmountUpdateJob_";
    /**
     * 案件附件批量上传定时任务名称
     */
    public static final String SYSTEM_PARAM_CASEFILEUPLOADJOB = "caseFileUploadJob_";

    /**
     * system
     */
    public static final String SYSTEM_STR = "system";
    /**
     * system
     */
    public static final Long SYSTEM_ID =0L;

    /**
     * resource:special:
     */
    public static final String RESOURCE_SPECIAL_REDIS = "resource:special:";

    /**
     * resource:exclude:
     */
    public static final String RESOURCE_EXCLUDE_REDIS = "resource:exclude:";

    /**
     * ErrorCode
     */
    public static final int RETURN_INFO_CODE = 409;

    /**
     * yes:resource:
     */
    public static final String YES_RESOURCE_REDIS = "auth:resource:";
    /**
     * 全部案件池-手动分配
     */
    public static final String ALL_CASE_POOL_RECOURCE_ID ="206001";
    /**
     * 团队案件池-手动分配
     */
    public static final String  TEAM_CASE_POOL_RECOURCE_ID ="203001";
    /**
     * 全部案件池-上传分配
     */
    public static final String ALL_EXCEL_CASE_POOL_RECOURCE_ID ="206002";
    /**
     * 团队案件池-上传分配
     */
    public static final String  TEAM_EXCEL_CASE_POOL_RECOURCE_ID ="203002";
    /**
     * 全部案件池-手动分配-普通分配
     */
    public static final Long A_MANUAL_MAJOR_RESOURCE_ID = 20600101L;
    /**
     * 团队案件池-手动分配-普通分配
     */
    public static final Long T_MANUAL_MAJOR_RESOURCE_ID = 20300101L;
    /**
     * 全部案件池-上传分配-普通分配
     */
    public static final Long A_EXCEL_MAJOR_RESOURCE_ID = 20600201L;
    /**
     * 团队案件池-上传分配-普通分配
     */
    public static final Long T_EXCEL_MAJOR_RESOURCE_ID = 20300201L;

    /**
     * CallRecord:outCall:
     */
    public static final String CALLRECORD_OUTCALL_REDIS = "callrecord:outcall:";

    /**
     * CallRecord:inCall:
     */
    public static final String CALLRECORD_IUTCALL_REDIS = "callrecord:incall:";

    /**
     * CallRecord:inCall:
     */
    public static final String CALLRECORD_URL_REDIS = "callrecord:url:";

    /**
     * 分配算法执行任务-兜底规则码-月度记录汇总保存
     */
    public static final String CASEDISTRIBUTE_MONTH_ALLOTS_SAVE_REDIS = "casedistribute:monthallots:savekey";

    /**
     * HistoryCallRecord:inCall:
     */
    public static final String HISTORY_CALLRECORD_URL_REDIS = "history_callrecord:maxid:";

    /**
     * constant:config:
     */
    public static final String CONSTANT_CONFIG_REDIS = "constant:config:";

    public static String SCHEDULE_Y="Y";

    public static String SCHEDULE_OVER_TIME_REMARK="加班";

    /**
     * module
     */
    public static final String MODULE = "module";

    public static final String AUTO_CASE_CLOSE = "自动结案";

    public static final String AUTO_CANCEL = "自动过期";

    public static final String TIMELINE_DESC_FMORT = "%s -> %s";

    public static final String YES = "YES";


    public static final String ARES = "ares";


    public static Long AI_CURRENT_COLLECTOR_ID = -999l;

    public static String AI = "AI";


    public static String INTERVAL_TIME_AI_TO_MANUAL = "intervalTimeAItoManual";

    public static String AI_IMPORT_TRANSFER_TIME = "ares_case_ai_import_transfer_time";


    public static String OUT_COLLLECTION = "出催";

    public static final String L = "L";

    public static final String MSG_FORMAT = "{%s}";

    public static final String LABEL = "label";
    /**
     * 天津滨海短信文件
     */
    String TIAN_JIN_BIN_HAI = "天津滨海短信文件";
    /**
     * 天津滨海短信文件-路径
     */
    String TIAN_JIN_BIN_HAI_TMP_FILE_PATH = "/tmp/tianjinbinhai";
    /**
     * 默认UID
     */
    String DEFAULT_UID = "0000-0000-0000-0000";
    /**
     * 下划线
     */
    String UNDERLINE = "_";
    /**
     * 冒号
     */
    String COLON_EN = ":";
    /**
     * 批次号
     */
    String BATCH_NO = "batchNo";
    /**
     * 逗号
     */
    String COMMA_EN = ",";
    /**
     * 分隔符
     */
    String SEPARATOR = "/";
    /**
     * 等于
     */
    String EQUAL = "=";
    String SHE_HE = "shuhe";

    String DOWN = "down";

    String START_TIME = "startTime";

    String END_TIME = "endTime";

    String CALL_ID_LIST = "callIdList";

    String START_POSITION = "startPosition";

    String END_POSITION = "endPosition";
}
