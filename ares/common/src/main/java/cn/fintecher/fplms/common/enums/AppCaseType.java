package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * AppCaseType
 * @Author: jian.li
 * @Description: app案件类型
 * @Date 2019/1/9
 */
public enum AppCaseType implements EnumMessage {
    //外访
    @ApiModelProperty(value = "外访")
    VISIT,
    @ApiModelProperty(value = "协催")
    ASSIST,
    @ApiModelProperty(value = "法务")
    LEGAL
}
