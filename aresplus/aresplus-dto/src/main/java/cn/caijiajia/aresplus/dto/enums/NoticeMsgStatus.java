package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

public enum NoticeMsgStatus implements EnumMessage {
    @ApiModelProperty(value = "已读")
    READ,

    @ApiModelProperty(value = "未读")
    UNREAD,

    @ApiModelProperty(value = "全部")
    ALL,

    @ApiModelProperty(value = "删除")
    DEL
}

