package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 案件池催收状态
 * @Author: qijigui
 * @Date: 2018-09-11 10:59
 * @Description: 案件池催收状态
 */
public enum CollectionStatus implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    WAIT_DISTRIBUTE,
    @ApiModelProperty("内催待分配")
    INNER_WAIT_DISTRIBUTE,
    @ApiModelProperty("内催催收中")
    INNER_COLLECTING,
    @ApiModelProperty("内催归C")
    INNER_BANKC,
    @ApiModelProperty("内催结清")
    INNER_PAYOFF,
    @ApiModelProperty("内催回收")
    INNER_RETURN,
    @ApiModelProperty(value = "内催停催")
    INNER_PAUSE,

    @ApiModelProperty("委外待分配")
    OUTER_WAIT_DISTRIBUTE,
    @ApiModelProperty("委外催收中")
    OUTER_COLLECTING,
    @ApiModelProperty("委外归C")
    OUTER_BANKC,
    @ApiModelProperty("委外结清")
    OUTER_PAYOFF,
    @ApiModelProperty("委外回收")
    OUTER_RETURN,

    @ApiModelProperty("诉讼待分配")
    LAW_WAIT_DISTRIBUTE,
    @ApiModelProperty("诉讼催收中")
    LAW_COLLECTING,
    @ApiModelProperty("诉讼回收")
    LAW_RETURN,

    @ApiModelProperty("待核销")
    WAIT_VERIFY,

    @ApiModelProperty("已核销")
    VERIFIED,
    /**
     * 案件流转或回收状态
     */
    @ApiModelProperty("任务被关闭")
    SHUT_DOWN,


}
