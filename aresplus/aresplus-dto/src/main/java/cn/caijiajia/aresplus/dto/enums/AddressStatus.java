package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 */
public enum AddressStatus implements EnumMessage {
    @ApiModelProperty("有效")
    VALIDADDR,
    @ApiModelProperty("无效")
    NOADDR,
    @ApiModelProperty("未知")
    UNKNOWN
}
