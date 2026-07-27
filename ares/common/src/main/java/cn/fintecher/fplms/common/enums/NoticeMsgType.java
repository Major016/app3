package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

public enum NoticeMsgType implements EnumMessage{
    @ApiModelProperty(value = "审批类")
    APPROVE,

    @ApiModelProperty(value = "案件流出")
    CASE_TURN,

    @ApiModelProperty(value = "预约还款")
    REPAY_APPOINTMENT,

    @ApiModelProperty(value = "下次跟进")
    NEXT_FOLLOW_UP,

    @ApiModelProperty(value = "客户登录")
    APP_LOGIN,

    @ApiModelProperty(value = "实时还款通知")
    REAL_TIME_REPAYMENT,

    @ApiModelProperty(value = "人员入职信息")
    STAFF_ENTRY,

    @ApiModelProperty(value = "人员离职信息")
    STAFF_LEAVE,

    @ApiModelProperty(value = "进线提醒")
    INBOUND,

    @ApiModelProperty(value = "转人工信息")
    TRANSFER_TO_MANUAL,

    @ApiModelProperty(value = "全部")
    ALL,

    @ApiModelProperty(value = "来电提醒")
    CALL_ALERT,

    @ApiModelProperty(value = "工单处理")
    WORKORDER_PROCESSING,

    @ApiModelProperty(value = "补充总结")
    FOLLOWUP_RECORD_REPAIR,

    @ApiModelProperty(value = "工单催办")
    URGE_ORDER,

    @ApiModelProperty(value = "策略推荐")
    STRATEGY_RECOMMERD,

    @ApiModelProperty(value = "客户上传材料")
    UPLOAD,

    @ApiModelProperty(value = "案件结案")
    MED_CASE_CLOSE,

    @ApiModelProperty(value = "云短信")
    CLOUD_SMS,

    @ApiModelProperty(value = "案件过期")
    MED_CASE_EXPIRED,

    @ApiModelProperty(value = "案件查询")
    CASE_SEARCH,

    @ApiModelProperty(value = "重要提醒")
    IMPORTANT_REMINDER,

    @ApiModelProperty(value = "短信回复")
    SMS_REPLY,
}
