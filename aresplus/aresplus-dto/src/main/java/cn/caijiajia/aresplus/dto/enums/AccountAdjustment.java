package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 * 调账类型
 */
public enum AccountAdjustment implements EnumMessage {
    //调整委外方确认金额
    @ApiModelProperty("调整委外方确认金额")
    ADJUSTED_CONFIRMATION,
    //调整入账金额
    @ApiModelProperty("调整入账金额")
    ADJUSTED_AMOUNT
}
