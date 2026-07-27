package cn.caijiajia.collectioncore.domain.exception;

/**
 * @author xiongzixuan.
 * @date 2021/4/28.
 */
public class ErrorResponseConstant {

    private ErrorResponseConstant(){}

    public static final String D_999 = "D#999";

    public static final Integer ADD_CHANNEL_FAIL_EXCEPTION_CODE=100001;
    public static final String ADD_CHANNEL_FAIL_EXCEPTION_MSG="添加渠道失败！";

    public static final Integer DELETE_CHANNEL_FAIL_EXCEPTION_CODE=100002;
    public static final String DELETE_CHANNEL_FAIL_EXCEPTION_MSG="删除渠道失败！";

    public static final Integer UPDATE_CHANNEL_FAIL_EXCEPTION_CODE=10003;
    public static final String UPDATE_CHANNEL_FAIL_EXCEPTION_MSG="渠道编辑失败！";

    public static final Integer ADD_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE=10004;
    public static final String ADD_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG="添加渠道账户失败！";

    public static final Integer DELETE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE=10005;
    public static final String DELETE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG="删除渠道账户失败！";

    public static final Integer UPDATE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE=10006;
    public static final String UPDATE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG="渠道编辑账户失败！";

    public static final Integer DELETE_TEMPLATE_FAIL_EXCEPTION_CODE=10008;
    public static final String DELETE_TEMPLATE_FAIL_EXCEPTION_MSG="删除模板失败！";

    public static final Integer UPDATE_TEMPLATE_FAIL_EXCEPTION_CODE=10009;
    public static final String UPDATE_TEMPLATE_FAIL_EXCEPTION_MSG="模板编辑失败！";

    public static final Integer FETCH_RESP_ILLEGAL_CODE=10014;
    public static final String FETCH_RESP_ILLEGAL_MSG="取数响应体非法";

    public static final Integer FETCH_VALUE_SOURCE_ILLEGAL_CODE=10015;
    public static final String FETCH_VALUE_SOURCE_ILLEGAL_MSG="取数源参数非法,fetchValueSource:%s";

    public static final Integer RECORD_NOT_EXIST_EXCEPTION_CODE=10016;
    public static final String RECORD_NOT_EXIST_EXCEPTION_MSG="根据指定的流水号bizserial:%s,未找打外呼记录";

    public static final Integer SOUND_RECORD_DOWN_LOAD_EXCEPTION_CODE=10017;
    public static final String SOUND_RECORD_DOWN_LOAD_EXCEPTION_MSG="录音文件下载异常";

    public static final Integer CALL_TIME_DEFECT_EXCEPTION_CODE=10018;
    public static final String CALL_TIME_DEFECT_EXCEPTION_MSG="禁呼时段缺失，请联系管理员";

    public static final Integer CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE=10020;
    public static final String CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG="未获取到用户uid:%s 外呼手机号";

    public static final Integer CAN_NOT_FETCH_USERINFO_EXCEPTION_CODE=10036;
    public static final String CAN_NOT_FETCH_USERINFO_EXCEPTION_MSG="未获取到用户uid:%s 申请信息";

    public static final Integer CALL_TIME_EXCEPTION_CODE=10021;
    public static final String CALL_TIME_EXCEPTION_MSG="非外呼时段，禁止外呼 bizserial:%s";

    public static final Integer UID_BLACK_LIST_EXCEPTION_CODE=10022;
    public static final String UID_BLACK_LIST_EXCEPTION_MSG="命中用户禁呼黑名单，禁止外呼 bizserial:%s";

    public static final Integer MOBILE_BLACK_LIST_EXCEPTION_CODE=10023;
    public static final String MOBILE_BLACK_LIST_EXCEPTION_MSG="命中手机禁呼黑名单，禁止外呼 bizserial:%s";

