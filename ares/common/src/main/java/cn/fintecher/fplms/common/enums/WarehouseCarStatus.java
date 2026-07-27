package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * WarehouseCarStatus
 * @Author:chengyuanbo
 * @Desc: 库存车辆-车辆状态
 * @Date:Create in 17:23 2020/3/11
 */
public enum WarehouseCarStatus implements EnumMessage {
    @ApiModelProperty("入库申请待审核")
    IN_WAREHOUSE_WAIT_APPROVED,
    @ApiModelProperty("入库申请拒绝")
    IN_WAREHOUSE_REJECT,
    @ApiModelProperty("已入库")
    IN_WAREHOUSE_FINISH,
    @ApiModelProperty("出库申请待审核")
    OUT_WAREHOUSE_WAIT_APPROVED,
    @ApiModelProperty("出库申请拒绝")
    OUT_WAREHOUSE_REJECT,
    @ApiModelProperty("已出库")
    OUT_WAREHOUSE_FINISH,
    @ApiModelProperty("临时出库待入库")
    TEMPORARY_OUT_WAIT_IN
}
