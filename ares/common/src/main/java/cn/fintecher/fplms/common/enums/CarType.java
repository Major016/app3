package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 车辆类型
 * @author: chengyuanbo
 * @Date: 2018-10-13 15:36
 * @Description:车辆类型
 */
public enum CarType implements EnumMessage {
    @ApiModelProperty("新车")
    NEW_CAR,
    @ApiModelProperty("二手车")
    USED_CAR,
    @ApiModelProperty("新能源车")
    NEW_ENERGY_CAR
}
