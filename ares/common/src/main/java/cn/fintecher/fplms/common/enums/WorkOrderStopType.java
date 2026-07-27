package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
/**
 * 停催类型枚举
 * @Description 停催类型枚举
 * @Author chenxy
 * @Date 2018/7/27 11:05
 * @Version V1.0
 **/
public enum WorkOrderStopType implements EnumMessage{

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
