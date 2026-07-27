package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 线下还款预约状态枚举
 *
 * @author shijianpeng
 */
@Getter
public enum OfflineRepayStatus implements EnumMessage {
    INIT("INIT", "预约成功"),
    MATCH("MATCH", "预约处理中"),
    SUCCESS("SUCCESS", "还款成功"),
    FAIL("FAIL", "还款失败"),
    INVALID("INVALID", "预约失效"),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    OfflineRepayStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
