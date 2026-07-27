package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 采样方式枚举。
 *
 * @author AI
 * @date 2026-05-09
 */
public enum SamplingType {

    /** 按比例 */
    PERCENT("PERCENT"),

    /** 按条数 */
    FIXED("FIXED");

    private final String code;

    SamplingType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static SamplingType fromCode(String code) {
        for (SamplingType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown SamplingType code: " + code);
    }
}
