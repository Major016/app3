package cn.fintecher.fplms.common.enums;


import io.swagger.annotations.ApiModelProperty;

/**
 * AddressStatus
 */
public enum AddressStatus implements EnumMessage {
    @ApiModelProperty("有效")
    VALIDADDR,
    @ApiModelProperty("无效")
    NOADDR,
    @ApiModelProperty("未知")
    UNKNOWN
}
