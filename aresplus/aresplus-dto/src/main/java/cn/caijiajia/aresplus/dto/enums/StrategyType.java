package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 */
public enum StrategyType implements EnumMessage {
//账单
    @ApiModelProperty(value = "账单")
    BILL,
    @ApiModelProperty(value = "月初")
    EARLY_MONTH


}
