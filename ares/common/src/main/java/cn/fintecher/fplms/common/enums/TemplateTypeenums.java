package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author tzl
 * @Date 2021/7/29 10:09
 * @Desc
 */
public enum TemplateTypeenums implements EnumMessage {
    @ApiModelProperty(value = "手动发送")
    MANUAL,
    @ApiModelProperty(value = "自动批量发送")
    AUTOMATIC
}
