package cn.caijiajia.textengine.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 意图对话模型信息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntentChatModelInfo {

    /**
     * 角色职业描述
     */
    private String roleOccupation;


    /**
     * 角色性格描述
     */
    private String rolePersonality;


    /**
     * 情绪规则
     */
    private List<EmotionRule> emotionRules;


    /**
     * 挂机条件
     */
    private String hangupCondition;


    /**
     * 对话策略
     */
    private String dialogueStrategy;


    /**
     * 其他规则
     */
    private String otherRules;


    /**
     * 对话限制
     */
    private String dialogueRestriction;


    /**
     * 特殊场景
     */
    private String specialScenario;


    /**
     * 情绪
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EmotionRule {
        /**
         * 情绪类型
         */
        private String emotionType;

        /**
         * 适用场景
         */
        private String emotionScene;
    }
}
