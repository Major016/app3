package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * WarehouseChangeType
 * @Author:chengyuanbo
 * @Desc: 车辆出入库操作类型
 * @Date:Create in 17:23 2020/3/11
 */
public enum WarehouseChangeType implements EnumMessage {
    @ApiModelProperty("入库申请")
    IN_WAREHOUSE_APPLY,
    @ApiModelProperty(value = "临时出库申请")
    TEMPORARY_OUT_WAREHOUSE_APPLY,
    @ApiModelProperty(value = "处置出库申请")
    PERMANENT_OUT_WAREHOUSE_APPLY,
    @ApiModelProperty(value = "临时入库登记")
    TEMPORARY_IN_WAREHOUSE
}
