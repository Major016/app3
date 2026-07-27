package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CustomerCategory
 *  @author: qijigui
 * @Date: 2018-11-02 11:12
 * @Description:
 */
public enum CustomerCategory implements EnumMessage {
//普通
    @ApiModelProperty("普通")
    COMMON,
    @ApiModelProperty("B类")
    B,
    @ApiModelProperty("C类")
    C,
    @ApiModelProperty("D类")
    D

}
