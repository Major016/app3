package cn.caijiajia.aresplus.dto.common;

/**
 * @author wudi
 */
public interface ErrorResponseConstant {
    /**
     * 通用错误返回
     */
    Integer COMMON_CODE = 10000000;

    // 登录用户相关
    Integer USER_AUTO_USER_DATA_NULL_CODE = 15000001;
    String USER_AUTO_USER_DATA_NULL_MSG = "错误，用户信息缺失！";
    String USER_NOT_EXISTS_MSG = "您好，此用户不存在！";
    String PARAM_ERROR_MSG = "请求参数错误，请检查后，重试！";
    Integer USER_AUTO_USER_DATA_ERROR_CODE = 15000002;
    String USER_AUTO_USER_DATA_ERROR_MSG = "您的登录信息有误，请尝试重新登录！";
    Integer USER_AUTO_LOGOUT_CODE = 15000003;
    String USER_AUTO_LOGOUT_MSG = "用户长时间无操作，系统退出";
    Integer REQUEST_API_TIMEOUT_CODE = 15000004;
    String REQUEST_API_TIMEOUT_MSG = "系统请求超时，请稍后再试！";
    String PASSWORD_IS_IDENTICAL_MSG =  "新旧密码一致，请重新输入!";
    String PASSWORD_IS_NOT_IDENTICAL_MSG =  "原始密码错误，请重新输入!";
    String PASSWORD_IS_IDENTICAL_OLD_MSG =  "不能与最近3次密码相同!";
    String BUSY_OPERATION_MSG = "操作过于频繁，请稍后重试！";
    String DATA_ERROR_MSG = "数据不存在！";

    String COMMON_BUSY_OPERATION_MSG = "当前操作繁忙，请稍后再试！";

    Integer PERSON_REQ_ERROR_CODE = 15000005;
    String PERSON_REQ_ERROR_MSG = "新建规则配置，请求必须参数缺失，请补全!";

    Integer PERSON_REQ_DETAIL_ERROR_CODE = 15000006;
    String PERSON_REQ_DETAIL_ERROR_MSG = "缺失任意规则配置子项目，请补全!";

    Integer PERSON_REQ_BATCH_ERROR_CODE = 15000007;
    String PERSON_REQ_BATCH_ERROR_MSG = "规则停用，输入规则为空，请补全!";

    Integer PERSON_REQ_REPEAT_ERROR_CODE = 15000008;
    String PERSON_REQ_REPEAT_ERROR_MSG = "存在重复的规则配置";

    Integer LOGIN_USER_NAME_ERROR_CODE = 15000009;
    String LOGIN_USER_NAME_ERROR_MSG = "用户名或密码错误!";

    Integer REAL_NAME_ERROR_CODE = 15000010;
    String REAL_NAME_ERROR_MSG = "姓名获取异常，请检查用户名或联系运营！";

    Integer PERSON_EXEC_RULE_TYPE_ERROR_CODE = 15000020;
    String PERSON_EXEC_RULE_TYPE_ERROR_MSG = "规则码调整非法";

    Integer PERSON_EXEC_RULE_TYPE_NULL_CODE = 15000021;
    String PERSON_EXEC_RULE_TYPE_NULL_MSG = "规则码调整非法";

    Integer PERSON_EXCEL_TYPE_ERROR_CODE = 15000031;
    String PERSON_EXCEL_TYPE_ERROR_MSG = "未知的排班类型";

    Integer PERSON_EXCEL_UPLOAD_ERROR_CODE = 15000032;
    String PERSON_EXCEL_UPLOAD_ERROR_MSG = "上传Excel至oss失败!";

    Integer DATA_AUTH_ERROR_CODE = 10000014;
    String DATA_AUTH_ERROR_MSG = "您暂无权限操作！";

    Integer ASYNC_DATA_NOT_READY_CODE = 15000015;
    String ASYNC_DATA_NOT_READY_MSG = "未获取到结果，请重新操作！";

