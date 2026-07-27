package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: qijigui
 * @Date: 2018-10-17 09:38
 * @Description:
 */
public enum RepaymentType implements EnumMessage {
//按期数扣划
    @ApiModelProperty("按期数扣划")
    PERIOD,
    @ApiModelProperty("提前结清")
    ADVANCE,
    @ApiModelProperty("按金额扣划")
    MONEY

}
