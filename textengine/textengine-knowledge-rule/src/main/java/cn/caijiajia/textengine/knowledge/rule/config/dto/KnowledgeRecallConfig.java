package cn.caijiajia.textengine.knowledge.rule.config.dto;

import lombok.Data;

/**
 * 知识库召回配置
 *
 * <p>用于配置知识库向量检索的调用参数，支持通过配置中心动态更新。</p>
 *
 * <p>配置中心 key: {@code textengine_cs_rule_knowledge_recall_config}，JSON 格式：</p>
 * <pre>
 * {
 *   "knowledgeCode": "default",
 *   "topK": 3,
 *   "categoryIds": ["cat1", "cat2"]
 * }
 * </pre>
 *
 * @author claude
 * @since 2026-04-15
 */
@Data
public class KnowledgeRecallConfig {

    /**
     * 知识库 code，标识召回时使用的知识库标识
     *
     * <p>对应 kbcore 知识库平台中的知识库编码，
     * 不同机器人或业务场景可配置不同的 code 以隔离知识域。</p>
     */
    private String knowledgeBaseCode;

    /**
     * 召回结果数量 Top-K，默认 3
     *
     * <p>向量检索返回的候选知识点数量，
     * 建议范围 3 ~ 10，过多会增加后续处理开销。</p>
     */
    private Integer topK = 3;
}