    public static Integer PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_CODE = 15000101;
    public static String PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_MSG = "规则调用生效时间异常";
    public static Integer PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_CODE = 15000102;
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_MSG = "规则调用主办人个数超限制";
    public static Integer PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_CODE = 15000103;
    public static String PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_MSG = "规则调用替补人未选择";
    public static Integer PERSON_MGM_TASK_USER_STATUS_ERROR_CODE = 15000104;
    public static String PERSON_MGM_TASK_USER_STATUS_ERROR_MSG = "所选用户中包含离职员工，不可进行在职管理。";
    public static Integer PERSON_MGM_TASK_STATUS_ERROR_CODE = 15000105;
    public static String PERSON_MGM_TASK_STATUS_ERROR_MSG = "不能对某人同时发起同类型的未完成的变更任务";
    public static Integer PERSON_MGM_TASK_DATA_AUTH_ERROR_CODE = 15000106;
    public static String PERSON_MGM_TASK_DATA_AUTH__ERROR_MSG = "发起人不可对非本机构或非其下子机构的主办人员发起调整！";
    public static Integer PERSON_MGM_TASK_PARAMETER_VALID_ERROR_CODE = 15000107;
    public static String PERSON_MGM_TASK_PARAMETER_VALID__ERROR_MSG = "执行项入参校验失败";
    public static Integer PERSON_MGM_TASK_RULE_NULL_ERROR_CODE = 15000108;
    public static String PERSON_MGM_TASK_RULE_NULL_ERROR_MSG = "规则为空";
    public static Integer PERSON_MGM_RULE_CONFIG_TYPE_ENUM_ERROR_CODE = 15000109;
    public static String PERSON_MGM_RULE_CONFIG_TYPE_ENUM_ERROR_MAG = "错误的规则配置类型";
    public static Integer PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_CODE = 15000110;
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_MSG = "递补规则场景下，主办人员不可多选！请更换规则或重新选择用户！";
    public static Integer PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_CODE = 15000111;
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_MSG = "主办人和替补人不能是同一个人";
    public static Integer PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_CODE = 15000112;
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_MSG = "主办人未选择";
    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE = 15000113;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG = "规则项配置值存在空值";
    public static Integer PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_CODE = 15000114;
    public static String PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_MSG = "规则项为空";
    public static Integer PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_CODE = 15000115;
    public static String PERSON_MGM_TASK_DATE_BEFORE_NOW_ERROR_MSG = "不可填写历史日期！";
    public static Integer PERSON_MGM_TASK_EXCHANGE_DATE_EQ_ERROR_CODE = 15000116;
    public static String PERSON_MGM_TASK_EXCHANGE_DATE_EQ_ERROR_MSG = "换班日期不可相同";
    public static Integer PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_CODE = 15000117;
    public static String PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_MSG = "规则项code不存在";
    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_CODE = 15000118;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_MSG = "规则项configValue格式错误";
    public static Integer PERSON_MGM_TASK_CONFIG_CLASS_NOT_FOUND_ERROR_CODE = 15000119;
    public static String PERSON_MGM_TASK_CONFIG_CLASS_NOT_FOUND_ERROR_MSG = "规则项配置类不存在";
    public static Integer PERSON_MGM_TASK_CONFIG_CHECK_ERROR_CODE = 15000120;
    public static String PERSON_MGM_TASK_CONFIG_CHECK_ERROR_MSG = "规则项configValue校验不通过";
    public static Integer PERSON_MGM_TASK_DATE_COMPARE_ERROR_CODE = 15000121;
    public static String PERSON_MGM_TASK_DATE_COMPARE_ERROR_MSG = "开始时间必须大于等于结束时间";
    public static Integer PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE = 15000120;
    public static String PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG = "主办人员字段内容输入不合法，请使用系统中的用户名！";
    public static Integer PERSON_MGM_TASK_DATE_TIME_BEFORE_NOW_ERROR_CODE = 15000121;
    public static String PERSON_MGM_TASK_DATE_TIME_BEFORE_NOW_ERROR_MSG = "不可选择现在之前的时间";
    public static Integer PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE = 15000122;
    public static String PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG = "提交日期中存在主办人员无班表情况！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_USER_EMPTY_ERROR_CODE = 15000123;
    public static String PERSON_MGM_TASK_SCHEDULE_USER_EMPTY_ERROR_MSG = "提交文件中用户名为空";
    public static Integer PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE = 15000124;
    public static String PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG = "参数内容校验失败";
    public static Integer PERSON_MGM_TASK_SCHEDULE_OVERTIME_DAYS_OUTBOUND_ERROR_CODE = 15000125;
    public static String PERSON_MGM_TASK_SCHEDULE_OVERTIME_DAYS_OUTBOUND_ERROR_MSG = "申请的加班天数，不能超过申请天数限制范围！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_CODE = 15000126;
    public static String PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_MSG = "申请的日期中，原班表含有全天排班、加班或休假的情况，不允许申请加班！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_DAYS_OUTBOUND_ERROR_CODE = 15000127;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_DAYS_OUTBOUND_ERROR_MSG = "申请的请假天数，不能超过申请天数限制范围！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_CODE = 15000128;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_MSG = "申请的日期中，原班表含有加班或全天休假的情况，不允许申请请假！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_CODE = 15000129;
    public static String PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_MSG = "申请的日期中，原班表未含有加班的情况，不允许申请取消加班！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_CODE = 15000130;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_MSG = "申请的日期中，原班表未含有休假的情况，不允许申请取消请假！";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_ERROR_CODE = 15000131;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_ERROR_MSG = "「备注」输入框不能填写”加班“";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_LENGTH_ERROR_CODE = 15000132;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_REMARK_LENGTH_ERROR_MSG = "「备注」输入框长度10个字";
    public static Integer PERSON_MGM_TASK_REASON_LENGTH_ERROR_CODE = 15000133;
    public static String PERSON_MGM_TASK_REASON_LENGTH_ERROR_MSG = "「理由」最多支持200个字";
    public static Integer PERSON_MGM_BPM_CODE_ERROR_CODE = 15000134;
    public static String PERSON_MGM_BPM_CODE_ERROR_MSG = "bpm流程不存在";
    public static Integer PERSON_MGM_BPM_CREATE_USER_ERROR_CODE = 15000135;
    public static String PERSON_MGM_BPM_CREATE_USER_ERROR_MSG = "申请人在系统中不存在";
    public static Integer PERSON_MGM_BPM_CREATE_ERROR_CODE = 15000136;
    public static String PERSON_MGM_BPM_CREATE_ERROR_MSG = "BPM流程发起异常";
    public static Integer PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_CODE = 15000137;
    public static String PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_MSG = "生成班表下载地址异常";
    public static Integer PERSON_MGM_TASK_EFFECTIVE_TIME_ERROR_CODE = 15000138;
    public static String PERSON_MGM_TASK_EFFECTIVE_TIME_ERROR_MSG = "生效时间不在限制区间内";
    public static Integer PERSON_MGM_TASK_EFFECTIVE_TIME_EMPTY_ERROR_CODE = 15000139;
    public static String PERSON_MGM_TASK_EFFECTIVE_TIME_EMPTY_ERROR_MSG = "生效时间为空";
    public static Integer PERSON_MGM_TASK_MUTI_DATE_ERROR_CODE = 15000140;
    public static String PERSON_MGM_TASK_MUTI_DATE_ERROR_MSG = "人员和日期不可都相同";

