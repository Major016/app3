package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

public enum HandleType implements EnumMessage {

    @ApiModelProperty("回复申请")
    REPLY_APPLY,

    @ApiModelProperty("提退申请")
    REJECT_APPLY,

    @ApiModelProperty("工单处理")
    HANDLE_ORDER;

}
