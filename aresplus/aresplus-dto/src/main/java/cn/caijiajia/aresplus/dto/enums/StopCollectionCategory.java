package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 停催类型 客户、电话和短信
 */
public enum StopCollectionCategory implements EnumMessage {
    @ApiModelProperty(value = "客户")
    CASE,
    @ApiModelProperty(value = "电话")
    PHONE,
    @ApiModelProperty(value = "短信")
    SMS,
}
