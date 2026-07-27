package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * The enum Work order task type.
 */
public enum WorkOrderTaskType implements EnumMessage {
    /**
     * Offline account work order task type.
     */
    @ApiModelProperty("线下入账")
    OFFLINE_ACCOUNT,
    /**
     * Stop work order task type.
     */
    @ApiModelProperty("停催")
    STOP,
    /**
     * Other work order task type.
     */
    @ApiModelProperty("其他")
    OTHER,
    /**
     * Overdue negotiation work order task type.
     */
    @ApiModelProperty("逾期协商还款")
    OVERDUE_NEGOTIATION,
    /**
     * Negotiation not overdue work order task type.
     */
    @ApiModelProperty("未逾期协商还款")
    NEGOTIATION_NOT_OVERDUE,
    /**
     * Bqa work order task type.
     */
    @ApiModelProperty("BQA标签提前结清")
    BQA,
    /**
     * Lawyer work order task type.
     */
    @ApiModelProperty("委托律师/第三方进线")
    LAWYER,
    /**
     * Third repay work order task type.
     */
    @ApiModelProperty("第三人代还")
    THIRD_REPAY,
    /**
     * Verify work order task type.
     */
    @ApiModelProperty("核实催收短信/电话")
    VERIFY,
    /**
     * Sensitive information not commented work order task type.
     */
    @ApiModelProperty("敏感信息未备注")
    SENSITIVE_INFORMATION_NOT_COMMENTED,
    /**
     * Stop not executed work order task type.
     */
    @ApiModelProperty("停催未执行")
    STOP_NOT_EXECUTED,
    /**
     * Unsuccessful appeasement work order task type.
     */
    @ApiModelProperty("投诉倾向安抚不成功")
    UNSUCCESSFUL_APPEASEMENT,
    /**
     * Unappeased work order task type.
     */
    @ApiModelProperty("投诉倾向未安抚")
    UNAPPEASED,
    /**
     * Director unsuccessful appeasement work order task type.
     */
    @ApiModelProperty("投诉倾向主任安抚不成功")
    DIRECTOR_UNSUCCESSFUL_APPEASEMENT,
    /**
     * Issue a certificate of settlement work order task type.
     */
    @ApiModelProperty("开具结清证明")
    ISSUE_A_CERTIFICATE_OF_SETTLEMENT,
    /**
     * Verify the settlement work order task type.
     */
    @ApiModelProperty("核实结清情况")
    VERIFY_THE_SETTLEMENT,

    @ApiModelProperty("催收员转派")
    TRANSFER,

    @ApiModelProperty("遗留事项")
    REMAIN_MATTER
    ;

    /**
     * 客服系统在用
     *
     * @param key the key
     * @return the work order task type
     */
    public static WorkOrderTaskType findType(String key) {
        switch (key) {
            case "线下入账":
                return WorkOrderTaskType.OFFLINE_ACCOUNT;
            case "停催":
                return WorkOrderTaskType.STOP;
            case "其他":
                return WorkOrderTaskType.OTHER;
            case "逾期协商还款":
                return WorkOrderTaskType.OVERDUE_NEGOTIATION;
            case "未逾期协商还款":
                return WorkOrderTaskType.NEGOTIATION_NOT_OVERDUE;
            case "BQA标签提前结清":
                return WorkOrderTaskType.BQA;
            case "委托律师/第三方进线":
                return WorkOrderTaskType.LAWYER;
            case "第三人代还":
                return WorkOrderTaskType.THIRD_REPAY;
            case "核实催收短信/电话":
                return WorkOrderTaskType.VERIFY;
            case "敏感信息未备注":
                return WorkOrderTaskType.SENSITIVE_INFORMATION_NOT_COMMENTED;
            case "停催未执行":
                return WorkOrderTaskType.STOP_NOT_EXECUTED;
            case "投诉倾向安抚不成功":
                return WorkOrderTaskType.UNSUCCESSFUL_APPEASEMENT;
            case "投诉倾向未安抚":
                return WorkOrderTaskType.UNAPPEASED;
            case "投诉倾向主任安抚不成功":
                return WorkOrderTaskType.DIRECTOR_UNSUCCESSFUL_APPEASEMENT;
            case "开具结清证明":
                return WorkOrderTaskType.ISSUE_A_CERTIFICATE_OF_SETTLEMENT;
            case "核实结清情况":
                return WorkOrderTaskType.VERIFY_THE_SETTLEMENT;
            default:
                return null;
        }
    }

    /**
     * 客服系统在用
     *
     * @param type the type
     * @return the string
     */
    public static String findKey(WorkOrderTaskType type) {
        switch (type) {
            case OFFLINE_ACCOUNT:
                return "线下入账";
            case STOP:
                return "停催";
            case OTHER:
                return "其他";
            case OVERDUE_NEGOTIATION:
                return "逾期协商还款";
            case NEGOTIATION_NOT_OVERDUE:
                return "未逾期协商还款";
            case BQA:
                return "BQA标签提前结清";
            case LAWYER:
                return "委托律师/第三方进线";
            case THIRD_REPAY:
                return "第三人代还";
            case VERIFY:
                return "核实催收短信/电话";
            case SENSITIVE_INFORMATION_NOT_COMMENTED:
                return "敏感信息未备注";
            case STOP_NOT_EXECUTED:
                return "停催未执行";
            case UNSUCCESSFUL_APPEASEMENT:
                return "投诉倾向安抚不成功";
            case UNAPPEASED:
                return "投诉倾向未安抚";
            case DIRECTOR_UNSUCCESSFUL_APPEASEMENT:
                return "投诉倾向主任安抚不成功";
            case ISSUE_A_CERTIFICATE_OF_SETTLEMENT:
                return "开具结清证明";
            case VERIFY_THE_SETTLEMENT:
                return "核实结清情况";
            default:
                return null;
        }
    }
}
