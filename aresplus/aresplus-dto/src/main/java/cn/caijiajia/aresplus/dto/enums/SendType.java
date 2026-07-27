package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 发送时间类别
 * @Date 2020/11/20 11:26
 **/
public enum SendType implements EnumMessage {

    @ApiModelProperty("还款日前")
    PAYDAY_BEFORE,
    @ApiModelProperty("还款日后")
    PAYDAY_AFTER,
    @ApiModelProperty("账单日前")
    BILL_BEFORE,
    @ApiModelProperty("账单日后")
    BILL_AFTER

}
