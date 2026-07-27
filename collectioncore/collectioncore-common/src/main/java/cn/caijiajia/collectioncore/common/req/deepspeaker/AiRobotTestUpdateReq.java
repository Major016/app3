package cn.caijiajia.collectioncore.common.req.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 测试页面更新参数
 * 创建日期：2026/03/26
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotTestUpdateReq", description = "机器人测试页面更新参数请求")
public class AiRobotTestUpdateReq {

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("机器人音色")
    private String timbreKey;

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


    @ApiModelProperty("机器人版本")
    private Integer version;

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
     * 用户提示词
     */
    @ApiModelProperty("用户提示词")
    private UserPromptInfo userPromptInfo;

    /**
     * 系统提示词
     */
    @ApiModelProperty("系统提示词")
    private SystemPromptInfo systemPromptInfo;

}
