package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程引用关系表，记录流程版本对API服务和子流程的引用关系。
 * <p>
 * 用于：
 * <ul>
 *   <li>API服务页 - 查询关联流程</li>
 *   <li>子流程 - 查询被哪些主流程引用</li>
 *   <li>流程版本 - 查询引用了哪些API/子流程</li>
 * </ul>
 * </p>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_reference")
public class FlowReference {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 租户编码
     */
    @Column(name = "tenant_code", length = 64, nullable = false)
    private String tenantCode;

    /**
     * 引用类型：API-API服务引用，SUB_FLOW-子流程引用
     */
    @Column(name = "ref_type", length = 16, nullable = false)
    private String refType;

    /**
     * 被引用对象编码：API服务编码或子流程编码
     */
    @Column(name = "target_code", length = 64, nullable = false)
    private String targetCode;

    /**
     * 引用方流程编码
     */
    @Column(name = "source_code", length = 64, nullable = false)
    private String sourceCode;

    /**
     * 引用方版本号
     */
    @Column(name = "source_version", nullable = false)
    private Integer sourceVersion;

    /**
     * 引用发生的节点编码
     */
    @Column(name = "node_code", length = 64, nullable = false)
    private String nodeCode;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 150, nullable = false)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 150, nullable = false)
    private String updatedBy;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
}
