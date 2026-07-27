package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.InnerCaseState;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 综合查询
 */

@Data
public class SynthesizeQueryRequest {


    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号数组")
    private List<String> caseNumberList;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("uidList")
    private List<String> uidList;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty(value = "逾期天数/max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数/min")
    private Integer overdueDaysMin;

    @ApiModelProperty("逾期阶段")
    private String overdueStatus;

    @ApiModelProperty("逾期阶段")
    private String overdueStatusStr;

    @ApiModelProperty("逾期阶段集合")
    private List<String> overdueStatusList;

    @ApiModelProperty("逾期总金额/max")
    private BigDecimal overMoneyMax;

    @ApiModelProperty("逾期总金额/min")
    private BigDecimal overMoneyMin;

    @ApiModelProperty(notes = "案件总欠款金额/max")
    private BigDecimal totalUnpaidAmountMax;

    @ApiModelProperty(notes = "案件总欠款金额/min")
    private BigDecimal totalUnpaidAmountMin;

    @ApiModelProperty(value = "案件状态")
    private String collectionStatus;

    @ApiModelProperty(value = "催收员")
    private String handleNo;

    @ApiModelProperty("分案状态 TO_BE_DISTRIBUTED:待分配  ALLOCATED:已分配")
    private AllocatedStatus allocatedStatus;

    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    @ApiModelProperty("是否停催")
    private String stopCollectionStatus;

    @ApiModelProperty(value = "停催截止日期/max")
    private Date leaveDueDateMax;

    @ApiModelProperty(value = "停催截止日期/min")
    private Date leaveDueDateMin;

    @ApiModelProperty("组织机构")
    private String deptIdStr;

    private List<Long> caseIds;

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
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overdueAmountMax;

    @ApiModelProperty(value = "逾期阶段Max")
    private Integer overduePeriodMax;

    @ApiModelProperty(value = "逾期阶段Min")
    private Integer overduePeriodMin;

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

    @ApiModelProperty(value = "产品类型")
    private String productType;

    @ApiModelProperty(value = "产品编号")
    private String productNo;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty("渠道码")
    private RuleCategory channelCode;

    @ApiModelProperty(value = "锁定时间Max")
    private Date lockTimeMax;

    @ApiModelProperty(value = "锁定时间Min")
    private Date lockTimeMin;

    @ApiModelProperty(value = "队列时间Max")
    private Date queueDateMax;

    @ApiModelProperty(value = "队列时间Min")
    private Date queueDateMin;

    @ApiModelProperty(value = "进入渠道时间Max")
    private Date inChannelDateMax;

    @ApiModelProperty(value = "进入渠道时间Min")
    private Date inChannelDateMin;

    @ApiModelProperty(value = "AT")
    private String at;

    @ApiModelProperty(value = "CT")
    private String ct;

    @ApiModelProperty(value = "最新跟进时间Max")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间Min")
    private Date followupTimeMin;

    @ApiModelProperty(value = "机构号")
    private String companyCode;

    @ApiModelProperty(value = "组别号")
    private String deptNo;

    @ApiModelProperty(value = "经办代号")
    private String currentCollectorCode;

    @ApiModelProperty(value = "案件状态")
    private InnerCaseState innerCaseState;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @ApiModelProperty("个人案件池选择的第几条")
    private int page;
    @ApiModelProperty("当前页")
    private int index;
    @ApiModelProperty("一页显示几条")
    private int size;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        if (Objects.nonNull(this.uid)) {
            queryBuilder.and(qCaseInfo.uid.eq(this.uid));
        }
        if (CollectionUtils.isNotEmpty(this.uidList)) {
            queryBuilder.and(qCaseInfo.uid.in(this.uidList));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(qCaseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(qCaseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.overMoneyMin)) {
            queryBuilder.and(qCaseInfo.totalOverdueAmount.goe(this.overMoneyMin));
        }
        if (Objects.nonNull(this.overMoneyMax)) {
            queryBuilder.and(qCaseInfo.totalOverdueAmount.loe(this.overMoneyMax));
        }
        if (Objects.nonNull(this.ruleName)) {
            queryBuilder.and(qCaseInfo.ruleName.like(this.ruleName + "%"));
        }
        if (StringUtils.isNotBlank(this.collectionStatus)) {
            if ("IN".equals(this.collectionStatus)) {
                this.collectionStatus = "入催";
            } else if ("OUT".equals(this.collectionStatus)) {
                this.collectionStatus = "出催";
            }

            queryBuilder.and(qCaseInfo.collectionStatus.eq(this.collectionStatus));
        }
        if (Objects.nonNull(this.stopCollectionStatus)) {
            queryBuilder.and(qCaseInfo.stopCollectionStatus.eq(this.stopCollectionStatus.equals("1") ? "YES" : ""));
        }
        if (Objects.nonNull(this.leaveDueDateMin)) {
            queryBuilder.and(qCaseInfo.stopOverDate.before(this.leaveDueDateMin));
        }
        if (Objects.nonNull(this.leaveDueDateMax)) {
            queryBuilder.and(qCaseInfo.stopOverDate.after(this.leaveDueDateMax));
        }
        if (Objects.nonNull(this.totalUnpaidAmountMin)) {
            queryBuilder.and(qCaseInfo.totalUnpaidAmount.goe(this.totalUnpaidAmountMin));
        }
        if (Objects.nonNull(this.totalUnpaidAmountMax)) {
            queryBuilder.and(qCaseInfo.totalUnpaidAmount.loe(this.totalUnpaidAmountMax));
        }
        if (Objects.nonNull(this.deptIdStr)) {
            /**
             * Noncompliant Code Example
             * Arrays.stream(deptId).forEach(id -> deptIdList.add(Long.parseLong(id)));
             */
            String[] deptId = this.deptIdStr.split(",");
            List<Long> deptIdList = Arrays.asList(deptId).stream().map(s -> Long.parseLong(s.trim())).collect(Collectors.toList());
            queryBuilder.and(qCaseInfo.caseInfoRecords.any().deptId.in(deptIdList));
        }
        if (Objects.nonNull(this.allocatedStatus)) {
            queryBuilder.and(qCaseInfo.allocatedStatus.eq(this.allocatedStatus));
        }
        if (Objects.nonNull(this.handleNo)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().currentCollectorRealName.like(StringUtils.trim(this.handleNo).concat("%")));
        }
        if (Objects.nonNull(this.apiCustomer)) {
            queryBuilder.and(qCaseInfo.apiCustomer.contains(this.apiCustomer));
        }
        if (Objects.nonNull(this.apiChannelList)) {
            queryBuilder.and(qCaseInfo.apiChannelList.contains(this.apiChannelList));
        }
        return queryBuilder;
    }

    public int getPageNumber() {
        return this.page * this.size + index;
    }
}
