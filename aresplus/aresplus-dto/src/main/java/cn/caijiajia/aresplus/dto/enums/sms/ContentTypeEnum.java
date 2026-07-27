package cn.caijiajia.aresplus.dto.enums.sms;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author tzl
 * @Date 2021/7/29 10:09
 * @Desc
 */
public enum ContentTypeEnum {
    @ApiModelProperty(value = "模板短信")
    TEMPLATE,
    @ApiModelProperty(value = "自定义短信")
    CUSTOME
}
