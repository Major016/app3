package cn.fintecher.fplms.common.enums;

/**
 * 减免计划
 *
 * @author shijianpeng
 */
public enum ReductionRulePlanType implements EnumMessage {
    /**
     * 逾期计划
     */
    OVERDUE(1, "逾期计划"),
    /**
     * 逾期及最近一期M0
     */
    CURRENT(2, "逾期及最近一期M0"),
    /***
     * 全部计划
     */
    ALL(3, "全部计划"),
    ;

    private final Integer code;
    private final String desc;

    ReductionRulePlanType(Integer code, String desc) {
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
