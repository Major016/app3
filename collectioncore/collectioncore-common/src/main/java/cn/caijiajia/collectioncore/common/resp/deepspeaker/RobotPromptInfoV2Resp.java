package cn.caijiajia.collectioncore.common.resp.deepspeaker;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
/**
 * 获取模型默认提示词相关配置(V2版本)
 * 创建日期：2026/05/25
 * 作者：pf
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RobotPromptInfoV2Resp", description = "机器人提示词信息V2")
public class RobotPromptInfoV2Resp {
    /**
     * 机器人关系唯一编码
     */
    @ApiModelProperty(value = "机器人关系唯一编码")
    private String robotRelationUuid;

    /**
     * 用户提示词
     */
    @ApiModelProperty(value = "用户提示词")
    private UserPromptInfo userPromptInfo;


    /**
     * 系统提示词
     */
    @ApiModelProperty(value = "系统提示词")
    private SystemPromptInfo systemPromptInfo;


    /**
     * 用户提示词
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class UserPromptInfo {


        /**
         * 用户提示词参数
         */
        @ApiModelProperty("用户提示词-参数")
        private List<String> paramList;


        /**
         * 用户提示词开场包说明
         */
        @ApiModelProperty("用户提示词-开场白说明")
        private String openingSpeechDesc;


        /**
         * 用户提示词-开场白
         */
        @ApiModelProperty("用户提示词-开场白")
        private String openingSpeech;


        /**
         * 用户提示词-对话流程说明
         */
        @ApiModelProperty("用户提示词-对话流程说明")
        private String dialogueProcessDesc;


        /**
         * 用户提示词-对话流程
         */
        @ApiModelProperty("用户提示词-对话流程")
        private String dialogueProcess;


    }


    /**
     * 系统提示词
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SystemPromptInfo {
        /**
         * 系统提示词-开场白说明
         */
        @ApiModelProperty("系统提示词-开场白说明")
        private String openingSpeechDesc;


        /**
         * 开场白
         */
        @ApiModelProperty("系统提示词-开场白")
        private String openingSpeech;


        /**
         * 系统提示词-启用分段配置:0: 不分段 1: 分段
         */
        @ApiModelProperty("系统提示词-启用分段配置:0: 不分段 1: 分段")
        private String stageFlag;

        /**
         * 分段配置
         * eg：
         * [
         * {
         * "stageType": "stage 1:开场确认身份",
         * "stageDesc": "确认接听者为目标本人"
         * },
         * {
         * "stageType": "stage 2:说明来电目的",
         * "stageDesc": "说明来电目的引起客户对权益的兴趣"
         * }
         * ]
         */
        @ApiModelProperty("系统提示词-分段配置")
        private List<Stage> stageConf;


        /**
         * 系统提示词-对话流程
         */
        @ApiModelProperty("系统提示词-对话流程说明")
        private String dialogueProcessDesc;


        /**
         * 系统提示词-对话流程
         */
        @ApiModelProperty("系统提示词-对话流程")
        private String processPrompt;


    }


    /**
     * 系统提示-分段配置
     */

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "Stage", description = "分段配置")
    public static class Stage {
        /**
         * 分段类别
         */
        @ApiModelProperty("系统提示词-分段类别")
        private String stageType;

        /**
         * 分段提示词
         */
        @ApiModelProperty("系统提示词-分段提示词")
        private String stageDesc;

    }
}
