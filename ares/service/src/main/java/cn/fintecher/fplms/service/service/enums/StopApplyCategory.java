package cn.fintecher.fplms.service.service.enums;

import lombok.Getter;

/**
 * StopApplyCategory
 *
 * @author shijiapeng
 */
@Getter
public enum StopApplyCategory {
    /**
     * 停催电话
     */
    STOP_PHONE("STOP_PHONE", StopTypeEnum.PHONE, "停催电话"),
    /**
     * 解除停催电话
     */
    RELEASE_PHONE("RELEASE_PHONE", StopTypeEnum.PHONE, "解除停催电话"),
    /**
     * 停催短信
     */
    STOP_SMS("STOP_SMS", StopTypeEnum.SMS, "停催短信"),
    /**
     * 解除停催短信
     */
    RELEASE_SMS("RELEASE_SMS", StopTypeEnum.SMS, "解除停催短信"),
    /**
     * 停催客户
     */
    STOP_CASE("STOP_CASE", StopTypeEnum.CASE, "停催客户"),
    /**
     * 解除停催客户
     */
    RELEASE_CASE("RELEASE_CASE", StopTypeEnum.CASE, "解除停催客户"),
    ;

    /**
     * code
     */
    private final String code;
    /**
     * stopType
     */
    private final StopTypeEnum stopType;
    /**
     * desc
     */
    private final String desc;

    StopApplyCategory(String code, StopTypeEnum stopType, String desc) {
        this.code = code;
        this.stopType = stopType;
        this.desc = desc;
    }

    /**
     * 根据Code查询
     *
     * @param code code
     * @return StopApplyCategory
     */
    public static StopApplyCategory findByCode(String code) {
        for (StopApplyCategory value : StopApplyCategory.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
