package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 车辆管理-审核类型
 * @Author: chengyuanbo
 * @Description: 车辆管理-审核类型
 * @Date 2020/4/7
 */
public enum CarApprovalType implements EnumMessage {
    @ApiModelProperty(value = "入库审核")
    IN_WAREHOUSE,
    @ApiModelProperty(value = "出库审核")
    OUT_WAREHOUSE,
    @ApiModelProperty(value = "临时入库登记")
    TEMPORARY_IN_WAREHOUSE
}
