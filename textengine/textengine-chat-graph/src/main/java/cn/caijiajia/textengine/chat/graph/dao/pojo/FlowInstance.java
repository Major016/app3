package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程实例表。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_instance")
public class FlowInstance {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** 租户编码 */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /** 实例ID */
    @Column(name = "instance_id", length = 64, nullable = false)
    private String instanceId;

    /** 会话ID */
    @Column(name = "session_id", length = 64)
    private String sessionId;

    /** 关联实例ID（子流程场景） */
    @Column(name = "related_instance_id", length = 64)
    private String relatedInstanceId;

    /** 流程编码 */
    @Column(name = "flow_code", length = 64, nullable = false)
    private String flowCode;

    /** 流程名称 */
    @Column(name = "flow_name", length = 128)
    private String flowName;

    /** 流程版本号 */
    @Column(name = "flow_version")
    private Integer flowVersion;

    /** 流程层级 */
    @Column(name = "flow_level", length = 32)
    private String flowLevel;

    /** 用户ID */
    @Column(name = "uid", length = 64)
    private String uid;

    /** 实例状态: INITIALIZED/EXECUTING/WAITING_INPUT/COMPLETED/FAILED/CANCELLED */
    @Column(name = "instance_status", length = 32, nullable = false)
    private String instanceStatus;

    /** 当前节点实例ID */
    @Column(name = "current_node_instance_id", length = 64)
    private String currentNodeInstanceId;

    /** 实例级日志序号 */
    @Column(name = "log_seq_no")
    private Integer logSeqNo;

    /** 开始时间 */
    @Column(name = "start_time")
    private Date startTime;

    /** 结束时间 */
    @Column(name = "end_time")
    private Date endTime;

    /** 结束原因 */
    @Column(name = "end_reason", length = 64)
    private String endReason;

    /** 错误类型 */
    @Column(name = "error_type", length = 64)
    private String errorType;

    /** 结束附加信息 */
    @Column(name = "finish_extra")
    private String finishExtra;

    /** 转人工原因 */
    @Column(name = "transfer_reason", length = 512)
    private String transferReason;

    /** 升级目标 */
    @Column(name = "escalate_target", length = 128)
    private String escalateTarget;

    /** 升级原因 */
    @Column(name = "escalate_reason", length = 512)
    private String escalateReason;

    /** 实例类型: PROD/TEST */
    @Column(name = "instance_type", length = 32, nullable = false)
    private String instanceType;

    /** 创建人 */
    @Column(name = "created_by", length = 150, nullable = false)
    private String createdBy;

    /** 更新人 */
    @Column(name = "updated_by", length = 150, nullable = false)
    private String updatedBy;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
}
