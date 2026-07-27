package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 参数绑定模式。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ParamBindingMode {

    /** 引用已有变量。 */
    REF("ref"),

    /** 运行期采集用户输入。 */
    COLLECT("collect"),

    /** 字面量值。 */
    LITERAL("literal");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建参数绑定模式。
     *
     * @param code JSON 编码
     */
    ParamBindingMode(String code) {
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
     * 根据 JSON 编码解析绑定模式。
     *
     * @param code JSON 编码
     * @return 参数绑定模式
     */
    @JSONCreator
    public static ParamBindingMode fromCode(String code) {
        for (ParamBindingMode mode : values()) {
            if (mode.code.equals(code)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown param binding mode: " + code);
    }
}
