package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:peishouwen
 * @Desc: 消息模式
 * @Date:Create in 16:58 2018/7/28
 */
public enum ReminderMsgMode implements EnumMessage {
    //弹屏提醒
    @ApiModelProperty("弹屏提醒")
    POPUP,
    @ApiModelProperty("普通提醒")
    COMMON;
}
