package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum ShowOrNot implements EnumMessage {
    @ApiModelProperty(value = "可见")
    YES,
    @ApiModelProperty(value = "不可见")
    NO
}
