package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 流转记录
 * @Author: xixi.wang
 */
@Data
@Entity
@Table(name = "plc_turn_record")
@org.hibernate.annotations.Table(appliesTo = "plc_turn_record",comment = "流转记录表")
public class TurnRecord  implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @Column(name = "id", columnDefinition = "bigint(20) comment '记录id'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("案件类型")
    @Column(name = "case_type", columnDefinition = "varchar(20) comment '案件类型'")
    private CaseType caseType;

    @ApiModelProperty("触发动作")
    @Column(name = "trigger_action", columnDefinition = "varchar(30) comment '触发动作'")
    private TriggerAction triggerAction;

    @ApiModelProperty("案件id")
    @ManyToOne
    @JoinColumn(name = "case_id", columnDefinition = "bigint(20) comment '案件id'")
    private CaseInfo caseInfo;

    @ApiModelProperty("案件编号")
    @Column(name = "case_number", columnDefinition = "varchar(100) comment '案件编号'")
    private String caseNumber;

    @ApiModelProperty(notes = "案件流转时间")
    @Column(name = "case_turn_time", columnDefinition = "datetime comment '案件流转时间'")
    private Date caseTurnTime;

    @ApiModelProperty(value = "逾期期数")
    @Column(name = "overdue_period", columnDefinition = "varchar(5) comment '逾期期数'")
    private String overduePeriod;

    @ApiModelProperty("逾期天数")
    @Column(name = "overdue_days", columnDefinition = "int(4) comment '逾期天数'")
    private Integer overdueDays;

    @ApiModelProperty("催收员或受托方名称")
    @Column(name = "name", columnDefinition = "varchar(225) comment '催收员或受托方名称'")
    private String name;

    @ApiModelProperty("操作人姓名")
    @Column(name = "operator_real_name", columnDefinition = "varchar(225) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("操作说明")
    @Column(name = "operation_instruction", columnDefinition = "varchar(225) comment '操作说明'")
    private String operationInstruction;

    @ApiModelProperty("属性")
    @Column(name = "property", columnDefinition = "varchar(50) comment '属性'")
    private String property;

    @ApiModelProperty("案件留存到期日")
    @Column(name = "case_expire_date", columnDefinition = "datetime comment '案件留存到期日'")
    private Date caseExpireDate;

    @ApiModelProperty("操作时间")
    @Column(name = "operator_date", columnDefinition = "datetime comment '操作时间'")
    private Date operatorDate;

    @ApiModelProperty("规则码")
    @Column(name = "rule_code", columnDefinition = "varchar(50) comment '规则码'")
    private String ruleCode;

    @ApiModelProperty("机构编码")
    @Column(name = "dept_code", columnDefinition = "varchar(100) comment '机构编码'")
    private String deptCode;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
