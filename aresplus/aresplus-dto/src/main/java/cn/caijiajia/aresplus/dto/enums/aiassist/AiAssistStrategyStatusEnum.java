package cn.caijiajia.aresplus.dto.enums.aiassist;

import io.swagger.annotations.ApiModelProperty;

/**
 * 策略执行状态
 */
public enum AiAssistStrategyStatusEnum {
    @ApiModelProperty(value = "允许")
    Y,
    @ApiModelProperty(value = "不允许")
    N,
    @ApiModelProperty(value = "异常")
    E,
}
