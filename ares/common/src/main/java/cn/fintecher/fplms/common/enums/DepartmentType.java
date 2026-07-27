package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DepartmentType
 * @author Created by ChenChang on 2018/7/2.
 * 机构类型
 */
public enum DepartmentType implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    WAIT_DISTRIBUTE,
    @ApiModelProperty("综合")
    UNIVERSAL,
    @ApiModelProperty("电催")
    TEL,
    @ApiModelProperty("外访")
    VISIT,
    @ApiModelProperty("法催")
    LEGAL,
    @ApiModelProperty("委托方")
    PRINCIPAL,
    @ApiModelProperty("委外")
    OUTER,
    @ApiModelProperty("停催")
    STOP,
    @ApiModelProperty("诉讼")
    LAW,
    @ApiModelProperty("欺诈")
    CHEAT,
    //    @ApiModelProperty("外诉")
//    OUT_LAW,
    @ApiModelProperty("核销")
    VERIFIER,
    @ApiModelProperty("信修")
    REPAIR,
    @ApiModelProperty("抢案")
    GRAB_CASE,
    @ApiModelProperty("已回收")
    RECOVERED,
    @ApiModelProperty("AI")
    AI,
    @ApiModelProperty("调解")
    MEDIATION
}
