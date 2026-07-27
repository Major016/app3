package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 账单状态
 *
 * @author shijianpeng
 */
@Getter
public enum FeeCheckInfoStatus {
    /**
     * 作废
     */
    CANCEL(0, "作废"),
    /**
     * 待入账
     */
    WAIT_CHECK(1, "待入账"),
    /**
     * 已入账
     */
    CHECK_IN(2, "已入账"),
    ;

    private final Integer code;
    private final String desc;

    FeeCheckInfoStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
