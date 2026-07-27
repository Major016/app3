package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 规则码的委外方式
 * @author: cyh
 * @create: 2021/07/14 14:21
 */
public enum OutSourceWay implements EnumMessage {

    @ApiModelProperty("手工委外")
    MANUAL,
    @ApiModelProperty("自动委外")
    AUTOMATIC
}
