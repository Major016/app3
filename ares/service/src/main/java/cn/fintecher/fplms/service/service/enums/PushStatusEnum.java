package cn.fintecher.fplms.service.service.enums;

import lombok.Getter;

/**
 * 推送状态枚举
 */
@Getter
public enum PushStatusEnum {
    PUSHED("PUSHED", "已推送"),
    NOT_PUSHED("NOT_PUSHED", "未推送");

    private final String code;
    private final String desc;

    PushStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


}
