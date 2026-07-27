package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 16:05
 */
public enum ExecStatus {
    FAIL(-1, "失败"),
    PROCESSING(0, "处理中"),
    SUCCESS(1, "成功");

    private int code;
    private String value;

    ExecStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static ExecStatus valueOf(Integer code) {
        return Stream.of(ExecStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
