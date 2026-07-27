package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 运行模式枚举。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum RunMode {

    /** 生产模式 */
    PROD("PROD"),

    /** 灰度模式 */
    GRAY("GRAY"),

    /** 试运行模式 */
    DRY_RUN("DRY_RUN"),

    /** 测试模式 */
    TEST("TEST");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    RunMode(String code) {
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
    public static RunMode fromCode(String code) {
        for (RunMode type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown RunMode code: " + code);
    }
}