    public static final Integer CHANNEL_CODE_EXIST_EXCEPTION_CODE=10026;
    public static final String CHANNEL_CODE_EXIST_EXCEPTION_MSG="渠道号已存在，请勿重复添加！";

    public static final Integer ONE_CHANNEL_ONE_ACCOUNT_EXCEPTION_CODE=10027;
    public static final String ONE_CHANNEL_ONE_ACCOUNT_EXCEPTION_MSG="同一个渠道下不能存在同名的账号";

    public static final Integer TEMPLATE_NAME_EXIST_EXCEPTION_CODE=10028;
    public static final String TEMPLATE_NAME_EXIST_EXCEPTION_MSG="模板名称重复！";

    public static final Integer TEMPLATE_CODE_EXIST_EXCEPTION_CODE=10029;
    public static final String TEMPLATE_CODE_EXIST_EXCEPTION_MSG="模板代码重复！";

    public static final Integer TEMPLATE_REFERENCE_TEMPLATE_PARAMS_CODE=10030;
    public static final String TEMPLATE_REFERENCE_TEMPLATE_PARAMS_MSG="模版参数被以下模版引用,模版code:%s,不能删除";

    public static final Integer EXTERNAL_PARAM_ISNULL_CODE=10050;
    public static final String EXTERNAL_PARAM_ISNULL_CODE_MSG="上游透传手机号,不能为空，code:%s";

    public static final Integer PARAM_KEY_EXIST_CODE=10031;
    public static final String PARAM_KEY_EXIST_MSG="API标识符已存在";

    public static final Integer PARAM_NAME_EXIST_CODE=10032;
    public static final String PARAM_NAME_EXIST_MSG="参数名称已存在";

    public static final Integer TEMPLATE_PARAMS_NOT_EXIST_CODE=10033;
    public static final String TEMPLATE_PARAMS_NOT_EXIST_MSG="模版参数不存在,非法id:%s";

    public static final Integer CONFIG_KEY_EXCEPTION_CODE=10034;
    public static final String CONFIG_KEY_EXCEPTION_MSG="配置key:%s异常";

    public static final Integer NO_ACCOUNT_ACCORDING_TO_CHANNEL_EXCEPTION_CODE=10035;
    public static final String NO_ACCOUNT_ACCORDING_TO_CHANNEL_EXCEPTION_MSG="根据渠道code:%s，未获取到渠道账号";

    public static final Integer GATEWAY_RESP_PARAM_TRANSFORM_ERROR_CODE=10037;
    public static final String GATEWAY_RESP_PARAM_TRANSFORM_ERROR_MSG="网关返回参数转换异常";

    public static final Integer CHANNEL_WITH_NO_EGRESS=10038;
    public static final String CHANNEL_WITH_NO_EGRESS_MSG="渠道channelcode:%s，未配置录音下载网关";

    public static final Integer QUALITY_ITEM_DEFINE_INFO_ERROR=10039;
    public static final String  QUALITY_ITEM_DEFINE_INFO_ERROR_MSG="质检项添加异常";

    public static final Integer QUALITY_CLASSIFY_EXIST_ERROR_CODE=10040;
    public static final Integer QUALITY_CLASSIFY_NAME_DUPLICATE_ERROR_CODE=10041;

    public static final Integer QUALITY_ILLEGAL_ITEM_EXIST_ERROR_CODE=10042;
    public static final Integer QUALITY_ILLEGAL_ITEM_CODE_DUPLICATE_ERROR_CODE=10043;
    public static final Integer QUALITY_ILLEGAL_ITEM_NAME_DUPLICATE_ERROR_CODE=10044;

    public static final Integer QUALITY_SELF_PARAM_EXIST_ERROR_CODE=10045;
    public static final Integer QUALITY_SELF_PARAM_SCENE_CODE_ERROR_CODE=10046;
    public static final Integer QUALITY_SELF_PARAM_ENUM_VALUES_ERROR_CODE=10047;

