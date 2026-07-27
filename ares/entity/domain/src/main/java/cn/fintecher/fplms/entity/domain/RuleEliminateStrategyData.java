package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.strategy.StrategyDataKey;
import cn.fintecher.fplms.common.model.strategy.StrategyField;
import cn.fintecher.fplms.common.model.strategy.StrategySource;
import cn.fintecher.fplms.common.model.strategy.StrategySymbol;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName: RuleEliminateStrategyData
 * @Description: 规则策略下拉条件
 * @Author: xixi.wang
 * @Date: 2020/12/29 10:33
 * @Version: 1.0
 */
@Data
public class RuleEliminateStrategyData {

    @StrategyField(dataSource = StrategySource.DATA, name = "客户证件类别", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.ID_TYPE, fieldName = "per.id_type")
    @ApiModelProperty(value = "客户证件类别")
    private String idType;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户总账户数", symbol = StrategySymbol.RANGE, fieldName = "per.total_accounts")
    @ApiModelProperty(value = "客户总账户数")
    private Integer perTotalAccounts;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户归并账户数", symbol = StrategySymbol.RANGE, fieldName = "per.merge_accounts")
    @ApiModelProperty(value = "客户归并账户数")
    private Integer perMergeAccounts;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户归并延滞阶段", symbol = StrategySymbol.RANGE, fieldName = "per.overdue_period")
    @ApiModelProperty(value = "客户归并延滞阶段")
    private String perOverduePeriod;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户归并账户历史最高延滞阶段", symbol = StrategySymbol.RANGE, fieldName = "per.history_max_overdue_stage")
    @ApiModelProperty(value = "客户归并账户历史最高延滞阶段")
    private String perHistoryMaxOverdueStage;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户归并总金额", symbol = StrategySymbol.RANGE, fieldName = "per.case_money")
    @ApiModelProperty(value = "客户归并总金额")
    private String perCaseMoney;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户归并逾期总金额", symbol = StrategySymbol.RANGE, fieldName = "per.overdue_amount")
    @ApiModelProperty(value = "客户归并逾期总金额")
    private String perOverdueAmount;

    @StrategyField(dataSource = StrategySource.DATA, name = "客户纯费息标识", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "per.net_interest_flag")
    @ApiModelProperty(value = "客户纯费息标识")
    private String perNetInterestFlag;

    @StrategyField(dataSource = StrategySource.NONE, name = "客户层风险状态字", symbol = StrategySymbol.CONTAIN_EQUALS, fieldName = "per.risk_flag")
    @ApiModelProperty(value = "客户层风险状态字")
    private String perRiskFlag;

