package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotConfigurable;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotDialogueStep;
import cn.caijiajia.collectioncore.common.vo.airobot.text.BottomTagVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.CommonQuestionVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 响应类
 * 创建日期：2026/04/17
 * 作者：pf
 *
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageVersionInfoResps", description = "机器人版本详情响应")
public class AiRobotManageVersionInfoResps implements AiRobotConfigurable {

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

    @ApiModelProperty("版本号")
    private String version;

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

   /* *//**
     * 意图模型Id
     *//*
    @ApiModelProperty("意图模型Id")
    private String intentionLlmId;*/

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
    private List<String> userData;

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
    // 新增字段结束

    // 文本机器人新增（结构化对象，供前端直接使用）
    @ApiModelProperty("底部标签")
    private List<BottomTagVo> bottomTags;

    @ApiModelProperty("知识分类配置")
    private List<KnowledgeCategoryItemVo> knowledgeCategories;

    @ApiModelProperty("常见问题配置")
    private CommonQuestionVo commonQuestions;

    // 客服机器人渠道编码列表（来自ai_robot_base_info.channels）
    @ApiModelProperty("渠道编码列表")
    private List<String> channels;
}
