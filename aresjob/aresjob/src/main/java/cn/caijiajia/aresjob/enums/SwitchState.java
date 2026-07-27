package cn.caijiajia.aresjob.enums;

import io.swagger.annotations.ApiModelProperty;

public enum SwitchState implements EnumMessage {
    @ApiModelProperty("开启")
    OPEN,
    @ApiModelProperty("关闭")
    CLOSE
}