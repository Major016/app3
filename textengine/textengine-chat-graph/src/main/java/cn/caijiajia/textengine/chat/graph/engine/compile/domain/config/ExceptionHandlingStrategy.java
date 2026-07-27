package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 外部服务异常处理策略。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ExceptionHandlingStrategy {

    /** 转人工处理。 */
    TRANSFER_TO_HUMAN("transferToHuman"),

    /** 退出当前流程。 */
    EXIT_FLOW("exitFlow");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建异常处理策略。
     *
     * @param code JSON 编码
     */
    ExceptionHandlingStrategy(String code) {
        this.code = code;
    }

    /**
     * 获取 JSON 编码。
     *
     * @return JSON 编码
     */
    @JSONField
    public String getCode() {
        return code;
    }

    /**
     * 根据 JSON 编码解析异常处理策略。
     *
     * @param code JSON 编码
     * @return 异常处理策略
     */
    @JSONCreator
    public static ExceptionHandlingStrategy fromCode(String code) {
        for (ExceptionHandlingStrategy strategy : values()) {
            if (strategy.code.equals(code)) {
                return strategy;
            }
        }
        throw new IllegalArgumentException("Unknown exception handling strategy: " + code);
    }
}
