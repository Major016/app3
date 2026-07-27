package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 案件查询Request的公共抽象类
 * @Date 2018/9/25
 */
@Data
public abstract class BaseCommonCaseBaseSearchRequest extends BaseSearchRequest {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseCommonCaseBaseSearchRequest.class);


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

    @ApiModelProperty(value = "欠款总本金Min")
    private BigDecimal casePrincipalMin;

    @ApiModelProperty(value = "欠款总本金Max")
    private BigDecimal casePrincipalMax;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overdueAmountMax;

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
    private String custTag;

    @ApiModelProperty(value = "AT")
    private List<String> custTags;

    @ApiModelProperty(value = "CT")
    private String ct;
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty(value = "规则码")
    private List<String> ruleCodes;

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
    @ApiModelProperty(value = "任务标记")
    private List<String> handworkCodes;

    @ApiModelProperty(value = "留存到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateStart;

    @ApiModelProperty(value = "留存到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateEnd;

    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMax;

    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMin;
    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overMoneyMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overMoneyMax;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;
    @ApiModelProperty(value = "协催催收员")
    private String assistCollectorRealName;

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

    @ApiModelProperty("查询方式：0当天 1非当天")
    private String searchType;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private FollowupStatus followupStatus;
    @ApiModelProperty(value = "协催到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateStart;

    @ApiModelProperty(value = "协催到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateEnd;
    @ApiModelProperty("ptp电话码")
    private String ptpCode;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("uidList")
    private List<String> uidList;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("是否承诺还款留案案件")
    private Boolean isRetainedCase;

    private String sort;

    @ApiModelProperty("进线标志")
    private Byte inboundTag;

    @ApiModelProperty("个人备注")
    private String caseRemark;

    @ApiModelProperty(value = "催员")
    private String collectorRealName;

    @ApiModelProperty(value = "主任")
    private String directorRealName;

    @ApiModelProperty(value = "主催MAJOR 协催-ASSIST")
    private String collectionType;

    @ApiModelProperty(value = "停催状态，YES-停催 NO-正常")
    private String stopCollectionStatus;


    public static Date endOfDay() {
        Calendar todayEnd = Calendar.getInstance();
        todayEnd.set(Calendar.HOUR, 23);
        todayEnd.set(Calendar.MINUTE, 59);
        todayEnd.set(Calendar.SECOND, 59);
        todayEnd.set(Calendar.MILLISECOND, 999);
        return todayEnd.getTime();
    }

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

    @Override
    protected BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.caseNumber.eq(this.caseNumber));
        }
        if (!CollectionUtils.isEmpty(this.caseNumberList)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.caseNumber.in(caseNumberList));
        }
        if (Objects.nonNull(this.distributeTimeStart)) {
            queryBuilder.and(qCaseInfoRecord.distributeTime.goe(this.distributeTimeStart));
        }
        if (Objects.nonNull(this.distributeTimeEnd)) {
            queryBuilder.and(qCaseInfoRecord.distributeTime.loe(this.distributeTimeEnd));
        }

        if(Objects.nonNull(this.searchType)&&"0".equals(this.searchType)){
            queryBuilder.and(qCaseInfoRecord.distributeTime.goe(atStartOfDay(new Date())));
        }
        if (Objects.nonNull(this.ptpCode)) {
            queryBuilder.and(qCaseInfoRecord.ptpCode.eq(this.ptpCode));
            queryBuilder.and(qCaseInfoRecord.ptpUpdatedAt.goe(ZwDateUtil.getNowDate()));
        }
        if(Objects.nonNull(this.searchType)&&"1".equals(this.searchType)){
            queryBuilder.and(qCaseInfoRecord.distributeTime.lt(atStartOfDay(new Date())));
        }
        if (Objects.nonNull(this.latelyFollowupTimeStart)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.latelyFollowupTime.goe(this.latelyFollowupTimeStart));
        }
        if (Objects.nonNull(this.latelyFollowupTimeEnd)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.latelyFollowupTime.loe(this.latelyFollowupTimeEnd));
        }

        if (Objects.nonNull(this.followupStatus)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.followupStatus.eq(this.followupStatus));
        }
        if (Objects.nonNull(this.phoneCode)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.phoneCode.eq(this.phoneCode));
        }
        if (Objects.nonNull(this.overduePeriodMin)) {
        }
        if (Objects.nonNull(this.overduePeriodMax)) {
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.overdueStatus)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.overdueStatus.in(this.overdueStatus.split(",")));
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
        if (Objects.nonNull(this.custTag)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.userTags.any().description.contains(this.custTag));
        }
        if (Objects.nonNull(this.ct)) {
        }
        if (Objects.nonNull(this.caseMoneyMax)) {
        }
        if (Objects.nonNull(this.caseMoneyMin)) {
        }
        if(Objects.nonNull(this.casePrincipalMax)){
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalUnpaidPrincipal.loe(this.casePrincipalMax));
        }
        if(Objects.nonNull(this.casePrincipalMin)){
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalUnpaidPrincipal.goe(this.casePrincipalMin));
        }
        if (Objects.nonNull(this.overdueAmountMax)) {
        }
        if (Objects.nonNull(this.overdueAmountMin)) {
        }
        if (Objects.nonNull(this.queueCode)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.ruleCode.eq(this.queueCode));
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
            queryBuilder.and(qCaseInfoRecord.caseInfo.overDate.loe(this.bankcDateMax));
        }
        if (Objects.nonNull(this.bankcDateMin)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.overDate.goe(this.bankcDateMin));
        }
        if (Objects.nonNull(this.deptId)) {
            queryBuilder.and(qCaseInfoRecord.deptId.eq(this.deptId));
        }
        if (Objects.nonNull(this.companyCode)) {
        }

        if (Objects.nonNull(this.totalUnpaidAmountMax)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalUnpaidAmount.loe(this.totalUnpaidAmountMax));
        }
        if (Objects.nonNull(this.totalUnpaidAmountMin)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalUnpaidAmount.goe(this.totalUnpaidAmountMin));
        }

        if (Objects.nonNull(this.caseExpireDateEnd)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.caseInfoRecords.any().caseExpireDate.loe(atEndOfDay(this.caseExpireDateEnd)));
        }
        if (Objects.nonNull(this.caseExpireDateStart)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.caseInfoRecords.any().caseExpireDate.goe(this.caseExpireDateStart));
        }
        if (Objects.nonNull(this.ruleName)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.ruleName.contains(this.ruleName));
        }
        if (Objects.nonNull(this.overMoneyMax)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalOverdueAmount.loe(this.overMoneyMax));
        }
        if (Objects.nonNull(this.overMoneyMin)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.totalOverdueAmount.goe(this.overMoneyMin));
        }
        if (Objects.nonNull(this.currentCollectorRealName)) {
            queryBuilder.and(qCaseInfoRecord.currentCollectorRealName.like(StringUtils.trim(this.currentCollectorRealName).concat("%")));
        }
        if (Objects.nonNull(this.assistCollectorRealName)) {
            queryBuilder.and(qCaseInfoRecord.assistCollectorRealName.like(StringUtils.trim(this.assistCollectorRealName).concat("%")));
        }
        if (Objects.nonNull(this.handworkCode)) {
            queryBuilder.and(qCaseInfoRecord.handworkCode.contains(this.handworkCode));
        }
        if (Objects.nonNull(this.assistCaseExpireDateEnd)) {
            queryBuilder.and(qCaseInfoRecord.assistCaseExpireDate.loe(atEndOfDay(this.assistCaseExpireDateEnd)));
        }
        if (Objects.nonNull(this.assistCaseExpireDateStart)) {
            queryBuilder.and(qCaseInfoRecord.assistCaseExpireDate.goe(this.assistCaseExpireDateStart));
        }
        if(Objects.nonNull(this.apiCustomer)){
            queryBuilder.and(qCaseInfoRecord.caseInfo.apiCustomer.contains(this.apiCustomer));
        }
        if(Objects.nonNull(this.apiChannelList)){
            queryBuilder.and(qCaseInfoRecord.caseInfo.apiChannelList.contains(this.apiChannelList));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.uid.eq(this.uid));
        }
        if(!CollectionUtils.isEmpty(this.uidList)){
            queryBuilder.and(qCaseInfoRecord.caseInfo.uid.in(this.uidList));
        }
        if (StringUtils.isNotBlank(this.customerName)) {
            queryBuilder.and(qCaseInfoRecord.caseInfo.customerName.like(this.customerName + "%"));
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
