package cn.caijiajia.themis.domain.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

/**
 * 状态
 *
 * @author shijianpeng
 */
@Getter
public enum Status {
    /**
     * 状态
     */
    ENABLED("ENABLED", "启用"),
    /**
     * Disabled status.
     */
    DISABLED("DISABLED", "禁用");

    private final String code;
    private final String desc;

    Status(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets desc by code.
     *
     * @param code the code
     * @return the desc by code
     */
    public static String getDescByCode(String code) {
        return Optional.ofNullable(getByCode(code)).flatMap(value -> Optional.of(value.getDesc())).orElse(StringUtils.EMPTY);
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static Status getByCode(String code) {
        for (Status value : Status.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
