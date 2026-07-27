package cn.caijiajia.collectionengine.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 13:43
 */
public enum EmptyExecStatus {

    FAIL(-1, "失败"),
    PROCESSING(0, "处理中"),
    SUCCESS(1, "成功");

    private int code;
    private String value;

    EmptyExecStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static EmptyExecStatus valueOf(Integer code) {
        return Stream.of(EmptyExecStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
