package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程版本操作日志表。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_version_log")
public class FlowVersionLog {

    /** 主键ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** 租户编码 */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /** 流程编码 */
    @Column(name = "flow_code", length = 64, nullable = false)
    private String flowCode;

    /** 版本号 */
    @Column(name = "version", nullable = false)
    private Integer version;

    /** 操作: CREATE-新建版本, START_DRY_RUN-开始空跑, END_DRY_RUN-结束空跑, RESTART_DRY_RUN-再次空跑, ROLLBACK-回滚, START_GRAY-开始灰度, ADJUST_GRAY-调整灰度, PUBLISH-发布, AUTO_DEPRECATE-自动废弃, DELETE_VERSION-删除版本 */
    @Column(name = "action", length = 32, nullable = false)
    private String action;

    /** 变更前状态 */
    @Column(name = "from_status", length = 16)
    private String fromStatus;

    /** 变更后状态 */
    @Column(name = "to_status", length = 16)
    private String toStatus;

    /** 操作人 */
    @Column(name = "operator", length = 64, nullable = false)
    private String operator;

    /** 触发方式: MANUAL-手动, AUTO-自动, SYSTEM-系统联动 */
    @Column(name = "trigger_type", length = 16, nullable = false)
    private String triggerType;

    /** 操作备注 */
    @Column(name = "remark", length = 512)
    private String remark;

    /** 创建人 */
    @Column(name = "created_by", length = 150, nullable = false)
    private String createdBy;

    /** 更新人 */
    @Column(name = "updated_by", length = 150, nullable = false)
    private String updatedBy;

    /** 操作时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
}
