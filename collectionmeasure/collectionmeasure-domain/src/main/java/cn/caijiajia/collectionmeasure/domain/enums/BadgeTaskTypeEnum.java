package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeTaskTypeEnum：徽章任务类型枚举
 * 任务类型 1-试跑, 2-实跑
 *
 * @author qiumingli
 */
public enum BadgeTaskTypeEnum {
    /**
     * 试跑
     */
    TRY_RUNNING("1", "试跑"),
    /**
     * 实跑
     */
    REAL_RUNNING("2", "实跑"),
    ;

    private final String code;
    private final String desc;

    BadgeTaskTypeEnum(String code, String desc) {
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
    public static BadgeTaskTypeEnum getByCode(String code) {
        for (BadgeTaskTypeEnum value : BadgeTaskTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
