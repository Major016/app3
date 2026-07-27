package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CaseApplyStatus
 */
public enum CaseApplyStatus implements EnumMessage {

    @ApiModelProperty(value = "待审批")
    PENDING,
    @ApiModelProperty(value = "审批通过")
    PASS,
    @ApiModelProperty(value = "审批拒绝")
    REJECT

}
