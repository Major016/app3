package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.OperationSymbol;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Data
public class QueueCasesRequest {

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty("委托方id")
    private Long principalId;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号码")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "逾期期数最小")
    private Integer overduePeriodMin;

    @ApiModelProperty(value = "逾期期数最大")
    private Integer overduePeriodMax;

    @ApiModelProperty("还款日")
    private int payDays;

    @ApiModelProperty("运算符号")
    private OperationSymbol operationSymbol;

    @ApiModelProperty(value = "欠款金额")
    private BigDecimal overdueAmountMax;

    @ApiModelProperty(value = "欠款金额")
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "总剩余金额最小")
    private BigDecimal caseMoneyMin;

    @ApiModelProperty(value = "总剩余金额最大")
    private BigDecimal caseMoneyMax;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty("队列代码")
    @NotNull
    private String queueCode;

    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        builder.and(qCaseInfo.ruleCode.eq(this.queueCode));
//        builder.and(qCaseInfo.allocatedStatus.eq(AllocatedStatus.TO_BE_DISTRIBUTED));
//        if (Objects.nonNull(operationSymbol)) {
//            switch (operationSymbol) {
//                case EQ:
////                    builder.and(qCaseInfo.payDate.goe(LocalDateUtils.getAfterSeveralDaysDate(new Date(), payDays)));
//                    break;
//                case LT:
////                    builder.and(qCaseInfo.payDate.gt(new Date()).and(qCaseInfo.payDate.lt(LocalDateUtils.getAfterSeveralDaysDate(new Date(), payDays))));
//                    break;
//                case GT:
////                    builder.and(qCaseInfo.payDate.gt(LocalDateUtils.getAfterSeveralDaysDate(new Date(), payDays)));
//                    break;
//                case NEQ:
////                    builder.and(qCaseInfo.payDate.ne(LocalDateUtils.getAfterSeveralDaysDate(new Date(), payDays)));
//                    break;
//                default:
//                    break;
//            }
//        }
        if (Objects.nonNull(this.reasonCode)) {
//            builder.and(qCaseInfo.reasonCode.eq(this.reasonCode));
        }
        if (Objects.nonNull(this.caseNumber)) {
            builder.and(qCaseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
//        if (Objects.nonNull(this.overdueAmountMax)) {
//            builder.and(qCaseInfo.overdueAmount.loe(this.overdueAmountMax));
//        }
//        if (Objects.nonNull(this.overdueAmountMin)) {
//            builder.and(qCaseInfo.overdueAmount.goe(this.overdueAmountMin));
//        }
//        if (Objects.nonNull(this.overduePeriodMax)) {
//            builder.and(qCaseInfo.overduePeriod.loe(this.overduePeriodMax));
//        }
//        if (Objects.nonNull(this.overduePeriodMin)) {
//            builder.and(qCaseInfo.overduePeriod.goe(this.overduePeriodMin));
//        }
        if (Objects.nonNull(this.caseMoneyMax)) {
//            builder.and(qCaseInfo.caseMoney.loe(this.caseMoneyMax));
        }
        if (Objects.nonNull(this.caseMoneyMin)) {
//            builder.and(qCaseInfo.caseMoney.goe(this.caseMoneyMin));
        }
//        if (Objects.nonNull(this.personalName)) {
//            builder.and(qCaseInfo.personal.personalName.like(this.personalName + "%"));
//        }
//        if (Objects.nonNull(this.mobileNo)) {
//            builder.and(qCaseInfo.personal.mobileNo.eq(this.mobileNo));
//        }
//        if (Objects.nonNull(this.idCard)) {
//            builder.and(qCaseInfo.personal.idCard.eq(this.idCard));
//        }
        if (Objects.nonNull(this.productCategory)) {
//            builder.and(qCaseInfo.productType.eq(this.productCategory));
        }
        return builder;
    }


}
