package cn.caijiajia.textengine.chat.graph.dao.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * 流程版本采样配置表。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "flow_sampling_config")
public class FlowSamplingConfig {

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

    /** 配置类型:DRY_RUN-空跑,GRAY-灰度 */
    @Column(name = "config_type", length = 16, nullable = false)
    private String configType;

    /** 采样方式:RATIO-按比例,COUNT-按条数 */
    @Column(name = "sampling_type", length = 16, nullable = false)
    private String samplingType;

    /** 采样值:RATIO时为百分比(0-100),COUNT时为每天条数 */
    @Column(name = "sampling_value", nullable = false)
    private Integer samplingValue;

    /** 持续天数(1-7),仅空跑使用 */
    @Column(name = "duration_days")
    private Integer durationDays;

    /** 开始时间 */
    @Column(name = "start_at")
    private Date startAt;

    /** 结束时间 */
    @Column(name = "end_at")
    private Date endAt;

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
