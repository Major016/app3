package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * ResponseCode
 *
 * @author shijianpeng
 */
@Getter
public enum ResponseCode {
    /**
     * 错误
     */
    VALID_LOGIN_ERROR(17000001, "您好，系统登录认证失败，请稍后重试！"),
    NO_LOGIN_ERROR(17000002, "您好，登录已过期，请重新登录！"),
    AUTH_ERROR(17000003, "您好，暂无权限操作！"),
    DATA_AUTH_ERROR(17000004, "系统异常，数据查询失败，请确认后重新操作！"),
    REPEAT_ERROR(17000005, "您好，请勿重复操作！"),
    PASSWORD_WRONG_TOO_MANY_ERROR(17000006, "您输入的账号或密码不正确次数较多，请输入验证码后重试！"),
    DATA_EMPTY_ERROR(17000007, "查询数据为空，请检查后重试！"),
    ASYNC_DATA_NOT_READY(17000008, "未获取到结果，请重新操作！"),
    COMMON_ERROR(17000422, "操作失败！"),
    FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR(10025001,"转换异常！"),
    NO_CALL_ERROR_CODE(17000423, "没有对应的语音"),

    /**
     * 成功
     */
    COMMON_SUC(17000200, "操作成功！"),

    // file
    FILE_SIZE_MAX_ERROR(ResponseCode.COMMON_ERROR.getCode(), "文件过大，请压缩后重新上传！"),
    FILE_DOWNLOAD_ERROR(ResponseCode.COMMON_ERROR.getCode(), "文件下载失败！"),
    // Job
    JOB_ERROR(ResponseCode.COMMON_ERROR.getCode(), "JOB执行错误"),
    JOB_INTERRUPT_ERROR(ResponseCode.COMMON_ERROR.getCode(), "JOB执行中断"),
    JOB_MISS_DP_TABLE_CONFIG_ERROR(ResponseCode.COMMON_ERROR.getCode(), "JOB缺失DP表配置"),

    //批次管理
    BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR(17004001, "未查询到批次信息"),
    BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR(17004002, "未查询到受让主体信息"),
    BATCH_MGM_REMARK_LENGTH_OVER_ERROR(17004003, "备注超过500字"),
    BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR(17004004, "不存在的业务模式"),
    BATCH_ENTRUST_STATUS_ERROR(17004005, "当前状态不支持委案操作"),
    BATCH_ENTRUST_ASSIGNED_SUBJECT_EMPTY_ERROR(17004006, "受让主体信息为空"),
    BATCH_AUTH_ERROR(170004007,"无该批次权限"),
    CONTRACT_RECORD_NOT_EXIST(170004008,"协议记录不存在"),
    CONTRACT_INFO_EMPTY_ERROR(170004009,"协议信息不存在"),
    TRANSFER_SUBJECT_CONFIG_EMPTY(170004010,"债权主体信息配置缺失"),
    SMS_RECEIPT_STATUS_ERROR(170004011,"当前状态不允许生成短信回执"),
    SMS_TEMPLATE_EMPTY_ERROR(170004012,"无匹配的短信模板"),
    SEND_SMS_STATUS_CHECK_ERROR(170004013, "当前状态不允许发送短信"),
    SEND_SMS_RECORD_CHECK_ERROR(170004014, "短信发送中或已发送成功，不可重复发送"),
    BATCH_CREATE_APPROVAL_ERROR(170004015,"发起委案审批失败"),
    BATCH_RECYCLE_STATUS_ERROR(17004016, "当前状态不支持回收操作"),
    BATCH_LAW_MODE_NOT_SUPPORT_ERROR(17004017, "不支持的业务模式"),
    BATCH_LAW_MODE_NOT_CONFIG_ERROR(17004018, "所属公司的业务模式未配置"),
    CONTRACT_CREATE_ERROR(170004019,"协议生成失败"),
    BATCH_LAW_SMS_SEND_OVER_ERROR(17004020, "短信发送已发起，请不要重复操作！"),

