package cn.fintecher.fplms.entity.domain;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * PlcRuleCodeDistribution
 */
@Data
@Entity
@Table( name ="plc_rule_code_distribution")
@org.hibernate.annotations.Table(appliesTo = "plc_rule_code_distribution",comment = "规则码分案补偿表")
public class PlcRuleCodeDistribution implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 状态:INIT 初始化，DONE 完成
     */
    private String status;
    /**
     * 创建时间
     */
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;
    /**
     * 更新时间
     */
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
    /**
     * 是否兜底：1 兜底，0 不兜底
     */
    private Integer isFallback;
}
