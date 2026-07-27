package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeAdornStatusEnum：徽章佩戴状态枚举
 *
 * @author qiumingli
 */
public enum BadgeAdornStatusEnum {
    /**
     * 未领取
     */
    NOT_RECEIVED("NOT_RECEIVED", "未领取"),
    /**
     * 未佩戴
     */
    NOT_WEAR("NOT_WEAR", "未佩戴"),
    /**
     * 已穿戴
     */
    WEAR("WEAR", "已佩戴"),
    /**
     * 个人和团队重复
     */
    REPEAT("REPEAT", "个人和团队重复"),
    ;

    private final String code;
    private final String desc;

    BadgeAdornStatusEnum(String code, String desc) {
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
    public static BadgeAdornStatusEnum getByCode(String code) {
        for (BadgeAdornStatusEnum value : BadgeAdornStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
