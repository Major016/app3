package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CaseType
 * @ClassName CaseType
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/12/9 10:52
 * 案件类型
 **/
public enum CaseType implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    WAIT_DISTRIBUTE,
    @ApiModelProperty("电催")
    TEL,
    @ApiModelProperty("外访")
    VISIT,
    @ApiModelProperty("法务")
    LEGAL,
    @ApiModelProperty("委外")
    OUTER,
    @ApiModelProperty("核销")
    VERIFIER,
    @ApiModelProperty("抢案")
    GRAB_CASE,
    @ApiModelProperty("转出")
    CASE_OUT,
    @ApiModelProperty("转入")
    CASE_IN
}
