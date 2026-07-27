package cn.caijiajia.aresplus.dto.enums;


import io.swagger.annotations.ApiModelProperty;

public enum MsgNoticeType implements EnumMessage{
    @ApiModelProperty(value = "任务")
    TASK,

    @ApiModelProperty(value = "业务")
    BUSINESS
}