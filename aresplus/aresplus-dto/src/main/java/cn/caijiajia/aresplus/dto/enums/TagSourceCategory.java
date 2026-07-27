package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

public enum TagSourceCategory implements EnumMessage {

    @ApiModelProperty(value = "系统自有")
    SYSTEM,

    @ApiModelProperty(value = "特征平台")
    FETURE_HUB,

    @ApiModelProperty(value = "魔方平台")
    MAGIC;

}
