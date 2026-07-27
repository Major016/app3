package cn.fintecher.fplms.entity.report;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_case_detail_report")
@org.hibernate.annotations.Table(appliesTo = "plc_case_detail_report",comment = "案件明细报表")
public class CaseDetailReport {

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

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(40) comment '客户号'")
    private String personalNo;

    @ApiModelProperty("实体ID(实体标识号)")
    @Column(columnDefinition = "varchar(300) comment '实体ID(实体标识号)'")
    private String entityId;

    @Column(columnDefinition = "varchar(100) COMMENT '账户号'")
    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty("产品编号")
    @Column(columnDefinition = "varchar(40) comment '产品编号'")
    private String productNo;

    @ApiModelProperty("个人姓名或企业名称")
    @Column(columnDefinition = "varchar(100) comment '个人姓名或企业名称'")
    private String personalName;

    @Column(columnDefinition = "varchar(10) comment '性别'")
    @ApiModelProperty(value = "性别")
    @Enumerated(EnumType.STRING)
    private Sex sex;

    @ApiModelProperty(value = "年龄")
    @Column(columnDefinition = "int(4) comment '往来月数'")
    private Integer age;

    @Column(columnDefinition = "varchar(20) comment '证件类型'")
    @ApiModelProperty(value = "证件类型")
    @Enumerated(EnumType.STRING)
    private PersonalIdType idType;

    @ApiModelProperty("证件号码")
    @Column(columnDefinition = "varchar(100) comment '证件号码'")
    private String idCard;

    @Column(columnDefinition = "varchar(40) comment '学历'")
    @ApiModelProperty(value = "学历")
    @Enumerated(EnumType.STRING)
    private Education education;

    @Column(columnDefinition = "varchar(50) comment '婚姻状况'")
    @ApiModelProperty(value = "婚姻状况")
    @Enumerated(EnumType.STRING)
    private Marital marital;

    @Column(columnDefinition = "varchar(32) COMMENT '省份'")
    @ApiModelProperty(value = "省份")
    private String province;

    @Column(columnDefinition = "varchar(32) COMMENT '城市'")
    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "本次AT")
    @Column(name = "current_at", columnDefinition = "varchar(1000) comment '本次AT'")
    private String currentAt;

    @ApiModelProperty(value = "本次CT")
    @Column(name = "current_ct", columnDefinition = "varchar(1000) comment '本次CT'")
    private String currentCt;

    @ApiModelProperty("应还款日")
    @Column(columnDefinition = "date comment '应还款日'")
    private Date payDate;

    @ApiModelProperty("逾期天数")
    @Column(columnDefinition = "int(4) comment '逾期天数'")
    private Integer overdueDays;

    @Column(columnDefinition = "int(4) comment '逾期期数'")
    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("实体下最高逾期阶段")
    @Column(columnDefinition = "int(10) comment '实体下最高逾期阶段'")
    private Integer entityMaxOverduePeriod;

    @ApiModelProperty("逾期金额")
    @Column(columnDefinition = "decimal(20,5) comment '逾期金额'")
    private BigDecimal overdueAmount;

    @ApiModelProperty("贷款余额")
    @Column(columnDefinition = "decimal(20,5) comment '贷款余额'")
    private BigDecimal caseMoney;

    @ApiModelProperty("逾期本金")
    @Column(columnDefinition = "decimal(20,5) comment '逾期本金'")
    private BigDecimal overdueCapital;

    @ApiModelProperty("逾期利息")
    @Column(columnDefinition = "decimal(20,5) comment '逾期利息'")
    private BigDecimal overdueInterest;

    @ApiModelProperty("逾期罚息")
    @Column(columnDefinition = "decimal(20,5) comment '逾期罚息'")
    private BigDecimal overdueFine;

    @ApiModelProperty("逾期复利")
    @Column(columnDefinition = "decimal(20,5) comment '逾期复利'")
    private BigDecimal overdueCompound;

    @ApiModelProperty("本金余额")
    @Column(columnDefinition = "decimal(20,5) comment '本金余额'")
    private BigDecimal capitalBalance;

    @ApiModelProperty("利息余额")
    @Column(columnDefinition = "decimal(20,5) comment '利息余额'")
    private BigDecimal interestBalance;

    @ApiModelProperty("入催原因码")
    @Column(columnDefinition = "varchar(20) COMMENT '入催原因码'")
    @Enumerated(EnumType.STRING)
    private ReasonCode reasonCode;

    @ApiModelProperty("客群代码")
    @Column(columnDefinition = "varchar(200) comment '客群代码'")
    private String customersCode;

    @ApiModelProperty("队列代码")
    @Column(columnDefinition = "varchar(128) comment '队列代码'")
    private String queueCode;

    @ApiModelProperty("机构代号")
    @Column(columnDefinition = "varchar(100) comment '机构代号'")
    private String deptNo;

    @ApiModelProperty("催收员代号（经办代号）")
    @Column(columnDefinition = "varchar(50) comment '经办代号'")
    private String currentCollectorCode;

    @ApiModelProperty("代理经办号")
    @Column(columnDefinition = "varchar(50) comment '代理经办号'")
    private String currentAgentCode;

    @ApiModelProperty(value = "留案到期日期（指定锁定时间）")
    @Column(columnDefinition = "datetime comment '（指定锁定时间）'")
    private Date leaveDueDate;

    @ApiModelProperty(value = "锁定时间")
    @Column(columnDefinition = "datetime comment '锁定时间'")
    private Date lockTime;

    @ApiModelProperty(value = "重组标识")
    @Column(columnDefinition = "varchar(64) comment '重组标识'")
    @Enumerated(EnumType.STRING)
    private RecombinationState recombinationState;

    @ApiModelProperty(value = "创建时间")
    @Column(name = "time_created", columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(name = "time_modified", columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;


}
