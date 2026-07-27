package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 队列启用标识
 * @Date 2020/11/18 10:34
 **/

public enum QueueStatus implements EnumMessage {

    @ApiModelProperty(value = "待审批")
    PENDING,
    @ApiModelProperty(value = "审批拒绝")
    REJECT,
    @ApiModelProperty("已生效")
    ON,
    @ApiModelProperty("已停用")
    OFF,
}
