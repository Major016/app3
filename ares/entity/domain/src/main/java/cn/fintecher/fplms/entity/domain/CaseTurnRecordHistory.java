package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-18 13:52
 * @Description: 案件流转实体
 */
@Data
@Entity
@Table(name = "plc_case_turn_record_history")
@org.hibernate.annotations.Table(appliesTo = "plc_case_turn_record_history", comment = "流转记录历史表")
public class CaseTurnRecordHistory implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "账户号")
    @Column(columnDefinition = "varchar(50) comment '申请号'")
    private String caseNumber;

    @ApiModelProperty(notes = "案件流转动作")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '分案类型: MANUAL表示手动；AUTOMATIC表示自动；''")
    private TurnType turnType;

    @ApiModelProperty("规则码Code")
    private String ruleCode;

    @ApiModelProperty("案件属性")
    @Column(columnDefinition = "varchar(50) comment '案件属性： MAJOR主催；ASSIST 协催；'")
    @Enumerated(EnumType.STRING)
    private TurnProperty turnProperty;

    @ApiModelProperty(value = "当前分配部门id")
    @Column(columnDefinition = "bigint(20) comment '当前分配部门id'")
    private Long deptId;

    @ApiModelProperty(value = "当前分配部门名称")
    @Column(columnDefinition = "varchar(100) comment '当前分配部门名称'")
    private String deptName;

    @ApiModelProperty("当前催收员姓名")
    @Column(columnDefinition = "varchar(100) comment '催收员姓名'")
    private String currentCollectorName;

    @ApiModelProperty("当前催收员Id")
    @Column(columnDefinition = "bigint(20) comment '案件ID'")
    private Long currentCollectorId;

    @ApiModelProperty(notes = "案件流转时间")
    @Column(columnDefinition = "datetime comment '案件流转时间'")
    private Date caseTurnTime;

    @ApiModelProperty(notes = "留案到期日")
    @Column(columnDefinition = "datetime comment '留案到期日'")
    private Date leaveDueDate;

    @ApiModelProperty(notes = "流转类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '流转类型'")
    private TurnGoal turnGoal;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(364) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("案件转入时间")
    @Column(columnDefinition = "date comment '案件转入时间'")
    private Date caseTurnInTime;

}