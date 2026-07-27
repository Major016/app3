package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;


public enum SwitchStates implements EnumMessage {
    @ApiModelProperty("开启")
    OPEN,
    @ApiModelProperty("关闭")
    CLOSE
}
