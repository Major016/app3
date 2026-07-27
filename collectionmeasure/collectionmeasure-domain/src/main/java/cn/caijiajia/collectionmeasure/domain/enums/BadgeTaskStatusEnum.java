package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeTaskStatusEnum：任务状态枚举
 * 任务状态 1-初始化, 2-处理中, 3-成功, 4-失败， 5-无效
 *
 * @author qiumingli
 */
public enum BadgeTaskStatusEnum {
    /**
     * 初始化
     */
    INIT("1", "初始化"),
    /**
     * 处理中
     */
    PROCESSING("2", "处理中"),
    /**
     * 成功
     */
    SUCCESS("3", "成功"),
    /**
     * 失败
     */
    FAIL("4", "失败"),
    ;

    private final String code;
    private final String desc;

    BadgeTaskStatusEnum(String code, String desc) {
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
    public static BadgeTaskStatusEnum getByCode(String code) {
        for (BadgeTaskStatusEnum value : BadgeTaskStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
