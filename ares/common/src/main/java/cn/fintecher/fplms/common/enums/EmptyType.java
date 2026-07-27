package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * EmptyType
 */
public enum EmptyType implements EnumMessage{

    @ApiModelProperty("固定日期" )
    DAY_OF_FIXED,
    @ApiModelProperty("自然月固定N号")
    N_DAY

}
