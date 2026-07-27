package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotConfigurable;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotDialogueStep;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 文件名：AiRobotManageInfoResp
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageInfoResp", description = "机器人详情响应")
public class AiRobotManageInfoResp implements AiRobotConfigurable {

    @ApiModelProperty("机器人id")
    private String aiRobotId;


    @ApiModelProperty("机器人头像")
    private String icon;

    @ApiModelProperty("机器人名称")
    private String name;

    @ApiModelProperty("租户（业务线）")
    private String tenant;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("场景")
    private Integer scene;

    @ApiModelProperty("机器人描述")
    private String description;

    @ApiModelProperty("机器人音色")
    private String timbreKey;

    @ApiModelProperty("生效中版本")
    private String availableVersion;

    @ApiModelProperty("最新版本")
    private String latestVersion;

    @ApiModelProperty("音色")
    private String timbreConfig;

    @ApiModelProperty("机器人角色特点（json）")
    private String aiRobotCharacter;

    @ApiModelProperty("机器人对话流程（json）")
    private String aiRobotDialogueProcess;

    @ApiModelProperty("机器人对话流程（step）")
    private List<AiRobotDialogueStep> aiRobotDialogueStepList;

    @ApiModelProperty("机器人角色特点 - 性格")
    private String personalityType;

    @ApiModelProperty("机器人角色特点 - 社会身份")
    private String socialIdentity;

    @ApiModelProperty("机器人角色特点 - 用户画像")
    private String userProfile;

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


    @ApiModelProperty("机器人对话规则")
    private RobotDialogueRule robotDialogueRule;
}
