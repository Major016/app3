package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 实体ID策略状态
 */
public enum EntityStrategyState implements EnumMessage {
    @ApiModelProperty("待审批")
    PENDING,
    @ApiModelProperty("已生效")
    ALREADY_EFFECT,
    @ApiModelProperty("已停用")
    ALREADY_STOP,
    @ApiModelProperty("审批拒绝")
    REJECT

}
