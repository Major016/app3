package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * WorkOrderCall
 *
 * @author shijianpeng
 */
@Getter
public enum WorkOrderCall implements EnumMessage {
    /**
     * 手机号-1
     */
    MOBILE("1"),
    /**
     * 可联号码-2
     */
    CONTACT_MOBILE("2"),
    ;
    private final String code;

    WorkOrderCall(String code) {
        this.code = code;
    }
}