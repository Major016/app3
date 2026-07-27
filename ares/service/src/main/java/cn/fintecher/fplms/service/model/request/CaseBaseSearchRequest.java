package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;


@Data
public class CaseBaseSearchRequest extends BaseSearchRequest {

    private List<Long> caseIds;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty("个人编号或企业编号")
    private String personalNo;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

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

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "产品类型")
    private String productType;

    @ApiModelProperty("渠道码")
    private RuleCategory channelCode;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty("客群代码")
    private String customersCode;

    @ApiModelProperty(value = "队列时间Max")
    private Date queueDateMax;

    @ApiModelProperty(value = "队列时间Min")
    private Date queueDateMin;

    @ApiModelProperty(value = "渠道时间Max")
    private Date channelDateMax;

    @ApiModelProperty(value = "渠道时间Min")
    private Date channelDateMin;

    @ApiModelProperty(value = "AT")
    private String at;

    @ApiModelProperty(value = "CT")
    private String ct;

    @ApiModelProperty(value = "productNo")
    private String productNo;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(QCaseInfo.caseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(QCaseInfo.caseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.queueCode)) {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCode.eq(this.queueCode));
        }
        return queryBuilder;
    }
}
