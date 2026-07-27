package cn.caijiajia.aresjob.enums;

public interface ErrorResponseConstant {
    Integer COMMON_CODE = 10000000;

    Integer USER_AUTO_USER_DATA_NULL_CODE = 15000001;
    String USER_AUTO_USER_DATA_NULL_MSG = "错误，用户信息缺失！";
    Integer USER_AUTO_USER_DATA_ERROR_CODE = 15000002;
    String USER_AUTO_USER_DATA_ERROR_MSG = "您的登录信息有误，请尝试重新登录！";
    Integer USER_AUTO_LOGOUT_CODE = 15000003;
    String USER_AUTO_LOGOUT_MSG = "用户长时间无操作，系统退出";
    Integer REQUEST_API_TIMEOUT_CODE = 15000004;
    String REQUEST_API_TIMEOUT_MSG = "系统请求超时，请稍后再试！";

    Integer PERSON_REQ_ERROR_CODE = 15000005;
    String PERSON_REQ_ERROR_MSG = "新建规则配置，请求必须参数缺失，请补全!";

    Integer PERSON_REQ_DETAIL_ERROR_CODE = 15000006;
    String PERSON_REQ_DETAIL_ERROR_MSG = "缺失任意规则配置子项目，请补全!";

    Integer PERSON_REQ_BATCH_ERROR_CODE = 15000007;
    String PERSON_REQ_BATCH_ERROR_MSG = "规则停用，输入规则为空，请补全!";

    Integer PERSON_REQ_REPEAT_ERROR_CODE = 15000008;
    String PERSON_REQ_REPEAT_ERROR_MSG = "存在重复的规则配置";

    Integer DATA_AUTH_ERROR_CODE = 10000014;
    String DATA_AUTH_ERROR_MSG = "您暂无权限操作！";

    Integer PERSON_EXEC_ADJUST_TYPE_ERROR_CODE = 15000020;
    String PERSON_EXEC_ADJUST_TYPE_ERROR_MSG = "调整类型非法";

    Integer PERSON_EXEC_RULE_TYPE_NULL_CODE = 15000021;
    String PERSON_EXEC_RULE_TYPE_NULL_MSG = "规则码调整非法, 存在不存在的规则码";

    Integer PERSON_EXEC_AGENT_NUM_NULL_CODE = 15000022;
    String PERSON_EXEC_AGENT_NUM_NULL_MSG = "没有可用的坐席号";

    Integer PERSON_EXEC_AGENT_MOBILE_NULL_CODE = 15000023;
    String PERSON_EXEC_AGENT_MOBILE_NULL_MSG = "坐席不存在手机号关联";

    Integer PERSON_EXEC_USER_NULL_CODE = 15000024;
    String PERSON_EXEC_USER_NULL_MSG = "用户不存在或已经离职";

    Integer PERSON_EXEC_ROLE_NULL_CODE = 15000025;
    String PERSON_EXEC_ROLE_NULL_MSG = "需要保证用户至少有一个角色";

    Integer PERSON_EXEC_ROLE_ADD_NULL_CODE = 15000026;
    String PERSON_EXEC_ROLE_ADD_NULL_MSG = "添加角色为空！请确认！";

    Integer PERSON_EXEC_DEPARTMENT_NULL_CODE = 15000027;
    String PERSON_EXEC_DEPARTMENT_NULL_MSG = "传入组织机构查询为空！请确认！";

    Integer PERSON_EXEC_ADMIN_ERROR_CODE = 15000028;
    String PERSON_EXEC_ADMIN_ERROR_MSG = "传入【是否管理员】值错误！请确认！";

    Integer PERSON_EXEC_ASSIST_ERROR_CODE = 15000029;
    String PERSON_EXEC_ASSIST_ERROR_MSG = "传入【坐席辅助类型】值错误！请确认！";

