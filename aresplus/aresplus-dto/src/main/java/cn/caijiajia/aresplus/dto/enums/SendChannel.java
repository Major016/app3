package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum SendChannel implements EnumMessage {
    @ApiModelProperty("SMS")
    SMS,
    @ApiModelProperty("EMAIL")
    EMAIL,
    @ApiModelProperty("APP")
    APP,
    @ApiModelProperty("微信")
    WE_CHAT
}
