package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.DataFromSource;
import cn.fintecher.fplms.common.enums.RecoveryType;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: chengyuanbo
 * @Date: 2020-03-02 15:42
 * @Description:
 */
@Data
public class RecoveredCaseSearchRequest extends BaseSearchRequest {

    private List<Long> caseIds;

    public static final int OVER_DUE = 37;
    @ApiModelProperty("案件批次号")
    private String batchNumber;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号码")
    private String idCard;

    @ApiModelProperty("客户手机号")
    private String mobileNo;

    @ApiModelProperty("逾期天数开始")
    private Integer overdueDaysStart;

    @ApiModelProperty("逾期天数结束")
    private Integer overdueDaysEnd;

    @ApiModelProperty("欠款金额开始")
    private BigDecimal overdueAmountStart;

    @ApiModelProperty("欠款金额结束")
    private BigDecimal overdueAmountEnd;

    @ApiModelProperty("佣金比例起")
    private BigDecimal commissionRateBegin;

    @ApiModelProperty("佣金比例止")
    private BigDecimal commissionRateEnd;

    @ApiModelProperty("委托方")
    private Long principalId;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("区域")
    private Long areadId;

    @ApiModelProperty("案件标签")
    private String[] labelName;

    @ApiModelProperty("案件金额开始")
    private BigDecimal caseMoneyMin;

    @ApiModelProperty("案件金额结束")
    private BigDecimal caseMoneyMax;

    @ApiModelProperty("订单号")
    private String caseNumber;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty(value = "业务承接地")
    private String businessAddress;

    @ApiModelProperty(value = "上牌地")
    private String boardAddress;

    @ApiModelProperty(value = "车牌号")
    private String carNo;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMax;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMin;

    @ApiModelProperty(value = "部门分案时间")
    private Date partDistributeDateMin;

    @ApiModelProperty(value = "部门分案时间")
    private Date partDistributeDateMax;

    @ApiModelProperty(value = "部门回收时间")
    private Date returnDateMin;

    @ApiModelProperty(value = "部门回收时间")
    private Date returnDateMax;

    @ApiModelProperty(notes = "数据来源")
    private DataFromSource dataFromSource;

    @ApiModelProperty(notes = "部门回收类型")
    private RecoveryType recoveryType;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        if(Objects.nonNull(this.dataFromSource)){
//            builder.and(qCaseInfo.dataFromSource.eq(this.dataFromSource));
        }
        if(Objects.nonNull(this.recoveryType)){
//            builder.and(qCaseInfo.recoveryType.eq(this.recoveryType));
        }
        if (StringUtils.isNotBlank(caseNumber)) {
            builder.and(qCaseInfo.caseNumber.like(this.caseNumber+"%"));
        }
        if (StringUtils.isNotBlank(idCard)) {
//            builder.and(qCaseInfo.personal.idCard.eq(this.idCard));
        }
        if (StringUtils.isNotBlank(batchNumber)) {
            builder.and(qCaseInfo.batchNumber.eq(this.batchNumber));
        }
        if (StringUtils.isNotBlank(personalName)) {
//            builder.and(qCaseInfo.personal.personalName.like(this.personalName+"%"));
        }
        if (StringUtils.isNotBlank(mobileNo)) {
//            builder.and(qCaseInfo.personal.mobileNo.eq(this.mobileNo).or(qCaseInfo.personal.personalContacts.any().phone.eq(this.mobileNo)));
        }
        if (Objects.nonNull(overdueDaysStart)) {
            builder.and(qCaseInfo.overdueDays.goe(this.overdueDaysStart));
        }
        if (Objects.nonNull(overdueDaysEnd)) {
            builder.and(qCaseInfo.overdueDays.loe(this.overdueDaysEnd));
        }
        if (Objects.nonNull(overdueAmountStart)) {
//            builder.and(qCaseInfo.overdueAmount.goe(this.overdueAmountStart));
        }
        if (Objects.nonNull(overdueAmountEnd)) {
//            builder.and(qCaseInfo.overdueAmount.loe(this.overdueAmountEnd));
        }
        if (Objects.nonNull(overduePeriod)) {
//            if (this.overduePeriod == OVER_DUE) {
////                builder.and(qCaseInfo.overduePeriod.goe(this.overduePeriod));
//            } else {
////                builder.and(qCaseInfo.overduePeriod.eq(this.overduePeriod));
//            }
        }
        if (Objects.nonNull(this.caseMoneyMax)) {
//            builder.and(qCaseInfo.caseMoney.loe(this.caseMoneyMax));
        }
        if (this.caseMoneyMin != null) {
//            builder.and(qCaseInfo.caseMoney.goe(this.caseMoneyMin));
        }
        if (Objects.nonNull(partDistributeDateMin)) {
//            builder.and(qCaseInfo.partDistributeDate.goe(this.partDistributeDateMin));
        }
        if (Objects.nonNull(partDistributeDateMax)) {
//            builder.and(qCaseInfo.partDistributeDate.loe(this.partDistributeDateMax));
        }
        if (Objects.nonNull(returnDateMin)) {
//            builder.and(qCaseInfo.returnDate.goe(this.returnDateMin));
        }
        if (Objects.nonNull(returnDateMax)) {
//            builder.and(qCaseInfo.returnDate.loe(this.returnDateMax));
        }
//        builder.and(qCaseInfo.allocatedStatus.eq(AllocatedStatus.RECOVERED));
//        builder.and(qCaseInfo.isDue.eq(1));
        builder.and(qCaseInfo.totalOverdueAmount.goe(0));
        return builder;
    }
}
