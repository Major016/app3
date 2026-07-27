package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * @author wangdayong
 */

public enum StatementAccountStatus {
    /**
     * 作废
     */
    CANCEL(0, "作废"),
    INIT(1, "初始化"),
    ALREADY_ACCRUAL(2, "已计提"),
    APPROVAL(3, "对账审批中"),
    APPROVAL_REFUSE(4,"对账审批不通过"),
    APPROVAL_DONE(5,"已对账"),
    SETTLEMENT(6,"已纳入结算")
    ;
    private final Integer code;
    private final String desc;

    StatementAccountStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
