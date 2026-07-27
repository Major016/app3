package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * LLM 调用用途枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum LlmPurpose {

    /** 意图分类 */
    INTENT_CLASSIFICATION("INTENT_CLASSIFY"),

    /** 参数提取 */
    PARAM_EXTRACTION("PARAM_EXTRACT"),

    /** 话术生成 */
    REPLY_GENERATION("REPLY_GENERATE");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    LlmPurpose(String code) {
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
    public static LlmPurpose fromCode(String code) {
        for (LlmPurpose type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown LlmPurpose code: " + code);
    }
}
