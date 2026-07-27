package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * WarehouseOutType
 * @Author: chengyuanbo
 * @Description: 车辆管理-出库类型
 * @Date 2020/4/7
 */
public enum WarehouseOutType implements EnumMessage {
    @ApiModelProperty(value = "临时出库")
    TEMPORARY_OUT,
    @ApiModelProperty(value = "处置出库")
    PERMANENT_OUT

}
