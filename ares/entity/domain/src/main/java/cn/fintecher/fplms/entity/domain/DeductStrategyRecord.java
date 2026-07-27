package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 策略扣款记录表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_deduct_strategy_record")
@org.hibernate.annotations.Table(appliesTo = "plc_deduct_strategy_record", comment = "策略扣款记录表")
public class DeductStrategyRecord extends BaseNewEntity {
    private static final long serialVersionUID = 104081877192554114L;
    @Column(columnDefinition = "varchar(350) NOT NULL COMMENT '扣款流水号'")
    private String deductNo;
    @Column(columnDefinition = "varchar(350) NOT NULL COMMENT '客户号'")
    private String caseNumber;
    @Column(columnDefinition = "int(1) NOT NULL COMMENT '扣款类型:1-逾期扣款 2-结清扣款'")
    private Integer deductType;
}
