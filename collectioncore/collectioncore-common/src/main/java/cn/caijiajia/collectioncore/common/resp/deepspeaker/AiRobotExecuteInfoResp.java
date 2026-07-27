package cn.caijiajia.collectioncore.common.resp.deepspeaker;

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

import java.util.List;

/**
 * 文件名：AiRobotExecuteInfoResp
 * 创建日期：2025/11/01
 * 作者：wangtianqi
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotExecuteInfoResp", description = "机器人详情响应")
public class AiRobotExecuteInfoResp {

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

    @ApiModelProperty("机器人音色服务商")
    private String timbreServiceProvider;

    @ApiModelProperty("机器人角色特点（json）")
    private String aiRobotCharacter;

    @ApiModelProperty("机器人对话流程（json）")
    private String aiRobotDialogueProcess;

    @ApiModelProperty("使用的版本")
    private Integer version;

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

    /**
     * 机器人对话规则 查询页面渲染使用
     */
    @ApiModelProperty("机器人对话规则明细")
    private RobotDialogueRule robotDialogueRule;

    /**
     * 用户信息自定义字段
     */
    private String userData;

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