    Integer PERSON_EXEC_SCHEDULE_TYPE_NULL_CODE = 15000030;
    String PERSON_EXEC_SCHEDULE_TYPE_NULL_MSG = "【变更人/替补人班表调整】操作内容为空！";

    Integer PERSON_EXEC_DATE_PARAS_ERROR_CODE = 15000030;
    String PERSON_EXEC_DATE_PARAS_ERROR_MSG = "【日期转换】转换结果异常";
    Integer PERSON_EXCEL_TYPE_ERROR_CODE = 15000031;
    String PERSON_EXCEL_TYPE_ERROR_MSG = "未知的排班类型";

    Integer PERSON_EXCEL_UPLOAD_ERROR_CODE = 15000032;
    String PERSON_EXCEL_UPLOAD_ERROR_MSG = "上传Excel至oss失败!";

    public static Integer PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_CODE = 15000101;
    public static String PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_MSG = "生效时间异常";
    public static Integer PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_CODE = 15000102;
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_MSG = "主办人个数超限制";
    public static Integer PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_CODE = 15000103;
    public static String PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_MSG = "替补人未选择";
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
    public static String PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_MSG = "递补规则场景下，主办人员不可多选";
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
    public static Integer PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE = 15000120;
    public static String PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG = "用户名不存在";
    public static Integer PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_CODE = 15000122;
    public static String PERSON_MGM_TASK_SCHEDULE_NOT_FOUND_ERROR_MSG = "不存在班表内容";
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
    public static Integer PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE = 15000133;
    public static String PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG = "催收资源为空！";
    public static Integer PERSON_MGM_CASE_ADJUST_PROPORTION_ZERO_ERROR_CODE = 15000134;
    public static String PERSON_MGM_CASE_ADJUST_PROPORTION_ZERO_ERROR_MSG = "催收资源分案系数都为0!";
    public static Integer PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_CODE = 15000135;
    public static String PERSON_MGM_TASK_SCHEDULE_LEAVE_TYPE_CHECK_ERROR_MSG = "请假类型无效";




    public static Integer PERSON_MGM_TASK_EXCEL_PARAS_ERROR_CODE = 15000201;
    public static String PERSON_MGM_TASK_EXCEL_PARAS_ERROR_MSG = "文件解析失败,请重新上传";

    public static Integer PERSON_MGM_TASK_EXCEL_DATA_ERROR_CODE = 15000202;
    public static String PERSON_MGM_TASK_EXCEL_DATA_ERROR_MSG = "文件数据转换有误,请确保数据正确性";

    public static Integer PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE = 15000203;
    public static String PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG = "EXCEL 解析异常，未知错误";

    public static Integer PERSON_MGM_TASK_EXCEL_CHECK_ERROR_CODE = 15000204;
    public static String PERSON_MGM_TASK_EXCEL_CHECK_ERROR_MSG = "EXCEL 内容解析异常，请保证内容正确性";

    public static Integer PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE = 15000205;
    public static String PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG = "EXCEL 文件下载/解析异常！";

    public static Integer PERSON_MGM_TASK_DATA_PARAS_ERROR_CODE = 15000206;
    public static String PERSON_MGM_TASK_DATA_PARAS_ERROR_MSG = "文件上传在检验日期业务逻辑时，发生日期转换异常！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_NULL_CODE = 15000207;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_NULL_MSG = "【文件上传】规则配置不存在日期限制！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_ERROR_CODE = 15000208;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_ERROR_MSG = "【文件上传】规则配置日期范围时间转换日常！";

    public static Integer PERSON_MGM_TASK_CONFIG_VALUE_ILLEGAL_CODE = 15000209;
    public static String PERSON_MGM_TASK_CONFIG_VALUE_ILLEGAL_MSG = "【文件上传】规则配置日期范围不合法！";

    public static Integer PERSON_MGM_TASK_SCHEDULE_TIME_OUT_CODE = 15000210;
    public static String PERSON_MGM_TASK_SCHEDULE_TIME_OUT_MSG = "【排班调整】人员信息管理，排班调整批量插入班表SQL执行超时！";

