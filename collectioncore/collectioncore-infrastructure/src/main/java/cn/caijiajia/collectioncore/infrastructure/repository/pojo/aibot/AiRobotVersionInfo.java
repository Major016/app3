package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: AI机器人版本信息表
 * Description: 存储AI机器人的版本配置信息，包括音色、角色特点、对话流程等
 * Copyright: 数禾科技 Copyright(c) 2025-10-21
 *
 * @author system
 */
@Table(name = "ai_robot_version_info")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AiRobotVersionInfo {
    /**
     * 主键
     */
    @Id
    private Long id;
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
     * 音色服务商
     */
    private String aiRobotTimbreServiceProvider;
    /**
     * 版本号
     */
    private Integer version;
    /**
     * 功能场景
     */
    private String businessType;
    /**
     * 备注描述
     */
    private String description;

    /**
     * 上线描述
     */
    private String onlineDescription;
    /**
     * 角色特点
     */
    private String aiRobotCharacter;
    /**
     * 对话流程
     */
    private String aiRobotDialogueProcess;
    /**
     * 状态，初始化:1|测试中:2|审批中:3|审批失败:4|生效中:5
     */
    private Integer status;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 是否已删除
     */
    private Integer isDeleted;

    /**
     * 更新人名称
     */
    private String updaterName;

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
     * 对话限制 -- 用户提示词
     */
    private String aiRobotDialogueLimit;

    /**
     * 特殊场景 -- 系统提示词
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
    private String userPromptInfo;

    /**
     * 系统提示词
     */
    private String systemPromptInfo;

    /**
     * 底部标签（JSON字符串，文本机器人场景使用）
     */
    private String bottomTags;

    /**
     * 知识分类配置（JSON字符串，文本机器人场景使用）
     */
    private String knowledgeCategories;

    /**
     * 常见问题配置（JSON字符串，文本机器人场景使用）
     */
    private String commonQuestions;
}