package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: jian.li
 * @Description: 跟进类型
 * @Date 2018/10/8
 */
public enum FollowupType implements EnumMessage {
//电催
    @ApiModelProperty(value = "电催")
    TEL,
    @ApiModelProperty(value = "外访")
    VISIT,
    @ApiModelProperty(value = "外访协催")
    ASSIST,
    @ApiModelProperty(value = "委外电催")
    OUTER_TEL,
    @ApiModelProperty(value = "委外外访")
    OUTER_VISIT
}
