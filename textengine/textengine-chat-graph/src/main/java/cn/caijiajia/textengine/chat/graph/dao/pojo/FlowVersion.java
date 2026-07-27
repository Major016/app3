package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程版本表。
 *
 * @author AI
 * @date 2026-05-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_version")
public class FlowVersion {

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

    /** 版本状态: DRAFT/PUBLISHED/DEPRECATED */
    @Column(name = "status", length = 32, nullable = false)
    private String status;

    /** 配置内容（画布JSON） */
    @Column(name = "config_content", nullable = false)
    private String configContent;

    /** 解析后的流程定义JSON，由画布JSON转换生成 */
    @Column(name = "definition_content")
    private String definitionContent;

    /** 画布布局信息 */
    @Column(name = "canvas_layout")
    private String canvasLayout;

    /** 备注 */
    @Column(name = "remark", length = 512)
    private String remark;

    /** 发布时间 */
    @Column(name = "published_at")
    private Date publishedAt;

    /** 废弃时间 */
    @Column(name = "deprecated_at")
    private Date deprecatedAt;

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
