package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

public enum NoticeMsgName implements EnumMessage{
    @ApiModelProperty(value = "案件停催")
    PAUSE_CASE,

    @ApiModelProperty(value = "案件停催解除")
    PAUSE_CASE_ACTIVE,

    @ApiModelProperty(value = "案件流出")
    CASE_TURN,

    @ApiModelProperty(value = "预约还款")
    REPAY_APPOINTMENT,

    @ApiModelProperty(value = "下次跟进")
    NEXT_FOLLOW_UP,

    @ApiModelProperty(value = "客户登录APP通知")
    APP_LOGIN,

    @ApiModelProperty(value = "客户登录小程序")
    APPLET_LOGIN,

    @ApiModelProperty(value = "人员入职信息通知")
    STAFF_ENTRY,

    @ApiModelProperty(value = "人员离职信息通知")
    STAFF_LEAVE,

    @ApiModelProperty(value = "实时还款通知")
    REAL_TIME_REPAYMENT,

    @ApiModelProperty(value = "进线客户通知")
    INBOUND,

    @ApiModelProperty(value = "转人工信息通知")
    TRANSFER_TO_MANUAL,

    @ApiModelProperty(value = "未知来电")
    UNKNOWN_CALL_IN,

    @ApiModelProperty(value = "本人来电")
    SELF_CALL_IN,

    @ApiModelProperty(value = "三方来电")
    THIRD_CALL_IN,

    @ApiModelProperty(value = "收到新工单")
    RECEIVE_NEWORDER,

    @ApiModelProperty(value = "超时未处理完成")
    NOT_PROCESSED,

    @ApiModelProperty(value = "案件结案")
    MED_CASE_CLOSE,

    @ApiModelProperty(value = "案件过期")
    MED_CASE_EXPIRED,

    @ApiModelProperty(value = "工单催办")
    URGE_ORDER,

    @ApiModelProperty(value = "违规提醒")
    VIOLATION_REMINDER,
    ;
}
