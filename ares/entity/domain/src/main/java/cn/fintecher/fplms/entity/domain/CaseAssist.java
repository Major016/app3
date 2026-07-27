package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import com.querydsl.core.annotations.QueryInit;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author 协催表（外访，电催，法务，诉讼，反欺诈）
 */

@Data
@Entity
@Table(name = "plc_case_assist")
@org.hibernate.annotations.Table(appliesTo = "plc_case_assist",comment = "协催案件表")
public class CaseAssist extends BaseEntity {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("任务ID")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_info_record_id", columnDefinition = "bigint(20) comment '任务Id'")
    @QueryInit({"caseInfo.personal", "caseInfo.carInfo"})
    private CaseInfoRecord caseInfoRecord;

    @ApiModelProperty("协催部门ID")
    @Column(columnDefinition = "bigint(20) COMMENT '协催部门ID'")
    private Long departId;

    @ApiModelProperty("协催区域")
    @Column(columnDefinition = "varchar(200) COMMENT '协催区域'")
    private String areaId;

    @ApiModelProperty("协催地址")
    @Column(columnDefinition = "varchar(200) COMMENT '协催地址'")
    private String addressDetail;

    @ApiModelProperty("协催持案天数")
    @Column(columnDefinition = "int(4) comment '协催持案天数'")
    private Integer holdDays;

    @ApiModelProperty("留案标志")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '留案标志'")
    private CommonFlag leaveCaseFlag = CommonFlag.NO;

    @ApiModelProperty("留案操作日期")
    @Column(columnDefinition = "datetime comment '留案操作日期'")
    private Date leaveDate;

    @ApiModelProperty("留案到期日期")
    @Column(columnDefinition = "datetime comment '留案到期日期'")
    private Date leaveEndDate;

    @ApiModelProperty("打标标记（0-无，1-红色，2-蓝色，3-黄色）")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '打标标记'")
    private CaseMark caseMark;

    @ApiModelProperty("协催公司code码")
    @Column(columnDefinition = "varchar(50) COMMENT '协催公司code码'")
    private String companyCode;

    @ApiModelProperty("协催方式")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '协催方式'")
    private AssistType assistType;

    @ApiModelProperty("协催结束标识（0-手动结束，1-自动结束）")
    @Column(columnDefinition = "varchar(50) COMMENT '协催结束标识'")
    private Integer assistCloseFlag;

    @ApiModelProperty("电催催收员ID")
    @Column(columnDefinition = "bigint(20) COMMENT '电催催收员ID'")
    private Long currentCollectorId;

    @ApiModelProperty(value = "电催催收员姓名")
    @Column(columnDefinition = "varchar(200) COMMENT '电催催收员姓名'")
    private String currentCollectorName;

    @ApiModelProperty("协催员")
    @Column(columnDefinition = "bigint(20) COMMENT '协催员'")
    private Long assistCollector;

    @ApiModelProperty("协催员名称")
    @Column(columnDefinition = "varchar(200) COMMENT '协催员名称'")
    private String assistCollectorName;

    @ApiModelProperty("协催时欠款金额")
    @Column(columnDefinition = "decimal(19,2) comment '协催时欠款金额'")
    private BigDecimal overdueAmount;

    @ApiModelProperty("协催时逾期期数")
    @Column(columnDefinition = "int(4) comment '协催时逾期期数'")
    private Integer overduePeriod;

    @ApiModelProperty("协催时逾期天数")
    @Column(columnDefinition = "int(4) comment '协催时逾期天数'")
    private Integer overdueDays;

    @ApiModelProperty("诉讼编号")
    @Column(columnDefinition = "varchar(50) COMMENT '诉讼编号'")
    private String lawNumber;

    @ApiModelProperty("到达协催池时间")
    @Column(columnDefinition = "datetime comment '到达协催池时间'")
    private Date flowInTime;

    @ApiModelProperty("诉讼跟进类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '诉讼跟进类型'")
    private LawsuitFollowType lawsuitFollowType;

    @ApiModelProperty("诉讼跟进状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '诉讼跟进状态'")
    private LawerStatus lawerStatus;

    @ApiModelProperty(value = "协催部门名称")
    @Column(columnDefinition = "varchar(50) COMMENT '协催部门名称'")
    private String deptName;

    @ApiModelProperty("协催时逾期本金")
    @Column(columnDefinition = "decimal(19,2) comment '协催时逾期本金'")
    private BigDecimal overdueCapital;

    @ApiModelProperty("地址类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '地址类型'")
    private AddressType addressType;

    @ApiModelProperty("协催结束时间")
    @Column(columnDefinition = "datetime comment '协催结束时间'")
    private Date visitEndDate;

    @ApiModelProperty("协催状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '协催状态'")
    private AssistStatus assistStatus;

    @ApiModelProperty("协催跟进时间")
    @Column(columnDefinition = "datetime comment '协催跟进时间'")
    private Date followTime;

    @ApiModelProperty("协催行动代码")
    @Column(columnDefinition = "varchar(50) COMMENT '协催行动代码'")
    @Enumerated(EnumType.STRING)
    private FollowupBack followupBack;

    @ApiModelProperty("欺诈调查结果")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) COMMENT '欺诈调查结果'")
    private SurveyResults surveyResults;

    @ApiModelProperty("协催机构编码")
    @Column(columnDefinition = "varchar(100) comment '协催机构编码'")
    private String assistDeptCode;

    @ApiModelProperty("协催案件分配时间")
    @Column(columnDefinition = "datetime comment '协催案件分配时间'")
    private Date caseDistributeTime;

    @ApiModelProperty("委外诉讼协催批次号")
    @Column(columnDefinition = "varchar(50) comment '委外诉讼协催批次号'")
    private String batchNumber;

}


