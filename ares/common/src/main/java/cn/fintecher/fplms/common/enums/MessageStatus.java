package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author wxd
 * @Description 短信发送状态码
 * @Date 2018/12/18 10:44
 */
public enum MessageStatus implements EnumMessage {
//发送成功
    @ApiModelProperty("发送成功")
    SEND_SUCCESS,

    @ApiModelProperty("发送失败")
    SEND_FAIL
}
