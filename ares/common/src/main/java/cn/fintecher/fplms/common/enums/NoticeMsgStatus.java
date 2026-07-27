package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * The enum Notice msg status.
 */
public enum NoticeMsgStatus implements EnumMessage{
    /**
     * Read notice msg status.
     */
    @ApiModelProperty(value = "已读")
    READ,

    /**
     * Unread notice msg status.
     */
    @ApiModelProperty(value = "未读")
    UNREAD,

    /**
     * All notice msg status.
     */
    @ApiModelProperty(value = "全部")
    ALL,

    /**
     * Del notice msg status.
     */
    @ApiModelProperty(value = "删除")
    DEL
}
