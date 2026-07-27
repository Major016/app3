package cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin;

/**
 * 订单状态
 *
 * @author shijianpen
 */
public enum OrderStatus {
    /**
     * 未结清
     */
    OUTSTANDING("1", "未结清"),
    /**
     * 已逾期
     */
    OVERDUE("2", "已逾期（不含宽限期）"),
    /**
     * 已结清
     */
    SETTLEMENT_OF("3", "已结清"),
    /**
     * 已核销
     */
    CONSUMED("4", "已核销"),
    ;

    private final String code;
    private final String desc;

    OrderStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
