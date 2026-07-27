package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * @Author: chengyuanbo
 * @Date: 2020-02-24 10:36
 * @Description: 收款方式
 */
public enum PaymentType implements EnumMessage {

    @ApiModelProperty("支付宝")
    ALIPAY,
    @ApiModelProperty("微信")
    WECHAT,
    @ApiModelProperty("银行卡")
    BANK_CARD,
    @ApiModelProperty("车贷卡")
    CAR_LOAN_CARD

}
