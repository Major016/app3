package cn.fintecher.fplms.common.enums;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/9/3 14:11
 */
public enum Tenant implements EnumMessage {

    SHUHE("shuhe", "数禾"),
    ZXXJ("zxxj", "中信消金");

    private String code;
    private String value;

    Tenant(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

}
