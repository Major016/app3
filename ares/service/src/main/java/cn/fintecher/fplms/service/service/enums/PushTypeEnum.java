package cn.fintecher.fplms.service.service.enums;

import lombok.Getter;

/**
 * 推送枚举
 */
@Getter
public enum PushTypeEnum {
    SSE("SSE", "SSE推送"),
    WSS("WSS", "WSS推送");

    private final String code;
    private final String desc;

    PushTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


}
