package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_case_flow_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_flow_record",comment = "案件流转记录表")
public class CaseFlowRecord {
    //案件号	类型	动作	当前规则码	机构	属性	催收员	留存到期日	操作时间	操作人
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_number",columnDefinition = "varchar(100) COMMENT '账户号'")
    @ApiModelProperty(notes = "案件号")
    private String caseNumber;

    @Column(columnDefinition = "varchar(20) comment '类型'")
    @ApiModelProperty(value = "类型")
    private String type;

    @Column(columnDefinition = "varchar(100) comment '动作'")
    @ApiModelProperty(value = "动作")
    private String action;

    @ApiModelProperty("当前规则码")
    @Column(columnDefinition = "varchar(50) comment '当前规则码'")
    private String ruleCode;

    @ApiModelProperty("机构")
    @Column(columnDefinition = "varchar(20) comment '机构'")
    private String agency;

    @Column(columnDefinition = "varchar(100) comment '属性'")
    @ApiModelProperty(value = "属性")
    private String property;

    @Column(columnDefinition = "varchar(30) COMMENT '催收员'")
    @ApiModelProperty(value = "催收员")
    private String  handleNo;

    @Column(columnDefinition = "datetime COMMENT '留存到期日'")
    @ApiModelProperty(value = "留存到期日")
    private Date  dueDate;

    @ApiModelProperty("操作时间")
    @Column(columnDefinition = "datetime comment '操作时间'")
    private Date createdAt;

    @ApiModelProperty("操作人")
    @Column(columnDefinition = "varchar(64) comment '操作人'")
    private String createName;

}
