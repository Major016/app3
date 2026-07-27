package cn.fintecher.fplms.entity.middletable;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@org.hibernate.annotations.Table(appliesTo = "mt_model_decision_result", comment = "模型分案结果中间表")
public class MtModelDecisionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @ApiModelProperty("主键")
    private long id;

    @ApiModelProperty("案件号")
    @Column(name = "case_number")
    private String caseNumber;

    @ApiModelProperty("催收员id")
    @Column(name = "collector_id")
    private Long collectorId;

    @ApiModelProperty("规则码")
    @Column(name = "rule_code")
    private String ruleCode;

    @ApiModelProperty("分案金额(单位:分)")
    @Column(name = "amount")
    private BigDecimal amount;

    @ApiModelProperty("批次号")
    @Column(name = "batch_no")
    private String batchNo;

    @ApiModelProperty("id")
    @Column(name = "ds")
    private String ds;

    @ApiModelProperty("创建时间")
    @Column(name = "created_at")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(name = "updated_at")
    private Date updatedAt;


}
