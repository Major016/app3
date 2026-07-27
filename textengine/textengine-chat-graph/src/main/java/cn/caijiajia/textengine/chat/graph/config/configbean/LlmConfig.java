package cn.caijiajia.textengine.chat.graph.config.configbean;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * LLM 服务配置类，包含租户级 LLM 接入地址、认证密钥及运行时参数。
 * <p>
 * 通过 Configs 配置中心按租户动态下发，支持运行时切换 LLM 供应商。
 * <p>
 * <b>安全约束</b>：baseUrl 和 apiKey 默认为空字符串，必须由租户配置中心显式下发，
 * 禁止在代码中硬编码真实的服务地址或密钥。
 *
 * @author AI
 * @since 2026-05-09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LlmConfig {

    /** LLM 服务基础地址（含协议和端口，如 https://api.openai.com），默认空字符串，由租户配置中心下发 */
    @Builder.Default
    private String baseUrl = "";

    /** LLM 服务 API Key（用于 Authorization: Bearer {apiKey}），默认空字符串，由租户配置中心下发 */
    @Builder.Default
    private String apiKey = "";

    /** LLM 模型标识，由租户配置中心下发 */
    @Builder.Default
    private String model = Constants.LLM_DEFAULT_MODEL;

    /** LLM 温度参数，由租户配置中心下发 */
    @Builder.Default
    private Double temperature = Constants.LLM_DEFAULT_TEMPERATURE;

    /** LLM 历史消息截取条数，由租户配置中心下发 */
    @Builder.Default
    private Integer historySize = Constants.LLM_DEFAULT_HISTORY_SIZE;

    /** 是否为意图分类和参数提取开启 Qwen json_object response_format */
    @Builder.Default
    private Boolean jsonObjectResponseFormatEnabled = Boolean.TRUE;

    /** 是否开启 LLM thinking（深度推理）模式，默认不开启 */
    @Builder.Default
    private Boolean thinkingEnabled = Boolean.FALSE;
}
