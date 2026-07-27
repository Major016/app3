package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
/**
 * 工单状态枚举
 * @Description: 工单状态枚举
 * @Author: YongQi
 * @Date: 2020/5/26 11:05
 */
public enum WorkOrderStatus implements EnumMessage{


    @ApiModelProperty("待分配")
    UNASSIGNED(0, "待分配"),

    @ApiModelProperty("待处理")
    INIT(1, "待处理"),

    @ApiModelProperty("处理中")
    PROCESSING( 2, "处理中"),

    @ApiModelProperty("已过期")
    EXPIRE(3, "已过期"),

    @ApiModelProperty("已完成")
    DONE( 4, "已完成"),

    @ApiModelProperty("已踢退")
    WITHDRAW( 5, "已踢退"),

    @ApiModelProperty("已作废")
    CANCEL( 6, "已作废"),

    @ApiModelProperty("待审批")
    PENDING_APPROVAL( 7, "待审批"),;

    Integer code;
    String value;

    WorkOrderStatus(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public static String fingValue(Integer key) {
        switch (key) {
            case 0:
                return WorkOrderStatus.UNASSIGNED.value;
            case 1:
                return WorkOrderStatus.INIT.value;
            case 2:
                return WorkOrderStatus.PROCESSING.value;
            case 3:
                return WorkOrderStatus.EXPIRE.value;
            case 4:
                return WorkOrderStatus.DONE.value;
            case 5:
                return WorkOrderStatus.WITHDRAW.value;
            case 6:
                return WorkOrderStatus.CANCEL.value;
            case 7:
                return WorkOrderStatus.PENDING_APPROVAL.value;
            default:
                return null;
        }
    }

    public Integer getCode() {
        return code;
    }
}
