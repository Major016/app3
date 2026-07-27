package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 策略配置页面执行频率
 * @author: fan.cheng
 * @create: 2019/7/25 15:32
 */
public enum ExecutionFrequency implements EnumMessage {
    //单次
    @ApiModelProperty(value = "单次")
    SINGLE,
    @ApiModelProperty(value = "循环")
    CYCLE
}
