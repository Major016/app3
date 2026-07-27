package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 工单来源枚举
 * @Description: 工单来源枚举
 * @Author: YongQi
 * @Date: 2020/5/26 15:05
 */
public enum WorkOrderAuditStatus implements EnumMessage{

    @ApiModelProperty("待审批")
    PENDING("PENDING", "待审批"),

    @ApiModelProperty("审批通过")
    PASS("PASS", "审批通过"),

    @ApiModelProperty("审批拒绝")
    REJECT("REJECT", "审批拒绝"),

    @ApiModelProperty("已过期")
    EXPIRE("EXPIRE", "已过期"),

    @ApiModelProperty("空")
    NULL("NULL", "空");


    String code;
    String value;

    WorkOrderAuditStatus(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static String findType(String key) {
        switch (key) {
            case "PENDING":
                return WorkOrderAuditStatus.PENDING.value;
            case "PASS":
                return WorkOrderAuditStatus.PASS.value;
            case "REJECT":
                return WorkOrderAuditStatus.REJECT.value;
            case "EXPIRE":
                return WorkOrderAuditStatus.EXPIRE.value;
            case "NULL":
                return WorkOrderAuditStatus.NULL.value;
            default:
                return null;
        }
    }
}
