package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * ContentTypeEnum
 * @Author tzl
 * @Date 2021/7/29 10:09
 * @Desc
 */
public enum ContentTypeEnum implements EnumMessage {
    @ApiModelProperty(value = "模板短信")
    TEMPLATE,
    @ApiModelProperty(value = "自定义短信")
    CUSTOME
}
