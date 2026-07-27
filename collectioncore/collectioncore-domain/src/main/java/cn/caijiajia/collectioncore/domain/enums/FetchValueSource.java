package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

import java.util.stream.Stream;

/**
 *
 * 模板参数来源
 * @author duanchengmin
 * @version 1.0
 *
 */
@Getter
public enum FetchValueSource {

    /**
     * 魔方平台
     */
    MAGIC(0, "魔方平台"),

    /**
     * 特征平台
     */
    FEATURE_HUB(1, "特征平台"),

    /**
     * 系统实现
     */
    SYSTEM_TYPE(2, "系统实现");

    private final int code;
    private final String value;

    FetchValueSource(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public static FetchValueSource valueOf(Integer code) {
        return Stream.of(FetchValueSource.values()).filter(type -> code == type.getCode())
                .findFirst().orElse(null);
    }
}
