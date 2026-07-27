package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.enums.RuleCategory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Author: SunHao
 * @Description: 逾期信息
 * @Date 2018/9/11
 */
@Data
@Entity
@Table(name = "plc_case_info")
@org.hibernate.annotations.Table(appliesTo = "plc_case_info", comment = "案件表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseInfo implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @Column(name = "case_number", columnDefinition = "varchar(100) COMMENT '客户号'")
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @Column(columnDefinition = "varchar(350) COMMENT '用户id'")
    @ApiModelProperty(notes = "用户id")
    private String uid;

    @ApiModelProperty(notes = "客户总逾期本金(单位:分)")
    @Column(columnDefinition = "decimal(18,6) comment '客户总逾期本金(单位:分)'")
    private BigDecimal totalOverduePrincipal;

    @ApiModelProperty(notes = "客户总欠款本金(单位:分)")
    @Column(columnDefinition = "decimal(18,6) comment '客户总欠款本金(单位:分)'")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty(notes = "客户总逾期本金(单位:分)")
    @Column(columnDefinition = "decimal(18,6) comment '客户总额度(单位:分)'")
    private BigDecimal totalLimit;

    @ApiModelProperty(notes = "客户额度使用率")
    @Column(columnDefinition = "decimal(18,6) comment '客户额度使用率'")
    private BigDecimal limitRate;

    @Column(columnDefinition = "varchar(350) COMMENT '应还到期日期'")
    @ApiModelProperty("应还到期日期")
    private String dueDate;

    @Column(columnDefinition = "datetime COMMENT '最近一次缴款日'")
    @ApiModelProperty("最近一次缴款日")
    private Date lastRepaymentTime;

    @Column(columnDefinition = "datetime COMMENT '最近电话码时间'")
    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTime;

    @Column(columnDefinition = "varchar(64) COMMENT '最近电话码'")
    @ApiModelProperty("最近电话码")
    private String phoneCode;

    @Column(columnDefinition = "varchar(30) COMMENT '当日跟进状态 YES是 NO否'")
    @ApiModelProperty("当日跟进状态 YES是 NO否")
    @Enumerated(EnumType.STRING)
    private FollowupStatus followupStatus;

    @ApiModelProperty(notes = "分配状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20) comment '分配状态'")
    private AllocatedStatus allocatedStatus;

    @Column(columnDefinition = "varchar(100) COMMENT '批次号'")
    @ApiModelProperty("批次号")
    private String batchNumber;

    @Column(name = "total_unpaid_amount", columnDefinition = "decimal(26,10) COMMENT '案件总欠款金额'")
    @ApiModelProperty(notes = "案件总欠款金额")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("历史最高逾期阶段逾期金额")
    @Column(columnDefinition = "decimal(20,5) comment '历史最高逾期阶段逾期金额'")
    private BigDecimal historyMaxOverdueAmount;

    @Column(name = "history_max_overdue_period_days", columnDefinition = "bigint(20) COMMENT '历史最高逾期天数'")
    @ApiModelProperty(notes = "历史最高逾期天数")
    private Long historyMaxOverduePeriodDays;

    @Column(name = "overdue_status", columnDefinition = "varchar(20) COMMENT '逾期状态'")
    @ApiModelProperty(notes = "逾期状态")
    private String overdueStatus;

    @Column(name = "collection_all_count", columnDefinition = "bigint(20) COMMENT '近6个月内入催次数'")
    @ApiModelProperty(notes = "近6个月内入催次数")
    private Long collectionAllCount;

    @Column(name = "collection_m2_count", columnDefinition = "bigint(20) COMMENT '近6个月内M2以上次数'")
    @ApiModelProperty(notes = "近6个月内M2以上次数")
    private Long collectionM2Count;

    @Column(name = "current_schedule_total_amount", columnDefinition = "decimal(26,10) COMMENT '当期应还金额'")
    @ApiModelProperty(notes = "当期应还金额")
    private BigDecimal currentScheduleTotalAmount;

    @ApiModelProperty("逾期天数")
    @Column(columnDefinition = "bigint(20) comment '逾期天数'")
    private Integer overdueDays;

    @Column(name = "customer_name", columnDefinition = "varchar(100) COMMENT '客户姓名'")
    @ApiModelProperty(notes = "客户姓名")
    private String customerName;

    @Column(name = "customer_nation", columnDefinition = "varchar(30) COMMENT '民族'")
    @ApiModelProperty(notes = "民族")
    private String customerNation;

    @Column(name = "education_degree", columnDefinition = "varchar(30) COMMENT '学历'")
    @ApiModelProperty(notes = "学历")
    private String educationDegree;

    @Column(name = "customer_city", columnDefinition = "varchar(50) COMMENT '客户所属城市'")
    @ApiModelProperty(notes = "客户所属城市")
    private String customerCity;

    @ApiModelProperty("证件号码")
    @Column(columnDefinition = "varchar(100) comment '证件号码'")
    private String idCard;

    @ApiModelProperty("委案时间")
    @Column(columnDefinition = "date comment '委案时间'")
    private Date entrustDate;

    @ApiModelProperty("出催时间")
    @Column(columnDefinition = "date comment '出催时间'")
    private Date overDate;

    @ApiModelProperty("催收状态 入催、出催")
    @Column(columnDefinition = "varchar(50) comment '催收状态 入催、出催'")
    private String collectionStatus;

    @ApiModelProperty("当天还款金额")
    @Column(columnDefinition = "decimal(20,6) comment '当天还款金额'")
    private BigDecimal  todayMoney;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(50) comment '规则码'")
    private String  ruleCode;

    @ApiModelProperty("停催状态0正常1停催")
    @Column(columnDefinition = "varchar(30) comment '停催状态0正常1停催'")
    private String  stopCollectionStatus;

    @ApiModelProperty("停催到期日期")
    @Column(columnDefinition = "Date comment '停催到期日期'")
    private Date  stopExpireDate;


    @ExcelAnno(cellName = "停催时间", fieldDataType = ExcelAnno.FieldDataType.DATE, fieldType = ExcelAnno.FieldType.CASE)
    @Column(columnDefinition = "date comment '停催时间'")
    @ApiModelProperty("停催时间")
    private Date stopOverDate;

    @ApiModelProperty("逾期总金额")
    @Column(columnDefinition = "decimal(20,5) comment '逾期总金额'")
    private BigDecimal totalOverdueAmount;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "case_number", foreignKey = @ForeignKey(name = "case_number"),referencedColumnName = "case_number")
    private List<CaseInfoRecord> caseInfoRecords;

    @ApiModelProperty("规则码名称")
    @Column(columnDefinition = "varchar(30) comment '规则码名称'")
    private String ruleName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt = new Date();

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "账户标签")
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinTable(name = "plc_case_tag", joinColumns = @JoinColumn(name = "case_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    @OrderBy("maintain_date desc, id asc")
    private Set<UserTag> userTags;

    @ApiModelProperty(value = "催收方式")
    @Column(columnDefinition = "varchar(25) comment '催收方式'")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty(value = "外包机构ID")
    @Column(columnDefinition = "bigint(20) comment '外包机构ID'")
    private Long outsourceId;

    @ApiModelProperty("外包机构code")
    @Column(columnDefinition = "varchar(128) comment '外包机构code'")
    private String outSourceCode;

    @ApiModelProperty(value = "外包机构名称")
    @Column(columnDefinition = "varchar(200) comment '外包机构名称'")
    private String outsourceName;

    @ApiModelProperty("委外标识 默认0,已委外：1")
    @Column(columnDefinition = "int(2) comment 委外标识 默认0 可见,不可见：1")
    private int outerSign;

    @ApiModelProperty("委外到期时间")
    @Column(columnDefinition = "date comment 委外到期时间")
    private Date entrustEndDate;

    @ApiModelProperty("委外-前手公司ID")
    @Column(columnDefinition = "bigint(20) comment 委外-前手公司ID")
    private Long preOutSourceId;

    @ApiModelProperty("委外-前手公司名称")
    @Column(columnDefinition = "varchar(100) comment 委外-前手公司名称")
    private String preOutSourceName;

    @ApiModelProperty(value = "决策码")
    @Column(columnDefinition = "varchar(50) comment '决策码'")
    private String strategyCode;

    @ApiModelProperty("API标识，例API/HB/MIX")
    @Column(columnDefinition = "varchar(64) comment 'API标识'")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    @Column(columnDefinition = "varchar(500) comment 'API渠道集'")
    private String apiChannelList;

    @ApiModelProperty("新案标识，例新户、老户不重分、老户重分")
    @Column(columnDefinition = "varchar(64) comment '新案标识'")
    private String newFlag;

    @ApiModelProperty("特殊订单类型")
    @Column(columnDefinition = "varchar(50) comment '特殊订单类型'")
    private String orderType;

    @ApiModelProperty("最近登录时间")
    @Column(columnDefinition = "date comment 最近登录时间")
    private Date latelyLoginTime;

    @ApiModelProperty("推荐评分")
    @Column(columnDefinition = "int(2) comment 推荐评分，默认值-1")
    private Integer recommendScore;

    @ApiModelProperty("渠道编码")
    @Column(columnDefinition = "varchar comment 渠道编码")
    private String tenantCode;
}
