package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * BizSceneEnum：链路场景
 *
 * @author qiumingli
 */
public enum BizSceneEnum {

    LAW("LAW", "法诉"),

    OUTER("OUTER", "委外"),

    AI_SMS("AI_SMS", "AI短信"),

    IVR("IVR", "IVR"),

    VOS("VOS", "线路"),

    AI("AI", "AI语音"),

    SMS("SMS", "短信"),
    ALL("ALL", "全部"),
    ;

    private final String code;
    private final String desc;

    BizSceneEnum(String code, String desc) {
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
     * @return BizSceneEnum
     */
    public static BizSceneEnum getByCode(String code) {
        for (BizSceneEnum value : BizSceneEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