    public static Integer PERSON_MGM_TASK_EXCEL_PARAS_ERROR_CODE = 15000201;
    public static String PERSON_MGM_TASK_EXCEL_PARAS_ERROR_MSG = "文件解析失败,请重新上传";

    public static Integer PERSON_MGM_TASK_EXCEL_DATA_ERROR_CODE = 15000202;
    public static String PERSON_MGM_TASK_EXCEL_DATA_ERROR_MSG = "文件数据转换有误,请确保数据正确性";

    public static Integer PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE = 15000203;
    public static String PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG = "EXCEL 解析异常，未知错误";

    public static Integer PERSON_MGM_TASK_EXCEL_CHECK_ERROR_CODE = 15000204;
    public static String PERSON_MGM_TASK_EXCEL_CHECK_ERROR_MSG = "EXCEL 内容解析异常，请保证内容正确性";

    public static Integer PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE = 15000205;
    public static String PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG = "文件下载异常！";

    public static Integer PERSON_MGM_TASK_DATA_PARAS_ERROR_CODE = 15000206;
    public static String PERSON_MGM_TASK_DATA_PARAS_ERROR_MSG = "文件上传在检验日期业务逻辑时，发生日期转换异常！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_NULL_CODE = 15000207;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_NULL_MSG = "【文件上传】规则配置不存在日期限制！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_ERROR_CODE = 15000208;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_ERROR_MSG = "【文件上传】规则配置日期范围时间转换日常！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_ILLEGAL_CODE = 15000209;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_ILLEGAL_MSG = "【文件上传】规则配置日期范围不合法！";

    public static Integer PERSON_MGM_TASK_STOP_NULL_CODE = 15000401;
    public static String PERSON_MGM_TASK_STOP_NULL_MSG = "传入停止任务id为空";

    public static Integer PERSON_MGM_TASK_INFO_NULL_CODE = 15000402;
    public static String PERSON_MGM_TASK_INFO_NULL_MSG = "任务执行明细为空";

    public static Integer PERSON_MGM_TASK_FILE_NULL_CODE = 15000403;
    public static String PERSON_MGM_TASK_FILE_NULL_MSG = "不存在上传文件信息！";

    public static Integer PERSON_MGM_TASK_FILE_ERROR_CODE = 15000404;
    public static String PERSON_MGM_TASK_FILE_ERROR_MSG = "OSS文件下载失败！";

    public static Integer PERSON_MGM_STATUS_ERROR_CODE = 15000405;
    public static String PERSON_MGM_STATUS_ERROR_MSG = "停止任务运行失败！任务状态不合法";

    public static Integer PERSON_STOP_TASK_ERROR_CODE = 15000406;
    public static String PERSON_STOP_TASK_ERROR_MSG = "用户手动终止任务！";

    Integer PERSON_ATTACH_UPLOAD_ERROR_CODE = 15000501;
    String PERSON_ATTACH_UPLOAD_ERROR_MSG = "附件上传失败!";

    Integer FILE_UPLOAD_SIZE_LIMIT_ERROR_CODE = 15000502;
    String FILE_UPLOAD_SIZE_LIMIT_ERROR_MSG = "文件大小超出限制!";

    // 全量扣款相关
    public static Integer MANUAL_BATCH_DEDUCT_PROCESSING_TIME_FORMAT_ERROR_CODE = 15001001;
    public static String MANUAL_BATCH_DEDUCT_PROCESSING_TIME_FORMAT_ERROR_MSG = "扣款起始时间系统参数配置的格式有误";

    public static Integer MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_FORMAT_ERROR_CODE = 15001002;
    public static String MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_FORMAT_ERROR_MSG = "每日可扣款次数常量配置的格式有误";

    public static Integer MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_FORMAT_ERROR_CODE = 15001003;
    public static String MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_FORMAT_ERROR_MSG = "扣款操作间隔分钟常量配置的格式有误";

    public static Integer MANUAL_BATCH_DEDUCT_EFFECTIVE_TIME_ERROR_CODE = 15001004;
    public static String MANUAL_BATCH_DEDUCT_EFFECTIVE_TIME_ERROR_MSG = "此时间段不可操作扣款";

    public static Integer MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_LIMIT_ERROR_CODE = 15001005;
    public static String MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_LIMIT_ERROR_MSG = "您今日可操作次数为0";

    public static Integer MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_LIMIT_ERROR_CODE = 15001006;
    public static String MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_LIMIT_ERROR_MSG = "距离上一次操作时间不足？分钟，请稍后再试！";

    public static Integer MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_CODE = 15001007;
    public static String MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_MSG = "无可批扣案件";

    public static Integer MANUAL_BATCH_DEDUCT_LOAN_EMPTY_ERROR_CODE = 15001008;
    public static String MANUAL_BATCH_DEDUCT_LOAN_EMPTY_ERROR_MSG = "无可批扣订单";

