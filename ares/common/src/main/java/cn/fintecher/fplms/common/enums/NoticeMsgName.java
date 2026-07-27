package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

public enum NoticeMsgName implements EnumMessage{
    // 停催
    @ApiModelProperty(value = "案件停催")
    PAUSE_CASE,
    @ApiModelProperty(value = "案件停催")
    CASE_STOP,

    @ApiModelProperty(value = "客户停催修改审批")
    CASE_STOP_MODIFY,

    @ApiModelProperty(value = "案件停催解除")
    PAUSE_CASE_ACTIVE,

    @ApiModelProperty(value = "短信编辑停催审批")
    SMS_CASE_STOP_MODIFY,

    @ApiModelProperty(value = "短信解除停催审批")
    SMS_CASE_STOP_REMOVE,

    @ApiModelProperty(value = "电话编辑停催审批")
    PHONE_CASE_STOP_MODIFY,

    @ApiModelProperty(value = "电话解除停催审批")
    PHONE_CASE_STOP_REMOVE,

    // 停调
    @ApiModelProperty(value = "客户停调审批")
    CASE_MEDIATE,

    @ApiModelProperty(value = "客户停调修改审批")
    CASE_MEDIATE_MODIFY,

    @ApiModelProperty(value = "客户停调解除审批")
    CASE_MEDIATE_REMOVE,

    @ApiModelProperty(value = "短信停调修改审批")
    SMS_CASE_MEDIATE_MODIFY,

    @ApiModelProperty(value = "短信停调解除审批")
    SMS_CASE_MEDIATE_REMOVE,

    @ApiModelProperty(value = "电话停调修改审批")
    PHONE_CASE_MEDIATE_MODIFY,

    @ApiModelProperty(value = "电话停调解除审批")
    PHONE_CASE_MEDIATE_REMOVE,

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

    @ApiModelProperty(value = "转人工案件通知")
    TRANSFER_TO_MANUAL_CASE,

    @ApiModelProperty(value = "未知来电")
    UNKNOWN_CALL_IN,

    @ApiModelProperty(value = "本人来电")
    SELF_CALL_IN,

    @ApiModelProperty(value = "三方来电")
    THIRD_CALL_IN,

    @ApiModelProperty(value = "私有短信模板审批")
    PRIVATE_SMS_TEMPLATE,

    @ApiModelProperty(value = "收到新工单")
    RECEIVE_NEWORDER,

    @ApiModelProperty(value = "超时未处理完成")
    NOT_PROCESSED,

    //电话总结待补充
    @ApiModelProperty(value = "电话总结待补充")
    FOLLOWUP_RECORD_REPAIR,

    @ApiModelProperty(value = "工单催办")
    URGE_ORDER,

    @ApiModelProperty(value = "策略推荐")
    STRATEGY_RECOMMERD,

    @ApiModelProperty(value = "登录微信小程序")
    WECHAT_MINI_LOGIN,

    @ApiModelProperty(value = "登录支付宝小程序")
    ZFB_MINI_LOGIN,

    @ApiModelProperty(value = "上传材料")
    UPLOAD,

    @ApiModelProperty(value = "投诉安抚")
    COMPLAINT_APPEASEMENT,

    @ApiModelProperty(value = "客户标签调整审批")
    USER_TAG,

    @ApiModelProperty(value = "委外审批")
    ADJUSTMENT_OUT,

    @ApiModelProperty(value = "案件类型调整审批")
    CASE_ADJUSTMENT,

    @ApiModelProperty(value = "工单审批")
    WORK_ORDER,

    @ApiModelProperty(value = "工作手机关机重启审批")
    WORK_PHONE_CLOSE_RESTART,

    @ApiModelProperty(value = "委外减免审批")
    OUTER_REDUCTION,
    @ApiModelProperty(value = "AI在线转接提醒")
    TRANSFER_AI_TO_MANUAL,

    @ApiModelProperty(value = "委案审批")
    LAW_ENTRUST,

    @ApiModelProperty(value = "法诉协商还款审批")
    LAW_CONSULT_REPAYMENT_SINGLE,

    @ApiModelProperty(value = "法诉协商还款（双岗）审批")
    LAW_CONSULT_REPAYMENT_TWO,

    @ApiModelProperty(value = "法诉补充证据上传审批")
    LAW_SUPPLEMENT_EVIDENCE_UPLOAD,

    @ApiModelProperty(value = "留案申请审批")
    LAW_LEAVE_CASE,

    @ApiModelProperty(value = "协商还款申请审批")
    NEGOTIATE_REPAYMENT,

    @ApiModelProperty(value = "新增联系人审批")
    CONTACT_ADD,

    @ApiModelProperty(value = "调解结案审批")
    MEDIATION_CLOSE,

    @ApiModelProperty(value = "调解留案审批")
    MEDIATION_LEAVE,

    @ApiModelProperty(value = "调解协商还款审批")
    MEDIATION_CONSULT_REPAYMENT,

    @ApiModelProperty(value = "电子律师函首次点击通知")
    FIRST_DOWNLOAD_ELAWYER_LETTER,

    @ApiModelProperty(value = "案件结案")
    MED_CASE_CLOSE,

    @ApiModelProperty(value = "云短信来信")
    CLOUD_SMS_RECEIVE,

    @ApiModelProperty(value = "案件过期")
    MED_CASE_EXPIRED,

    @ApiModelProperty(value = "客户官网案件查询")
    CASE_SEARCH_OFFICIAL_WEBSITE,

    @ApiModelProperty(value = "资产包封包审批")
    ASSET_PACKET,

    @ApiModelProperty(value = "工单审批-投诉材料上传")
    WORK_ORDER_COMPLAINT_FILE,

    @ApiModelProperty(value = "工单作废审批")
    WORK_ORDER_CANCEL,

    @ApiModelProperty(value = "违规提醒")
    VIOLATION_REMINDER,

    @ApiModelProperty(value = "工作手机短信")
    WORK_SMS_RECEIVE,
    ;
}
