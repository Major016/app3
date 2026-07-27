package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;
/**
 * 停催类型枚举
 * @Description 停催类型枚举
 * @Author chenxy
 * @Date 2018/7/27 11:05
 * @Version V1.0
 **/
public enum WorkOrderHandleType implements EnumMessage {
    /**
     * 回复申请（处理完成）
     */
    @ApiModelProperty("回复申请")
    REPLY_APPLY("REPLY_APPLY","回复申请"),

    @ApiModelProperty("踢退申请")
    REJECT_APPLY("REJECT_APPLY","踢退申请"),

    /**
     * 工单处理（处理中）
     */
    @ApiModelProperty("工单处理")
    HANDLE_ORDER("HANDLE_ORDER","工单处理"),

    @ApiModelProperty("工单审批")
    APPROVAL_ORDER("APPROVAL_ORDER","工单审批"),

    @ApiModelProperty("转派")
    TURN_TO_SEND("TURN_TO_SEND","转派"),

    @ApiModelProperty("工单编辑")
    EDIT_WORKER_ORDER("EDIT_WORKER_ORDER","工单编辑"),

    @ApiModelProperty("工单催办")
    URGE_WORKER_ORDER("URGE_WORKER_ORDER","工单催办"),

    /**
     * 工单作废（作废）
     */
    @ApiModelProperty("工单作废")
    CANCEL_WORKER_ORDER("CANCEL_WORKER_ORDER", "工单作废"),

    @ApiModelProperty("自动过期")
    AUTO_EXPIRE("AUTO_EXPIRE", "自动过期"),

    @ApiModelProperty("追加日志")
    ADD_LOG("ADD_LOG", "追加日志"),
    ;

    String code;
    String value;

    WorkOrderHandleType(String code, String value) {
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
            case "REPLY_APPLY":
                return WorkOrderHandleType.REPLY_APPLY.value;
            case "REJECT_APPLY":
                return WorkOrderHandleType.REJECT_APPLY.value;
            case "HANDLE_ORDER":
                return WorkOrderHandleType.HANDLE_ORDER.value;
            case "APPROVAL_ORDER":
                return WorkOrderHandleType.APPROVAL_ORDER.value;
            case "TURN_TO_SEND":
                return WorkOrderHandleType.TURN_TO_SEND.value;
            case "EDIT_WORKER_ORDER":
                return WorkOrderHandleType.EDIT_WORKER_ORDER.value;
            case "URGE_WORKER_ORDER":
                return WorkOrderHandleType.URGE_WORKER_ORDER.value;
            case "CANCEL_WORKER_ORDER":
                return WorkOrderHandleType.URGE_WORKER_ORDER.value;
            case "AUTO_EXPIRE":
                return WorkOrderHandleType.URGE_WORKER_ORDER.value;
            case "ADD_LOG":
                return WorkOrderHandleType.URGE_WORKER_ORDER.value;
            default:
                return null;
        }
    }

}
