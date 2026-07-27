package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程执行栈帧表。
 * <p>
 * 每个 scope（主流程或子流程层）对应一条记录，存储当前执行位置和变量上下文。
 * 主流程 stack_order=0，子流程递增。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_execution_frame")
public class FlowExecutionFrame {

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

    /** scope路径：主流程=flow_code，子流程=main.sub1.sub2 */
    @Column(name = "scope_path", length = 256, nullable = false)
    private String scopePath;

    /** 栈序号：主流程=0，子流程递增 */
    @Column(name = "stack_order", nullable = false)
    private Integer stackOrder;

    /** 当前frame的流程编码 */
    @Column(name = "flow_code", length = 64, nullable = false)
    private String flowCode;

    /** 当前执行到的节点实例ID */
    @Column(name = "node_instance_id", length = 64)
    private String nodeInstanceId;

    /** 当前执行到的节点编码 */
    @Column(name = "node_code", length = 64)
    private String nodeCode;

    /** 调用方的SUB_FLOW节点实例ID（主流程为null） */
    @Column(name = "parent_node_instance_id", length = 64)
    private String parentNodeInstanceId;

    /** vendorParam JSON（每层都存一份，便于读取） */
    @Column(name = "vendor_params")
    private String vendorParams;

    /** slot变量 JSON */
    @Column(name = "slot_variables")
    private String slotVariables;

    /** svc变量 JSON */
    @Column(name = "svc_variables")
    private String svcVariables;

    /** 帧状态：ACTIVE-活跃，COMPLETED-已完成 */
    @Column(name = "frame_status", length = 16, nullable = false)
    private String frameStatus;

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
