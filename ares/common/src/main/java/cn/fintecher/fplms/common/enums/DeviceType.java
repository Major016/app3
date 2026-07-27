package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * DeviceType
 * @Author: qijigui
 * @Date: 2018-09-28 11:41
 * @Description:
 */
public enum DeviceType implements EnumMessage {
    //移动端
    @ApiModelProperty("移动端")
    MOBILE,
    @ApiModelProperty("PC端")
    PC
}
