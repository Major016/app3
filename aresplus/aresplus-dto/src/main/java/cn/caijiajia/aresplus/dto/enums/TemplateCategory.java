package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author
 */
public enum TemplateCategory implements EnumMessage {
//短信
    @ApiModelProperty("短信")
    MESSAGE,
    @ApiModelProperty("电子邮件")
    MAIL,
    @ApiModelProperty("话术")
    SPEECH,
    @ApiModelProperty("信函")
    LETTER,
    @ApiModelProperty("合同")
    CONTRACT
}
