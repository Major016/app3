package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description: 标签状态枚举类
 * @Date: 5:07 下午 2020/11/17
 */

public enum TagStatus implements EnumMessage {
    @ApiModelProperty(value = "生效")
    BE_EFFECT,
    @ApiModelProperty(value = "待生效")
    TO_BE_EFFECT,
    @ApiModelProperty(value = "停用")
    STOP_USE,
    @ApiModelProperty(value = "已拒绝")
    REFUSE
}
