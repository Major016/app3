package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author tzl
 * @Date 2021/8/6 16:06
 * @Desc
 */
public enum  ManagementType implements EnumMessage {
    @ApiModelProperty("电话类型")
    TEl_TYPE,
    @ApiModelProperty("短信类型")
    SMS_TYPE,
    @ApiModelProperty("客户类型")
    CASE_TYPE
}
