package cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin;


/**
 * 还款状态-中信
 *
 * @author shijianpeng
 */
public enum RepayStatus {
    /**
     * 未结清
     */
    OUTSTANDING("1", "还款中"),
    /**
     * 已结清
     */
    SETTLEMENT_OF("2", "已还清"),
    /**
     * 已逾期
     */
    OVERDUE("3", "已逾期"),
    ;

    private final String code;
    private final String desc;

    RepayStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets desc.
     *
     * @param code the code
     * @return the desc
     */
    public static String getDesc(String code) {
        for (RepayStatus repayStatus : RepayStatus.values()) {
            if (repayStatus.getCode().equals(code)) {
                return repayStatus.getDesc();
            }
        }
        return null;
    }
}