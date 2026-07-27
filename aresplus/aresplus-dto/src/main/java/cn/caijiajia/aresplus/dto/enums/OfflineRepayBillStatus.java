package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 线下还款预约-账单状态枚举
 *
 * @author shijianpeng
 */
@Getter
public enum OfflineRepayBillStatus {
    /**
     * 逾期
     */
    OVERDUE("OVERDUE", "逾期"),
    /**
     * 待还
     */
    STILL("STILL", "待还"),
    /**
     * 还款处理中
     */
    LOCK("LOCK", "还款处理中");

    private final String code;
    private final String desc;

    OfflineRepayBillStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