    Integer MANUAL_BATCH_DEDUCT_PROCESSING_TIME_MISS_ERROR_CODE = 15001009;
    String MANUAL_BATCH_DEDUCT_PROCESSING_TIME_MISS_ERROR_MSG = "发起时间范围配置缺失，请联系配置人员！";

    // 短信发送相关
    public static Integer SMS_SEND_PERSON_CONTACT_NOT_EXISTS_ERROR_CODE = 15003001;
    public static String SMS_SEND_PERSON_CONTACT_NOT_EXISTS_ERROR_MSG = "联系人不存在，不能发送短信！";

    public static Integer SMS_SEND_CONTACT_TYPE_NOT_MOBILE_ERROR_CODE = 15003002;
    public static String SMS_SEND_CONTACT_TYPE_NOT_MOBILE_ERROR_MSG = "号码类型非手机，不能发送短信！";

    public static Integer SMS_SEND_TOUCH_RED_ALERT_ERROR_CODE = 15003003;
    public static String SMS_SEND_TOUCH_RED_ALERT_ERROR_MSG = "在红警名单里，不能添加！";

    public static Integer SMS_SEND_CUSTOMER_NOT_EXISTS_ERROR_CODE = 15003004;
    public static String SMS_SEND_CUSTOMER_NOT_EXISTS_ERROR_MSG = "未查询到客户信息！";

    public static Integer SMS_SEND_TEMPLATE_NOT_EXISTS_ERROR_CODE = 15003005;
    public static String SMS_SEND_TEMPLATE_NOT_EXISTS_ERROR_MSG = "未查询到您要发送的模板！";

    public static Integer SMS_SEND_TEMPLATE_SEND_LIMIT_ERROR_CODE = 15003006;
    public static String SMS_SEND_TEMPLATE_SEND_LIMIT_ERROR_MSG = "该模板发送次数超限！";

    public static Integer SMS_SEND_CUSTOMER_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_CODE = 15003007;
    public static String SMS_SEND_CUSTOMER_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_MSG = "未配置客户发送短信数量限制！";

    public static Integer SMS_SEND_CUSTOMER_SEND_LIMIT_ERROR_CODE = 15003008;
    public static String SMS_SEND_CUSTOMER_SEND_LIMIT_ERROR_MSG = "该客户发送次数超限！";

    public static Integer SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_CODE = 15003009;
    public static String SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_CONFIG_NOT_EXISTS_ERROR_MSG = "未配置客户和号码发送短信数量限制！";

    public static Integer SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_ERROR_CODE = 15003010;
    public static String SMS_SEND_CUSTOMER_MOBILE_SEND_LIMIT_ERROR_MSG = "该客户此联系号码发送次数超限！";

    public static Integer SMS_SEND_CUSTOMER_AOCHUANG_SEND_LIMIT_ERROR_CODE = 15003011;
    public static String SMS_SEND_CUSTOMER_AOCHUANG_SEND_LIMIT_ERROR_MSG = "该客户小手机渠道发送短信超限！";

    public static Integer SMS_SEND_CUSTOMER_TYPE_TEMPLATE_CONTENT_EMPTY_ERROR_CODE = 15003012;
    public static String SMS_SEND_CUSTOMER_TYPE_TEMPLATE_CONTENT_EMPTY_ERROR_MSG = "发送自定义模板短信，模板内容不能为空！";

    public static Integer SMS_SEND_KEY_WORD_CONFIG_NOT_EXISTS_ERROR_CODE = 15003013;
    public static String SMS_SEND_KEY_WORD_CONFIG_NOT_EXISTS_ERROR_MSG = "管理员未配置违规关键字或者违规关键字未启用！";

    public static Integer SMS_SEND_KEY_WORD_CONFIG_SECOND_LEVEL_NOT_EXISTS_ERROR_CODE = 15003014;
    public static String SMS_SEND_KEY_WORD_CONFIG_SECOND_LEVEL_NOT_EXISTS_ERROR_MSG = "二级违规关键字未配置！";

    public static Integer SMS_SEND_TOUCH_KEY_WORD_ERROR_CODE = 15003015;
    public static String SMS_SEND_TOUCH_KEY_WORD_ERROR_MSG = "短信内容命中违规关键字:";

    public static Integer SMS_SEND_SYSTEM_ERROR_CODE = 15003016;
    public static String SMS_SEND_SYSTEM_ERROR_MSG = "发送短信异常";

    public static Integer SMS_SEND_TIMEOUT_ERROR_CODE = 15003017;
    public static String SMS_SEND_TIMEOUT_ERROR_MSG = "系统忙不过来，请稍后重试";

    public static Integer SMS_SEND_STRATEGY_REFUSE_ERROR_CODE = 15003018;
    public static String SMS_SEND_STRATEGY_REFUSE_ERROR_MSG = "短信发送策略拒绝";

    public static Integer SMS_SEND_AOCHUANG_ACCOUNT_NOT_EXISTS_ERROR_CODE = 15003019;
    public static String SMS_SEND_AOCHUANG_ACCOUNT_NOT_EXISTS_ERROR_MSG = "未配置对应工作手机账号";


    public static Integer SMS_TEMPLATE_EMPTY_ERROR_CODE = 15003020;
    public static String SMS_TEMPLATE_EMPTY_ERROR_MSG = "该客户未匹配到短信模版，请联系系统运营人员！";

