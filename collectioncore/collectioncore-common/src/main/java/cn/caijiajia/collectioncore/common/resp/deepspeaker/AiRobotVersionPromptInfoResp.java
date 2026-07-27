package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Stage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI机器人版本提示词信息响应
 *
 * @author yaosongbing
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionPromptInfoResp", description = "AI机器人版本提示词信息响应")
public class AiRobotVersionPromptInfoResp {

    @ApiModelProperty("版本信息主键ID")
    private Long id;

    @ApiModelProperty("开场白提示词")
    private PromptScene openingSpeech;

    @ApiModelProperty("对话流程提示词")
    private PromptScene dialogueProcess;

    /**
     * 提示词场景
     *
     * @author yaosongbing
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "PromptScene", description = "提示词场景")
    public static class PromptScene {

        @ApiModelProperty("场景编码")
        private String sceneCode;

        @ApiModelProperty("场景名称")
        private String sceneName;

        @ApiModelProperty("用户提示词")
        private String userPromptInfo;

        @ApiModelProperty("系统提示词")
        private String systemPromptInfo;

        @ApiModelProperty("系统提示词-启用分段配置:0:不分段 1:分段")
        private String stageFlag;

        @ApiModelProperty("系统提示词-分段配置")
        private List<Stage> stageConf;
    }
}
