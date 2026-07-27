package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * App的催收状态
 * @Author: jian.li
 * @Description: App的催收状态
 * @Date 2019/1/9
 */
public enum AppCollectionStatus implements EnumMessage {
//催收中
    @ApiModelProperty("催收中")
    COLLECTING,
    @ApiModelProperty("已归C")
    BACK_C,
    @ApiModelProperty("已结清")
    PAYOFF,
    @ApiModelProperty("协催中")
    ASSISTING,
    @ApiModelProperty("协催结束")
    ASSIST_OVER
}
