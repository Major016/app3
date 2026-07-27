package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CommonState
 *
 * @author Created by ChenChang on 2018/7/2.
 */
public enum CommonState implements EnumMessage {
    //启用
    @ApiModelProperty("启用")
    ENABLED,
    @ApiModelProperty("禁用")
    DISABLED

}
