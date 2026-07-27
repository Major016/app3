package cn.caijiajia.textengine.agent.cs.agent.llm;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * LLM 供应商枚举
 *
 * <p>通过模型名称中的关键词统一识别供应商，供 LlmExtraParameters、NettyLangchainHttpClient 等共用</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-16
 */
@Getter
@RequiredArgsConstructor
public enum LlmProvider {

    /** 阿里云千问系列 */
    QWEN("qwen", "阿里云千问"),

    /** DeepSeek */
    DEEPSEEK("deepseek", "深度求索"),

    /** 字节火山豆包（预留） */
    DOUBAO("doubao", "字节火山"),

    /** 未知供应商 */
    UNKNOWN(null, "未知");

    /** 模型名称中的匹配关键词（小写） */
    private final String keyword;

    /** 供应商中文描述 */
    private final String description;

    /**
     * 根据模型名称识别供应商
     *
     * @param modelName 模型名称，如 pub_qwen3.5-plus_bailian
     * @return 匹配的供应商枚举
     */
    public static LlmProvider fromModelName(String modelName) {
        if (modelName == null || modelName.isEmpty()) {
            return UNKNOWN;
        }
        String lowerName = modelName.toLowerCase();
        for (LlmProvider provider : values()) {
            if (provider.keyword != null && lowerName.contains(provider.keyword)) {
                return provider;
            }
        }
        return UNKNOWN;
    }
}
