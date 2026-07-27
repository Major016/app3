package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * @program: fplms-server
 * @description: 协催公共查询类
 * @author: fan.cheng
 * @create: 2020/1/9 10:56
 */
@Data
public class BaseCommonCaseAssistRequest extends BaseCommonSearchRequest {
    public static final int INT = 37;
    @ApiModelProperty(value = "caseId")
    private Long caseId;

    @ApiModelProperty(value = "申请号")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "顾客类型")
    private CustomerCategory customerCategory;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "欠款金额/最大")
    private BigDecimal overdueAmountMax;

    @ApiModelProperty(value = "欠款金额/最小")
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "案件流入时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date followInTimeMax;

    @ApiModelProperty(value = "案件流入时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date followInTimeMin;

    @ApiModelProperty(value = "地区ID")
    private String areaId;

    @ApiModelProperty("协催部门ID")
    private Long departId;

    @ApiModelProperty("诉讼编号")
    private String lawNumber;

    @ApiModelProperty("协催员名称")
    private String assistCollectorName;

    @ApiModelProperty("协催结束时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date visitEndDateMax;

    @ApiModelProperty("协催结束时间/最小")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date visitEndDateMin;

    @ApiModelProperty("案件分配时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date caseDistributeTimeMax;

    @ApiModelProperty("案件分配时间/最小")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date caseDistributeTimeMin;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date followTimeMax;

    @ApiModelProperty("跟进时间/最大")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date followTimeMin;

    @ApiModelProperty("行动代码")
    private FollowupBack followupBack;

    @ApiModelProperty("协催状态")
    private AssistStatus assistStatus;

    @ApiModelProperty("打标标记（0-无，1-红色，2-蓝色，3-黄色）")
    private CaseMark caseMark;

    @ApiModelProperty("详细地址")
    private String addressDetail;

    @ApiModelProperty("诉讼状态")
    private LawerStatus lawerStatus;


    @ApiModelProperty("组织机构Id(协催)")
    private Long deptId;

    @ApiModelProperty("组织机构名称(协催)")
    private String deptName;


    @ApiModelProperty("创建时间开始")
    private Date createTimeStart;

    @ApiModelProperty("创建时间结束")
    private Date createTimeEnd;


    private String[] labelName;

    @ApiModelProperty(value = "案件金额小")
    private BigDecimal caseMoneyMin;
    @ApiModelProperty(value = "案件金额大")
    private BigDecimal caseMoneyMax;


    @ApiModelProperty(value = "欠款金额起")
    private BigDecimal overdueAmountStart;

    @ApiModelProperty(value = "欠款金额止")
    private BigDecimal overdueAmountEnd;


    @ApiModelProperty("逾期天数起")
    private Integer overdueDaysStart;

    @ApiModelProperty("逾期天数止")
    private Integer overdueDaysEnd;


    @ApiModelProperty(value = "协催方式")
    private AssistType assistType;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty("委托方id")
    private Long principalId;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMin;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMax;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty("组织机构Id(主催)")
    private Long mainDeptId;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "贷款金额")
    private BigDecimal loanAmountMin;

    @ApiModelProperty(value = "贷款金额")
    private BigDecimal loanAmountMax;

    @ApiModelProperty("贷款期数")
    private Integer loanPeriodMin;

    @ApiModelProperty("贷款期数")
    private Integer loanPeriodMax;

    @ApiModelProperty(value = "业务承接地")
    private String businessAddress;

    @ApiModelProperty(value = "上牌地")
    private String boardAddress;

    @ApiModelProperty(value = "车牌号")
    private String plateNum;

    @ApiModelProperty(notes = "协催来源")
    private DepartmentType collectionType;

    @ApiModelProperty(value = "协催审批时间")
    private Date flowInTimeMin;

    @ApiModelProperty(value = "协催审批时间")
    private Date flowInTimeMax;

    @ApiModelProperty(value = "个人催收剩余天数")
    private Integer personalCollectionRemainingDaysMin;

    @ApiModelProperty(value = "个人催收剩余天数")
    private Integer personalCollectionRemainingDaysMax;

    @ApiModelProperty(value = "主催机构名称")
    private String mainDeptName;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseAssist caseAssist = QCaseAssist.caseAssist;
        if (Objects.nonNull(deptId)) {
            booleanBuilder.and(caseAssist.departId.eq(deptId));
        }
        if (StringUtils.isNotBlank(personalName)) {
        }
        if (StringUtils.isNotBlank(addressDetail)) {
            booleanBuilder.and(caseAssist.addressDetail.like(StringUtils.trim(addressDetail).concat("%")));
        }
        if (Objects.nonNull(assistStatus)) {
            booleanBuilder.and(caseAssist.assistStatus.eq(assistStatus));
        }
        if (Objects.nonNull(lawNumber)) {
            booleanBuilder.and(caseAssist.lawNumber.eq(lawNumber));
        }
        if (Objects.nonNull(followupBack)) {
            booleanBuilder.and(caseAssist.followupBack.eq(followupBack));
        }
        if (StringUtils.isNotBlank(caseNumber)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.caseInfo.caseNumber.like(StringUtils.trim(this.caseNumber).concat("%")));
        }
        if (Objects.nonNull(departId)) {
            booleanBuilder.and(caseAssist.departId.eq(departId));
        }
        if (Objects.nonNull(caseId)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.caseInfo.id.eq(caseId));
        }
        if (Objects.nonNull(areaId)) {
        }
        if (Objects.nonNull(caseMark)) {
            booleanBuilder.and(caseAssist.caseMark.eq(caseMark));
        }
        if (StringUtils.isNotBlank(mobileNo)) {
        }
        if (StringUtils.isNotBlank(idCard)) {
        }
        if (Objects.nonNull(assistCollectorName)) {
            booleanBuilder.and(caseAssist.assistCollectorName.eq(assistCollectorName));
        }
        if (StringUtils.isNotBlank(productCategory)) {
        }
        if (StringUtils.isNotBlank(productName)) {
        }
        if (Objects.nonNull(overdueAmountMin)) {
            booleanBuilder.and(caseAssist.overdueAmount.goe(overdueAmountMin));
        }
        if (Objects.nonNull(overdueAmountMax)) {
            booleanBuilder.and(caseAssist.overdueAmount.loe(overdueAmountMax));
        }

        if (Objects.nonNull(overdueDaysMin)) {
            booleanBuilder.and(caseAssist.overdueDays.goe(overdueDaysMin));
        }
        if (Objects.nonNull(overdueDaysMax)) {
            booleanBuilder.and(caseAssist.overdueDays.loe(overdueDaysMax));
        }
        if (Objects.nonNull(overduePeriod)) {
            if (this.overduePeriod == INT) {
                booleanBuilder.and(caseAssist.overduePeriod.goe(this.overduePeriod));
            } else {
                booleanBuilder.and(caseAssist.overduePeriod.eq(this.overduePeriod));
            }
        }
        if (Objects.nonNull(this.followInTimeMax)) {
            booleanBuilder.and(caseAssist.flowInTime.loe(this.followInTimeMax));
        }
        if (Objects.nonNull(this.followInTimeMin)) {
            booleanBuilder.and(caseAssist.flowInTime.goe(this.followInTimeMin));
        }

        if (Objects.nonNull(this.visitEndDateMax)) {
            booleanBuilder.and(caseAssist.visitEndDate.between(this.visitEndDateMin, this.visitEndDateMax));
        }
        if (Objects.nonNull(this.caseDistributeTimeMax)) {
            booleanBuilder.and(caseAssist.caseDistributeTime.loe(this.caseDistributeTimeMax));
        }
        if (Objects.nonNull(this.caseDistributeTimeMin)) {
            booleanBuilder.and(caseAssist.caseDistributeTime.goe(this.caseDistributeTimeMin));
        }

        if (Objects.nonNull(this.followTimeMax)) {
            booleanBuilder.and(caseAssist.followTime.loe(this.followTimeMax));
        }
        if (Objects.nonNull(this.followTimeMin)) {
            booleanBuilder.and(caseAssist.followTime.goe(this.followTimeMin));
        }
        if (Objects.nonNull(lawerStatus)) {
            booleanBuilder.and(caseAssist.lawerStatus.eq(this.lawerStatus));
        }
        if (Objects.nonNull(caseMoneyMin)) {
        }
        if (Objects.nonNull(caseMoneyMax)) {
        }
        if (StringUtils.isNotBlank(batchNumber)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.caseInfo.batchNumber.eq(this.batchNumber));
        }
        if (Objects.nonNull(mainDeptId)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.deptId.eq(mainDeptId));
        }
        if (StringUtils.isNotBlank(currentCollectorRealName)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.currentCollectorRealName.like(StringUtils.trim(currentCollectorRealName).concat("%")));
        }
        if (Objects.nonNull(collectionType)) {
        }
        if (Objects.nonNull(this.flowInTimeMax)) {
            booleanBuilder.and(caseAssist.flowInTime.loe(this.flowInTimeMax));
        }
        if (Objects.nonNull(this.flowInTimeMin)) {
            booleanBuilder.and(caseAssist.flowInTime.goe(this.flowInTimeMin));
        }
        return booleanBuilder;
    }
}
