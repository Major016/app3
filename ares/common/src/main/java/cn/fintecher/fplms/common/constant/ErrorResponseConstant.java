package cn.fintecher.fplms.common.constant;

/**
 * ErrorResponseConstant
 * @author xiongzixuan
 */
public interface ErrorResponseConstant {

    public static final Integer CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE=10001;
    public static final String CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG="【呼叫辅助】外呼拦截异常";
    public static final String CALL_ASSIST_CALL_OUT_FREQUENC_INTERCEPT_ERROR_MSG="呼叫辅助异常";

    public static final Integer CALL_ASSIST_NOT_EXIST_CIRCUIT_PREFIX_CODE=10002;
    public static final String CALL_ASSIST_NOT_EXIST_CIRCUIT_PREFIX_MSG="【呼叫辅助】未输出线路前缀，呼叫异常";

    public static final Integer PORTRAIT_FEATURE_ERROR_CODE=10003;

    public static final Integer CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_CODE=20001;
    public static final String CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_MSG="【呼叫辅助】外呼拦截异常-熔断";

    public static final Integer CALL_OUT_RED_ALERT_ERROR_CODE=30001;
    public static final String CALL_OUT_RED_ALERT_ERROR_MSG="【红警名单】拦截异常-红警名单";

    public static final Integer CALL_OUT_RED_ALERT_FUSE_CODE=30002;

    public static final String CALL_OUT_RED_ALERT_FUSE_MSG="【红警名单】拦截异常-熔断";

    /**
     * 系统
     */
    Integer COMMON_CODE = 10000000;
    /**
     * 熔断Code
     */
    Integer SENTINEL_CODE = 1010;
    Integer USER_NOT_LOGIN_CODE = 10000001;
    String USER_NOT_LOGIN_MSG = "用户未登录";
    Integer ENCRYPT_ERROR_CODE = 10000002;
    String ENCRYPT_ERROR_MSG = "加密字符串时遇到异常";
    Integer DECRYPT_ERROR_CODE = 10000003;
    String DECRYPT_ERROR_MSG = "解密字符串时遇到异常";
    Integer FILE_CANNOT_READ_CODE = 10000004;
    String FILE_CANNOT_READ_MSG = "文件有问题开不开";
    Integer SNOW_FLAKE_TIME_ERROR_CODE = 10000005;
    String SNOW_FLAKE_TIME_ERROR_MSG = "Last referenceTime %s is after reference time %s";
    Integer SNOW_FLAKE_SEQUENCE_ERROR_CODE = 10000006;
    String SNOW_FLAKE_SEQUENCE_ERROR_MSG = "Sequence exhausted at %s";
    Integer ENUM_ILLEGAL_CODE = 10000007;
    String ENUM_ILLEGAL_MSG = "Illegal enum %s";
    Integer ILLEGAL_SPIT_SIZE_CODE = 10000008;
    String ILLEGAL_SPIT_SIZE_MSG = "错误的分组数";
    Integer USER_AUTO_LOGOUT_CODE = 10000009;
    String USER_AUTO_LOGOUT_MSG = "用户长时间无操作，系统退出";
    Integer DATE_FORMAT_ERROR_CODE = 10000010;
    String DATE_FORMAT_ERROR_MSG = "日期转换异常";
    Integer JOB_STATUS_ERROR_CODE = 10000011;
    String JOB_STATUS_ERROR_MSG = "存在处理中的自动中间表数据同步日批任务，不能重复运行";
    Integer SYSTEM_NOTICE_NOT_EXISTS_CODE = 10000012;
    String SYSTEM_NOTICE_NOT_EXISTS_MSG = "广播不存在";
    Integer SYSTEM_PARAM_IS_NOT_EXIST_CODE = 10000013;
    String SYSTEM_PARAM_IS_NOT_EXIST_MSG = "该系统参数不存在";
    Integer DATA_AUTH_ERROR_CODE = 10000014;
    String DATA_AUTH_ERROR_MSG = "您暂无权限操作！";
    String UN_SUPPORT_OPERATION_TYPE_MSG = "当前操作类型不支持！";
    String LOGIN_TIMEOUT_MSG = "登录已超时";
    String PAGE_SIZE_LIMIT = "请勿查询超200条数据！";
    Integer ASYNC_DATA_NOT_READY_CODE = 10000015;
    String ASYNC_DATA_NOT_READY_MSG = "未获取到结果，请重新操作！";
    Integer FORCE_USE_FACE_LOGIN_WHEN_WAIT_EXAM_CODE = 10000016;
    String FORCE_USE_FACE_LOGIN_WHEN_WAIT_EXAM_MSG = "因您存在待考任务，请使用人脸方式登录！";
    String ACCOUNT_LOCK_ERROR_MSG = "此账号已被锁止！请联系上级或运营人员。";
    String BUSY_OPERATION_MSG = "操作过于频繁，请稍后重试！";
    Integer BLACK_CASE_ERROR_CODE = 10000017;
    String BLACK_CASE_ERROR_MSG = "本案件不支持进入工作台！";
    Integer STOP_COLLECTION_ERROR_CODE = 10000018;
    String STOP_COLLECTION_ERROR_MSG = "本案件已停催，不支持进入工作台！";

