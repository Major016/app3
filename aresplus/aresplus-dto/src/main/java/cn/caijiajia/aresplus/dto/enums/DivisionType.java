package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 分案类型
 */
public enum DivisionType implements EnumMessage {


    @ApiModelProperty("手动")
    MANUAL,

    @ApiModelProperty("系统")
    SYSTEM
}
