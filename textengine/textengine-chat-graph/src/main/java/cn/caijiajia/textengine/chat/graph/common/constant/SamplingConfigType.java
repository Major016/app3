package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 采样配置类型枚举。
 *
 * @author AI
 * @date 2026-05-09
 */
public enum SamplingConfigType {

    /** 空跑 */
    DRY_RUN("DRY_RUN"),

    /** 灰度 */
    GRAY("GRAY");

    private final String code;

    SamplingConfigType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static SamplingConfigType fromCode(String code) {
        for (SamplingConfigType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown SamplingConfigType code: " + code);
    }
}
