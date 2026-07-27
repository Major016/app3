package cn.fintecher.fplms.common.enums;


import lombok.Getter;

/**
 * 协商还款-还款状态
 *
 * @author shijianpeng
 */
@Getter
public enum ConsultRepayStatus implements EnumMessage {
    /**
     * 审批中
     */
    ARES_APPLY("ARES_APPLY", "审批中"),
    /**
     * 审批拒绝
     */
    ARES_APPLY_FAIL("ARES_APPLY_FAIL", "审批拒绝"),
    /**
     * 还款中
     */
    REPAYMENT_IN_PROGRESS("REPAYMENT_IN_PROGRESS", "还款中"),
    /**
     * 已结清
     */
    SETTLED("SETTLED", "已结清"),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    ConsultRepayStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}

