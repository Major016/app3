package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * The enum Work order handle type.
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderHandleType implements EnumMessage {
    /**
     * 工单处理
     */
    @ApiModelProperty("工单处理")
    HANDLE_ORDER("HANDLE_ORDER", "工单处理", "处理中"),
    /**
     * 处理完成
     */
    @ApiModelProperty("处理完成")
    REPLY_APPLY("REPLY_APPLY", "处理完成", "处理完成"),
    /**
     * 作废
     */
    @ApiModelProperty("作废")
    CANCEL_WORKER_ORDER("CANCEL_WORKER_ORDER", "作废", "作废"),
    /**
     * 工单审批
     */
    @ApiModelProperty("工单审批")
    APPROVAL_ORDER("APPROVAL_ORDER", "工单审批", ""),
    /**
     * 转派
     */
    @ApiModelProperty("转派")
    TURN_TO_SEND("TURN_TO_SEND", "转派", ""),
    /**
     * 工单编辑
     */
    @ApiModelProperty("工单编辑")
    EDIT_WORKER_ORDER("EDIT_WORKER_ORDER", "工单编辑", ""),
    /**
     * 工单催办
     */
    @ApiModelProperty("工单催办")
    URGE_WORKER_ORDER("URGE_WORKER_ORDER", "工单催办", ""),
    /**
     * 自动过期
     */
    @ApiModelProperty("自动过期")
    AUTO_EXPIRE("AUTO_EXPIRE", "自动过期", ""),
    /**
     * 追加日志
     */
    @ApiModelProperty("追加日志")
    ADD_LOG("ADD_LOG", "追加日志", ""),

    /**
     * 踢退申请
     */
    @Deprecated
    @ApiModelProperty("踢退申请")
    REJECT_APPLY("REJECT_APPLY", "踢退申请", ""),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * value
     */
    private final String value;
    /**
     * 沟通结果
     */
    private final String contractResult;

    WorkOrderHandleType(String code, String value, String contractResult) {
        this.code = code;
        this.value = value;
        this.contractResult = contractResult;
    }

    /**
     * Find type string.
     *
     * @param key the key
     * @return the string
     */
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
                return WorkOrderHandleType.CANCEL_WORKER_ORDER.value;
            case "ADD_LOG":
                return WorkOrderHandleType.ADD_LOG.value;
            case "AUTO_EXPIRE":
                return WorkOrderHandleType.AUTO_EXPIRE.value;
            default:
                return null;
        }
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return WorkOrderHandleType
     */
    public static WorkOrderHandleType getByCode(String code) {
        for (WorkOrderHandleType workOrderHandleType : WorkOrderHandleType.values()) {
            if (workOrderHandleType.getCode().equals(code)) {
                return workOrderHandleType;
            }
        }
        return null;
    }

}
