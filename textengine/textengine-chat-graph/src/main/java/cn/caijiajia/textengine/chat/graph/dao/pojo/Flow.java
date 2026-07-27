package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程定义表。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow")
public class Flow {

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

    /** 流程名称 */
    @Column(name = "flow_name", length = 128, nullable = false)
    private String flowName;

    /** 流程描述 */
    @Column(name = "description", length = 512)
    private String description;

    /** 流程类型 */
    @Column(name = "flow_type", length = 32, nullable = false)
    private String flowType;

    /** 流程层级 */
    @Column(name = "flow_level", length = 32)
    private String flowLevel;

    /** 业务域 */
    @Column(name = "biz_domain", length = 64)
    private String bizDomain;

    /** 启用状态: INITIALIZED/ENABLED/DISABLED */
    @Column(name = "enable_status", length = 32, nullable = false)
    private String enableStatus;

    /** 当前生效版本号 */
    @Column(name = "effective_version")
    private Integer effectiveVersion;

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
