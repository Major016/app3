package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeBaseStatusEnum：徽章基础状态枚举
 * 1-初始化,2-运行中,3-运行结束
 *
 * @author qiumingli
 */
public enum BadgeBaseStatusEnum {
    /**
     * 初始化
     */
    INIT("1", "初始化"),
    /**
     * 运行中
     */
    RUNNING("2", "运行中"),
    /**
     * 运行结束
     */
    END("3", "运行结束"),
    ;

    private final String code;
    private final String desc;

    BadgeBaseStatusEnum(String code, String desc) {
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
    public static BadgeBaseStatusEnum getByCode(String code) {
        for (BadgeBaseStatusEnum value : BadgeBaseStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