    public static Integer SMS_TEMPLATE_CONTACT_NOT_EXISTS_ERROR_CODE = 15003021;
    public static String SMS_TEMPLATE_CONTACT_NOT_EXISTS_ERROR_MSG = "联系人不存在";

    public static Integer SMS_TEMPLATE_CASE_NOT_EXISTS_ERROR_CODE = 15003022;
    public static String SMS_TEMPLATE_CASE_NOT_EXISTS_ERROR_MSG = "案件不存在";

    public static Integer SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_CODE= 15003023;

    public static String SMS_TEMPLATE_STRATEGY_REFUSE_ERROR_MSG= "策略返回异常";


    public static final Integer GATEWAY_RESP_PARAM_TRANSFORM_ERROR_CODE = 10037;
    public static final String GATEWAY_RESP_PARAM_TRANSFORM_ERROR_MSG = "网关返回参数转换异常";

    public static Integer UPLOAD_FILE_ERROR_CODE = 15002001;
    public static String UPLOAD_FILE_ERROR_MSG = "文件上传失败";
    String FILE_CREATE_ERROR_MSG = "文件创建失败";

    public static Integer NOTARY_INFO_STATUS_ERROR_CODE = 15002002;

    public static String NOTARY_INFO_STATUS_ERROR_MSG = "该笔业务当前状态不支持材料的补充！";

    public static Integer NOTARY_FILE_UPLOAD_ERROR_CODE = 15002004;

    public static String NOTARY_FILE_UPLOAD_ERROR_MSG = "「文件上传」接口调用失败，请联系管理人员！";

    public static Integer NOTARY_INFO_NOT_EXISTS_ERROR_CODE = 15002005;

    public static String NOTARY_INFO_NOT_EXISTS_ERROR_MSG = "公证信息未查到！";

    public static Integer NOTARY_CASE_NOT_EXISTS_ERROR_CODE = 15002006;

    public static String NOTARY_CASE_NOT_EXISTS_ERROR_MSG = "案件未查到！";

    public static Integer NOTARY_FILE_PREVIEW_ERROR_CODE = 15002007;

    public static String NOTARY_FILE_PREVIEW_ERROR_MSG = "文件预览异常！";

    public static Integer NOTARY_SMS_SEND_ERROR_CODE = 15002008;

    public static String NOTARY_SMS_SEND_ERROR_MSG = "赋强公证通知消息补发失败，请稍后重试！";

    public static Integer NOTARY_QUERY_BILL_ERROR_CODE = 15002009;

    public static String NOTARY_QUERY_BILL_ERROR_MSG = "账单信息未查到！";

    public static Integer NOTARY_IS_NOT_EXISTS_ERROR_CODE = 15002010;

    public static String NOTARY_IS_NOT_EXISTS_ERROR_MSG = "未查询到该笔公证订单！";

    public static Integer NOTARY_INFO_SMS_SEND_STATUS_ERROR_CODE = 15002011;

    public static String NOTARY_INFO_SMS_SEND_STATUS_ERROR_MSG = "该笔业务当前状态不支持补发短信！";

    public static Integer NOTARY_QUERY_STATUS_ERROR_CODE = 15002012;

    public static String NOTARY_QUERY_STATUS_ERROR_MSG = "公证进展查询失败！";

    // 赋强公证相关
    public static Integer NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_CODE = 1500301;

    public static String NOTARY_BUSINESS_NO_NOT_EXISTS_ERROR_MSG = "公证业务编号不存在！";

    public static Integer NOTARY_CREATE_EBILE_FAIL_CODE = 1500302;

    public static String NOTARY_CREATE_EBILE_FAIL_MSG = "生成电子账单失败！";

    public static String NOTARY_CREATE_CONTRACT_FAIL_MSG = "执行生成协议单失败！";


    public static Integer LOAN_CONTRACT_ERROR_CODE = 1500303;
    public static String LOAN_CONTRACT_ERROR_MSG = "借款协议获取失败";


    public static Integer CONTRACT_UPLOAD_ERROR_CODE = 1500304;
    public static String CONTRACT_UPLOAD_ERROR_MSG = "协议上传失败";

    public static Integer GUARANTEE_CONTRACT_ERROR_CODE = 1500305;
    public static String GUARANTEE_CONTRACT_ERROR_MSG = "担保协议获取失败";

    public static Integer NOTARY_EXECUTE_STATUS_ERROR_CODE = 1500306;
    public static String NOTARY_EXECUTE_STATUS_ERROR_MSG = "该笔业务当前状态不允许发起公证执行";


    public static Integer NOTARY_NO_ORDER_ERROR_CODE = 1500307;
    public static String NOTARY_NO_ORDER_ERROR_MSG = "无订单可办理此业务。";

    public static Integer NOTARY_NO_MAX_STOP_DAY = 1500308;
    public static String NOTARY_NO_MAX_STOP_DAY_MSG = "停催天数不能超过计控天数上限({}天)";

    public static Integer REUDCT_USER_RULE_IS_NULL_CODE = 150038;
    public static String REUDCT_USER_RULE_IS_NULL_MSG = "用户规则码未配置！";

    public static Integer REUDCT_RULE_MONTH_DATA_IS_NULL_CODE = 150039;
    public static String REUDCT_RULE_MONTH_DATA_IS_NULL_MSG = "规则码月度数据未配置！";

