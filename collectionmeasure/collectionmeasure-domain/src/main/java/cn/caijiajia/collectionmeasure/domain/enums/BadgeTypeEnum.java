package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeTypeEnum：徽章类型枚举
 *
 * @author qiumingli
 */
public enum BadgeTypeEnum {
    /**
     * 常驻
     */
    PERMANENT("1", "常驻"),
    /**
     * 赛季
     */
    SEASON("2", "赛季"),
    ;

    private final String code;
    private final String desc;

    BadgeTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return JobNameEnum
     */
    public static BadgeTypeEnum getByCode(String code) {
        for (BadgeTypeEnum value : BadgeTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
