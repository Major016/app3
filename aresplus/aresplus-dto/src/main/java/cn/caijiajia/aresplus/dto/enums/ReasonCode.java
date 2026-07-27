package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 入催原因码
 */
public enum ReasonCode implements EnumMessage {

    @ApiModelProperty("自定义入催")
    CUSTOM,

    @ApiModelProperty("延滞入催")
    DELAY,

    @ApiModelProperty("关联入催")
    RELATION,

    @ApiModelProperty("提醒入催")
    REMIND,

    @ApiModelProperty("出催")
    OVER


}
