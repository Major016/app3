package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 分配状态定义
 * @program: fplms-server
 * @description: 分配状态定义
 * @author: fan.cheng
 * @create: 2019/8/13 15:00
 */
public enum AllocatedStatus implements EnumMessage {
    //待分配
    @ApiModelProperty("待分配")
    TO_BE_DISTRIBUTED,
    @ApiModelProperty("已分配")
    ALLOCATED,
    @ApiModelProperty("已回收")
    RECOVERED,
}