    Integer PERSON_EXEC_CASE_ADJUST_TYPE_ERROR_CODE = 15000211;
    String PERSON_EXEC_CASE_ADJUST_TYPE_ERROR_MSG = "案件调整类型非法";

    Integer PERSON_EXEC_CASE_PERSON_TYPE_ERROR_CODE = 15000212;
    String PERSON_EXEC_CASE_PERSON_TYPE_ERROR_MSG = "人员类型不存在";

    Integer PERSON_EXEC_REPLACE_ROLE_ERROR_CODE = 15000213;
    String PERSON_EXEC_REPLACE_ROLE_ERROR_MSG = "主办人角色为空";

    Integer PERSON_EXEC_REPLACE_RULE_CODE_ERROR_CODE = 15000214;
    String PERSON_EXEC_REPLACE_RULE_CODE_ERROR_MSG = "主办人规则码资源为空";

    Integer PERSON_EXEC_REPLACE_CASE_ERROR_CODE = 15000215;
    String PERSON_EXEC_REPLACE_CASE_ERROR_MSG = "无可继承案件";


    Integer PERSON_EXEC_SCHEDULE_DATE_ERROR_CODE = 15000216;
    String PERSON_EXEC_SCHEDULE_DATE_ERROR_MSG = "日期格式异常";

    Integer PERSON_CHANGE_MODULE_ERROR_CODE = 15000217;
    String PERSON_CHANGE_MODULE_ERROR_MSG = "模块不存在";

    Integer PERSON_CHANGE_ROLE_ERROR_CODE = 15000218;
    String PERSON_CHANGE_ROLE_ERROR_MSG = "角色不存在";

    Integer PERSON_EXEC_AGENT_EXISTS_ERROR_CODE = 15000219;
    String PERSON_EXEC_AGENT_EXISTS_ERROR_MSG = "用户已存在坐席";

    Integer PERSON_CASE_ADJUST_ERROR_CODE = 15000220;
    String PERSON_CASE_ADJUST_ERROR_MSG = "待均撒案件为空";

    Integer PERSON_CASE_ADJUST_RULE_CODE_IS_NULL_ERROR_CODE = 15000221;

    String PERSON_CASE_ADJUST_RULE_CODE_IS_NULL_ERROR_MSG = "未查询到规则码";


    Integer PERSON_REPLACE_PERSON_TYPE_ERROR_CODE = 15000222;
    String PERSON_REPLACE_PERSON_TYPE_ERROR_MSG = "主办人人员类型为空";

    Integer PERSON_REPLACE_MODULE_ERROR_CODE = 15000223;
    String PERSON_REPLACE_MODULE_ERROR_MSG = "主办人模块为空";

    // 北森
    String INNER_SSO_DEPT_ERROR = "北森机构信息获取为空，请检查北森部门接口数据！";
    String INNER_SSO_SYNC_INNERSSO_DEPTID_CONFIG_ERROR = "北森需要同步的部门Id配置为空，请检查北森员工信息同步配置！";
    String INNER_SSO_DEPARTURE_DEPTID_NOT_EXISTS_ERROR = "北森离职部门Id配置不存在对应数据，请检查北森员工信息同步配置！";
    String INNER_SSO_SYNC_DEPT_FILTER_RESULT_EMPTY = "北森需要同步的部门未匹配上，请检查北森员工信息同步配置或北森部门接口数据！";
    String INNER_SSO_USER_EMPLOYEE_ERROR = "北森数据员工工号为空，请检查北森员工接口数据！";
    String INNER_SSO_EMPLOYEE_NUMBER_MULTIPLE_ERROR = "北森数据同步job异常，贷后存在多个相同工号的用户";
    String INNER_SSO_USER_NAME_NOT_EQUAL_ERROR = "北森数据同步job异常，存在工号与北森相同，但用户名不同的用户";
}

