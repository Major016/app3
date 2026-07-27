package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 版本操作触发类型枚举。
 *
 * @author AI
 * @date 2026-05-09
 */
public enum TriggerType {

    /** 手动 */
    MANUAL("MANUAL"),

    /** 自动 */
    AUTO("AUTO"),

    /** 系统联动 */
    SYSTEM("SYSTEM");

    private final String code;

    TriggerType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TriggerType fromCode(String code) {
        for (TriggerType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown TriggerType code: " + code);
    }
}
