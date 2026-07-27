package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程版本统计表，存储流程各维度的统计信息。
 * <p>
 * 统计类型包括：结构统计、会话变量、API数据、变量引用关系。
 * </p>
 *
 * @author wuyongle
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_statistic")
public class FlowStatistic {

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
     * 流程编码
     */
    @Column(name = "flow_code", length = 64, nullable = false)
    private String flowCode;

    /**
     * 版本号
     */
    @Column(name = "version", nullable = false)
    private Integer version;

    /**
     * 统计类型：STRUCTURE-结构统计，SLOT_VAR-会话变量，API_DATA-API数据，VAR_REF-变量引用关系
     */
    @Column(name = "stat_type", length = 32, nullable = false)
    private String statType;

    /**
     * 统计数据，JSON格式
     */
    @Column(name = "stat_data", nullable = false)
    private String statData;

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
