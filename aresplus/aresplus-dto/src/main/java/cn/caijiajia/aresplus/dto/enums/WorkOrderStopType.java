package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum WorkOrderStopType implements EnumMessage {

    @ApiModelProperty("号码停催")
    PHONE,

    @ApiModelProperty("短信停催")
    SMS,

    @ApiModelProperty("客户停催")
    CASE;


    public static WorkOrderStopType findType(String key) {
        switch (key) {
            case "PHONE":
                return WorkOrderStopType.PHONE;
            case "SMS":
                return WorkOrderStopType.SMS;
            case "CASE":
                return WorkOrderStopType.CASE;
            default:
                return null;
        }
    }
}
