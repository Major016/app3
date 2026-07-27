package cn.caijiajia.aresplus.dto.enums.negotiate;

import lombok.Getter;

/**
 * @author shijianpeng
 */
@Getter
public enum NegotiateRepaymentApprovalStatus {
    /**
     * 成功
     */
    SUCCESS("SUCCESS", "STATUS_APPROVED", "成功"),
    /**
     * 失败
     */
    FAIL("FAIL", "STATUS_REJECTED", "失败"),
    ;

    private final String code;
    private final String BpmStatus;
    private final String desc;

    NegotiateRepaymentApprovalStatus(String code, String bpmStatus, String desc) {
        this.code = code;
        BpmStatus = bpmStatus;
        this.desc = desc;
    }

    public static NegotiateRepaymentApprovalStatus getByBpmStatus(String bpmStatus) {
        for (NegotiateRepaymentApprovalStatus item : NegotiateRepaymentApprovalStatus.values()) {
            if (item.getBpmStatus().equals(bpmStatus)) {
                return item;
            }
        }
        return null;
    }

}