    ASSET_BATCH_NO_NOT_EXIST_ERROR(17004021, "未查询到资产包信息"),
    ASSET_BATCH_SOLD_STATUS_ERROR(17004022, "当前状态不允许操作出让"),
    ASSET_BATCH_SOLD_FILE_ERROR(17004023, "附件校验异常，请联系系统管理员"),
    ASSET_BATCH_SEND_TRANSFER_NOT_TAG_SUC_ERROR(17004024, "当前资产包下，存在案件待发送短信，但打标为非成功状态的案件，请补偿后重试"),
    ASSET_BATCH_SEND_SFTP_STATUS_ERROR(17004025, "当前资产包状态非已出让，不支持此操作"),
    ASSET_BATCH_SEND_SFTP_CASE_STATUS_ERROR(17004026, "当前资产包下存在非已出让的案件，不支持此操作"),
    ASSET_BATCH_SEND_SFTP_CASE_TAG_STATUS_ERROR(17004027, "当前资产包下存在打标失败的案件，不支持此操作"),
    ASSET_BATCH_SMS_CONTRACT_NO_CASE_ERROR(17004028, "当前资产包下不存在发送成功的债转短信，请检查后重试"),
    ASSET_DEBT_CONTRACT_STATUS_ERROR(170004029, "当前资产包状态不允许生成债转协议"),
    ASSET_DEBT_CONTRACT_CASE_STATUS_ERROR(170004030, "当前资产包下存在案件状态非【已封包】【待发送债转短信】【已出让】，不允许生成债转协议"),
    ASSET_DEBT_CONTRACT_GENERATE_ERROR(170004031, "当前资产包债转协议生成中或已生成，请勿重复操作"),
    ASSET_BATCH_SOLD_CASE_TAG_STATUS_ERROR(17004032, "当前批次下，存在已封包案件未打标成功，请稍后重试"),
    ASSET_SMS_RECEIPT_STATUS_ERROR(170004033, "当前状态不允许生成短信回执或已经生成过"),
    ASSET_BATCH_PACKET_APPROVAL_ERROR(170004034,"发起资产包封包审批失败"),
    ASSET_BATCH_PACKET_STATUS_ERROR(170004035, "当前资产包非待封包状态，不允许发起封包操作！"),

    //委案作业
    CASE_EXPORT_ERROR(170005001,"导出失败"),
    CASE_AUTH_ERROR(170005002,"无该案件权限"),
    CASE_LAW_EVIDENCE_FILE_TYPE_ERROR(170005003,"材料类型错误"),
    CASE_LAW_EVIDENCE_DOWNLOAD_ERROR(170005004,"材料获取异常"),
    CASE_NOT_EXISTS(170005005,"案件不存在"),
    FETCH_CONTRACT_ERROR(170005006,"获取合同异常"),
    CASE_PROGRESS_TYPE_INVALID(170005007,"案件进展状态校验无效，请选择其他状态"),
    CASE_PROGRESS_DETAIL_READABLE_ERROR(170005008,"无该案件进展查看权限"),
    CASE_PROGRESS_DETAIL_EDITABLE_ERROR(170005009,"无该案件进展编辑权限"),
    CASE_PROGRESS_NOT_EXISTS(170005010,"案件进展不存在"),
    CASE_BATCH_NOT_EXISTS(170005011,"案件批次不存在"),
    CASE_PROGRESS_BATCH_NOT_EXISTS(170005012,"案件进展批次不存在"),
    CASE_PROGRESS_TYPE_NOT_EXISTS(170005013,"案件进展阶段不存在"),
    CASE_PROGRESS_TYPE_EDIT_NOT_ALLOWED(170005014,"案件进展阶段不可编辑"),
    CASE_PROGRESS_ATTACH_INFO_ERROR(170005015,"上传附件信息异常"),
    CASE_EMPTY_ERROR(170005016, "查询结果为空，请确认后再操作！"),
    RECYCLE_CASE_STATUS_ERROR(170005017, "所选案件存在非“待委案”、“委案中”的案件，请确认后重新发起！"),
    RECYCLE_CASE_STATUS_SINGLE_ERROR(170005018, "所选案件只能是“待委案”、“委案中”其中一种，请确认后重新发起！"),
    CASE_PROGRESS_NEXT_NOT_EXISTS(170005019, "下一个案件进展不存在"),
    // sftp推送
    SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR(17006001,"获取公司信息为空，请检查后重试"),
    SFTP_PUSH_GET_COMPANY_SFTP_INFO_ERROR(17006002,"公司sftp信息缺失，请检查后重试"),
    SFTP_PUSH_COMPANY_EMAIL_SEND_INFO_ERROR(17006003,"公司邮件发送信息缺失，请检查后重试"),
    SFTP_PUSH_LOGIN_ERROR(17006004,"SFTP登录失败，请检查后重试"),
    SFTP_PUSH_ING_ERROR(17006005, "当前材料推送中，请稍后重试"),
    AUTO_SFTP_PUSH_ING_ERROR(17006006 ,"未先执行材料推送，不能补偿推送新增的证据材料，请检查后重试"),

