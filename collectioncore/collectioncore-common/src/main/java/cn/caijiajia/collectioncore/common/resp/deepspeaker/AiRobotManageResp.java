package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotConfigurable;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotDialogueStep;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 文件名：AiRobotManageResp
 * 创建日期：2025/11/03
 * 作者：kitkwok
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageResp", description = "机器人copy返回")
public class AiRobotManageResp implements AiRobotConfigurable {

    @ApiModelProperty("机器人头像")
    private String icon;

    @NotNull
    @ApiModelProperty("机器人名称")
    private String name;

    @NotNull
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

    @ApiModelProperty("版本")
    private Integer version;

    // 新增字段开始
    /**
     * 对话智能体
     */
    @ApiModelProperty("对话智能体")
    private String agentId;

    /**
     * 评价智能体
     */
    @ApiModelProperty("评价智能体")
    private String summaryId;

    /**
     * 模型Id
     */
    @ApiModelProperty("模型Id")
    private String llmId;

    /**
     * 智能体归属平台
     */
    @ApiModelProperty("智能体归属平台")
    private String platform;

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

    /**
     * 機器人版本主键id
     */
    private Long robotVersionId;

    /**
     * 用户信息自定义字段
     */
    private  String userData;

    /**
     * 用户提示词
     */
    @ApiModelProperty("用户提示词")
    private String userPromptInfo;

    /**
     * 系统提示词
     */
    @ApiModelProperty("系统提示词")
    private String systemPromptInfo;

    // 新增字段结束

    // 文本机器人新增（JSON字符串，Service层反序列化后设置到AiRobotManageResps）
    @ApiModelProperty("底部标签")
    private String bottomTags;

    @ApiModelProperty("知识分类配置")
    private String knowledgeCategories;

    @ApiModelProperty("常见问题配置")
    private String commonQuestions;

    // 客服机器人渠道（来自ai_robot_base_info.channels，JSON数组）
    @ApiModelProperty("渠道编码列表")
    private String channels;
}
