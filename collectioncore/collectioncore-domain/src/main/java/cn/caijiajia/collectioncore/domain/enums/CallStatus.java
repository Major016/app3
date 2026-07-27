package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 16:11
 */
public enum CallStatus {

    WAITING(1, "等待外呼"),
    CALLING(2, "外呼中"),
    DONE(3, "外呼完成"),
    BLACKLIST(4, "供应商黑名单"),
    FAIL(5,"供应商外呼失败"),
    ERROR(6,"外呼异常"),
    CANCEL(7, "外呼撤回");

    private int code;
    private String value;

    CallStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static CallStatus valueOf(Integer code) {
        return Stream.of(CallStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
