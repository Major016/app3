package cn.caijiajia.textengine.common.resp.inner;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人提示词信息
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RobotPromptInfoResp", description = "机器人提示词信息")
public class RobotPromptInfoResp {

    @ApiModelProperty(value = "机器人关系唯一编码")
    private String robotRelationUuid;

    /**
     * 性格
     */
    @ApiModelProperty("机器人角色特点 - 性格")
    private String personalityType;
    /**
     * 职业
     */
    @ApiModelProperty("机器人角色特点 - 职业")
    private String occupation;

    /**
     * 情绪
     */
    @ApiModelProperty("机器人角色特点 - 情绪")
    private List<Emotion> emotion;
    /**
     * 机器人对话规则
     */
    @ApiModelProperty("机器人对话规则")
    private RobotDialogueRule robotDialogueRule;
    /**
     * 对话限制
     */
    //@NotBlank
    @ApiModelProperty("对话限制")
    private String aiRobotDialogueLimit;

    /**
     * 特殊场景
     */
    //@NotBlank
    @ApiModelProperty("特殊场景")
    private String aiRobotSpecialScene;


    /**
     * 对话规则
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "RobotDialogueRule", description = "对话规则")
    public static class RobotDialogueRule {
        /**
         * 挂机条件
         */
        private String hangup;

        /**
         * 对话策略
         */
        private String dialogueRule;

        /**
         * 其他规则
         */
        private String otherRule;
    }


    /**
     * 情绪
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "Emotion", description = "情绪")
    public static class Emotion {
        /**
         * 情绪类型
         */
        private String emotionType;


        /**
         * 情绪类型code
         */
        private String emotionCode;


        /**
         * 适用场景
         */
        private String emotionScene;
    }

}
