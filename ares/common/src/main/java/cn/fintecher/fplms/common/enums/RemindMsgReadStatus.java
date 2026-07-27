package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:peishouwen
 * @Desc:
 * @Date:Create in 17:40 2018/7/28
 */
public enum RemindMsgReadStatus implements EnumMessage {
    //已读
    @ApiModelProperty("已读")
    READ,
    @ApiModelProperty("未读")
    UNREAD,
    @ApiModelProperty(value = "定时")
    SCHEDULE
}
