package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CommissionStrategyType
 *
 * @author qijigui
 */
public enum CommissionStrategyType implements EnumMessage {
//按照户数
    @ApiModelProperty("按照户数")
    NUMBER,
    @ApiModelProperty("按回收率")
    RETURN_RATE

}
