package cn.caijiajia.collectioncore.domain.enums;

public enum StopCallTypeEnum {
    /**
     * 客户停催
     */
    STOP_BY_CUST,
    /**
     * 手机停催
     */
    STOP_BY_PHONE,
    /**
     * 手工停催
     */
    STOP_BY_MANUAL,
    /**
     * PTP停催
     */
    STOP_BY_PROMISE,

    /**
     * 还款停催
     */
    STOP_BY_REPAY;

    StopCallTypeEnum() {
    }

}
