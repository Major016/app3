package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CaseActiveCategory
 */
public enum CaseActiveCategory implements EnumMessage {

    @ApiModelProperty(value = "电话激活")
    TEL_ACTIVE,

    @ApiModelProperty(value = "短信激活")
    MESSAGE_ACTIVE
}
