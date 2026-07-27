package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 注水线维度
 * @Date 2021/05/28 11:01
 **/
public enum InjectionType implements EnumMessage {

    @ApiModelProperty("欠款总金额")
    TOTAL_UNPAID_AMOUNT,
    @ApiModelProperty("逾期总金额")
    TOTAL_OVERDUE_AMOUNT,
    @ApiModelProperty("欠款总本金")
    TOTAL_UNPAID_PRINCIPAL,

    @ApiModelProperty("申请调节金额")
    MEDIATION_APPLY_AMOUNT
}
