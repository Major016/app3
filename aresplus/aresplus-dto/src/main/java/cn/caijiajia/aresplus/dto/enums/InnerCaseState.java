package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 自催案件状态
 */
public enum InnerCaseState implements EnumMessage {

    @ApiModelProperty("在催")
    COLLECTION,

    @ApiModelProperty("出催")
    OVER,

    @ApiModelProperty("待分配")
    WAIT_DSITRIBUTE,

}
