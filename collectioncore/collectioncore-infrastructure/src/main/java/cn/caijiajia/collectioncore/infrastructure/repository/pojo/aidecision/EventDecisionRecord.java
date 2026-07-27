package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 事件驱动决策触发记录 POJO - 对应 event_decision_record 表
 * <p>
 * 记录 on_event 触发上下文、调用状态和异步回调关联信息。
 * execution_id 用于事件幂等，action_serial 用于关联模型异步决策结果。
 * </p>
 *
 * @author codex
 * @date 2026/06/08
 */
@Getter
@Setter
@Builder
@Table(name = "event_decision_record")
@NoArgsConstructor
@AllArgsConstructor
public class EventDecisionRecord {

    /**
     * 主键
     */
    @Id
    @GeneratedValue
    private Long id;

    /**
     * 唯一执行标识，业务系统生成；用于 on_event 幂等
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
     * 所属日期，取事件发生日期
     */
    @JSONField(format = "yyyy-MM-dd")
    private Date scheduleDate;

    /**
     * 事件类型
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.EventType
     */
    private String eventType;

    /**
     * 动作唯一 ID，动作结果回流时回传
     */
    private String actionId;

    /**
     * 事件发生时间，格式 yyyy-MM-dd HH:mm:ss
     */
    private String occurredAt;

    /**
     * 实际触发 on_event 时间
     */
    private Date actualTime;

    /**
     * 状态：PENDING|QUEUED|DONE|SKIPPED|CANCELLED|ERROR
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus
     */
    private String status;

    /**
     * 触发类型：ON_EVENT
     * @see cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType
     */
    private String triggerType;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 模型实时响应唯一流水号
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
