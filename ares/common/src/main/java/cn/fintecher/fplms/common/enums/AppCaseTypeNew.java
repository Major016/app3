package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * app案件类型
 * @Author: jian.li
 * @Description: app案件类型
 * @Date 2019/1/9
 */
public enum AppCaseTypeNew implements EnumMessage {
    @ApiModelProperty("电催协催")
    ASSIT_TEL,
    @ApiModelProperty("法务协催")
    ASSIT_LEGAL,
    @ApiModelProperty("外访协催")
    ASSIT_VISIT,
    @ApiModelProperty("外访")
    VISIT,
    @ApiModelProperty("法催")
    LEGAL
}
