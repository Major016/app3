package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 18:11
 */
public enum OutbondTarget {

    SELF(0, "本人"),
    CLOSE(1,"紧急联系人"),
    COMMON(2,"一般联系人");

    private int code;
    private String value;

    OutbondTarget(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static OutbondTarget valueOf(Integer code) {
        return Stream.of(OutbondTarget.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
