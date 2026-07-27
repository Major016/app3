package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @program: fplms-server
 * @description: 时间格式
 * @author: fan.cheng
 * @create: 2019/7/25 15:42
 */
public enum TimeType implements EnumMessage {
    //小时
    @ApiModelProperty(value = "小时")
    HOURS,
    @ApiModelProperty(value = "天")
    DAY
}
