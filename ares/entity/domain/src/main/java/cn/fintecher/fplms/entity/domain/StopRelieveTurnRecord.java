package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.common.enums.TurnType;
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
@Table(name = "plc_case_stop_relieve_turn_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_stop_relieve_turn_record",comment = "停催解除流转记录表")
public class StopRelieveTurnRecord implements Serializable {

    private static final long serialVersionUID = -1L;

    @Id
    @Column(name = "id", columnDefinition = "bigint(20) comment '记录id'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("案件编号")
    @Column(name = "case_number", columnDefinition = "varchar(100) comment '案件编号'")
    private String caseNumber;

    @ApiModelProperty("解禁时决策码")
    @Column(columnDefinition = "varchar(50) comment '解禁时决策码'")
    private String strategyCode;

    @ApiModelProperty("解禁时规则码")
    @Column(columnDefinition = "varchar(64) comment '解禁时规则码'")
    private String ruleCode;

    @ApiModelProperty(value = "解禁方式")
    @Column(columnDefinition = "varchar(50) comment '解禁方式'")
    private String turnType;

    @ApiModelProperty(notes = "解禁时间")
    @Column(columnDefinition = "datetime comment '解禁时间'")
    private Date turnTime;

    @ApiModelProperty("备注")
    @Column(columnDefinition = "varchar(350) comment '备注'")
    private String remark;

    @ApiModelProperty("操作人姓名")
    @Column(name = "operator_real_name", columnDefinition = "varchar(225) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}
