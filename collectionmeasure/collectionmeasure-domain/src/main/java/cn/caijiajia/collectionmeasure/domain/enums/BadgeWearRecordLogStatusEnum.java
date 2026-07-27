package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BadgeWearRecordLogStatusEnum：佩戴状态
 *佩戴类型：1-佩戴2-取消佩戴3-移除佩戴
 * @author qiumingli
 */
public enum BadgeWearRecordLogStatusEnum {
    /**
     * 佩戴
     */
    WEAR("1", "佩戴"),
    /**
     * 取消佩戴
     */
    CANCEL_WEAR("2", "取消佩戴"),
    /**
     * 回收
     */
    RECYCLE("3", "回收"),
    /**
     * 移除佩戴
     */
    REMOVE_WEAR("4", "移除佩戴"),
    ;

    private final String code;
    private final String desc;

    BadgeWearRecordLogStatusEnum(String code, String desc) {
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
    public static BadgeWearRecordLogStatusEnum getByCode(String code) {
        for (BadgeWearRecordLogStatusEnum value : BadgeWearRecordLogStatusEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
