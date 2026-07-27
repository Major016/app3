package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Description: 分按开关标识
 * @Date 2020/12/26
 */
public enum SwitchState implements EnumMessage {
    @ApiModelProperty("开启")
    OPEN,
    @ApiModelProperty("关闭")
    CLOSE
}
