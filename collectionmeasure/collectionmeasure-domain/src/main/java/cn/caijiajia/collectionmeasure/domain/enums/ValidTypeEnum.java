package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * ValidTypeEnum：有效时间类型枚举
 * 有效期类型 1-长期有效,2-短期有效
 *
 * @author qiumingli
 */
public enum ValidTypeEnum {
    /**
     * 长期有效
     */
    LONG_TERM("1", "长期有效"),
    /**
     * 短期有效
     */
    SHORT_TERM("2", "设置有效期"),
    ;

    private final String code;
    private final String desc;

    ValidTypeEnum(String code, String desc) {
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
    public static ValidTypeEnum getByCode(String code) {
        for (ValidTypeEnum value : ValidTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
