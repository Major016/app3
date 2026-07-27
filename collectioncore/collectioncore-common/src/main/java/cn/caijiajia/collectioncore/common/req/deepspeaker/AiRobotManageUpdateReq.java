package cn.caijiajia.collectioncore.common.req.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.BottomTagVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 文件名：AiRobotManageCreateReq
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotManageUpdateReq", description = "机器人更新请求")
public class AiRobotManageUpdateReq implements AiRobotConfigurable{

    @ApiModelProperty("机器人id")
    private String aiRobotId;

    @ApiModelProperty("机器人头像")
    private String icon;

    @NotNull
    @ApiModelProperty("机器人名称")
    private String name;

    @ApiModelProperty("机器人描述")
    private String description;

    @ApiModelProperty("机器人音色")
    private String timbreKey;

    @ApiModelProperty("机器人角色特点（json）")
    private String aiRobotCharacter;

    @ApiModelProperty("机器人对话流程或者规则（json）")
    private String aiRobotDialogueProcess;

    @ApiModelProperty("机器人对话流程（step）")
    private List<AiRobotDialogueStep> aiRobotDialogueStepList;

    @ApiModelProperty("机器人角色特点 - 性格")
    private String personalityType;

    @ApiModelProperty("机器人角色特点 - 社会身份")
    private String socialIdentity;

    @ApiModelProperty("机器人角色特点 - 用户画像")
    private String userProfile;

    @ApiModelProperty("是否机器人版本复制")
    private Boolean copy;

    @ApiModelProperty("机器人版本")
    private Integer version;

    /**
     * 对话智能体
     */
    //@NotBlank
    @ApiModelProperty("对话智能体")
    private String agentId;

    /**
     * 评价智能体
     */
    //@NotBlank
    @ApiModelProperty("评价智能体")
    private String summaryId;

    /**
     * 模型Id
     */
    //@NotBlank
    @ApiModelProperty("模型Id")
    private String llmId;

    /**
     * 智能体归属平台
     */
    //@NotBlank
    @ApiModelProperty("智能体归属平台")
    private String platform;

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
     * 机器人对话规则 查询页面渲染使用
     */
    @ApiModelProperty("机器人对话规则明细")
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
     * 用户信息参数
     */
    //@NotBlank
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

    @ApiModelProperty("业务渠道编码列表（客服文本机器人场景使用）")
    private List<String> channels;

    @ApiModelProperty("底部标签")
    private List<BottomTagVo> bottomTags;

    @ApiModelProperty("知识分类配置")
    private List<KnowledgeCategoryItemVo> knowledgeCategories;
}
