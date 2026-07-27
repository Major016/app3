package cn.caijiajia.textengine.knowledge.rule.config.dto;

import lombok.Data;

/**
 * 知识召回匹配度阈值配置
 *
 * <p>用于配置知识召回匹配度的 A 值（未知问阈值）和 B 值（猜你想问阈值），
 * 以及猜你想问模式返回的知识点数量。</p>
 *
 * <p>配置中心 key: {@code agentflow_knowledge_threshold_config}，JSON 格式：</p>
 * <pre>
 * {
 *   "thresholdUnknown": 0.3,
 *   "thresholdGuess": 0.7,
 *   "guessTopK": 3
 * }
 * </pre>
 *
 * <p>匹配度处理逻辑：</p>
 * <ul>
 *   <li>maxScore &lt; thresholdUnknown(A值): 未知问模式，调用未知问模型识别 ACD</li>
 *   <li>thresholdUnknown &lt;= maxScore &lt; thresholdGuess(B值): 猜你想问模式，返回前 guessTopK 个知识点</li>
 *   <li>maxScore &gt;= thresholdGuess: 正常匹配模式，根据知识类型路由(QA/MULTI/TREE)</li>
 * </ul>
 *
 * @author claude
 * @since 2026-04-02
 */
@Data
public class KnowledgeThresholdConfig {

    /**
     * 判断是标准问的场景下，阈值
     */
    private Float thresholdStandard = 0.65f;

    /**
     * 猜你想问阈值下限
     */
    private Float thresholdGuessMin = 0.65f;

    /**
     * 猜你想问阈值上限
     */
    private Float thresholdGuessMax = 0.75f;

    /**
     * 判断是未知问的场景下的阈值，默认 0.65
     */
    private Float thresholdUnknown = 0.9f;

    /**
     * 猜你想问模式返回的知识点数量，默认 3
     * 取匹配度最高的前 guessTopK 个知识点
     * 建议范围: 3 ~ 5，过多会影响用户体验
     */
    private Integer guessTopK = 3;

}
