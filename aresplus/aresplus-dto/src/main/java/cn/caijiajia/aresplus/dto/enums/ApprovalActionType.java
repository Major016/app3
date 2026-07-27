package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 审批动作类型
 *
 * @author shijianpeng
 */
@Getter
public enum ApprovalActionType {
    /**
     * 审批通过
     */
    PASS("PASS", "审批通过"),
    /**
     * 审批拒绝
     */
    REJECT("REJECT", "审批拒绝"),
    /**
     * 转人工审批
     */
    TO_MANUAL("TO_MANUAL", "转人工审批"),
    ;

    private final String code;
    private final String desc;

    ApprovalActionType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
