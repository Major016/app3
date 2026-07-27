package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 配平维度
 * @Description 配平维度
 * @Date 2020/11/18 11:15
 **/
public enum BalanceDimension implements EnumMessage{

    @ApiModelProperty("按账户逾期总金额配平")
    CURRENT,
    @ApiModelProperty("按账户总金额配平")
    SURPLUS,
}