    public static Integer REUDCT_CUSTOMER_IS_EXISTS_CODE = 150040;
    public static String REUDCT_CUSTOMER_IS_EXISTS_MSG = "减免申请中，请勿重复发起申请！";

    public static Integer REUDCT_DEPARTMENT_IS_NOT_EXISTS_CODE = 150041;
    public static String REUDCT_DEPARTMENT_IS_NOT_EXISTS_MSG = "机构不存在！";

    public static Integer REUDCT_FILE_UPLOAD_ERROR_CODE = 150042;
    public static String REUDCT_FILE_UPLOAD_ERROR_MSG = "文件上传异常！";

    public static Integer REUDCT_APPLY_ERROR_CODE = 150043;
    public static String REUDCT_APPLY_ERROR_MSG = "发起减免申请异常，请联系管理员！";
    public static Integer REUDCT_FILE_IS_NOT_EXISTS_CODE = 150044;
    public static String REUDCT_FILE_IS_NOT_EXISTS_MSG = "文件不存在！";
    public static Integer REUDCT_CUSTOMER_IS_NOT_EXISTS_CODE = 150045;
    public static String REUDCT_CUSTOMER_IS_NOT_EXISTS_MSG = "客户不存在！";

    public static Integer REUDCT_DEPT_TYPE_IS_ERROR_CODE = 150046;
    public static String REUDCT_DEPT_TYPE_IS_ERROR_MSG = "机构类型不正确！";

    public static Integer REUDCT_GET_HANDLE_AMOUNT_ERROR_CODE = 150047;
    public static String REUDCT_GET_HANDLE_AMOUNT_ERROR_MSG = "查询经办额度异常！";

    public static Integer REUDCT_SPECIAL_ADJUEST_FILE_IS_NULL_CODE = 150048;
    public static String REUDCT_SPECIAL_ADJUEST_FILE_IS_NULL_MSG = "特殊减免需上传附件！";

    public static Integer REUDCT_WIN_NULL_CODE = 150049;
    public static String REUDCT_WIN_NULL_MSG = "不在减免时间窗口！";

    public static Integer REUDCT_USER_UID_IS_NULL_CODE = 150050;
    public static String REUDCT_USER_UID_IS_NULL_MSG = "经办uid为空！";

    public static Integer REUDCT_FILE_SOURCE_ERROR_CODE = 150051;
    public static String REUDCT_FILE_SOURCE_ERROR_MSG = "附件来源不正确！";
    public static Integer REUDCT_FILE_DOWNLOAD_ERROR_CODE = 150052;
    public static String REUDCT_FILE_DOWNLOAD_ERROR_MSG = "文件下载失败！";


    public static Integer REUDCT_TIME_WIN_IS_NULL_CODE = 150053;
    public static String REUDCT_TIME_WIN_IS_NULL_MSG = "时间窗口未配置！";


    public static Integer REUDCT_TIME_WIN_FMORT_ERROR_CODE = 150053;
    public static String REUDCT_TIME_WIN_FMORT_ERROR_MSG = "时间窗口格式不正确！";

    public static Integer REUDCT_AMOUNT_ERROR_CODE = 150054;
    public static String REUDCT_AMOUNT_ERROR_MSG = "减免额度填写不正确，请重新填写！";

    public static Integer REUDCT_AMOUNT_INFO_ERROR_CODE = 150055;
    public static String REUDCT_AMOUNT_INFO_ERROR_MSG = "查询额度数据失败！";

    public static Integer REDUCTION_DESC_XSS_CODE = 150070;
    public static String REDUCTION_DESC_XSS_MSG = "减免说明包含脚本语言，请重新输入！";

    Integer REDUCTION_RULE_CODE_ERROR_CODE = 150037;
    String REDUCTION_RULE_CODE_ERROR_MSG = "无该队列案件减免额度";

    public static Integer NEGOTIATE_REPAYMENT_IS_EXISTS_ERROR_CODE = 150056;

    public static String NEGOTIATE_REPAYMENT_IS_EXISTS_ERROR_MSG = "未查询到协商还款信息";

    public static Integer NEGOTIATE_NOTARY_APPLYED_ERROR_CODE = 150057;

    public static String NEGOTIATE_NOTARY_APPLYED_ERROR_MSG = "订单已在赋强公证流程中";

    public static Integer NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_CODE = 150058;

    public static String NEGOTIATE_NOT_SUPPORT_NOTARY_ERROR_MSG = "该订单不支持赋强公证";

    public static Integer NEGOTIATE_REPAYMENT_UNPAID_AMOUNT_ERROR_CODE = 150059;

    public static String NEGOTIATE_REPAYMENT_UNPAID_AMOUNT_ERROR_MSG = "订单欠款总额与提交申请时不一致";

    public static Integer NEGOTIATE_REPAYMENT_PLAN_IS_NOT_EXISTS_ERROR_CODE = 150060;

    public static String NEGOTIATE_REPAYMENT_PLAN_IS_NOT_EXISTS_ERROR_MSG = "未查询到还款计划";

    public static Integer NEGOTIATE_ORDER_INFO_IS_NULL_ERROR_CODE = 150061;

    public static String NEGOTIATE_ORDER_INFO_IS_NULL_ERROR_MSG = "客户订单信息查询为空";

    public static Integer NEGOTIATE_ORDER_TRIAL_ERROR_CODE = 150062;

    public static String NEGOTIATE_ORDER_TRIAL_ERROR_MSG = "试算订单成分异常";

