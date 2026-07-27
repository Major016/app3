package cn.fintecher.fplms.common.enums;

/**
 * 扣款类型
 *
 * @author shijianpeng
 */
public enum DeductType implements EnumMessage {
    /**
     * 逾期扣款
     */
    OVERDUE_DEDUCT(1),
    /**
     * 结清扣款
     */
    PAID_OFF_DEDUCT(2),
    ;

    private final Integer code;

    DeductType(Integer code) {
        this.code = code;
    }
}
