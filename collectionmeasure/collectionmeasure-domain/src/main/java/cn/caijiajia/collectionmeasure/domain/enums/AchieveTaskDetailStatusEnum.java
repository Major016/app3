package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * AchieveTaskDetailStatusEnum：任务明细状态枚举
 * 任务状态 达成状态 1-成功, 2-失败
 *
 * @author qiumingli
 */
public enum AchieveTaskDetailStatusEnum {
    /**
     * 成功
     */
    SUCCESS("1", "成功"),
    /**
     * 失败
     */
    FAIL("2", "失败"),
    ;

    private final String code;
    private final String desc;

    AchieveTaskDetailStatusEnum(String code, String desc) {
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
    public static AchieveTaskDetailStatusEnum getByCode(String code) {
        for (AchieveTaskDetailStatusEnum value : AchieveTaskDetailStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