    /**
     * 扣款
     */
    Integer DEDUCT_BUSY_OPERATION_CODE = 10001001;
    String COMMON_BUSY_OPERATION_MSG = "当前操作繁忙，请稍后再试！";
    Integer DEDUCT_TRIAL_ERROR_CODE = 10001002;
    String DEDUCT_TRIAL_ERROR_MSG = "扣款试算异常，请稍后再试！";

    /**
     * 红警名单
     */
    Integer CALL_OUT_RED_ALERT_FILE_NONSUPPORT_CODE = 10002001;
    String CALL_OUT_RED_ALERT_FILE_NONSUPPORT_MSG = "文件不是Excel文件";
    Integer CALL_OUT_RED_ALERT_FILE_EMPTY_CODE = 10002002;
    String CALL_OUT_RED_ALERT_FILE_EMPTY_MSG = "请填写行数";
    Integer CALL_OUT_RED_ALERT_FILE_DATA_MAX_CODE = 10002003;
    String CALL_OUT_RED_ALERT_FILE_DATA_MAX_MSG = "数据量超出";

    /**
     * 文件
     */
    Integer FILE_SAVE_DISK_ERROR_CODE = 10003001;
    String FILE_SAVE_DISK_ERROR_MSG = "文件存储到磁盘失败";
    Integer FILE_UPLOAD_ERROR_CODE = 10003002;
    String FILE_UPLOAD_ERROR_MSG = "文件上传失败";
    Integer GET_FILE_ERROR_CODE = 10003003;
    String GET_FILE_ERROR_MSG = "获取文件失败";
    Integer GET_FILE_NOT_EXIST_CODE = 10003004;
    String GET_FILE_NOT_EXIST_MSG = "文件不存在";

    /**
     * 客户标签
     */
    Integer TAG_FILE_TEMPLATE_NOT_EXISTS_CODE = 10004001;
    String TAG_FILE_TEMPLATE_NOT_EXISTS_MSG = "账户层标签批量调整模版不存在";

    /**
     * 诉讼
     */
    Integer CASE_LEGAL_RECORD_ERROR_CODE = 10005001;
    String CASE_LEGAL_RECORD_ERROR_MSG = "获取诉讼详情异常";


    /**
     * 观远
     */
    Integer GUAN_YUAN_TOKEN_ERROR_CODE = 10006001;
    String GUAN_YUAN_TOKEN_ERROR_MSG = "获取观远ssoToken异常";


    /**
     * 规则策略
     */
    Integer RULE_ELIMINATE_PARSE_ERROR_CODE = 10007001;
    String RULE_ELIMINATE_PARSE_ERROR_MSG = "策略规则解析异常！";
    Integer RULE_ELIMINATE_IS_NULL_CODE = 10007002;
    String RULE_ELIMINATE_IS_NULL_MSG = "策略规则不能为空！";
    Integer RULE_ELIMINATE_STRATEGY_NO_REPEAT_CODE = 10007003;
    String RULE_ELIMINATE_STRATEGY_NO_REPEAT_MSG = "策略代码重复";
    Integer RULE_ELIMINATE_STRATEGY_NAME_REPEAT_CODE = 10007004;
    String RULE_ELIMINATE_STRATEGY_NAME_REPEAT_MSG = "策略名称重复";

