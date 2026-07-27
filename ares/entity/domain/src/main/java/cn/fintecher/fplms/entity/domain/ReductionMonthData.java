package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.math.BigDecimal;

/**
 * 减免月度数据表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_reduction_month_data")
@org.hibernate.annotations.Table(appliesTo = "plc_reduction_month_data", comment = "减免月度数据表")
public class ReductionMonthData extends BaseNewEntity {
    private static final long serialVersionUID = 104081877192554114L;
    @Column(columnDefinition = "varchar(6) NOT NULL COMMENT '月度Key'")
    private String monthKey;
    @Column(columnDefinition = "varchar(128) NOT NULL COMMENT '规则码'")
    private String ruleCode;
    @Column(columnDefinition = "varchar(128) NOT NULL COMMENT '队列名'")
    private String queueName;
    @Column(columnDefinition = "int NOT NULL COMMENT '息费额度人头'")
    private Integer canAdjustNum;
    @Column(columnDefinition = "decimal(18,6) NOT NULL COMMENT '息费额度金额(单位：元)'")
    private BigDecimal canAdjustAmount;
}
