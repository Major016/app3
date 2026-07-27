package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * ResponseCode
 *
 * @author shijianpeng
 */
public enum ResponseCode {
    /**
     * 自定义通用错误
     */
    COMMON_ERROR(10000000, ""),
    UN_SUPPORT_ERROR(10000001, "系统不支持"),
    // Job
    JOB_ERROR(10001001, "JOB执行错误"),
    JOB_INTERRUPT_ERROR(10001002, "JOB执行中断"),
    JOB_MISS_DP_TABLE_CONFIG_ERROR(10001003, "JOB缺失DP表配置"),
    INTERRUPTED_EXCEPTION_ERROR(10001004, "中断异常！"),

    // 常量
    CONSTANT_CONFIG_IS_NOT_EXISTS(10002001, "处理类型不存在!"),

    // 奖惩
    USER_IS_NOT_EXISTS(10003001, "指定处理日期员工不存在!"),
    COUNT_TYPE_IS_NOT_EXISTS(10003002, "计算类型不存在!"),
    AMOUNT_IS_NOT_EXISTS(10003003, "数值不正确!"),
    UPLOAD_FILE_IS_NULL(10003004, "上传文件为空!"),
    FILE_EXCEED_MAX_COUNT(10003005, "文件超过最大上传行数!"),
    BEHAVIOR_UPLOAD_ERROR(10003006, "第%s行录入信息无法解析，请修改！%s"),
    BEHAVIOR_REMARK_TO_LONG_ERROR(10003007, "备注最多支持%s个字符，请修改!"),
    BEHAVIOR_UPLOAD_MODEL_DEAL_DATE_IS_NULL(10003008, "处理日期不能为空!"),
    BEHAVIOR_UPLOAD_MODEL_EMPLOYEE_NO_IS_NULL(10003009, "员工工号不能为空!"),
    BEHAVIOR_UPLOAD_MODEL_DEAL_TYPE_IS_NULL(10003010, "处理类型不能为空!"),
    BEHAVIOR_UPLOAD_MODEL_COUNT_TYPE_IS_NULL(10003011, "计算类型不能为空!"),
    BEHAVIOR_UPLOAD_MODEL_AMOUNT_IS_NULL(10003012, "数值不能为空!"),
    BEHAVIOR_UPLOAD_MODEL_REMARK_IS_NULL(10003013, "备注不能为空!"),

    BEHAVIOR_UPLOAD_MODEL_TENANT_CODE_IS_NULL(10003014, "业务线不能为空!"),

    USER_NO_HAVE_TENANT_CODE(10003015, "操作人没有业务线，上传失败!"),

    TENANT_CODE_CONFIG_IS_NOT_EXISTS(10003016, "对应业务线没有查询到常量!"),

    TENANT_CODE_NOT_EXISTS(10003017, "操作人没有该业务线的权限!"),

    EMPLOYEE_TENANT_CODE_MISMATCH(10003018, "员工的业务线和操作人上传的业务线不匹配!"),

    // 绩效Base
    BASE_DIFFICULTY_DEGREE_LESS_THAN_ZERO(10003014, "请输入大于或等于0的正整数!"),
    BASE_QUEUE_EXISTS(10003015, "%s队列已存在，请修改！"),
    BASE_CITY_BASE_ERROR(10003016, "请输入大于零的数字，支持小数点后两位!"),
    BASE_TENANT_CODE_ERROR(10003017, "业务线必填，请检查！"),

    TENANT_CODE_MUST_SAME(10003018, "批量修改操作的业务线必须相同!"),


    TENANT_CODE_DIFF_ERROR(10003017, "修改时业务线不允许，请检查！"),

    // 指标管理相关
    INDEX_INFO_CHOOSE_ARGUS_ERROR(10005001, "指标选择查询参数错误!"),
    // 公式编译错误
    EXPRESSION_STR_COMPILE_ERROR(10005005, "加工公式不完整或不符合，请重新修改"),
    // 方案管理相关
    PLAN_INFO_MGR_ARGUS_ERROR(10005010, "方案管理新增编辑查询等参数错误!"),
    // 指标计算

    // 供应商管理相关
    SUPPLIER_ERROR(10006000, "供应商简称不能重复!"),

    FEE_TYPE_ERROR(10006001, "供应商简称不能重复!"),

    FEE_PRICE_ERROR(10006002, "供应商简称不能重复!"),

    FEE_STATEMENT_ACCOUNT_ERROR(10006003, "供应商简称不能重复!"),

    FEE_CHECK_INFO_ERROR(10006004, ""),

    FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NULL(10006005, "费用类型编码不能为空!"),

    FEE_PRICE_UPLOAD_MODEL_PRICE_IS_NULL(10006006, "单价不能为空!"),

    FEE_PRICE_UPLOAD_MODEL_EFFECTIVETIME_IS_NULL(10006007, "生效日期不能为空!"),

    FEE_PRICE_UPLOAD_MODEL_INVAINTIME_IS_NULL(10006008, "失效日期不能为空!"),

    FEE_PRICE_UPLOAD_MODEL_HEAD(10006009, ""),

    FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_EXIST(10006010, "第%s行录入信息无法解析，请修改!【%s】单价生失效日区间存在重叠，请确认！！"),