    /**
     * 规则码
     */
    Integer RULE_CODE_BATCH_UPDATE_ERROR_CODE = 10008001;
    String RULE_CODE_BATCH_UPDATE_ERROR_MSG = "批量设置规则码异常";
    Integer RULE_CODE_REPEAT_CODE = 10008002;
    String RULE_CODE_REPEAT_MSG = "规则码代码已存在";
    Integer RULE_NAME_REPEAT_CODE = 10008003;
    String RULE_NAME_REPEAT_MSG = "规则码名称已存在";
    Integer DEPARTMENT_IS_NULL_CODE = 10008004;
    String DEPARTMENT_IS_NULL_MSG = "department.is.null";
    Integer RULE_CODE_IS_NOT_EXISTS_CODE = 10008005;
    String RULE_CODE_IS_NOT_EXISTS_MSG = "规则码不存在";

    /**
     * 短信
     */
    Integer SMS_SEND_LIMIT_CODE = 10009001;
    Integer SMS_TEMPLATE_NAME_IS_EXIST_CODE = 10009002;
    String SMS_TEMPLATE_NAME_IS_EXIST_MSG = "模板名字重复";
    Integer SMS_TEMPLATE_CODE_IS_EXIST_CODE = 10009003;
    String SMS_TEMPLATE_CODE_IS_EXIST_MSG = "模板代码重复";
    Integer SMS_TEMPLATE_APPLY_PENDING_CODE = 10009004;
    String SMS_TEMPLATE_APPLY_PENDING_MSG = "该模板更新审批未通过,请先审批完成";
    Integer SMS_TEMPLATE_APPLY_PENDING_TEMPLATE_CODE_CODE = 10009005;
    String SMS_TEMPLATE_APPLY_PENDING_TEMPLATE_CODE_MSG = "添加内容类型为模板的短信模板，模板编号和模板内容必传必传";
    /**
     * 停催
     */
    Integer STOP_COLLECTION_DAY_ERROR_CODE = 10010001;
    String STOP_COLLECTION_DAY_ERROR_MSG = "天数错误";
    Integer STOP_COLLECTION_MISS_ERROR_CODE = 10010002;
    String STOP_COLLECTION_MISS_ERROR_MSG = "记录不存在";

    /**
     * 电话码
     */
    Integer PHONE_CODE_PRIORITY_REPEAT_CODE = 10011001;
    String PHONE_CODE_PRIORITY_REPEAT_MSG = "优先级不能重复";

    /**
     * 常量配置
     */
    Integer CONSTANT_PARAM_CODE_REPEAT_CODE = 10012001;
    String CONSTANT_PARAM_CODE_REPEAT_MSG = "常量代码已存在，新增失败！";
    Integer CONSTANT_PARAM_NAME_REPEAT_CODE = 10012002;
    String CONSTANT_PARAM_NAME_REPEAT_MSG = "常量名称已存在，新增失败！";

    /**
     * 登陆
     */
    Integer LOGIN_USER_NAME_ERROR_CODE = 10013001;
    String LOGIN_USER_NAME_ERROR_MSG = "用户名或密码错误";
    Integer LOGIN_USER_PASSWORD_ERROR_CODE = 10013002;
    String LOGIN_USER_PASSWORD_ERROR_MSG = "用户名或密码错误";
    Integer LOGIN_USER_PASSWORD_NOT_EXIST_CODE = 10013003;
    String LOGIN_USER_PASSWORD_NOT_EXIST_MSG = "新用户需设置密码";
    Integer LOGIN_USER_DISABLED_CODE = 10013004;
    String LOGIN_USER_DISABLED_MSG = "用户处于停用状态";
    Integer LOGIN_USER_ROLE_NOT_EXIST_CODE = 10013005;
    String LOGIN_USER_ROLE_NOT_EXIST_MSG = "此用户没有设置角色";
    Integer LOGIN_USER_DEPARTMENT_NOT_EXIST_CODE = 10013006;
    String LOGIN_USER_DEPARTMENT_NOT_EXIST_MSG = "该用户不是外访或法务人员";
    Integer LOGIN_USER_RESOURCE_NOT_EXIST_CODE = 10013007;
    String LOGIN_USER_RESOURCE_NOT_EXIST_MSG = "用户权限异常，请联系管理员";
    Integer PASSWORD_IS_NOT_IDENTICAL_CODE = 10013008;
    String PASSWORD_IS_NOT_IDENTICAL_MSG = "原始密码错误，请重新输入";
    Integer PASSWORD_IS_IDENTICAL_CODE = 10013009;
    String PASSWORD_IS_IDENTICAL_MSG = "新旧密码一致，请重新输入";
    Integer PASSWORD_IS_IDENTICAL_OLD_CODE = 10013009;
    String PASSWORD_IS_IDENTICAL_OLD_MSG = "不能与最近3次密码相同";
    Integer PASSWORD_WRONG_TOO_MANY_CODE = 10013010;
    String PASSWORD_WRONG_TOO_MANY_SMG = "您输入的账号或密码不正确次数较多，请输入验证码后重试！";

