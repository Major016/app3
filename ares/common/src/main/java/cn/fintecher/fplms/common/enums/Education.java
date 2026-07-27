package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * Education
 *  @author
 * 学历
 */
public enum Education implements EnumMessage {

    @ApiModelProperty("高职")
    HIGHVOCATIONAL,
    @ApiModelProperty("大专")
    JUNIORCOLLEGE,
    @ApiModelProperty("本科")
    UNDERGRADUATE,
    @ApiModelProperty("硕士")
    MASTER,
    @ApiModelProperty("博士")
    DOCTOR,
    @ApiModelProperty("其他")
    OTHERS

}