    public static final Integer QUALITY_ITEM_CODENAME_DUPLICATE_ERROR_CODE=10048;
    public static final Integer QUALITY_ITEM_NOT_EXIST_ERROR_CODE= 10049;

    public static final Integer QUALITY_PROCESS_NOT_CONFIG_ERROR_CODE=10050;
    public static final String QUALITY_PROCESS_NOT_CONFIG_ERROR_MSG= "质检单BPM流程参数未配置";
    public static final Integer QUALITY_PROCESS_START_ERROR_CODE=10051;

    public static final Integer INSERT_SMS_OR_WECHAT_DETAIL_ERROR_CODE=10052;
    public static final String INSERT_SMS_OR_WECHAT_DETAIL_ERROR_MSG= "插入短信或微信详情失败";

    public static final Integer ADD_COMPENSATION_SUCCESS_ERROR_CODE=10053;
    public static final String ADD_COMPENSATION_SUCCESS_ERROR_MSG= "加入补偿成功表失败";

    public static final Integer DELETE_COMPENSATION_ERROR_CODE=10054;
    public static final String DELETE_COMPENSATION_ERROR_MSG= "删除补偿表失败";

    public static final Integer WORK_PHONE_MSG_ERROR_CODE=10400;
    public static final String  WORK_PHONE_MSG_ERROR_CODE_MSG="手机号码不能为空";

    public static final Integer SYSTEM_ERROR_CODE=1000001;
    public static final String  SYSTEM_ERROR_MSG="系统内部错误";

    public static final Integer EXTERNAL_CALL_FAILED_CODE=10055;
    public static final String  EXTERNAL_CALL_FAILED_MSG="外部调用失败";

    public static final Integer AI_SMS_STRATEGY_TEMPLATE_BIZKEY_EXIST_EXCEPTION_CODE=10057;
    public static final String AI_SMS_STRATEGY_TEMPLATE_BIZKEY_EXIST_EXCEPTION_MSG="已存在经营计划编号，您可在交互短信策略模版页输入经营计划编号进行查询！";

    public static final Integer ADD_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE=10058;
    public static final String ADD_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG="添加短信策略模板失败！";
    public static final Integer ADD_AI_SMS_STRATEGY_TEMPLATE_BIZKEY_CODE=10059;
    public static final String ADD_AI_SMS_STRATEGY_TEMPLATE_BIZKEY_MSG="计划编号不属于机器人管理平台！";

    public static final Integer UPDATE_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE=10060;
    public static final String UPDATE_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG="编辑短信策略模板失败！";

    public static final Integer DEL_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE=10061;
    public static final String DEL_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG="删除短信策略模板失败！";

    public static final Integer AI_SMS_CANVAS_STATUS_EXCEPTION_CODE=10062;
    public static final String AI_SMS_CANVAS_STATUS_EXCEPTION_MSG="该计划未下线，请下线后再删除！";

    public static final Integer AI_SMS_STRATEGY_TEMPLATE_SUCCESS_CODE=200;
    public static final String AI_SMS_STRATEGY_TEMPLATE_SUCCESS_MSG="配置完成！";
    public static final String AI_SMS_STRATEGY_TEMPLATE_DELETE_MSG="删除成功！";
    public static final String AI_SMS_STRATEGY_TEMPLATE_EDIT_MSG="编辑成功！";

    public static final Integer AI_SMS_PERIOD_TIME_EXCEPTION_CODE=10063;
    public static final String AI_SMS_PERIOD_TIME_EXCEPTION_MSG="有效期截止时间已过期！";
    public static final Integer PARAM_REQUIRED_CODE=10064;
    public static final String PARAM_REQUIRED_MSG="非强校验时异常默认值不能为空";

    // 电销AI外呼通知中心定义的异常状态码
    public static final String DX_AI_CALL_ERROR_CODE_1="204";
    public static final String DX_AI_CALL_ERROR_CODE_1_MSG="%s；经营计划接口异常或该经营计划状态非法";
}
