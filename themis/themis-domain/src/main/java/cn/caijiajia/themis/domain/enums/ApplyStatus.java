package cn.caijiajia.themis.domain.enums;

import cn.caijiajia.themis.domain.constant.Constants;
import lombok.Getter;

import java.util.Arrays;

/**
 * 状态
 *
 * @author shijianpeng
 */
@Getter
public enum ApplyStatus {
    /**
     * 状态
     */
    PROCESSING("PROCESSING", "", "PENDING", "审批中"),
    /**
     * Pass apply status.
     */
    PASS("PASS", "STATUS_APPROVED", "PASS", "审批通过"),
    /**
     * Reject apply status.
     */
    REJECT("REJECT", "STATUS_REJECTED", "REJECT,OVERDUE", "审批拒绝"),
    ;

    private final String code;
    private final String BpmStatus;
    private final String approvalStatus;
    private final String desc;

    ApplyStatus(String code, String bpmStatus, String approvalStatus, String desc) {
        this.code = code;
        BpmStatus = bpmStatus;
        this.approvalStatus = approvalStatus;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static ApplyStatus getByCode(String code) {
        for (ApplyStatus applyStatus : ApplyStatus.values()) {
            if (applyStatus.getCode().equals(code)) {
                return applyStatus;
            }
        }
        return null;
    }

    /**
     * Gets by bpm status.
     *
     * @param bpmStatus the bpm status
     * @return the by bpm status
     */
    public static ApplyStatus getByBpmStatus(String bpmStatus) {
        for (ApplyStatus applyStatus : ApplyStatus.values()) {
            if (applyStatus.getBpmStatus().equals(bpmStatus)) {
                return applyStatus;
            }
        }
        return null;
    }

    /**
     * Gets by approval status.
     *
     * @param approvalStatus the approval status
     * @return the by approval status
     */
    public static ApplyStatus getByApprovalStatus(String approvalStatus) {
        for (ApplyStatus applyStatus : ApplyStatus.values()) {
            if (Arrays.asList(applyStatus.getApprovalStatus().split(Constants.COMMA_EN)).contains(approvalStatus)) {
                return applyStatus;
            }
        }
        return null;
    }
}
