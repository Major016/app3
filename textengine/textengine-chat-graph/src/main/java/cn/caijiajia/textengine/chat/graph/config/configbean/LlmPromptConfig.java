package cn.caijiajia.textengine.chat.graph.config.configbean;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * LLM 提示词配置类，按租户和调用用途维护 per-purpose 运行参数及提示词模板。
 *
 * @author AI
 * @since 2026-05-12
 */
@Data
@NoArgsConstructor
public class LlmPromptConfig {

    /**
     * 按 purpose 维度的运行参数和模板配置。
     * <p>
     * 第一层 key 为 tenantCode，第二层 key 为 LlmPurpose.code，
     * 值为该 purpose 的独立配置（model/temperature/historySize/systemTemplate/userTemplate）。
     * </p>
     */
    private Map<String, Map<String, LlmPurposeConfig>> purposeConfigs = new HashMap<>();
}
