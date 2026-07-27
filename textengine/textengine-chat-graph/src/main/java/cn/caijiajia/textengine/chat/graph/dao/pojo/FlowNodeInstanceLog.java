package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程节点实例日志表。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_node_instance_log")
public class FlowNodeInstanceLog {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** 租户编码 */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /** 流程实例ID */
    @Column(name = "instance_id", length = 64, nullable = false)
    private String instanceId;

    /** 节点实例ID */
    @Column(name = "node_instance_id", length = 64, nullable = false)
    private String nodeInstanceId;

    /** 日志序号 */
    @Column(name = "seq_no")
    private Integer seqNo;

    /** 日志类型 */
    @Column(name = "log_type", length = 32, nullable = false)
    private String logType;

    /** 事件时间 */
    @Column(name = "event_time")
    private Date eventTime;

    /** 日志标题 */
    @Column(name = "title", length = 256)
    private String title;

    /** 持续时间（毫秒） */
    @Column(name = "duration_ms")
    private Integer durationMs;

    /** 日志详情 */
    @Column(name = "log_detail")
    private String logDetail;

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
