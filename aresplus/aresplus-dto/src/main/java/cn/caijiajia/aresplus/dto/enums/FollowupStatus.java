package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 分配状态定义
 * @author: fan.cheng
 * @create: 2019/8/13 15:00
 */
public enum FollowupStatus implements EnumMessage {
    //待分配
    @ApiModelProperty("是")
    YES,
    @ApiModelProperty("否")
    NO,
}
