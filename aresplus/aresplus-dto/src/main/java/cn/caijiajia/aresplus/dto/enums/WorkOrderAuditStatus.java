package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;

public enum WorkOrderAuditStatus implements EnumMessage {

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
        if (StringUtils.isBlank(key)) {
            return null;
        }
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

    /**
     * 根据code获取枚举
     * @param code code
     * @return WorkOrderAuditStatus
     */
    public static WorkOrderAuditStatus getByCode(String code) {
        for (WorkOrderAuditStatus workOrderAuditStatus : WorkOrderAuditStatus.values()) {
            if (workOrderAuditStatus.getCode().equals(code)) {
                return workOrderAuditStatus;
            }
        }
        return null;
    }
}
