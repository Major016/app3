package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:chengyuanbo
 * @Desc: 签署文件(车辆交付确认书、分期还款协议、还款承诺函、车辆处置委托书)
 * @Date:Create in 17:23 2020/3/11
 */
public enum SignPaperType implements EnumMessage {
    @ApiModelProperty("车辆交付确认书")
    CAR_DELIVERY_CONFIRMATION,
    @ApiModelProperty("分期还款协议")
    INSTALLMENT_AGREEMENT,
    @ApiModelProperty("还款承诺函")
    REPAYMENT_COMMITMENT_LETTER,
    @ApiModelProperty("车辆处置委托书")
    CAR_HANDLING_ATTORNEY
}