    // sftp推送
    CONSULT_NOT_EXIST(18001001,"协商记录不存在"),
    REPAY_NO_REPEAT(18001002,"还款流水号重复"),
    CONSULT_EXIST(18001003,"该案件已添加协商还款，请至协商还款菜单查看"),
    CONSULT_PERIODS_ERROR(18001004,"还款计划的期数与协商还款期数不一致"),
    FIRST_REPAY_DATE_ERROR(18001005,"首期还款日与第一期的应还日期不一致"),
    CONSULT_REPAY_DATE_ERROR(18001006,"还款计划越大期数的协商还款日需大于期数小的协商还款日"),
    LOAN_INFO_EMPTY(18001007,"查询核心用户借款信息失败或该用户无借款信息"),
    ORDER_NOT_EXIST(18001008,"核心无该订单信息"),
    AUTO_CALCULATED_VALUE_ERROR(18001009,"协商还款自动计算信息不正确"),
    FIRST_REPAY_DATE_LIMIT(18001010,"协商还款首期还款日超限"),
    CASE_NOT_EXIST_OR_STATUS_ERROR(18001011,"案件不存在或状态非委案中"),
    UNPAID_TOTAL_AMT_NOT_EXIST(18001012,"该案件无待还总金额"),
    PRINCIPAL_UNPAID_AMT_NOT_EXIST(18001013,"该案件无剩余未还本金"),
    STATE_AMT_NOT_EQUALS_CONSULT_AMT(18001014,"分期金额之和不等于协商还款总额"),
    CREATE_AND_AUTO_APPROVAL_ERROR(18001015,"创建审批单失败或无审批单号返回"),
    EXCEL_FILE_TEMPLATE_NOT_EXIST(18001016,"excel文件模板不存在"),
    TEMPLATE_HEADER_INCORRECT(18001017,"模板头字段不正确,请使用正确的模板"),
    REPAYMENT_RECORDS_NOT_EQUAL_PREPAYMENTS(18001018,"流水条数不正确"),
    BATCH_TOTAL_NUM_INCORRECT(18001019,"批次总数不正确"),
    CASE_TOTAL_NUM_INCORRECT(18001020,"案件总数不正确"),
    CASE_UID_TOTAL_NUM_INCORRECT(18001021,"案件客户总数不正确"),
    REPAY_TOTAL_AMT_INCORRECT(18001022,"还款总额不正确"),
    CHECK_STATUS_INCORRECT(18001023,"流水不存在或状态非核对不通过"),
    EXCEL_DATA_PROGRESS_TYPE_INCORRECT(18001024,"案件进展非当前所选案件进展"),
    REPAY_NOS_NOT_INCORRECT(18001025,"请输入已核对且对应案件的还款流水号"),
    EXCEL_DATA_IS_NULL(18001026,"excel表无数据"),
    EXCEL_DATA_EXTEND_MAX_LIMIT(18001027,"excel数据条数大于配置最大条数"),
    NOT_REPAYMENT_IN_PROGRESS(18001028,"审核未通过"),
    EXCEL_DATA_ILLEGAL(18001029,"数据不合法"),
    CONSULT_AMT_OVER_UNPAID_AMT(18001030,"协商金额大于总欠款金额"),
    ORDER_NO_IS_DUPLICATED(18001031,"订单号重复"),
    CASE_STATUS_ERROR(18001032,"案件状态存在非委案中"),

    // 公司
    COMPANY_FULL_NAME_NOT_EXIST(19001001,"公司全称不存在"),
    CONFIG_KEY_EXCEPTION_MSG(18001032, "配置key:%s异常"),

    //调解案件池
    MED_CONTRACT_INFO_IS_NULL(20001001, "【立案通知书获取失败】"),
    MED_STATUS_IS_ERROR(20001002, "调解状态有误！"),
    MED_CASE_INFO_IS_NOT_FILING(20001003, "所选择的案件，存在非已立案状态的案件，请重新选择！"),
    MED_CASE_INFO_APPROVAL_FAIL(20001004, "调解案件结案申请失败！"),
    MANUAL_DISTRIBUTE_NO_USER(20001005, "未找到可用的坐席，请重新选择！"),
    MED_CASE_INFO_IS_NULL(20001006, "获取不到案件明细，请重新选择！"),
    MED_CASE_INFO_ARES_FAIL(20001007, "调解案件结案ares修改失败！"),

