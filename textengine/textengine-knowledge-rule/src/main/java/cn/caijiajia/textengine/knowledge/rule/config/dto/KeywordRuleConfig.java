package cn.caijiajia.textengine.knowledge.rule.config.dto;

import lombok.Data;

/**
 * 关键词规则引擎（HEngine）配置
 *
 * <p>用于配置 HEngine 规则引擎的调用参数，支持通过配置中心动态更新，
 * 避免硬编码在代码中。</p>
 *
 * <p>配置中心 key: {@code textengine_cs_rule_keyword_rule_config}，JSON 格式：</p>
 * <pre>
 * {
 *   "decisionKey": "cs_keyword_rule_v1"
 * }
 * </pre>
 *
 * @author claude
 * @since 2026-04-15
 */
@Data
public class KeywordRuleConfig {

    /**
     * HEngine 规则引擎决策键（Decision Key）
     *
     * <p>对应 HEngine 平台中发布的规则决策流版本标识，
     * 不同机器人或业务场景可配置不同的 decisionKey。</p>
     */
    private String decisionKey = "";
}
