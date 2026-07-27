package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 案件查询Request的公共抽象类
 * @Date 2018/9/25
 */
@Data
public abstract class BaseCommonAllCaseBaseSearchRequest extends BaseSearchRequest {


    public static final int INT = 37;
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号列表")
    private List<String> caseNumberList;

    @ApiModelProperty("委托方id")
    private Long principalId;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "账户总金额Min")
    private BigDecimal caseMoneyMin;

    @ApiModelProperty(value = "账户总金额Max")
    private BigDecimal caseMoneyMax;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overMoneyMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overMoneyMax;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal totalUnpaidAmountMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal totalUnpaidAmountMax;
    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;
    @ApiModelProperty(value = "协催催收员")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "留存到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateStart;

    @ApiModelProperty(value = "留存到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateEnd;


    @ApiModelProperty(value = "协催到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateStart;

    @ApiModelProperty(value = "协催到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateEnd;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "逾期阶段Max")
    private Integer overduePeriodMax;

    @ApiModelProperty(value = "逾期阶段Min")
    private Integer overduePeriodMin;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty("还款日Max")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payDateMax;

    @ApiModelProperty("还款日Min")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payDateMin;

    @ApiModelProperty("账单日Max")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date billDateMax;

    @ApiModelProperty("账单日Min")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date billDateMin;

    @ApiModelProperty(value = "产品编号")
    private String productNo;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty(value = "锁定时间Max")
    private Date lockTimeMax;

    @ApiModelProperty(value = "锁定时间Min")
    private Date lockTimeMin;

    @ApiModelProperty(value = "留案到期日期Max")
    private Date leaveDueDateMax;

    @ApiModelProperty(value = "留案到期日期Min")
    private Date leaveDueDateMin;

    @ApiModelProperty(value = "AT")
    private String at;

    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    @ApiModelProperty(value = "最新跟进时间Max")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间Min")
    private Date followupTimeMin;

    @ApiModelProperty(value = "所属机构")
    private Long deptId;

    @ApiModelProperty(value = "机构号")
    private String companyCode;

    @ApiModelProperty(value = "组别号")
    private String deptNo;

    @ApiModelProperty(value = "经办代号")
    private String currentCollectorCode;

    @ApiModelProperty(value = "案件标色")
    private CaseMark caseMark;

    @ApiModelProperty(value = "出催时间Max")
    private Date bankcDateMax;

    @ApiModelProperty(value = "出催时间Min")
    private Date bankcDateMin;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty(value = "案件状态")
    private String collectionStatus;

    @ApiModelProperty(value = "分案时间开始")
    private Date distributeTimeStart;
    @ApiModelProperty(value = "分案时间结束")
    private Date distributeTimeEnd;

    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeStart;

    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeEnd;

    @ApiModelProperty("最近电话码")
    private String phoneCode;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private FollowupStatus followupStatus;
    @ApiModelProperty(value = "AT")
    private String custTag;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("uidList")
    private List<String> uidList;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("是否承诺还款留案案件")
    private Boolean isRetainedCase;

    private static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());

    }

    private static Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());

    }
    public static Date atStartOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);

        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);

        return localDateTimeToDate(startOfDay);

    }

    public static Date atEndOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);

        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);

        return localDateTimeToDate(endOfDay);

    }

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @Override
    protected BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(qCaseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
        if (!CollectionUtils.isEmpty(this.caseNumberList)) {
            queryBuilder.and(qCaseInfo.caseNumber.in(caseNumberList));
        }
        if (Objects.nonNull(this.distributeTimeStart)) {
            queryBuilder.and(qCaseInfo.caseInfoRecords.any().distributeTime.goe(this.distributeTimeStart));
        }
        if (Objects.nonNull(this.distributeTimeEnd)) {
            queryBuilder.and(qCaseInfo.caseInfoRecords.any().distributeTime.loe(this.distributeTimeEnd));
        }
        if (Objects.nonNull(this.collectionStatus)) {
            queryBuilder.and(qCaseInfo.collectionStatus.eq(this.collectionStatus));
        }
        if (Objects.nonNull(this.latelyFollowupTimeStart)) {
            queryBuilder.and(qCaseInfo.latelyFollowupTime.goe(this.latelyFollowupTimeStart));
        }
        if (Objects.nonNull(this.latelyFollowupTimeEnd)) {
            queryBuilder.and(qCaseInfo.latelyFollowupTime.loe(this.latelyFollowupTimeEnd));
        }

        if (Objects.nonNull(this.followupStatus)) {
            queryBuilder.and(qCaseInfo.followupStatus.eq(this.followupStatus));
        }
        if (Objects.nonNull(this.phoneCode)) {
            queryBuilder.and(qCaseInfo.phoneCode.eq(this.phoneCode));
        }
        if (Objects.nonNull(this.idCard)) {
        }
        if (Objects.nonNull(this.personalNo)) {
        }
        if (Objects.nonNull(this.mobileNo)) {
        }
        if (Objects.nonNull(this.overduePeriodMin)) {
        }
        if (Objects.nonNull(this.overduePeriodMax)) {
        }
        if (Objects.nonNull(this.overdueStatus)) {
            queryBuilder.and(qCaseInfo.overdueStatus.in(this.overdueStatus.split(",")));
        }

        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(qCaseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(qCaseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.productNo)) {
        }
        if (Objects.nonNull(this.lockTimeMax)) {
        }
        if (Objects.nonNull(this.lockTimeMin)) {
        }

        if (Objects.nonNull(this.payDateMax)) {
        }
        if (Objects.nonNull(this.payDateMin)) {
        }
        if (Objects.nonNull(this.at)) {
        }
        if (Objects.nonNull(this.ruleName)) {
        }
        if (Objects.nonNull(this.caseMoneyMax)) {
        }
        if (Objects.nonNull(this.caseMoneyMin)) {
        }
        if (Objects.nonNull(this.overMoneyMax)) {
            queryBuilder.and(qCaseInfo.totalOverdueAmount.loe(this.overMoneyMax));
        }
        if (Objects.nonNull(this.overMoneyMin)) {
            queryBuilder.and(qCaseInfo.totalOverdueAmount.goe(this.overMoneyMin));
        }

        if (Objects.nonNull(this.totalUnpaidAmountMax)) {
            queryBuilder.and(qCaseInfo.totalUnpaidAmount.loe(this.totalUnpaidAmountMax));
        }
        if (Objects.nonNull(this.totalUnpaidAmountMin)) {
            queryBuilder.and(qCaseInfo.totalUnpaidAmount.goe(this.totalUnpaidAmountMin));
        }


        if (Objects.nonNull(this.queueCode)) {
            queryBuilder.and(qCaseInfo.ruleCode.eq(this.queueCode));
        }
        if (Objects.nonNull(this.queueName)) {
        }
        if (Objects.nonNull(this.reasonCode)) {
        }
        if (Objects.nonNull(this.billDateMax)) {
        }
        if (Objects.nonNull(this.billDateMin)) {
        }
        if (Objects.nonNull(this.bankcDateMax)) {
            queryBuilder.and(qCaseInfo.overDate.loe(this.bankcDateMax));
        }
        if (Objects.nonNull(this.bankcDateMin)) {
            queryBuilder.and(qCaseInfo.overDate.goe(this.bankcDateMin));
        }
        if (Objects.nonNull(this.companyCode)) {
        }
        if (Objects.nonNull(this.currentCollectorRealName)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().currentCollectorRealName.like(StringUtils.trim(this.currentCollectorRealName).concat("%")));
        }
        if (Objects.nonNull(this.assistCollectorRealName)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().assistCollectorRealName.like(StringUtils.trim(this.assistCollectorRealName).concat("%")));
        }

        if (Objects.nonNull(this.assistCaseExpireDateEnd)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().assistCaseExpireDate.loe(atEndOfDay(this.assistCaseExpireDateEnd)));
        }
        if (Objects.nonNull(this.assistCaseExpireDateStart)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().assistCaseExpireDate.goe(this.assistCaseExpireDateStart));
        }

        if (Objects.nonNull(this.caseExpireDateEnd)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().caseExpireDate.loe(this.caseExpireDateEnd));
        }
        if (Objects.nonNull(this.caseExpireDateStart)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().caseExpireDate.goe(atEndOfDay(this.caseExpireDateStart)));
        }
        if (Objects.nonNull(this.ruleName)) {
            queryBuilder.and(qCaseInfo.ruleName.contains(this.ruleName));
        }
        if (Objects.nonNull(this.custTag)) {
            queryBuilder.and(qCaseInfo.userTags.any().description.contains(this.custTag));
        }
        if (Objects.nonNull(this.apiCustomer)) {
            queryBuilder.and(qCaseInfo.apiCustomer.contains(this.apiCustomer));
        }
        if (Objects.nonNull(this.apiChannelList)) {
            queryBuilder.and(qCaseInfo.apiChannelList.contains(this.apiChannelList));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(qCaseInfo.uid.eq(this.uid));
        }
        if(!CollectionUtils.isEmpty(this.uidList)){
            queryBuilder.and(qCaseInfo.uid.in(this.uidList));
        }
        if (StringUtils.isNotBlank(this.customerName)) {
            queryBuilder.and(qCaseInfo.customerName.like(this.customerName + "%"));
        }
        return queryBuilder;
    }


    /**
     * 该方法的重写需要调用generateQueryBuilder
     *
     * @return
     */
    public abstract BooleanBuilder generateCaseSearchQueryBuilder();

}