    //策略
    MED_BIZFLOW_ERROR(21001001, "策略执行失败"),
    MED_BIZFLOW_EMPTY_ERROR(21001002, "策略返回值为空"),
    MED_BIZFLOW_RULECODE_ERROR(21001003, "策略输出规则码不在配置中"),
    MED_BIZFLOW_RESULT_ERROR(21001004, "策略未返回结案状态！"),

    //验证码
    VCODE_SEND_ERROR(22001001, "验证码获取失败，请稍后重试！"),
    VCODE_GET_FREQUENTLY(22001002, "验证码获取过于频繁，请稍后重试！"),
    VCODE_OVERDUE(22001003, "验证码已过期，请重新获取！"),
    VCODE_ERROR(22001004, "验证码校验不正确，请重新输入！"),

    //官网查询调解案件
    ID_CARD_AND_PHONE_MATCH_ERROR(23001001, "身份证号与姓名不匹配，请确认后重新查询！"),
    PHONE_MATCH_ERROR(23001002, "手机号匹配失败，请确认后重新查询！"),
    MED_NO_MATCH_ERROR(23001003, "案件号不存在，请确认后重新输入！"),

    //资处案件池
    ASSET_CASE_INFO_IS_NULL(24001001, "查询结果为空"),
    ASSET_CASE_INFO_TAG_STATUS_NOT_FAIL(24001002, "所选案件中存在非“打标失败”的案件，请重新选择！"),
    ASSET_CASE_INFO_IMPROPER(24001003, "所选案件不符合要求，请重新选择！"),
    ASSET_CASE_INFO_ELIMINATE_STATUS_ERROR(24401004, "所选案件中存在不可剔除的案件，请重新选择！"),
    ASSET_CASE_INFO_ELIMINATE_FAIL(24401005, "剔除案件失败"),
    ASSET_CASE_INFO_TAG_FAIL(24401006, "打标案件失败"),
    ASSET_CASE_INFO_BATCH_NO_IS_NULL(24401007, "批次不能为空"),
    ASSET_CASE_INFO_SMS_STATUS_ERROR(24401008, "所选案件中非“待发送债转短信”案件，请重新选择！"),
    ASSET_CASE_INFO_NOT_EXIST(24401009, "资处案件数据不存在"),
    ASSET_CASE_INFO_TAG_STATUS_NOT_SUC(24401010, "所选案件打标状态不正确，请重新选择！"),
    ASSET_BATCH_INFO_STATUS_NO_WAIT_PACKET(24401011, "资产包不是待封包不能修改！"),
    ASSET_CASE_INFO_BATCH_NO_NOT_ONE(24401012, "所选案件存在不同的资产包，请选择同一资产包案件重新发起！"),
    ASSET_CASE_INFO_DOUBLE_CHECK_ERROR(24401013, "数据异常，请重新操作或联系管理员！"),
    ASSET_CASE_INFO_NO_HAVE_ASSIGNED_SUBJECT(24401014, "受让主体不存在，请确认数据后重新发起！"),
    ASSET_CASE_INFO_NO_HAVE_TRANSFER_SUBJECT(24401015, "债权主体不存在，请确认数据后重新发起！"),
    ASSET_CASE_INFO_HAVE_MANY_TRANSFER_SUBJECT(24401016, "债权主体存在多个，请确认数据后重新发起！"),
    ASSET_BATCH_INFO_IS_NULL(24401017, "资产包数据不存在！"),
    ASSET_BATCH_INFO_STATUS_NO_WAIT_SOLD(24401018, "资产包不是待封包状态，请重新选择！"),
    CASE_ASSET_EVIDENCE_DOWNLOAD_ERROR(24401019,"材料获取异常"),
    ASSET_BATCH_INFO_TRANSFER_SUBJECT_NO_EQUAL_REQ_TRANSFER_SUBJECT(24401020,"资产包和案件中的债权主体不一致！"),
    ASSET_PACKET_LOCK_ERROR(24401021,"案件打包操作上一次为完成，请勿短时间重复使用！"),
    ASSET_CASE_OPERATE_ERROR(24401022,"操作中案件状态有变化，请刷新后重试！！"),
    ;



    private final Integer code;
    private final String msg;

    ResponseCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
