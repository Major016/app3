package cn.fintecher.fplms.common.enums;

import lombok.Getter;

/**
 * 话务工作状态
 *
 * @ClassName CallWorkStatus
 * @Author liuyafei
 * @Date 2025/6/30 15:32
 * @Version 1.0
 */
@Getter
public enum CallWorkStatusEnum implements EnumMessage{

    /**
     * ONLINE
     */
    ONLINE("签入"),

    /**
     * READY
     */
    READY("就绪"),

    /**
     * NOTREADY
     */
    NOTREADY("未就绪"),

    /**
     * OFFLINE
     */
    OFFLINE("签出"),

    /**
     * ACW
     */
    ACW("坐席置忙"),

    ;


    private String desc;

    CallWorkStatusEnum(String desc) {
        this.desc = desc;
    }
}
