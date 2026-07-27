package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.InnerCaseState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.ReasonCode;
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

/**
 * @Author: chengyuanbo
 * @Description: 案件查找request
 * @Date 2020/12/01
 */
@Data
public class CaseInfoSearchRequest {

    private List<Long> caseIds;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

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

    @ApiModelProperty(value = "留案到期日期Max")
    private Date leaveDueDateMax;

    @ApiModelProperty(value = "留案到期日期Min")
    private Date leaveDueDateMin;

    @ApiModelProperty(value = "AT")
    private String at;

    @ApiModelProperty(value = "CT")
    private String ct;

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

    @ApiModelProperty(value = "案件状态")
    private InnerCaseState innerCaseState;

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
        if (Objects.nonNull(this.deptId)) {
            queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().deptId.eq(this.deptId));
        }

        if (Objects.nonNull(this.innerCaseState)) {
            if(this.innerCaseState.equals(InnerCaseState.COLLECTION)){
                queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.any().currentCollectorId.isNotNull());
            }

            if(this.innerCaseState.equals(InnerCaseState.WAIT_DSITRIBUTE)){
                queryBuilder.and(QCaseInfo.caseInfo.caseInfoRecords.isEmpty().or(QCaseInfo.caseInfo.caseInfoRecords.any().currentCollectorId.isNull()));
            }
        }
        return queryBuilder;
    }
}