    /**
     * 用户
     */
    Integer USER_NAME_IS_EXIST_CODE = 10014001;
    String USER_NAME_IS_EXIST_MSG = "该账号已存在";
    Integer USER_ID_NOT_EXIST_CODE = 10014002;
    String USER_ID_NOT_EXIST_MSG = "用户不存在";
    Integer USER_REGISTER_WHEN_DIMISSION_CODE = 10014003;
    String USER_REGISTER_WHEN_DIMISSION_MSG = "已离职,不允许注册账号";
    Integer USER_CASE_INFO_IS_EXIST_CODE = 10014004;
    String USER_CASE_INFO_IS_EXIST_MSG = "该用户下有案件，不能删除";
    Integer USER_EMPLOYEE_NUMBER_IS_EXIST_CODE = 10014005;
    String USER_EMPLOYEE_NUMBER_IS_EXIST_MSG = "工号已存在";
    Integer USER_USERNAME_IS_EXIST_CODE = 10014006;
    String USER_USERNAME_IS_EXIST_MSG = "用户已存在";
    Integer DEPARTMENT_IS_NOT_EXIST_CODE = 10014007;
    String DEPARTMENT_IS_NOT_EXIST_MSG = "组织机构不存在";
    Integer CASE_EXIST_USER_STATUS_CODE = 10014008;
    String CASE_EXIST_USER_STATUS_MSG = "该用户下有案件，不能设置离职状态";
    Integer CASE_EXIST_FOR_DEPARTMENT_CODE = 10014009;
    String CASE_EXIST_FOR_DEPARTMENT_MSG = "组织机构不存在";
    Integer DEPT_OWNER_USERNAME_IS_NULL_CODE = 10014010;
    String DEPT_OWNER_USERNAME_IS_NULL_MSG = "机构负责人不存在，请重新填入";
    Integer DEPARTMENT_ADD_USER_CODE = 10014011;
    String DEPARTMENT_ADD_USER_MSG = "请添加管理员用户";
    Integer DEPARTMENT_PARENT_IS_NOT_EXIST_CODE = 10014012;
    String DEPARTMENT_PARENT_IS_NOT_EXIST_MSG = "父机构不存在";
    Integer DEPARTMENT_IS_NOT_CREATE_OUT_DEPARTMENT_CODE = 10014013;
    String DEPARTMENT_IS_NOT_CREATE_OUT_DEPARTMENT_MSG = "不能在此机构下建立委外机构";
    Integer DEPARTMENT_NAME_IS_EXIST_CODE = 10014014;
    String DEPARTMENT_NAME_IS_EXIST_MSG = "机构名称已存在";
    Integer ROLE_NAME_IS_EXIST_CODE = 10014015;
    String ROLE_NAME_IS_EXIST_MSG = "角色名字已存在";
    Integer ROLE_IS_NOT_EXIST_CODE = 10014016;
    String ROLE_IS_NOT_EXIST_MSG = "该角色不存在";
    Integer ROLE_USER_IS_EXIST_CODE = 10014017;
    String ROLE_USER_IS_EXIST_MSG = "该角色下有用户，请先移除用户";
    Integer ROLE_USER_BIND_ALREADY_CODE = 10014018;
    String ROLE_USER_BIND_ALREADY_MSG = "该角色下已绑定用户，不能删除！";
    Integer DEPARTMENT_USER_IS_EXIST_CODE = 10014019;
    String DEPARTMENT_USER_IS_EXIST_MSG = "当前机构下存在用户";
    Integer DEPARTMENT_CHILD_IS_EXIST_CODE = 10014020;
    String DEPARTMENT_CHILD_IS_EXIST_MSG = "当前机构下存在子机构";
    Integer DEPARTMENT_CASE_INFO_IS_EXIST_CODE = 10014020;
    String DEPARTMENT_CASE_INFO_IS_EXIST_MSG = "该机构下存在案件，不能删除";
    Integer DEPARTMENT_OUT_SOURCE_COMPANY_IS_EXIST_CODE = 10014020;
    String DEPARTMENT_OUT_SOURCE_COMPANY_IS_EXIST_MSG = "该机构已绑定外包公司，不能删除";
    Integer DEPARTMENT_APPLY_IS_EXIST_CODE = 10014021;
    String DEPARTMENT_APPLY_IS_EXIST_MSG = "下仍有审批中的委外批次，请回收后再进行调整！";
    Integer DEPARTMENT_DEPT_TYPE_IS_NOT_SAME_CODE = 10014022;
    String DEPARTMENT_DEPT_TYPE_IS_NOT_SAME_MSG = "当前机构与所选父级机构催收方式不同，请重新选择！";
    Integer USER_ROLE_LIMIT_CODE = 10014023;
    String USER_ROLE_LIMIT_MSG = "删除后没有角色信息，不可进行操作！";