    FEE_PRICE_UPLOAD_MODEL_FEE_CODE_IS_NOT_NULL(10006011, "【%s】不存在或非单价制，请确认!"),

    FEE_TYPE_IS_NULL(10006012, "无法获取费用类型!"),
    FEE_PRICE_IS_NULL(10006013, "无法获取单价!"),
    FEE_PRICE_CALCULATE_ERROR(10006014, "费用计算异常!"),
    //对账单多条对账时，数据不是同一批次或者同一供应商类型！
    RECONCILIATIONS_DATA_GROUP_ERROR(10006015, "【所选对账单存在多个供应商或多个批次，请重新选择！】"),

    BATCHNO_IS_NULL(10006016, "Job名称为账单明细导入Job时，batchNo为必填项!"),
    JOB_NAME_OR_BIZ_SCENE_ERROR(10006017, "Job名称或者线路场景类型有误！"),

    BATCHNO_IS_FAIL(10006018, "batchNo格式不对，请重新输入！"),

    FEE_CODE_EQUAL_FAIL(10006019, "所选费用类型或对账批次跟选择的对账单不一致，请重新选择！"),

    FEE_FINAL_STATEMENT_INFO_ERROR(10006020, "新增结算单异常！"),

    // 荣誉徽章错误
    BADGE_ARG_ERROR(10007000, "参数错误"),
    BADGE_NOT_FOUND(10007001, "徽章不存在"),
    BADGE_DUP_KEY(10007002, "徽章代码重复！"),
    BADGE_DUP_NAME(10007003, "徽章名称重复！"),
    BADGE_IMAGE_SUFFIX_ILLEGAL(10007004, "徽章图片仅支持PNG、SVG格式"),
    BADGE_TYPE_ILLEGAL(10007005, "徽章类型仅支持 1-常驻 / 2-赛季"),
    BADGE_VALID_TYPE_ILLEGAL(10007006, "有效期类型非法：1-长期有效,2-短期有效"),
    BADGE_VALID_RANGE_REQUIRED(10007007, "短期有效需选择有效期范围"),
    BADGE_VALID_RANGE_INVALID(10007008, "有效期开始日必须大于等于今日！"),
    BADGE_ISSUE_TYPE_ILLEGAL(10007009, "发放方式非法：1-达成即发放,2-达成后人工审核"),
    BADGE_PLAN_CODE_REQUIRED(10007010, "方案(planCode)必填"),
    BADGE_RULE_NOT_FOUND(10007012, "未找到徽章规则配置"),
    BADGE_RULE_EXPIRE_REQUIRED(10007013, "短期有效需配置有效期"),
    BADGE_RULE_EXPIRED(10007014, "勋章有效期已过期，不能进入【运行中】"),
    BADGE_DB_INSERT_FAILED(10007020, "新增徽章失败"),
    BADGE_DB_UPDATE_FAILED(10007021, "更新徽章失败"),
    BADGE_OPERATOR_ILLEGAL(10007030, "运算符不合法"),
    BADGE_THRESHOLD_REQUIRED(10007031, "该运算符需填写阈值"),
    BADGE_THRESHOLD_NOT_ALLOWED(10007032, "该运算符不允许填写阈值"),
    BADGE_THRESHOLD_TOO_LONG(10007033, "阈值最多支持100个字符"),
    BADGE_OPERATOR_MISMATCH(10007034, "运算符与阈值类型不匹配"),

    // Badge Trial (1000705x)
    BADGE_TRIAL_RESULT_NOT_FOUND(10007005, "查无数据"),
    BADGE_TRIAL_DATE_REQUIRED(10007050, "方案日期必填"),
    BADGE_TRIAL_DATE_FUTURE_FORBIDDEN(10007051, "方案日期不能选择未来日期"),
    BADGE_TRIAL_BADGE_NOT_FOUND(10007052, "徽章不存在"),
    BADGE_TRIAL_DUP_IN_PROGRESS(10007053, "该徽章key已有该方案日期的试跑任务在进行中，请勿重复发起！"),
    BADGE_TRIAL_TOO_MANY_IN_PROGRESS(10007054, "同一个徽章key，至多发起7个在进行中任务！"),
    BADGE_TRIAL_DB_INSERT_FAILED(10007055, "发起试跑失败"),

    USER_NAME_IS_NULL(10007000, "用户名不能为空"),

    BADGE_GET_ERROR(10007001, "徽章领取失败，请稍后重试！"),

    BADGE_WEAR_ERROR(10007002, "徽章佩戴/摘下操作失败，请稍后重试！"),

    GET_NOT_HAVE_BADGE_ERROR(10007003, "获取未获得徽章失败，请稍后重试！"),

    MY_BADGE_SHOW_ERROR(10007003, "个人徽章墙获取失败，请稍后重试！"),

    TEAM_BADGE_SHOW_ERROR(10007004, "团队徽章墙获取失败，请稍后重试！"),

    MY_BADGE_ADORN_ERROR(10007005, "本人佩戴徽章获取失败，请稍后重试！"),
    BADGE_RECYCLE_ERROR(10007006, "操作失败！徽章信息错误，请检查！"),

    BADGE_SERVER_ERROR(10007007, "服务器内部错误"),

    BADGE_BUSY(10007008, "系统繁忙，请稍后再试"),
    ;

    private final Integer code;
    private final String msg;

    ResponseCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
