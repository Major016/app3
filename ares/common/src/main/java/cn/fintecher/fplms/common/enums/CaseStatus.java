package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CaseStatus
 * @ClassName CaseStatus
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/12/9 11:09
 * 案件类型
 **/
public enum CaseStatus implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    WAIT_DISTRIBUTE,
    @ApiModelProperty("待分配")
    INNER_WAIT_DISTRIBUTE,
    @ApiModelProperty("催收中")
    INNER_COLLECTING,
    @ApiModelProperty("归C")
    INNER_BANKC,
    @ApiModelProperty("结清")
    INNER_PAYOFF,
    @ApiModelProperty("回收")
    INNER_RETURN,
    @ApiModelProperty(value = "停催")
    INNER_PAUSE,
    @ApiModelProperty("待分配")
    OUTER_WAIT_DISTRIBUTE,
    @ApiModelProperty("催收中")
    OUTER_COLLECTING,
    @ApiModelProperty("归C")
    OUTER_BANKC,
    @ApiModelProperty("结清")
    OUTER_PAYOFF,
    @ApiModelProperty("回收")
    OUTER_RETURN,

    @ApiModelProperty("待核销")
    WAIT_VERIFY,
    @ApiModelProperty("已核销")
    VERIFIED

}
