package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 呼叫类型
 * @Author: jian.li
 * @Description: 呼叫类型
 * @Date 2018/9/29
 */
public enum CallType implements EnumMessage {
//主叫
    @ApiModelProperty(value = "主叫")
    CALLER,
    @ApiModelProperty(value = "被叫")
    CALLED

}
