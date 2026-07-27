package cn.caijiajia.aresjob.error;

public enum ResponseCode {

    COMMON_ERROR(16001001, ""),

    FILE_IS_EMPTY(16001002, "文件内空记录"),

    FILE_UPPER_LIMIT_TO_LONG(16001003, "文件内记录上限%s条"),

    FOLLOWUP_AT_IS_NULL(16001004, "「催收操作时间」未填写"),

    FOLLOWUP_AT_FMORT_ERROR(16001005, "「催收操作时间」格式错误"),
    UID_IS_NULL(16001006, "「UID」未填写"),
    UID_NOT_EXISTS(16001007, "「UID」不存在"),

    FOLLOWUP_TYPE_IS_NULL(16001008, "「催收动作类型」未填写"),

    FOLLOWUP_TYPE_ERROR(16001009, "「催收动作类型」错误"),

    CONT_NAME_IS_NULL(16001011, "「联系人姓名」未填写"),

    CONT_NAME_TO_LONG(16001012, "「联系人姓名」至多100字"),

    CONTACT_RELATION_IS_NULL(16001013, "「联系人类型」未填写"),

    CONTACT_RELATION_ERROR(16001014, "「联系人类型」错误"),

    SUMMARY_CODE_IS_NULL(16001015, "「总结码」未填写"),

    SUMMARY_CODE_ERROR(16001016, "「总结码」错误"),

    REMARK_TO_LONG(16001017, "「备注」至多200字"),

    JOB_INTERRUPT_ERROR(ResponseCode.COMMON_ERROR.getCode(), "JOB执行中断"),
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
