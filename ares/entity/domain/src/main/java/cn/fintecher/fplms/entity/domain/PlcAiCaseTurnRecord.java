package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_ai_case_turn_record")
@org.hibernate.annotations.Table(appliesTo = "plc_ai_case_turn_record", comment = "AI案件流转记录表")
public class PlcAiCaseTurnRecord implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty(notes = "案件流转动作")
    @Enumerated(EnumType.STRING)
    private TurnType turnType;

    @ApiModelProperty("规则码Code")
    private String ruleCode;

    @ApiModelProperty("案件属性")
    @Enumerated(EnumType.STRING)
    private TurnProperty turnProperty;

    @ApiModelProperty(value = "当前分配部门id")
    private Long deptId;

    @ApiModelProperty(value = "当前分配部门名称")
    private String deptName;

    @ApiModelProperty("当前催收员姓名")
    private String currentCollectorName;

    @ApiModelProperty("当前催收员Id")
    private Long currentCollectorId;

    @ApiModelProperty(notes = "案件流转时间")
    private Date caseTurnTime;

    @ApiModelProperty(notes = "留案到期日")
    private Date leaveDueDate;

    @ApiModelProperty(notes = "流转类型")
    @Enumerated(EnumType.STRING)
    private TurnGoal turnGoal;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'" , updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("案件转入时间")
    private Date caseTurnInTime;

}
