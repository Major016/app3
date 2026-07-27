package cn.caijiajia.textengine.chat.graph.engine.compile.domain.config;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.alibaba.fastjson.annotation.JSONField;

/**
 * 机器人回复节点生成回复内容的方式。
 *
 * @author TextEngine
 * @since 1.0
 */
public enum ReplyType {

    /** 固定配置回复。 */
    CONFIG("config"),

    /** LLM 生成回复。 */
    LLM("llm");

    /** JSON 编码。 */
    private final String code;

    /**
     * 创建回复类型。
     *
     * @param code JSON 编码
     */
    ReplyType(String code) {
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
     * 根据 JSON 编码解析回复类型。
     *
     * @param code JSON 编码
     * @return 回复类型
     */
    @JSONCreator
    public static ReplyType fromCode(String code) {
        for (ReplyType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown reply type: " + code);
    }
}
