package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 动作类型
 */
public enum ActionType implements EnumMessage {
    @ApiModelProperty(value = "客户停催")
    CASE_STOP,
    @ApiModelProperty(value = "客户停催自动解除")
    CASE_STOP_REMOVE_AUTO,
    @ApiModelProperty(value = "客户停催手动解除")
    CASE_STOP_REMOVE,
    @ApiModelProperty(value = "电话停催")
    PHONE_STOP,
    @ApiModelProperty(value = "电话停催自动解除")
    PHONE_STOP_REMOVE_AUTO,
    @ApiModelProperty(value = "电话停催手动解除")
    PHONE_STOP_REMOVE,
    @ApiModelProperty(value = "短信停催")
    SMS_STOP,
    @ApiModelProperty(value = "短信停催自动解除")
    SMS_STOP_REMOVE_AUTO,
    @ApiModelProperty(value = "短信停催手动解除")
    SMS_STOP_REMOVE,

    @ApiModelProperty(value = "外部投诉倾向")
    EXTERNAL_COMPLAINTS,
    @ApiModelProperty(value = "协商还款")
    CONSULT_REIMBURSEMENT,
    @ApiModelProperty(value = "不认识借款人")
    NOT_KNOWING_THE_BORROWER,
    @ApiModelProperty(value = "已还款被催收和敏感人群")
    SENSITIVE_CROWD,


}
