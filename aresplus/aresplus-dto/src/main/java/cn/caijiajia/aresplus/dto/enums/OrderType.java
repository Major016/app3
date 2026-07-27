package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jpp
 * @Description: 订单阶段
 * @Date 2021/7/8
 */
public enum OrderType implements EnumMessage {
    @ApiModelProperty("现金")
    CASH,
    @ApiModelProperty("信用卡金额待偿")
    BALANCE_TRANSFER
}
