package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 *  @author
 */
public enum CaseActiveCategory implements EnumMessage {

    @ApiModelProperty(value = "电话激活")
    TEL_ACTIVE,

    @ApiModelProperty(value = "短信激活")
    MESSAGE_ACTIVE
}
