package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeAchieveRecordStatusEnum：徽章达成状态枚举
 * 状态：1-待审核2-已发放3-已领取4-终止发放 5-已回收
 *
 * @author qiumingli
 */
public enum BadgeAchieveRecordStatusEnum {
    /**
     * 待审核
     */
    TO_BE_REVIEWED("1", "待审核"),
    /**
     * 已发放
     */
    ISSUED("2", "已发放"),
    /**
     * 已领取
     */
    RECEIVED("3", "已领取"),
    /**
     * 终止发放
     */
    TERMINATE_THE_ISSUANCE("4", "发放终止"),
    /**
     * 已回收
     */
    RECYCLED("5", "已回收"),
    ;

    private final String code;
    private final String desc;

    BadgeAchieveRecordStatusEnum(String code, String desc) {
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
    public static BadgeAchieveRecordStatusEnum getByCode(String code) {
        for (BadgeAchieveRecordStatusEnum value : BadgeAchieveRecordStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
