package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * @Author: chengyuanbo
 * @Date: 2020-02-24 10:36
 * @Description: 还款方式（佣金/绩效比例设置专用）
 */
public enum PaymentAccountType implements EnumMessage {

    @ApiModelProperty("账户")
    ACCOUNT,
    @ApiModelProperty("车贷卡")
    CAR_LOAN_CARD

}

