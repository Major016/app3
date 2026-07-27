package cn.caijiajia.aresplus.dto.enums.sms;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/4/6 16:25
 */
public enum SmsPrivatizationEnum {

    @ApiModelProperty(value = "私有短信")
    PRIVATE,
    @ApiModelProperty(value = "公有短信")
    PUBLIC
}
