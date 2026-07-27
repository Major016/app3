package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description
 * @Date 2020/12/2 14:03
 **/

public enum OperationSymbol implements EnumMessage{

    @ApiModelProperty("大于")
    GT,
    @ApiModelProperty("小于")
    LT,
    @ApiModelProperty("等于")
    EQ,
    @ApiModelProperty("不等于")
    NEQ,
}
