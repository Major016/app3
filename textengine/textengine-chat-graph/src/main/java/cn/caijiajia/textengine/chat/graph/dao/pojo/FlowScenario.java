package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程测试场景表。
 * <p>
 * 每个场景一行记录，scenario_yaml 字段存储该场景的完整 YAML 内容。
 * 场景归属于流程，所有版本共享同一套场景配置。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_scenario")
public class FlowScenario {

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

    /** 场景编码（唯一标识，统一前缀 + 自增序号，如 scenario_1） */
    @Column(name = "scenario_code", length = 64, nullable = false)
    private String scenarioCode;

    /** 场景名称（同一流程内唯一） */
    @Column(name = "scenario_name", length = 128, nullable = false)
    private String scenarioName;

    /** 该场景的完整YAML内容 */
    @Column(name = "scenario_yaml", nullable = false)
    private String scenarioYaml;

    /** 是否默认场景: 0-否, 1-是 */
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault;

    /** 排序序号，值越小越靠前 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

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
