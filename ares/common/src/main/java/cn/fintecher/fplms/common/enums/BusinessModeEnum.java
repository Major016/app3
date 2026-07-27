package cn.fintecher.fplms.common.enums;

/**
 * BusinessModeEnum
 */
public enum BusinessModeEnum implements EnumMessage{

    GUARANTEE("GUARANTEE", "融担"),
    LOAN("LOAN", "小贷"),

    ;

    String code;
    String desc;

    BusinessModeEnum(String code, String desc) {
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
