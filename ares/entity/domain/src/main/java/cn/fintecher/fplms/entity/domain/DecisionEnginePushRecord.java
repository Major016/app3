package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.RecombinationState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table( name ="plc_decision_engine_push_record")
@org.hibernate.annotations.Table(appliesTo = "plc_decision_engine_push_record",comment = "策略引擎推送记录表")
public class DecisionEnginePushRecord {

    @Id
    @ApiModelProperty(value = "主键ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(value = "日期")
    @Column(name = "date", columnDefinition = "date comment '日期'")
    private Date date;

    @ApiModelProperty(value = "委案批次号")
    @Column(name = "batch_number", columnDefinition = "varchar(100) comment '委案批次号'")
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @Column(name = "month", columnDefinition = "varchar(20) comment '委案月'")
    private String month;

    @ApiModelProperty(value = "客户号")
    @Column(name = "personal_no", columnDefinition = "varchar(100) comment '客户号'")
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @Column(name = "entity_no", columnDefinition = "varchar(100) comment '实体号'")
    private String entityNo;

    @ApiModelProperty(value = "账户号")
    @Column(name = "case_number", columnDefinition = "varchar(100) comment '账户号'")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    @Column(name = "personal_name", columnDefinition = "varchar(100) comment '客户姓名'")
    private String personalName;

    @ApiModelProperty(value = "证件类型")
    @Column(name = "id_type", columnDefinition = "varchar(20) comment '证件类型'")
    @Enumerated(EnumType.STRING)
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    @Column(name = "id_card", columnDefinition = "varchar(50) comment '证件号码'")
    private String idCard;

    @ApiModelProperty("队列代码")
    @Column(columnDefinition = "varchar(128) comment '队列代码'")
    private String queueCode;

    @ApiModelProperty("客户标签")
    @Column(columnDefinition = "varchar(255) comment '账户编号'")
    private String userTags;

    @ApiModelProperty("账户标签")
    @Column(columnDefinition = "varchar(255) comment '账户标签'")
    private String caseTags;

    @Column(columnDefinition = "int(4) comment '逾期期数'")
    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "重组标识")
    @Column(columnDefinition = "varchar(64) comment '重组标识'")
    @Enumerated(EnumType.STRING)
    private RecombinationState recombinationState;

    @ApiModelProperty("重组结果")
    @Column(columnDefinition = "varchar(30) comment '重组结果'")
    private String recombineResult;

    @ApiModelProperty("重组原因")
    @Column(columnDefinition = "varchar(100) comment '重组原因'")
    private String recombineReason;

    @ApiModelProperty("推送异常原因")
    @Column(columnDefinition = "varchar(255) comment '推送异常原因'")
    private String pushErrorReason;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "time_created", columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "time_modified", columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @ApiModelProperty("入催原因码")
    @Column(columnDefinition = "varchar(20) COMMENT '入催原因码'")
    @Enumerated(EnumType.STRING)
    private ReasonCode reasonCode;

}
