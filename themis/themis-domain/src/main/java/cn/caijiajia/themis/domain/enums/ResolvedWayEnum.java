package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * 结案方式枚举
 */
@Getter
public enum ResolvedWayEnum {
    /**
     * 自动
     */
    AUTO_CLOSING("AUTO_CLOSING", "自动结案"),
    /**
     * 手动
     */
    MANUAL_CLOSING("MANUAL_CLOSING", "手动结案"),
    ;

    private final String code;
    private final String desc;

    ResolvedWayEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets by code.
     *
     * @param code the code
     * @return the by code
     */
    public static ResolvedWayEnum getByCode(String code) {
        for (ResolvedWayEnum value : ResolvedWayEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }


}
