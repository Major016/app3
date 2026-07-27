package cn.fintecher.fplms.common.enums;

/**
 * BusinessSceneEnum
 */
public enum BusinessSceneEnum implements EnumMessage{

    REDUCE("REDUCE", "减免"),
    STOP_CALL("STOP_CALL", "停催"),
    NEGOTIATE_REPAYMENT("NEGOTIATE_REPAYMENT", "协商还款"),

    ;

    String code;
    String desc;

    BusinessSceneEnum(String code, String desc) {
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
