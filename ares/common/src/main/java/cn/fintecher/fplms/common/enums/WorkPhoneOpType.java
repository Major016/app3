package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * WorkPhoneOpType
 * @Author: duanchengmin
 * @Date: 2023-05-11 13:42
 * @Description: 工作手机操作类型
 */
public enum WorkPhoneOpType implements EnumMessage {
    //委外调账
    @ApiModelProperty(value = "关机")
    SHUTDOWN,
    @ApiModelProperty(value = "重启")
    RESTART
}
