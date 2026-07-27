package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-11 10:59
 * @Description: 案件池催收状态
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
