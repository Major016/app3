package cn.caijiajia.aresjob.enums;

import io.swagger.annotations.ApiModelProperty;

public enum AllocatedStatus implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    TO_BE_DISTRIBUTED,
    @ApiModelProperty("已分配")
    ALLOCATED,
    @ApiModelProperty("已回收")
    RECOVERED,
    @ApiModelProperty("分配失败")
    FAILED,
}

