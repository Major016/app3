package cn.caijiajia.textengine.chat.graph.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * LLM 按 purpose 维度的运行参数和模板配置。
 * <p>
 * 每个调用用途（意图分类、参数提取、回复生成）可独立配置 model、temperature、
 * historySize、systemTemplate、userTemplate 和 fallbackReply。未配置的运行参数回退到全局
 * {@link LlmConfig} 默认值。
 * </p>
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmPurposeConfig {

    /** 模型标识，null 时回退到全局 LlmConfig.model */
    private String model;

    /** 温度参数，null 时回退到全局 LlmConfig.temperature */
    private Double temperature;

    /** 历史消息截取条数，null 时回退到全局 LlmConfig.historySize */
    private Integer historySize;

    /** system 消息模板，支持 {{userInput}} 等占位符，未配置时不追加 system 消息 */
    private String systemTemplate;

    /** user 消息模板，支持 {{userInput}}/{{candidates}}/{{rules}} 等占位符 */
    private String userTemplate;

    /** 是否开启 thinking（深度推理）模式，null 时回退到全局 LlmConfig.thinkingEnabled */
    private Boolean thinkingEnabled;

    /** LLM 调用失败时返回用户侧的兜底话术，空值时使用系统默认兜底话术 */
    private String fallbackReply;
}
