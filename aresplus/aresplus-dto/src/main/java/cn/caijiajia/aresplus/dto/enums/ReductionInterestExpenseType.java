package cn.caijiajia.aresplus.dto.enums;

/**
 * 息费类型
 *
 * @author shijianpeng
 */
public enum ReductionInterestExpenseType implements EnumMessage {
    /**
     * 逾期息费
     */
    OVERDUE_INTEREST_EXPENSE(1, "逾期息费"),
    /**
     * 当期息费
     */
    CURRENT_INTEREST_EXPENSE(2, "当期息费"),
    /**
     * 未出账息费
     */
    NO_CHARGE_OFF_INTEREST_EXPENSE(3, "未出账息费"),
    /**
     * 近六个月历史贡献
     */
    LAST_SIX_INTEREST_EXPENSE(4, "近六个月历史贡献"),
    ;

    private final Integer code;
    private final String desc;

    ReductionInterestExpenseType(Integer code, String desc) {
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
