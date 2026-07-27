package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.StrategyEliminateType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QRecordDetailSearch;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Data
public class EliminateCaseSearchRequest extends BaseCommonSearchRequest {

    //剔除记录信息
    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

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

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty("还款日Max")
    private Date payDateMax;

    @ApiModelProperty("还款日Min")
    private Date payDateMin;

    @ApiModelProperty("账单日Max")
    private Date billDateMax;

    @ApiModelProperty("账单日Min")
    private Date billDateMin;

    @ApiModelProperty(value = "产品编号")
    private String productNo;

    @ApiModelProperty(value = "AT")
    private String at;

    @ApiModelProperty(value = "CT")
    private String ct;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    //剔除记录信息
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty("剔除渠道")
    private ChannelType eliminateChannel;

    @ApiModelProperty("策略代码")
    private String strategyNo;

    @ApiModelProperty("生效日期Min")
    private Date effectiveDateMin;

    @ApiModelProperty("生效日期Max")
    private Date effectiveDateMax;

    @ApiModelProperty("失效日期Min")
    private Date expirationDateMin;

    @ApiModelProperty("失效日期Max")
    private Date expirationDateMax;

    @ApiModelProperty("剔除类型")
    private StrategyEliminateType strategyEliminateType;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(this.caseNumber)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.caseNumber.in(this.caseNumber.split(",")));
        }
        if (Objects.nonNull(this.eliminateChannel)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.eliminateChannel.eq(this.eliminateChannel));
        }
        if (Objects.nonNull(this.strategyNo)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.strategyNo.eq(this.strategyNo));
        }
        if (Objects.nonNull(this.effectiveDateMax)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.effectiveDate.loe(this.effectiveDateMax));
        }
        if (Objects.nonNull(this.effectiveDateMin)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.effectiveDate.goe(this.effectiveDateMin));
        }
        if (Objects.nonNull(this.expirationDateMax)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.expirationDate.loe(this.expirationDateMax));
        }
        if (Objects.nonNull(this.expirationDateMin)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.expirationDate.goe(this.expirationDateMin));
        }
        if (Objects.nonNull(this.queueCode)) {
            booleanBuilder.and(QCaseInfo.caseInfo.ruleCode.eq(this.queueCode));
        }
        if (Objects.nonNull(this.strategyEliminateType)) {
            booleanBuilder.and(QRecordDetailSearch.recordDetailSearch.strategyEliminateType.eq(this.strategyEliminateType));
        }
        return booleanBuilder;
    }
}
