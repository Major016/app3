package cn.caijiajia.aresjob.enums;

public enum AiCaseFailMsgEnum implements EnumMessage {

    /**
     * 有主催经办、逾期金额小于等于0 、无效规则码、客户出催、客户停催、无可分配资源、日终清理、其他
     */

    /**
     * 无可分配资源   逾期金额小于等于0
     */

    ALLOCATED("ALLOCATED", "有主催经办"),

    RULE_ERROR("RULE_ERROR", "无效规则码"),

    OUT_COLLECTION("OUT_COLLECTION", "客户出催"),

    CASE_STOP("CASE_STOP", "客户停催"),

    DAY_CLEAR("DAY_CLEAR", "日终清理"),

    OTHER("OTHER", "其他"),

    REPAYED("REPAYED", "逾期金额小于等于0"),

    NO_RESOURCE("NO_RESOURCE", "无可分配资源"),

    ;

    String code;

    String desc;


    AiCaseFailMsgEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

