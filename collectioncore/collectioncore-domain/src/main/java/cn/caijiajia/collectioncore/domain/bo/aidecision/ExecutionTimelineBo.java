package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.util.Date;

/**
 * 执行时间线领域对象
 * <p>
 * 封装执行时间线的核心业务属性，供 Repository 和 Service 层使用，
 * 与基础设施层的 POJO 解耦。
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
@Data
public class ExecutionTimelineBo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 唯一执行标识（UUID/分布式ID）
     */
    private String executionId;

    /**
     * 案件号
     */
    private String caseId;

    /**
     * 用户 ID
     */
    private String uid;

    /**
     * 所属日期
     */
    private Date scheduleDate;

    /**
     * 动作类型：CALL_SELF / CALL_THIRD / SEND_SMS / DEDUCTION
     */
    private String actionType;

    /**
     * 计划执行时间
     */
    private Date plannedTime;

    /**
     * 实际触发时间
     */
    private Date actualTime;

    /**
     * 状态：PENDING / QUEUED / DONE / SKIPPED / CANCELLED / MISSED / ERROR
     */
    private String status;

    /**
     * 是否来自降级数据
     */
    private Boolean isFallback;

    /**
     * 触发类型：ON_TIMER(定时) / ON_EVENT(事件)
     */
    private String triggerType;

    /**
     * 决策说明（来自小脑 next_action.reasoning）
     */
    private String reasoning;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 模型实时响应唯一流水号（来自小脑同步 ack 的 action_serial）
     */
    private String actionSerial;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
