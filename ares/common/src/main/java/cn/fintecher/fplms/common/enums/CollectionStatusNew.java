package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CollectionStatusNew
 *
 * @author qijigui
 */
public enum CollectionStatusNew implements EnumMessage {
    @ApiModelProperty("催收中")
    INNER_COLLECTING,
    @ApiModelProperty("已归C")
    INNER_BANKC,
    @ApiModelProperty("已结清")
    INNER_PAYOFF,
    @ApiModelProperty("协催中")
    ASSISTING
}
