package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * AI机器人审批版本数据
 *创建日期：2026/04/15
 * @author pf
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AiRobotBpmVersionInfo {
    /**
     * 头像图标URL
     */
    private String icon;
    /**
     * 机器人名称
     */
    private String name;
    /**
     * 业务场景类型
     */
    private String businessType;

    /**
    * 场景（1：陪练 2：外呼）
    */
    private Integer scene;

    /**
     * 机器人id
     */
    private String aiRobotId;
    /**
     * 租户标识
     */
    private String tenant;
    /**
     * 音色key
     */
    private String aiRobotTimbreKey;
    /**
     * 版本号
     */
    private Integer version;
    /**
     * 备注描述
     */
    private String description;

    /**
     * 状态，初始化:1|测试中:2|审批中:3|审批失败:4|生效中:5
     */
    private Integer status;

    /**
     * 调整前比例
     */
    private BigDecimal grayRatioBefore;

    /**
     * 调整后比例
     */
    private BigDecimal grayRatioAfter;

    /**
     * 智能体Id
     */
    private String agentId;

    /**
     * 性格
     */
    private String personalityType;
    /**
     * 职业
     */
    private String occupation;

    /**
     * 情绪
     */
    private List<Emotion> emotion;

    /**
     * 对话限制
     */
    private RobotDialogueRule robotDialogueRule;

    /**
     * 对话限制
     */
    private String aiRobotDialogueLimit;

    /**
     * 特殊场景
     */
    private String aiRobotSpecialScene;

    /**
     * 总结模型Id
     */
    private String summaryId;

    /**
     * 模型Id
     */
    private String llmId;

    /**
     * 智能体归属平台 AL:阿里
     */
    private String platform;

    /**
     * 用户信息自定义字段
     */
    private String userData;

    /**
     * 用户提示词
     */
    private UserPromptInfo userPromptInfo;

    /**
     * 系统提示词
     */
    private SystemPromptInfo systemPromptInfo;
}