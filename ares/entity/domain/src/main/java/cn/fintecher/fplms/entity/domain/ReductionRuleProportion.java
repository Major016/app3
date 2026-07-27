package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseNewEntity;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * 减免比例规则表
 *
 * @author shijianpeng
 */
@Data
@Entity
@Table(name = "plc_reduction_rule_proportion")
@org.hibernate.annotations.Table(appliesTo = "plc_reduction_rule_proportion", comment = "减免规则表")
public class ReductionRuleProportion extends BaseNewEntity {
    private static final long serialVersionUID = -8351980668901364503L;
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '减免规则Code'")
    private String reductionRuleCode;
    @Column(columnDefinition = "varchar(50) NOT NULL COMMENT '客户评级'")
    private String customerLevel;
    @Column(columnDefinition = "int(1) NOT NULL COMMENT '减免计划：1-逾期计划；2-逾期及最近一期M0；3-全部计划'")
    private Integer planType;
    @Column(columnDefinition = "int(1) NOT NULL COMMENT '息费类型：1-逾期息费；2-当期息费；3-未出账息费；4-近六个月历史贡献'")
    private Integer interestExpenseType;
    @Column(columnDefinition = "decimal(18,6) NOT NULL COMMENT '减免比例，精确到小数点后2位'")
    private BigDecimal reductionProportion;
}