    public static Integer NEGOTIATE_CONTRACT_IS_NOT_EXISTS_ERROR_CODE = 150063;

    public static String NEGOTIATE_CONTRACT_IS_NOT_EXISTS_ERROR_MSG = "未查询到协议";

    public static Integer NEGOTIATE_LOAN_IS_NOT_EXISTS_ERROR_CODE = 150064;

    public static String NEGOTIATE_LOAN_IS_NOT_EXISTS_ERROR_MSG = "未查到借款协议";

    public static Integer NEGOTIATE_LOAN_IS_MORE_ERROR_CODE = 150065;

    public static String NEGOTIATE_LOAN_IS_MORE_ERROR_MSG = "存在多份借款协议";

    public static Integer NEGOTIATE_GUARANTEE_IS_NOT_EXISTS_ERROR_CODE = 150066;

    public static String NEGOTIATE_GUARANTEE_IS_NOT_EXISTS_ERROR_MSG = "未查到融担协议";

    public static Integer NEGOTIATE_GUARANTEE_IS_MORE_ERROR_CODE = 150067;

    public static String NEGOTIATE_GUARANTEE_IS_MORE_ERROR_MSG = "存在多份融担协议";

    public static Integer NEGOTIATE_NOTARY_APPLY_ERROR_MSG_CODE = 150068;

    public static Integer REDUCTION_NOTARY_APPLY_ERROR_MSG_CODE = 150069;


    public static String NEGOTIATE_NOTARY_APPLY_ERROR_MSG = "赋强公证申请失败";


    public static String NOTARY_ESIGN_ERROR_MSG = "赋强公证申请失败";


    public static Integer NOTARY_EXECUTE_CONTRACT_FAIL_CODE = 150069;

    Integer REDUCTION_STRATEGY_AMOUNT_ERROR_CODE = 150071;
    String REDUCTION_STRATEGY_AMOUNT_ERROR_MSG = "贷后策略减免额度获取失败!";

    public static String NOTARY_EXECUTE_CONTRACT_FAIL_MSG = "校验不通过,已结清当期应还金额不等当期实还金额";
    public static String NOTARY_EXECUTE_CONTRACT_FAIL_MSG1 = "校验不通过,每期应还金额不等应还本金，应还利息，应还罚息之和";

    String CALCULATE_TOTAL_UNPAID_AMT_ERROR = "获取客户剩余未还总额失败，请稍后重试！";

    String TOTAL_UNPAID_AMT_ZERO_ERROR = "客户已结清，请刷新页面查看！";

    public static Integer AI_ASSIST_STRATEGY_ERROR_CODE = 150155;
    public static String AI_ASSIST_STRATEGY_ERROR_MSG = "AI辅助策略异常:";


    public static Integer AI_ASSIST_CONFIG_ERROR_CODE = 150156;
    public static String AI_ASSIST_CONFIG_ERROR_MSG = "AI辅助配置异常:";

    public static Integer AI_ASSIST_OPERATE_ERROR_CODE = 150157;


    public static String AI_ASSIST_OPERATE_TIME_ERROR_MSG = "请在%s-%s期间发起AI辅助！";

    public static String AI_ASSIST_OPERATE_LIMIT_NUM_ERROR_MSG = "您在一定时间范围内发起超过数量规定的AI辅助任务，请稍后发起！";

    public static String AI_ASSIST_OPERATE_SUCCESS_MSG = "AI即将开始拨打，可点击【AI辅助】查看拨打情况！";


    public static String AI_ASSIST_OPERATE_SELECT_STRATEGY_ERROR_MSG = "未找到对应的策略，请联系管理员！";


    public static String AI_ASSIST_OPERATE_CONFIG_ERROR_MSG = "参数配置错误，请联系管理员！";

    public static String AI_ASSIST_OPERATE_STRATEGY_ERROR_MSG = "策略配置错误，请联系管理员！";


    public static String AI_ASSIST_OPERATE_TYPE_ERROR_MSG = "您没有配置相关配置，请联系相关人员调整";


    public static String AI_ASSIST_OPERATE_CALL_TIME_ERROR_MSG = "请在%s之前发起AI辅助！";

    public static String AI_ASSIST_STRATEGY_CALL_TIME_ERROR_MSG = "定时时间应在%s之间！";


    public static String AI_ASSIST_OPERATE_BIZFLOW_ERROR_MSG = "策略执行异常，请重新发起";


    public static String AI_ASSIST_OPERATE_STRATEGY_MODEL_ERROR_MSG = "策略模式发起错误，请重新发起！";

    public static String AI_ASSIST_OPERATE_CONFIG_MODEL_ERROR_MSG = "参数配置模式发起错误，请重新发起！";

    public static String AI_ASSIST_OPERATE_TMG_SUCCESS_MSG = "AI将于%s开始拨打，请届时查看AI拨打情况！";

    public static String AI_ASSIST_OPERATE_SUBMIT_ERROR_MSG = "因%s导致任务发起失败！";

    public static Integer CASE_EXIST_FOR_DEPARTMENT_CODE = 10014009;
    public static  String CASE_EXIST_FOR_DEPARTMENT_MSG = "组织机构不存在";

    public static Integer ADD_PERSONAL_CODE = 10014009;
    public static  String ADD_PERSONAL_MSG = "新增联系人失败";
    int MED_CASE_NOT_FOUND_ERROR_CODE = 10015001;

