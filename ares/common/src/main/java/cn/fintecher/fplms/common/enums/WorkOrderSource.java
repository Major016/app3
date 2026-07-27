package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 工单来源枚举
 * @Description: 工单来源枚举
 * @Author: YongQi
 * @Date: 2020/5/26 15:05
 */
public enum WorkOrderSource implements EnumMessage{

    @ApiModelProperty("客服")
    CUSTOMER("CUSTOMER", "客服"),

    @ApiModelProperty("BPM")
    BPM("BPM", "BPM"),

    @ApiModelProperty("质检")
    QUALITY("QUALITY", "质检"),

    ;

    String code;
    String value;

    WorkOrderSource(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static String findType(String key) {
        switch (key) {
            case "BPM":
                return WorkOrderSource.BPM.value;
            case "QUALITY":
                return WorkOrderSource.QUALITY.value;
            case "CUSTOMER":
                return WorkOrderSource.CUSTOMER.value;
            default:
                return null;
        }
    }
}
