package cn.caijiajia.collectioncore.domain.enums;

import java.util.stream.Stream;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 9:33
 */
public enum TemplateStatus {

    ENABLE(1, "启用"),
    DISABLE(0, "禁用");

    private int code;
    private String value;

    TemplateStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static TemplateStatus valueOf(Integer code) {
        return Stream.of(TemplateStatus.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