    String MED_CASE_NOT_FOUND_ERROR_MSG = "【该案件已发起结案或过期，无法再次发起结案！】";

    int MED_CASE_UPDATE_ERROR_CODE = 10015002;

    String MED_CASE_UPDATE_ERROR_CODE_MSG = "结案申请失败";

    int MED_CASE_SYNC_ERROR_CODE = 10015003;

    String MED_CASE_SYNC_ERROR_MSG = "themis调解案件结果同步ares失败";

    String WORK_ORDER_NULL_ERROR_MSG = "订单数据不存在！";

    String WORK_ORDER_ERROR_ORDER_STATUS_MSG = "工单状态必须是【待分配】【待处理】才可作废！";

    String WORK_ORDER_ERROR_UPDATE_MSG = "工单作废失败";

    int WORK_ORDER_UID_IS_NULL_ERROR_CODE = 10016000;

    String WORK_ORDER_UID_IS_NULL_ERROR_MSG = "工单生成失败，UID为空或贷后不存在";

    int WORK_ORDER_ORDER_TYPE_IS_NULL_ERROR_CODE = 10016002;

    String WORK_ORDER_ORDER_TYPE_IS_NULL_ERROR_MSG = "工单生成失败，案件归属类型为空";

    int WORK_ORDER_ORDER_TYPE_IS_NOTHING_ERROR_CODE = 10016003;

    String WORK_ORDER_ORDER_TYPE_IS_NOTHING_ERROR_MSG = "工单生成失败，案件归属类型为无所属";

    int WORK_ORDER_ORDER_TYPE_IS_D999_ERROR_CODE = 10016004;

    String WORK_ORDER_ORDER_TYPE_IS_D999_ERROR_MSG = "工单生成失败，案件归属类型为D#999";
    String NUMBER_STRATEGY_ERROR = "号码策略调用失败";

    public static Integer ASSIST_RULE_CODE_EXIST_CODE = 10015001;
    public static String ASSIST_RULE_CODE_EXIST_MSG = "协催代码已存在！";

    public static Integer ASSIST_RULE_CODE_ADD_FAIL_CODE = 10015002;
    public static String ASSIST_RULE_CODE_ADD_FAIL_MSG = "新增规则码失败";

    public static Integer ASSIST_RULE_CODE_UPDATE_FAIL_CODE = 10015003;
    public static String ASSIST_RULE_CODE_UPDATE_FAIL_MSG = "更新规则码失败";

    public static Integer ASSIST_RULE_NAME_EXIST_CODE = 10015004;
    public static String ASSIST_RULE_NAME_EXIST_MSG = "协催码名称已存在！";


    Integer WORKER_ORDER_TYPE_IS_NULL_CODE = 10029000;

    String WORKER_ORDER_TYPE_IS_NULL_MSG = "工单类型不能为空！";

    Integer WORKER_ORDER_TRANSFER_ERROR_CODE = 10029001;
    String WORKER_ORDER_TRANSFER_ERROR_MSG = "已完成, 已踢退，已过期，已作废，待审批状态不可进行转派操作！";

    Integer WORKER_ORDER_TYPE_ERROR_CODE = 10029002;
    String WORKER_ORDER_TYPE_ERROR_MSG = "催收转办，投诉安抚不能使用转派至投诉处理专员功能！";

    Integer WORKER_ORDER_TYPE_NO_PERSON_ERROR_CODE = 10029003;
    String WORKER_ORDER_TYPE_NO_PERSON_ERROR_MSG = "没有可转派的处理专员！";

    Integer WORKER_ORDER_TYPE_DIFF_ERROR_CODE = 10029004;
    String WORKER_ORDER_TYPE_DIFF_ERROR_MSG = "所选工单中存在多类工单类型的工单，不可发起【批量转派】。请选择同一类型工单重新发起！";

    // 考试
    String PAPER_NOT_EXIST_ERROR_MSG = "试卷不存在!";
    String EXAM_TASK_NOT_EXIST_ERROR_MSG = "考试不存在!";
    String PAPER_NOT_AVAILABLE_ERROR_MSG = "发起考试的试卷编号不存在或状态非运行中!";
    String EXAM_START_ERROR_MSG = "开始考试失败，请稍后再试！";
    String EXAM_GET_ERROR_MSG = "获取考试试卷失败，请稍后再试！";
    String EXAM_SUBMIT_ERROR_MSG = "提交考试试卷失败，请稍后再试！";
    String EXAM_NOT_START_ERROR_MSG = "请先开始考试！";
    String EXAM_PASS_SUBMIT_TWICE_ERROR_MSG = "当前考试已通过，请勿重复提交！";
    String EXAM_CANCEL_ERROR_MSG = "当前考试已取消，请勿重复提交！";
    String EXAM_EXPIRE_ERROR_MSG = "当前考卷已失效，请重新开始考试！";
    String EXAM_EXPIRE_SUBMIT_ERROR_MSG = "当前考试已过期，请勿提交！";
    String EXAM_SUBMIT_TWICE_ERROR_MSG = "当前考试已提交，请勿重复提交！";
    String VIOLATION_NOT_FOUND_ERROR_MSG = "当前考试考点缺失，请联系管理员！";

    Integer VIEW_SIMILARITY_ERROR_CODE = 10030000;
    String VIEW_SIMILARITY_ERROR_MSG = "相似度查询失败";
}