    @StrategyField(dataSource = StrategySource.NONE, name = "单位电话区号", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.company_phone_area_code")
    @ApiModelProperty(value = "单位电话区号")
    private String perCompanyPhoneAreaCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "家庭电话区号", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.local_phone_area_code")
    @ApiModelProperty(value = "家庭电话区号")
    private String perLocalPhoneAreaCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "户籍电话区号", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.register_phone_area_code")
    @ApiModelProperty(value = "户籍电话区号")
    private String perRegisterPhoneAreaCode;

    @StrategyField(dataSource = StrategySource.OTHER, name = "单位地址城市", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.company_address_city")
    @ApiModelProperty(value = "单位地址城市")
    private String perCompanyAddressCity;

    @StrategyField(dataSource = StrategySource.OTHER, name = "家庭地址城市", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.local_address_city")
    @ApiModelProperty(value = "家庭地址城市")
    private String perLocalAddressCity;

    @StrategyField(dataSource = StrategySource.OTHER, name = "户籍地址城市", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "per.register_address_city")
    @ApiModelProperty(value = "户籍地址城市")
    private String perRegisterAddressCity;

    @StrategyField(dataSource = StrategySource.OTHER, name = "注册地所在城市", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "ei.registered_city")
    @ApiModelProperty(value = "注册地所在城市")
    private String eiRegisteredCity;

    @StrategyField(dataSource = StrategySource.OTHER, name = "经营地所在城市", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.CITY, fieldName = "ei.business_city")
    @ApiModelProperty(value = "经营地所在城市")
    private String eiBusinessCity;

    @StrategyField(dataSource = StrategySource.NONE, name = "往来月数", symbol = StrategySymbol.RANGE, fieldName = "per.up_months")
    @ApiModelProperty(value = "往来月数")
    private Integer perUpMonths;

    @StrategyField(dataSource = StrategySource.DATA, name = "账户AT", symbol = StrategySymbol.CONTAIN_EQUALS, key = StrategyDataKey.AT, fieldName = "at_tag")
    @ApiModelProperty(value = "账户AT")
    private String atTag;

    @StrategyField(dataSource = StrategySource.DATA, name = "客户CT", symbol = StrategySymbol.CONTAIN_EQUALS, key = StrategyDataKey.CT, fieldName = "ct_tag")
    @ApiModelProperty(value = "客户CT")
    private String ctTag;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户类型", symbol = StrategySymbol.EQUALS, fieldName = "ci.product_type")
    @ApiModelProperty(value = "账户类型")
    private String ciProductType;

    @StrategyField(dataSource = StrategySource.DATA, name = "账户小金额标识", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "ci.small_amount_flag")
    @ApiModelProperty(value = "账户小金额标识")
    private String ciSmallAmountFlag;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户授信额度", symbol = StrategySymbol.RANGE, fieldName = "ci.credit_limit")
    @ApiModelProperty(value = "账户授信额度")
    private String ciCreditLimit;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户当前额度", symbol = StrategySymbol.RANGE, fieldName = "ci.current_limit")
    @ApiModelProperty(value = "账户当前额度")
    private String ciCurrentLimit;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户可用额度", symbol = StrategySymbol.RANGE, fieldName = "ci.available_limit")
    @ApiModelProperty(value = "账户可用额度")
    private String ciAvailableLimit;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户额度使用率", symbol = StrategySymbol.RANGE, fieldName = "ci.total_limit_rate")
    @ApiModelProperty(value = "账户额度使用率")
    private String ciTotalLimitRate;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户账单日", symbol = StrategySymbol.RANGE, fieldName = "ci.bill_date")
    @ApiModelProperty(value = "账户账单日")
    private String ciBillDate;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户还款日", symbol = StrategySymbol.RANGE, fieldName = "ci.pay_date")
    @ApiModelProperty(value = "账户还款日")
    private String ciPayDate;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户总金额", symbol = StrategySymbol.RANGE, fieldName = "ci.case_money")
    @ApiModelProperty(value = "账户总金额")
    private String ciCaseMoney;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户应还金额", symbol = StrategySymbol.RANGE, fieldName = "ci.entity_overdue_should_repay_amount")
    @ApiModelProperty(value = "账户应还金额")
    private String ciEntityOverdueShouldRepayAmount;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户最低应还金额", symbol = StrategySymbol.RANGE, fieldName = "ci.min_should_repay_amount")
    @ApiModelProperty(value = "账户最低应还金额")
    private String ciMinShouldRepayAmount;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户逾期金额", symbol = StrategySymbol.RANGE, fieldName = "ci.overdue_amount")
    @ApiModelProperty(value = "账户逾期金额")
    private String ciOverdueAmount;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户逾期最低应还金额", symbol = StrategySymbol.RANGE, fieldName = "ci.min_overdue_amount")
    @ApiModelProperty(value = "账户逾期最低应还金额")
    private String ciMinOverdueAmount;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户当前延滞阶段", symbol = StrategySymbol.RANGE, fieldName = "ci.overdue_period")
    @ApiModelProperty(value = "账户当前延滞阶段")
    private String ciOverduePeriod;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户逾期天数", symbol = StrategySymbol.RANGE, fieldName = "ci.overdue_days")
    @ApiModelProperty(value = "账户逾期天数")
    private String ciOverdueDays;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户历史最高延滞阶段", symbol = StrategySymbol.RANGE, fieldName = "ci.history_max_overdue_stage")
    @ApiModelProperty(value = "账户历史最高延滞阶段")
    private String ciHistoryMaxOverdueStage;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户会计核算码", symbol = StrategySymbol.CONTAIN_EQUALS, fieldName = "ci.accounting_code")
    @ApiModelProperty(value = "账户会计核算码")
    private String ciAccountingCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户风险管控码", symbol = StrategySymbol.CONTAIN_EQUALS, fieldName = "ci.risk_control_code")
    @ApiModelProperty(value = "账户风险管控码（账务类）")
    private String ciRiskControlCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户风险状态字", symbol = StrategySymbol.CONTAIN_EQUALS, fieldName = "ci.risk_status")
    @ApiModelProperty(value = "账户风险状态字")
    private String ciRiskStatus;

    @StrategyField(dataSource = StrategySource.DATA, name = "账户入催原因码", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.REASON_CODE, fieldName = "ci.reason_code")
    @ApiModelProperty(value = "账户入催原因码")
    private String ciReasonCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "账户最近六个月逾期还款次数", symbol = StrategySymbol.RANGE, fieldName = "ci.half_year_repay_times")
    @ApiModelProperty(value = "账户最近六个月逾期还款次数")
    private String ciHalfYearRepayTimes;

    @StrategyField(dataSource = StrategySource.DATA, name = "账户纯息费标记", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "ci.net_interest_flag")
    @ApiModelProperty(value = "账户纯息费标记")
    private String cirNetInterestFlag;

    @StrategyField(dataSource = StrategySource.DATA, name = "分案标识", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "ci.division_flag")
    @ApiModelProperty(value = "分案标识（自催经办/外包机构/律所）")
    private String ciDivisionFlag;

    @StrategyField(dataSource = StrategySource.DATA, name = "是否有关联自扣卡号", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "ci.deduction_card_flag")
    @ApiModelProperty(value = "是否有关联自扣卡号")
    private String ciDeductionCardFlag;

    @StrategyField(dataSource = StrategySource.NONE, name = "分群时客群代码", symbol = StrategySymbol.EQUALS, fieldName = "ci.prior_customers_code")
    @ApiModelProperty(value = "分群时客群代码")
    private String ciPriorCustomersCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "分群时队列代码", symbol = StrategySymbol.EQUALS, fieldName = "ci.prior_queue_code")
    @ApiModelProperty(value = "分群时队列代码")
    private String ciPriorQueueCode;

    @StrategyField(dataSource = StrategySource.NONE, name = "渠道代码", symbol = StrategySymbol.EQUALS, fieldName = "ci.channel_code")
    @ApiModelProperty(value = "渠道代码")
    private String ciChannelcode;

    @StrategyField(dataSource = StrategySource.DATA, name = "手工PTP标记", symbol = StrategySymbol.EQUALS, key= StrategyDataKey.SYSTEM_YN, fieldName = "ci.ptp_flag")
    @ApiModelProperty(value = "手工PTP标记")
    private String ciPtpflag;
}
