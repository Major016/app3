package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author:chengyuanbo
 * @Desc: 库存车辆-钥匙数量
 * @Date:Create in 17:23 2020/3/11
 */
public enum KeysNumber implements EnumMessage {
    @ApiModelProperty("0把")
    ZERO,
    @ApiModelProperty("1把")
    ONE,
    @ApiModelProperty("2把")
    TWO,
    @ApiModelProperty("3把")
    THREE,
}
