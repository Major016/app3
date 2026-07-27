package cn.caijiajia.textengine.knowledge.rule.config.dto;

import lombok.Data;

import java.util.Map;

/**
 * 未知问模式（NoAnswer）配置
 *
 * <p>用于配置 {@link cn.caijiajia.textengine.knowledge.rule.handler.impl.NoAnswerRouteHandler}
 * 调用大模型识别 ACD 意图所需的全部参数，支持通过配置中心动态更新，无需重启服务。</p>
 *
 * <p>配置中心 key：{@code textengine_cs_rule_no_answer_config}，JSON 格式示例：</p>
 * <pre>
 * {
 *   "model": "gpt-4o",
 *   "apiKey": "sk-xxxxxxxx",
 *   "promptTemplate": "你是一个意图分类助手，请根据用户问题判断其意图。\\n用户问题：{{question}}\\n请以JSON格式返回，格式为：{\"intention\": \"意图路径\"}",
 *   "intentCodeMapping": {
 *     "语义不清": "nosense",
 *     "用户辱骂": "swear",
 *     "还款-提前还款-如何提前还款": "rhtqhk"
 *   }
 * }
 * </pre>
 *
 * <p>字段说明：</p>
 * <ul>
 *   <li>{@code model} - 调用的大模型名称，如 gpt-4o、qwen-plus 等</li>
 *   <li>{@code apiKey} - 调用大模型网关的鉴权 API Key</li>
 *   <li>{@code promptTemplate} - Prompt 模板，支持 {@code {{question}}} 占位符，运行时替换为用户问题</li>
 *   <li>{@code intentCodeMapping} - 意图名称到 ACD 英文代码的映射；key 为意图路径（斜杠/连字符均可），value 为 ACD code</li>
 * </ul>
 *
 * @author claude
 * @since 2026-04-15
 */
@Data
public class NoAnswerCategoryConfig {

    /**
     * 大模型名称，如 {@code gpt-4o}、{@code qwen-plus}
     */
    private String model;

    /**
     * 大模型网关 API Key，用于 Authorization Bearer 鉴权
     */
    private String apiKey;

    /**
     * Prompt 模板，支持 {@code {{question}}} 占位符
     *
     * <p>运行时将 {@code {{question}}} 替换为用户实际问题。
     * 模板应指示模型以 JSON 格式输出意图路径，例如：
     * <pre>{"intention": "还款/提前还款/如何提前还款"}</pre>
     * </p>
     */
    private String promptTemplate;

    /**
     * 意图名称到 ACD 英文代码的映射表
     *
     * <p>key 为意图路径（格式：{@code 一级/二级/三级} 或 {@code 一级-二级-三级}），
     * value 为对应的 ACD 英文 code，用于从话术库中匹配轮询话术。</p>
     *
     * <p>当模型返回的意图路径未在映射表中找到时，会记录 WARN 日志以便运营同学感知并补充映射。</p>
     */
    private Map<String, String> intentCodeMapping;
}
