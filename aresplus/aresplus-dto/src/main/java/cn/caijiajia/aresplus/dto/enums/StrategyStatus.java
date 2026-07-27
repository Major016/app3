package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 策略状态
 * @author: fan.cheng
 * @create: 2019/7/26 15:43
 */
public enum StrategyStatus implements EnumMessage {
    //就绪
    @ApiModelProperty("就绪")
    READY,
    @ApiModelProperty("运行中")
    PUBLISHED,
    @ApiModelProperty("已作废")
    ABOLISHED,
    @ApiModelProperty("已终止")
    TERMINATED,
    @ApiModelProperty("已完成")
    COMPLETED,
}
