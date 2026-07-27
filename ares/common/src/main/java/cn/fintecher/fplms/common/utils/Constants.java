package cn.fintecher.fplms.common.utils;

import cn.fintecher.fplms.common.enums.RuleCategory;

import java.util.Arrays;
import java.util.List;

/**
 * The type Constants.
 *
 * @Author: qijigui
 * @Date: 2018 -09-11 16:24
 * @Description:e
 */
public class Constants {
    /**
     * The constant TOKEN_EXPIRE_MINUTES.
     */
    public static final int TOKEN_EXPIRE_MINUTES = 30;

    /**
     * The constant DATE_TIME_PATTERN.
     */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * The constant ROLE_RESOURCES_REDIS.
     */
    public static final String ROLE_RESOURCES_REDIS = "roleResources:";
    /**
     * The constant DATA_DICT_REIDS.
     */
    public static final String DATA_DICT_REIDS = "dataDict:hashcode";
    /**
     * The constant OVERDUE_DAYS_PARAMS.
     */
    public static final String OVERDUE_DAYS_PARAMS = "${overdue_days}";
    /**
     * system
     */
    public static final String SYSTEM_STR = "system";
    /**
     * system
     */
    public static final Long SYSTEM_ID =0L;

    /**
     * user:id:
     */
    public static final String USER_ID_REDIS = "user:id:";

    /**
     * user:entity:
     */
    public static final String USER_ENTITY_REDIS = "user:entity:";

    /**
     * user:token:
     */
    public static final String USER_TOKEN_REDIS = "user:token:";

    /**
     * user:notice:
     */
    public static final String USER_NOTICE_REDIS = "user:notice:";

    /**
     * user:resource:
     */
    public static final String USER_RESOURCE_REDIS = "user:resource:";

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
    /**
     * constant:config:parent:
     */
    public static final String CONSTANT_CONFIG_PARENT = "constant:config:parent:";
    /**
     * 默认短信发送Uid
     */
    public static final String DEFAULT_SMS_SEND_UID = "00000000-0000-0000-0000-000000000000";

    /**
     * The constant ARES_MULTICALL_CAMPAIGNNAME_REDIS.
     */
    public static final String ARES_MULTICALL_CAMPAIGNNAME_REDIS = "ares:multicall:campaignname:";
    /**
     * 登陆用户队列
     */
    public static final String USER_LOGIN_SET = "ares:user:login:";

    /**
     * The constant YES.
     */
    public static final String YES = "YES";

    /**
     * The constant TIMELINE_DESC_FMORT.
     */
    public static final String TIMELINE_DESC_FMORT = "%s -> %s";


    /**
     * The constant CASE_EXTEND_UPDATE_REDIS.
     */
    public static final String CASE_EXTEND_UPDATE_REDIS = "ares:caseextend:";

    /**
     * The constant UPDATE_PHONE_CODE_LOCK.
     */
    public static final String UPDATE_PHONE_CODE_LOCK="ares:phonecode:update:lock:";

    /**
     * The constant USER_TOKEN.
     */
    public static final String USER_TOKEN = "X-UserToken";

    /**
     * The constant PTP.
     */
    public static final String PTP = "PTP";

    /**
     * The constant PHONE_CODE.
     */
    public static final String PHONE_CODE = "phoneCode";

    /**
     * The constant CHECK_AT.
     */
    public static final String CHECK_AT = "checkAt";

    /**
     * The constant SELF.
     */
    public static final String SELF = "本人";

    /**
     * The constant OTHER.
     */
    public static final String OTHER = "三方";
    public static final String SUCCESS_NOTARY = "兜底成功";


    /**
     * The constant INTERVAL_TIME_AI_TO_MANUAL.
     */
    public static String INTERVAL_TIME_AI_TO_MANUAL = "intervalTimeAItoManual";

    /**
     * The constant AI_IMPORT_TRANSFER_TIME.
     */
    public static String AI_IMPORT_TRANSFER_TIME = "ares_case_ai_import_transfer_time";


    /**
     * The constant AI_SUPPLIER_CODE.
     */
    public static String AI_SUPPLIER_CODE = "aiSupplierCode";


    /**
     * The constant RULE_CODE_GROUP.
     */
    public static final String RULE_CODE_GROUP = "ares:rulecodegroup:rulecode:";


    /**
     * The constant CUISHOU_OPERATOR.
     */
    public static final String CUISHOU_OPERATOR = "cuishou_operator";

    /**
     * The constant MULTI_CALL_SCENES.
     */
    public static final String MULTI_CALL_SCENES = "multi_call_scenes";

    /**
     * The constant PHONE_TYPE_LIST.
     */
    public static final String PHONE_TYPE_LIST = "phone_type_list";


    /**
     * The constant WORK_PLACE.
     */
    public static final String WORK_PLACE = "work_place";


    /**
     * The constant MULTI_CALL_CONCT.
     */
    public static final String MULTI_CALL_CONCT = "multi_call_conct";


    /**
     * The constant USER_SSE_REDIS.
     */
    public static final String USER_SSE_REDIS = "user:sse:";


    /**
     * The constant SSE_IP.
     */
    public static final String SSE_IP = "ip";

    /**
     * The constant SSE_PORT.
     */
    public static final String SSE_PORT = "port";

    /**
     * The constant SERVICE_IP_KEY.
     */
    public static final String SERVICE_IP_KEY = "ares:service:ip:";

    public static final List<RuleCategory> RULECATEGORY_ALGORITHM_LIST = Arrays.asList(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.MEDIATION);

    /**
     * The constant CHANNEL_HB.
     */
    public static final String CHANNEL_HB = "HB";

    /**
     * The constant PERSONNEL_TYPE_34.
     */
    public static final String PERSONNEL_TYPE_34 = "34";

    public static final String ONE = "1";

    public static final String ZERO = "0";

    //中线
    public static final String MIDLINE = "-";

    /**
     * CallRecord:inCall:
     */
    public static final String HECC_CALL_REDIS = "ares:hecc:call:";

    /**
     * CALL_CENTER_RESULT_CODE
     */
    public static final String CALL_CENTER_RESULT_CODE = "000";
    /**
     * CALL_CENTER_TENANT
     */
    public static final String CALL_CENTER_TENANT = "DH";

    /**
     * CALL_CENTER_AGENT_PREFIX
     */
    public static final String CALL_CENTER_AGENT_PREFIX = "@daihou.shuhe.com";


}
