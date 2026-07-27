package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.*;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 执行时间线 POJO - 对应 execution_timeline 表
 * <p>
 * 案件每日执行时间线，按执行计划初始化，每个执行节点一行。
 * 驱动 SchedulerPlus Job 的触发，记录状态流转（PENDING→QUEUED→DONE）。
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
@Getter
@Setter
@Builder
@Table(name = "execution_timeline")
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionTimeline {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
    private Long id;

    /**
     * 唯一执行标识，业务系统生成（UUID/分布式ID），关联 action_execute_record.execution_id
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
     * 执行计划指定的动作类型
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType
     */
    private String actionType;

    /**
     * 计划执行时间（来自 action_schedule.planned_time）
     */
    private Date plannedTime;

    /**
     * 实际触发时间
     */
    private Date actualTime;

    /**
     * 状态：PENDING|QUEUED|DONE|SKIPPED|CANCELLED|MISSED|ERROR
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus
     */
    private String status;

    /**
     * 是否来自降级数据：0-否，1-是
     */
    private Boolean isFallback;

    /**
     * 触发类型：ON_TIMER(定时) | ON_EVENT(事件)
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType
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
