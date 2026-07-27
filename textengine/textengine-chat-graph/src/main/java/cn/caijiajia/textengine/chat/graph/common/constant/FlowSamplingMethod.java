package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程版本采样方式枚举。
 *
 * @author AI
 * @date 2026-05-09
 */
public enum FlowSamplingMethod {

    /** 按比例 */
    RATIO("RATIO"),

    /** 按条数 */
    COUNT("COUNT");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowSamplingMethod(String code) {
        this.code = code;
    }

    /**
     * 获取编码值。
     *
     * @return 编码值
     */
    public String getCode() {
        return code;
    }

    /**
     * 根据编码值查找枚举实例。
     *
     * @param code 编码值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 找不到对应枚举时抛出
     */
    public static FlowSamplingMethod fromCode(String code) {
        for (FlowSamplingMethod type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FlowSamplingMethod code: " + code);
    }
}
