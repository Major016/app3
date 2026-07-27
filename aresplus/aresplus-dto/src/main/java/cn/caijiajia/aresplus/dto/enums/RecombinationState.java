package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum RecombinationState implements EnumMessage{

    @ApiModelProperty("即首次进入系统的案件")
    F,
    @ApiModelProperty("触发重组策略的原系统内案件")
    Y,
    @ApiModelProperty("人工名单指定需要发生强制重组的案件")
    D,
    @ApiModelProperty("默认值，不发生重组")
    N
}
