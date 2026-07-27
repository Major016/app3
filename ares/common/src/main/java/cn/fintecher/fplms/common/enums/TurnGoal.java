package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 流转去向
 * @Date 2018/10/11
 */
public enum TurnGoal implements EnumMessage {
    @ApiModelProperty("从电催到电催")
    TEL_TO_TEL,
    @ApiModelProperty("从电催到委外")
    TEL_TO_OUT,
    @ApiModelProperty("从电催到外访")
    TEL_TO_VISIT,
    @ApiModelProperty("从电催到诉讼")
    TEL_TO_LEGAL,
    @ApiModelProperty("从电催到核销")
    TEL_TO_VERIFY,
    @ApiModelProperty("从外访到电催")
    VISIT_TO_TEL,
    @ApiModelProperty("从外访到法务")
    VISIT_TO_LEGAL,
    @ApiModelProperty("从诉讼到电催")
    LEGAL_TO_TEL,
    @ApiModelProperty("从诉讼到诉讼")
    LEGAL_TO_LEGAL,
    @ApiModelProperty("从诉讼到外访")
    LEGAL_TO_VISIT,
    @ApiModelProperty("从外访到委外")
    VISIT_TO_OUT,
    @ApiModelProperty("从外访到核销")
    VISIT_TO_VERIFY,
    @ApiModelProperty("从委外到电催")
    OUT_TO_TEL,
    @ApiModelProperty("从委外到外访")
    OUT_TO_VISIT,
    @ApiModelProperty("从委外到核销")
    OUT_TO_VERIFY,
    @ApiModelProperty("从核销到电催")
    VERIFY_TO_TEL,
    @ApiModelProperty("从核销到外访")
    VERIFY_TO_VISIT,
    @ApiModelProperty("从核销到委外")
    VERIFY_TO_OUT,
    @ApiModelProperty("案件分配")
    DISTRIBUTE,
    @ApiModelProperty("转入")
    SHIFT_TO,
    @ApiModelProperty("转出")
    SHIFT_OUT
    }
