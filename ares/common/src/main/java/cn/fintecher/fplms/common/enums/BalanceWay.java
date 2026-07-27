package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 配平方式
 * @Description 配平方式
 * @Date 2020/11/18 11:08
 **/
public enum BalanceWay implements EnumMessage{

    @ApiModelProperty("优先配平金额，兼顾户数")
    AMOUNT,
    @ApiModelProperty("优先配平户数，兼顾金额")
    NUMBER
}
