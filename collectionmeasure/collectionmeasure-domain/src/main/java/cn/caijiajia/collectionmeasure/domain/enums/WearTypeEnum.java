package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * WearTypeEnum：佩戴类型
 *佩戴类型：1-个人2-团队
 * @author qiumingli
 */
public enum WearTypeEnum {
    /**
     * 个人
     */
    PERSONAL("1", "个人"),
    /**
     * 团队
     */
    TEAM("2", "团队"),
    ;

    private final String code;
    private final String desc;

    WearTypeEnum(String code, String desc) {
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
    public static WearTypeEnum getByCode(String code) {
        for (WearTypeEnum value : WearTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
