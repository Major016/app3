package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum  SendResult implements EnumMessage {

    @ApiModelProperty(value = "发送成功")
    SUCCESS,
    @ApiModelProperty(value = "发送失败")
    FAILURE,
}
