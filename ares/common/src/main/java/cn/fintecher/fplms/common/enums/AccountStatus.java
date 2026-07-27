package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 账号状态
 *
 */
@Getter
public enum AccountStatus implements EnumMessage {
    /**
     * 待锁止
     */
    WAIT_LOCK("WAIT_LOCK", "待锁止"),
    /**
     * 锁止
     */
    LOCKED("LOCKED", "锁止"),
    /**
     * 正常
     */
    NORMAL("NORMAL", "正常");

    private final String code;
    private final String desc;

    AccountStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
