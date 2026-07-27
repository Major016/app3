package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 消息类型
 * @Date 2018/11/28
 */

public enum MessageType implements EnumMessage {
//后台任务
    @ApiModelProperty(value = "后台任务")
    BACKGROUND,

    @ApiModelProperty(value = "任务中心")
    TASK_BOX,

    @ApiModelProperty(value = "提醒消息")
    REMINDER_MESSAGE,

    @ApiModelProperty(value = "法务待办任务")
    LEGAI_TASK_MESSAGE,

    @ApiModelProperty(value = "系统广播")
    SYSTEM_NOTICE,

    @ApiModelProperty(value = "任务通知")
    TASK_NOTICE,

    @ApiModelProperty(value = "业务通知")
    BUSINESS_NOTICE,

    @ApiModelProperty(value = "AI辅助拨打通知")
    AI_ASSIST_CALL_NOTICE
}
