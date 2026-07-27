package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 申请类型
 * @Author: qijigui
 * @Date: 2018-09-18 13:42
 * @Description: 申请类型
 */
public enum ApplyCategory implements EnumMessage {
    //委外调账
    @ApiModelProperty(value = "客户停催审批")
    CASE_STOP,
    @ApiModelProperty(value = "客户停催解除审批")
    CASE_STOP_REMOVE,
    @ApiModelProperty(value = "客户停催修改审批")
    CASE_STOP_MODIFY,
    @ApiModelProperty(value = "短信停催修改审批")
    SMS_CASE_STOP_MODIFY,
    @ApiModelProperty(value = "短信停催解除审批")
    SMS_CASE_STOP_REMOVE,
    @ApiModelProperty(value = "电话停催修改审批")
    PHONE_CASE_STOP_MODIFY,
    @ApiModelProperty(value = "电话停催解除审批")
    PHONE_CASE_STOP_REMOVE,
    // 停调
    @ApiModelProperty(value = "客户停调审批")
    CASE_MEDIATE,
    @ApiModelProperty(value = "客户停调解除审批")
    CASE_MEDIATE_REMOVE,
    @ApiModelProperty(value = "客户停调修改审批")
    CASE_MEDIATE_MODIFY,
    @ApiModelProperty(value = "短信停调修改审批")
    SMS_CASE_MEDIATE_MODIFY,
    @ApiModelProperty(value = "短信停调解除审批")
    SMS_CASE_MEDIATE_REMOVE,
    @ApiModelProperty(value = "电话停调修改审批")
    PHONE_CASE_MEDIATE_MODIFY,
    @ApiModelProperty(value = "电话停调解除审批")
    PHONE_CASE_MEDIATE_REMOVE,

    @ApiModelProperty(value = "委外审批")
    ADJUSTMENT_OUT,
    @ApiModelProperty(value = "客户标签调整")
    TAG_USER,
    @ApiModelProperty(value = "案件类型调整")
    CASE_ADJUSTMENT,
    @ApiModelProperty(value = "工单审批")
    WORK_ORDER,
    @ApiModelProperty(value = "私有短信模板审批")
    PRIVATE_SMS_TEMPLATE,
    @ApiModelProperty(value = "工作手机关机重启审批")
    WORK_PHONE_SHUTDOWN_OR_RESTART,
    @ApiModelProperty(value = "云手机关机重启审批")
    CLOUD_MOBILE_SHUTDOWN_OR_RESTART,

    @ApiModelProperty(value = "委外减免审批")
    OUTER_REDUCTION,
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
    @ApiModelProperty(value = "资产包封包审批")
    ASSET_PACKET,
    @ApiModelProperty(value = "工单审批-投诉材料上传")
    WORK_ORDER_COMPLAINT_FILE,
    @ApiModelProperty(value = "工单作废审批")
    WORK_ORDER_CANCEL,
}
