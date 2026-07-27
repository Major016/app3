package cn.fintecher.fplms.service.service.enums;

import lombok.Getter;

/**
 * 消息发送类型
 */
@Getter
public enum MessageSendTypeEnum {

    REAL_TIME("REAL_TIME", "及时消息"),
    HISTORY("HISTORY", "历史消息"),
    HEARTBEAT("HEARTBEAT", "心跳");

    private final String code;
    private final String desc;

    MessageSendTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


}
