package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 工单案件归属类型
 */
public enum WorkOrderCaseAttributionType implements EnumMessage {


    @ApiModelProperty("无所属")
    A(0, "无所属"),

    @ApiModelProperty("委外")
    B(1, "委外"),

    @ApiModelProperty("出让")
    C( 2, "出让"),

    @ApiModelProperty("内催")
    D(3, "内催"),

    @ApiModelProperty("法诉")
    E( 4, "法诉"),

    @ApiModelProperty("D#999")
    F( 5, "D#999");

    Integer code;
    String value;

    WorkOrderCaseAttributionType(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    /**
     * 根据value获取code
     * @param value value
     * @return String
     */
    public static String fingValue(String value) {
        if (null == value) {
            return null;
        }
        switch (value) {
            case "委外":
                return WorkOrderCaseAttributionType.B.value;
            case "出让":
                return WorkOrderCaseAttributionType.C.value;
            case "内催":
                return WorkOrderCaseAttributionType.D.value;
            case "法诉":
                return WorkOrderCaseAttributionType.E.value;
            default:
                return null;
        }
    }

    /**
     * 获取code
     * @return Integer
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取value
     * @return String
     */
    public String getValue() {
        return value;
    }
}