    /**
     * 地区码
     */
    Integer AREA_NAME_IS_EXIST_CODE = 10015001;
    String AREA_NAME_IS_EXIST_MSG = "大区名称已存在";
    Integer AREA_CODE_IS_EXIST_CODE = 10015002;
    String AREA_CODE_IS_EXIST_MSG = "大区码已存在";
    Integer REGIONAL_CONFIG_IS_NOT_EXIST_CODE = 10015003;
    String REGIONAL_CONFIG_IS_NOT_EXIST_MSG = "RegionalConfig.is.not.exist";

    /**
     * 手工标识
     */
    Integer CODE_CONFIG_NAME_IS_NOT_EXIST_CODE = 10016001;
    String CODE_CONFIG_NAME_IS_NOT_EXIST_MSG = "代码参数不存在";
    Integer CODE_CONFIG_NAME_IS_EXIST_CODE = 10016002;
    String CODE_CONFIG_NAME_IS_EXIST_MSG = "参数名称已存在";
    Integer CODE_CONFIG_LEVEL_IS_EXIST_CODE = 10016003;
    String CODE_CONFIG_LEVEL_IS_EXIST_MSG = "参数优先级已存在";
    Integer CODE_CONFIG_ID_IS_NOT_EXIST_CODE = 10016004;
    String CODE_CONFIG_ID_IS_NOT_EXIST_MSG = "CodeConfig.id.is.not.exist";

    /**
     * 外包机构管理
     */
    Integer ORG_OUT_DIVISION_CODE_LENGTH_CODE = 10017001;
    String ORG_OUT_DIVISION_CODE_LENGTH_MSG = "orgOut.divisionCode.length";
    Integer ORG_OUT_OUTORGNAME_IS_EXIST_CODE = 10017002;
    String ORG_OUT_OUTORGNAME_IS_EXIST_MSG = "orgOut.outOrgName.is.exist";
    Integer ORG_OUT_DIVISIONCODE_IS_EXIST_CODE = 10017003;
    String ORG_OUT_DIVISIONCODE_IS_EXIST_MSG = "orgOut.divisionCode.is.exist";
    Integer ORG_OUT_REGISTRATION_CODE_IS_EXIST_CODE = 10017004;
    String ORG_OUT_REGISTRATION_CODE_IS_EXIST_MSG = "orgOut.registrationCode.is.exist";
    Integer ORG_OUT_ID_IS_EXIST_CODE = 10017004;
    String ORG_OUT_ID_IS_EXIST_MSG = "orgOut.id.is.exist";

