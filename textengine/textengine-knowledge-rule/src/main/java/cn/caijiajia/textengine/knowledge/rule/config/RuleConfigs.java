package cn.caijiajia.textengine.knowledge.rule.config;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.textengine.knowledge.rule.config.dto.KnowledgeRecallConfig;
import cn.caijiajia.textengine.knowledge.rule.config.dto.KnowledgeThresholdConfig;
import cn.caijiajia.textengine.knowledge.rule.config.dto.NoAnswerCategoryConfig;
import cn.caijiajia.textengine.knowledge.rule.config.dto.RoBotInfo;
import lombok.Getter;

import java.util.List;

/**
 * 客服规则引擎配置
 *
 * <p>从配置中心读取 KnowledgeRuleExecutor 运行所需的动态配置项，
 * 支持不重启服务实时更新。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@AppConf
@Getter
public class RuleConfigs {

    /**
     * 知识召回匹配度阈值配置（JSON 格式）
     *
     * <p>示例：</p>
     * <pre>
     * {"thresholdUnknown": 0.3, "thresholdGuess": 0.7, "guessTopK": 3}
     * </pre>
     */
    @ConfElement(name = "textengine_cs_rule_knowledge_threshold_config")
    private KnowledgeThresholdConfig knowledgeThresholdConfig;

    /**
     * 关键词规则引擎（HEngine）配置
     *
     * <p>示例：</p>
     * <pre>
     * {"decisionKey": "cs_keyword_rule_v1"}
     * </pre>
     */
    @ConfElement(name = "textengine_cs_rule_keyword_decision_key")
    private String keywordDecisionKey;

    /**
     * 知识召回
     */
    @ConfElement(name = "textengine_cs_rule_knowledge_recall")
    private KnowledgeRecallConfig knowledgeRecallConfig;

    /**
     * 机器人配置
     */
    @ConfElement(name = "chatbotflow_kfbot_configs")
    private List<RoBotInfo> kfBotConfigs;

    /**
     * 未知问模式配置（ACD 意图识别）
     *
     * <p>包含调用大模型所需的 model、apiKey、promptTemplate 及意图映射表，
     * 支持动态更新，无需重启服务。</p>
     *
     * <p>配置中心 key：{@code textengine_cs_rule_no_answer_config}</p>
     */
    @ConfElement(name = "textengine_cs_rule_no_answer_config")
    private NoAnswerCategoryConfig noAnswerCategoryConfig;


    /**
     * 未知问统一话术
     */
    @ConfElement(name = "textengine_cs_rule_no_answer_script")
    private String noAnswerScript = "抱歉未能理解您的诉求，麻烦您简单描述一下遇到的问题，还小呗会尽力为您解答～";
}
