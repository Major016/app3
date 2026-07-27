package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Auther: xiaqun
 * @Description: 申请类型
 * @Date: 4:54 下午 2020/11/19
 */
public enum ApplyType implements EnumMessage {
    @ApiModelProperty(value = "停催")
    STOP,
    @ApiModelProperty(value = "解除")
    REMOVE,
}
