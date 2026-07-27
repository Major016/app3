package cn.caijiajia.collectionchannel.infrastructure.enums.zhongxin;

/**
 * 还款状态
 *
 * @author shijianpeng
 */
public enum TxnStatus {
    /**
     * 成功
     */
    SUCCESS("success", "SUCCESS", "成功"),
    /**
     * Fail txn status.
     */
    FAIL("fail", "FAILURE", "失败"),
    /**
     * Process txn status.
     */
    PROCESS("process", "PROCESSING", "处理中"),
    ;

    private final String zhongXinCode;
    private final String ShuHeCode;
    private final String desc;

    TxnStatus(String zhongXinCode, String shuHeCode, String desc) {
        this.zhongXinCode = zhongXinCode;
        ShuHeCode = shuHeCode;
        this.desc = desc;
    }

    /**
     * Gets shu he code.
     *
     * @return the shu he code
     */
    public String getShuHeCode() {
        return ShuHeCode;
    }

    /**
     * Gets zhong xin code.
     *
     * @return the zhong xin code
     */
    public String getZhongXinCode() {
        return zhongXinCode;
    }

    /**
     * Gets desc by zhong xin code.
     *
     * @return the desc by zhong xin code
     */
    public String getDescByZhongXinCode() {
        return desc;
    }

    /**
     * Gets desc by zhong xin code.
     *
     * @param zhongXinCode the zhong xin code
     * @return the desc by zhong xin code
     */
    public static String getDescByZhongXinCode(String zhongXinCode) {
        for (TxnStatus txnStatus : TxnStatus.values()) {
            if (txnStatus.getZhongXinCode().equals(zhongXinCode)) {
                return txnStatus.getDescByZhongXinCode();
            }
        }
        return null;
    }

    /**
     * Gets desc by shu he code.
     *
     * @param shuHeCode the shu he code
     * @return the desc by shu he code
     */
    public static String getDescByShuHeCode(String shuHeCode) {
        for (TxnStatus txnStatus : TxnStatus.values()) {
            if (txnStatus.getShuHeCode().equals(shuHeCode)) {
                return txnStatus.getDescByZhongXinCode();
            }
        }
        return null;
    }
}