    /**
     * 扣款
     */
    Integer DEDUCT_ERROR_CODE = 10018001;

    /**
     * 话务
     */
    Integer CONN_ID_IS_NULL_CODE = 10019001;
    String CONN_ID_IS_NULL_MSG = "connId为空";
    Integer ANI_IS_NULL_CODE = 10019002;
    String ANI_IS_NULL_MSG = "呼入号码ani为空";
    Integer CALL_TYPE_IS_NULL_CODE = 10019003;
    String CALL_TYPE_IS_NULL_MSG = "呼入类型callType为空";
    Integer CONN_ID_IS_REPEAT_CODE = 10019004;
    String CONN_ID_IS_REPEAT_MSG = "connId重复";

    /**
     * 委外
     */
    Integer OUTSOURCE_COMPANY_NAME_IS_EXIST_CODE = 10020001;
    String OUTSOURCE_COMPANY_NAME_IS_EXIST_MSG = "公司名称已存在";
    Integer OUTSOURCE_COMPANY_CODE_IS_EXIST_CODE = 10020002;
    String OUTSOURCE_COMPANY_CODE_IS_EXIST_MSG = "公司代码已存在";

    /**
     * 审批
     */
    Integer SUPER_ADMIN_IS_NOT_ALLOW_OPERATION_CODE = 10021001;
    String SUPER_ADMIN_IS_NOT_ALLOW_OPERATION_MSG = "超级管理员不被允许该操作";

    /**
     * 分案
     */
    Integer MANUAL_DAY_NOT_COMPLETE_CODE = 10022001;
    String MANUAL_DAY_NOT_COMPLETE_MSG = "日批数据导入未完成";
    Integer MANUAL_BATCH_NO_IS_NOT_EXIST_CODE = 10022002;
    String MANUAL_BATCH_NO_IS_NOT_EXIST_MSG = "未找到对应的批次号";
    Integer TRYTORUN_RULE_CODE_IS_NULL_CODE = 10022003;
    String TRYTORUN_RULE_CODE_IS_NULL_MSG = "请选择规则码";

    /**
     * 人案
     */
    Integer UNKNOWN_CALL_WHEN_CASE_RECOMMEND_CODE = 10023001;
    String UNKNOWN_CALL_WHEN_CASE_RECOMMEND_MSG = "该电话未接通，不允许下P!";

    /**
     * 案件
     */
    Integer CASE_NOT_EXISTS_CODE = 10024001;
    String CASE_NOT_EXISTS_MSG = "案件不存在";
    /**
     * 北森job同步
     */
    Integer INNERSSO_DEFAULT_DEPARTMENT_CODE_NOT_FOUND_ERROR_CODE = 10024001;
    String INNERSSO_DEFAULT_DEPARTMENT_CODE_NOT_FOUND_ERROR_MSG = "confplus中配置的机构code不存在";

    Integer COPY_FILE_ERROR_CODE = 10003004;

    String COPY_FILE_ERROR_MSG = "文件复制失败";


    Integer FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_CODE = 10025001;

    String FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_MSG = "转换异常！";


    Integer REDICTION_APPLY_IS_NOT_EXISTS_CODE = 10026001;

    String REDICTION_APPLY_IS_NOT_EXISTS_MSG = "减免申请流水不存在！";

    Integer AI_TO_MANUAL_CHECK_ERROR_CODE = 10027001;

    Integer CASE_STOP_ERROR_CODE = 10028001;

    Integer WORKER_ORDER_TYPE_IS_NULL_CODE = 10029000;

    String WORKER_ORDER_TYPE_IS_NULL_MSG = "工单类型不能为空！";

    String NUMBER_STRATEGY_ERROR = "号码策略调用失败";

    public static final String CALL_ASSIST_CLOUD_MOBILE_NOT_EXIST_CALL_NUMBER_MSG="策略未输出外显号码，请联系运营！";


    /**
     * 批量保存
     */
    Integer BATCH_SAVE_EXCEPTION_CODE = 10004011;
    String BATCH_SAVE_EXCEPTION_MSG = "批量保存异常";

    Integer FILE_SUFFIX_ERROR_CODE = 10004012;

    String FILE_SUFFIX_ERROR_MSG = "文件格式是非法格式";
}
