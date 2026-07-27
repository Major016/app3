package cn.fintecher.fplms.service.service.enums;

/**
 * 订单状态
 *
 * @author shijianpeng
 */
public enum OrderStatusEnum {
    /**
     * 已逾期
     */
    OVERDUE("已逾期");

    private final String code;

    OrderStatusEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
