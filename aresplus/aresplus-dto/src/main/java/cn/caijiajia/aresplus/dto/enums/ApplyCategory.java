package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * @Author: qijigui
 * @Date: 2018-09-18 13:42
 * @Description: 申请类型
 */
@Getter
public enum ApplyCategory implements EnumMessage {
    /**
     * 审批类型
     */
    CASE_STOP("客户停催审批"),
    CASE_STOP_REMOVE("客户停催解除审批"),
    CASE_STOP_MODIFY("客户停催修改审批"),
    SMS_CASE_STOP_MODIFY("短信停催修改审批"),
    SMS_CASE_STOP_REMOVE("短信停催解除审批"),
    PHONE_CASE_STOP_MODIFY("电话停催修改审批"),
    PHONE_CASE_STOP_REMOVE("电话停催解除审批"),
    ADJUSTMENT_OUT("委外审批"),
    TAG_USER("客户标签调整"),
    CASE_ADJUSTMENT("案件类型调整"),
    WORK_ORDER("工单审批"),
    PRIVATE_SMS_TEMPLATE("私有短信模板审批"),
    WORK_PHONE_SHUTDOWN_OR_RESTART("工作手机关机重启审批"),
    OUTER_REDUCTION("委外减免审批"),
    LAW_ENTRUST("委案审批"),
    LAW_CONSULT_REPAYMENT_SINGLE("法诉协商还款审批"),
    LAW_CONSULT_REPAYMENT_TWO("法诉协商还款（双岗）审批"),
    LAW_SUPPLEMENT_EVIDENCE_UPLOAD("法诉补充证据上传审批"),
    LAW_LEAVE_CASE("留案申请审批"),
    NEGOTIATE_REPAYMENT("协商还款申请审批"),
    CONTACT_ADD("新增联系人审批"),
    MEDIATION_CLOSE("调解结案审批"),
    MEDIATION_LEAVE("调解留案审批"),
    MEDIATION_CONSULT_REPAYMENT("调解协商还款审批"),
    ASSET_PACKET("资产包封包审批"),
    WORK_ORDER_COMPLAINT_FILE("工单审批-投诉材料上传"),
    WORK_ORDER_CANCEL("工单作废审批")
    ;

    private final String desc;

    ApplyCategory(String desc) {
        this.desc = desc;
    }

    /**
     * 根据名称获取描述
     *
     * @param code code
     * @return String
     */
    public static String getDescByName(String code) {
        for (ApplyCategory applyCategory : ApplyCategory.values()) {
            if (applyCategory.name().equals(code)) {
                return applyCategory.getDesc();
            }
        }
        return "审批";
    }

}
