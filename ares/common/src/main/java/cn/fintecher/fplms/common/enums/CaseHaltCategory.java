package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 *  CaseHaltCategory
 */
public enum CaseHaltCategory implements EnumMessage {
//案件停催
    @ApiModelProperty(value = "案件停催")
    CASE_HALT,

    @ApiModelProperty(value = "电话停催")
    TEL_HALT,

    @ApiModelProperty(value = "信函停催")
    LETTER_HALT,

    @ApiModelProperty(value = "短信停催")
    MESSAGE_HALT,

    @ApiModelProperty(value = "解除停催电话")
    RELIEVE_TEL,

    @ApiModelProperty(value = "解除停催短信")
    RELIEVE_SMS

}
