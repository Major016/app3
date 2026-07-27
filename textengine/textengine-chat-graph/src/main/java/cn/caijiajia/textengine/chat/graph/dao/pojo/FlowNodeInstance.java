package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程节点实例表。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_node_instance")
public class FlowNodeInstance {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** 租户编码 */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /** 节点实例ID */
    @Column(name = "node_instance_id", length = 64, nullable = false)
    private String nodeInstanceId;

    /** 流程实例ID */
    @Column(name = "instance_id", length = 64, nullable = false)
    private String instanceId;

    /** 节点执行序号 */
    @Column(name = "seq_no")
    private Integer seqNo;

    /** 流程编码 */
    @Column(name = "flow_code", length = 64, nullable = false)
    private String flowCode;

    /** 节点编码 */
    @Column(name = "node_code", length = 64, nullable = false)
    private String nodeCode;

    /** 节点名称 */
    @Column(name = "node_name", length = 128)
    private String nodeName;

    /** 节点类型 */
    @Column(name = "node_type", length = 32, nullable = false)
    private String nodeType;

    /** 节点状态: EXECUTING/WAITING_INPUT/COMPLETED/FAILED/SKIPPED */
    @Column(name = "node_status", length = 32, nullable = false)
    private String nodeStatus;

    /** 进入时间 */
    @Column(name = "enter_time")
    private Date enterTime;

    /** 退出时间 */
    @Column(name = "exit_time")
    private Date exitTime;

    /** 耗时（毫秒） */
    @Column(name = "time_cost_ms")
    private Integer timeCostMs;

    /** 多轮各轮耗时JSON */
    @Column(name = "turn_time_costs")
    private String turnTimeCosts;

    /** 停留次数（多轮） */
    @Column(name = "stay_count")
    private Integer stayCount;

    /** 最大停留次数 */
    @Column(name = "max_stay_count")
    private Integer maxStayCount;

    /** 回复模式 */
    @Column(name = "reply_mode", length = 32)
    private String replyMode;

    /** 收集到的参数JSON */
    @Column(name = "collected_params")
    private String collectedParams;

    /** 选择的出边目标 */
    @Column(name = "edge_taken_to", length = 64)
    private String edgeTakenTo;

    /** 错误类型 */
    @Column(name = "error_type", length = 64)
    private String errorType;

    /** 错误详情 */
    @Column(name = "error_detail")
    private String errorDetail;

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
