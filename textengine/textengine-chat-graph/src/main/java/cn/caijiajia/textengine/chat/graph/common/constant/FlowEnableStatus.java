package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 流程启用状态枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum FlowEnableStatus {

    /** 初始化（未发布过） */
    INITIALIZED("INITIALIZED"),

    /** 已启用 */
    ENABLED("ENABLED"),

    /** 已停用 */
    DISABLED("DISABLED");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    FlowEnableStatus(String code) {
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
    public static FlowEnableStatus fromCode(String code) {
        for (FlowEnableStatus type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FlowEnableStatus code: " + code);
    }
}
