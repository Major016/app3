package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * The enum Sms send result.
 */
public enum SmsSendResult implements EnumMessage{

    /**
     * Success sms send result.
     */
    @ApiModelProperty(value = "发送成功")
    SUCCESS,
    /**
     * Fail sms send result.
     */
    @ApiModelProperty(value = "发送失败")
    FAIL,
}
