package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 16:01
 */
public enum EnableStatus {
    DISABLE(0, "禁用"),
    ENABLE(1, "启用");

    private int code;
    private String value;

    EnableStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static EnableStatus valueOf(Integer code) {
        return Stream.of(EnableStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
