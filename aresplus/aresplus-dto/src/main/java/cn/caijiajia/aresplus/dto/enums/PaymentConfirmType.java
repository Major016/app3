package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: chengyuanbo
 * @Date: 2018-10-13 15:36
 * @Description:回款确认方式
 */
public enum PaymentConfirmType implements EnumMessage {
    @ApiModelProperty("自动确认")
    AUTO,
    @ApiModelProperty("手动确认")
    MANUAL
}
