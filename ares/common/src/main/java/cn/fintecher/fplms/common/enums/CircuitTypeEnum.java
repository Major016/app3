package cn.fintecher.fplms.common.enums;

/**
 * 线路类型
 */
public enum CircuitTypeEnum implements EnumMessage {

    /**
     * 常规
     */
    COMMON("common","常规"),
    /**
     * 云电话
     */
    SIM("sim","云电话"),
    /**
     * 调解
     */
    ADJUST("adjust","调解");


    /**
     * The Code.
     */
    String code;
    /**
     * The Value.
     */
    String value;

    CircuitTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {return code;}

    /**
     * Gets value.
     *
     * @return the value
     */
    public String getValue() {
        return value;
    }
}
