package cn.caijiajia.themis.consumer.approval;

/**
 * The enum Approval type handler enum.
 *
 * @author liuxiang2640
 * @date 2023 /11/10 description: 审批消息处理器映射枚举
 */
public enum ApprovalTypeHandlerEnum {
    /**
     * 委案审批
     */
    LAW_ENTRUST("委案审批", "batchEntrustHandler"),
    /**
     * 协商还款单岗审批
     */
    LAW_CONSULT_REPAYMENT_SINGLE("协商还款单岗审批", "consultRepaymentHandler"),
    /**
     * 协商还款双岗审批
     */
    LAW_CONSULT_REPAYMENT_TWO("协商还款双岗审批", "consultRepaymentHandler"),
    /**
     * 留案申请审批
     */
    LAW_LEAVE_CASE("留案申请审批", "caseLeaveHandler"),
    /**
     * 法诉补充证据上传审批
     */
    LAW_SUPPLEMENT_EVIDENCE_UPLOAD("法诉补充证据上传审批", "supplementEvidenceHandler"),
    /**
     * 调解结案审批
     */
    MEDIATION_CLOSE("调解结案审批", "mediationCloseHandler"),
    /**
     * 调解留案审批
     */
    MEDIATION_LEAVE("调解留案审批", "medCaseLeaveHandler"),
    /**
     * 资产包封包审批
     */
    ASSET_PACKET("资产包封包审批", "assetBatchPacketHandler"),
    ;

    /**
     * The Desc.
     */
    final String desc;

    /**
     * The Bean name.
     */
    final String beanName;

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets bean name.
     *
     * @return the bean name
     */
    public String getBeanName() {
        return beanName;
    }

    ApprovalTypeHandlerEnum(String desc, String beanName) {
        this.desc = desc;
        this.beanName = beanName;
    }

    /**
     * Get by name approval type handler enum.
     *
     * @param name the name
     * @return the approval type handler enum
     */
    public static ApprovalTypeHandlerEnum getByName(String name){
        for (ApprovalTypeHandlerEnum approvalTypeHandlerEnum : ApprovalTypeHandlerEnum.values()) {
            if(name.equals(approvalTypeHandlerEnum.name())){
                return approvalTypeHandlerEnum;
            }
        }
        throw new IllegalArgumentException("未定义的ApprovalTypeHandlerEnum");
    }

}
