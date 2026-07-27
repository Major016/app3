package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * 外部调用错误类型枚举（LLM / API 服务）。
 *
 * @author AI
 * @date 2026-05-08
 */
public enum CallErrorType {

    /** 连接超时 */
    CONNECTION_TIMEOUT("CONNECTION_TIMEOUT"),

    /** 读取超时 */
    READ_TIMEOUT("READ_TIMEOUT"),

    /** HTTP 非 2xx 状态码 */
    HTTP_ERROR("HTTP_ERROR"),

    /** 响应解析失败 */
    PARSE_ERROR("PARSE_ERROR"),

    /** 网络异常 */
    NETWORK_ERROR("NETWORK_ERROR"),

    /** 限流 */
    RATE_LIMITED("RATE_LIMITED"),

    /** 鉴权失败 */
    AUTH_FAILED("AUTH_FAILED"),

    /** 服务不可用 */
    SERVICE_UNAVAILABLE("SERVICE_UNAVAILABLE"),

    /** 业务响应失败 */
    BUSINESS_ERROR("BUSINESS_ERROR"),

    /** 未知错误 */
    UNKNOWN("UNKNOWN");

    /** 编码值 */
    private final String code;

    /**
     * 构造方法。
     *
     * @param code 编码值
     */
    CallErrorType(String code) {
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
    public static CallErrorType fromCode(String code) {
        for (CallErrorType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown CallErrorType code: " + code);
    }
}
