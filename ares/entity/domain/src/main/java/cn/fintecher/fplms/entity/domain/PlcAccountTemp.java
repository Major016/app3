package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description  
 * @Author  liang
 * @Date 2020-12-15 16:07:35 
 */
@Data
@Entity
@Table (name ="plc_account_temp")
@org.hibernate.annotations.Table(appliesTo = "plc_account_temp",comment = "账户中间表")
public class PlcAccountTemp  implements Serializable {

	private static final long serialVersionUID =  3751843270365888983L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
   	@Column(columnDefinition = "bigint(20) comment 'null'")
	private Long id;

	@ApiModelProperty("用户编号")
	@Column(columnDefinition = "varchar(60) comment '用户编号'")
	private String userId;

	@ApiModelProperty("批次号")
   	@Column(columnDefinition = "varchar(25) comment '批次号'")
	private String batchNo;

	@ApiModelProperty("客户编号")
   	@Column(columnDefinition = "varchar(40) comment '客户编号'")
	private String personalNo;

	@ApiModelProperty("产品类型")
   	@Column(columnDefinition = "varchar(25) comment '产品类型'")
	private String productType;

	@ApiModelProperty("产品编号")
   	@Column(columnDefinition = "varchar(40) comment '产品编号'")
	private String productNo;

	@ApiModelProperty("产品渠道")
   	@Column(columnDefinition = "varchar(25) comment '产品渠道'")
	private String productChannel;

	@ApiModelProperty("账户编号")
   	@Column(columnDefinition = "varchar(100) comment '账户编号'")
	private String accountNo;

	@ApiModelProperty("入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER")
   	@Column(columnDefinition = "varchar(25) comment '入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER'")
	private String reasonCode;

	@ApiModelProperty("应还未还日期-用于计算逾期期数")
	@Column(columnDefinition = "date comment '应还未还日期-用于计算逾期期数'")
	private Date overdueDate;

	@ApiModelProperty("账单日")
   	@Column(columnDefinition = "date comment '账单日'")
	private Date billDate;

	@ApiModelProperty("应还款日")
   	@Column(columnDefinition = "date comment '应还款日'")
	private Date payDate;

	@ApiModelProperty("上一个账单日")
   	@Column(columnDefinition = "date comment '上一个账单日'")
	private Date preBillDate;

	@ApiModelProperty("下一个账单日")
   	@Column(columnDefinition = "date comment '下一个账单日'")
	private Date nextBillDate;

	@ApiModelProperty("上一个应还款日")
   	@Column(columnDefinition = "date comment '上一个应还款日'")
	private Date prePayDate;

	@ApiModelProperty("下一个应还款日")
   	@Column(columnDefinition = "date comment '下一个应还款日'")
	private Date nextPayDate;

	@ApiModelProperty("当前逾期阶段")
   	@Column(columnDefinition = "varchar(10) comment '当前逾期阶段'")
	private String overdueStage;

	@ApiModelProperty("24个月还款评等")
   	@Column(columnDefinition = "varchar(25) comment '24个月还款评等'")
	private String repayRating;

	@ApiModelProperty("逾期贷款笔数")
   	@Column(columnDefinition = "int(4) comment '逾期贷款笔数'")
	private Integer overdueLoans;

	@ApiModelProperty("绑定扣款卡号 多个用｜分隔")
   	@Column(columnDefinition = "varchar(100) comment '绑定扣款卡号 多个用｜分隔'")
	private String deductionCardNumber;

	@ApiModelProperty("绑定默认扣款卡号")
	@Column(columnDefinition = "varchar(30) comment '绑定默认扣款卡号'")
	private String defaultCardNumber;

	@ApiModelProperty("扣款卡银行")
   	@Column(columnDefinition = "varchar(25) comment '扣款卡银行'")
	private String deductionCardBank;

	@ApiModelProperty("是否有关联扣款卡")
   	@Column(columnDefinition = "varchar(2) comment '是否有关联扣款卡'")
	private String deductionCardFlag;

	@ApiModelProperty("代还卡号")
   	@Column(columnDefinition = "varchar(25) comment '代还卡号'")
	private String replaceCardNumber;

	@ApiModelProperty("动账监听标记")
   	@Column(columnDefinition = "varchar(10) comment '动账监听标记'")
	private String monitorFlag;

	@ApiModelProperty("账户风险管控码（系统账务类）")
   	@Column(columnDefinition = "varchar(25) comment '账户风险管控码（系统账务类）'")
	private String riskControlCode;

	@ApiModelProperty("账户风险管控码（系统账务类）维护时间")
   	@Column(columnDefinition = "datetime comment '账户风险管控码（系统账务类）维护时间'")
	private Date riskControlUpdateTime;

	@ApiModelProperty("前账户风险管控码（系统账务类）")
   	@Column(columnDefinition = "varchar(25) comment '前账户风险管控码（系统账务类）'")
	private String preRiskControlCode;

	@ApiModelProperty("前账户风险管控码（系统账务类）维护时间")
   	@Column(columnDefinition = "datetime comment '前账户风险管控码（系统账务类）维护时间'")
	private Date preRiskControlUpdateTime;

	@ApiModelProperty("账户风险状态字")
   	@Column(columnDefinition = "varchar(10) comment '账户风险状态字'")
	private String riskStatus;

	@ApiModelProperty("账户风险状态字最近更新日期")
   	@Column(columnDefinition = "date comment '账户风险状态字最近更新日期'")
	private Date riskStatusUpdateDate;

	@ApiModelProperty("账户风险状态字最近更新经办")
   	@Column(columnDefinition = "varchar(10) comment '账户风险状态字最近更新经办'")
	private String riskStatusUpdateAgent;

	@ApiModelProperty("账户风险状态字更新原因")
   	@Column(columnDefinition = "varchar(50) comment '账户风险状态字更新原因'")
	private String riskStatusUpdateReason;

	@ApiModelProperty("账户计划余额")
   	@Column(columnDefinition = "decimal(20,5) comment '账户计划余额'")
	private BigDecimal planBalance;

	@ApiModelProperty("账户总金额")
   	@Column(columnDefinition = "decimal(20,5) comment '账户总金额'")
	private BigDecimal caseMoney;

	@ApiModelProperty("账户小金额标识")
   	@Column(columnDefinition = "varchar(2) comment '账户小金额标识'")
	private String smallAmountFlag;

	@ApiModelProperty("本金余额")
   	@Column(columnDefinition = "decimal(20,5) comment '本金余额'")
	private BigDecimal capitalBalance;

	@ApiModelProperty("利息余额")
   	@Column(columnDefinition = "decimal(20,5) comment '利息余额'")
	private BigDecimal interestBalance;

	@ApiModelProperty("罚息余额")
   	@Column(columnDefinition = "decimal(20,5) comment '罚息余额'")
	private BigDecimal fineBalance;

	@ApiModelProperty("复利余额")
   	@Column(columnDefinition = "decimal(20,5) comment '复利余额'")
	private BigDecimal compoundBalance;

	@ApiModelProperty("其他费用余额")
   	@Column(columnDefinition = "decimal(20,5) comment '其他费用余额'")
	private BigDecimal otherFeeBalance;

	@ApiModelProperty("应还金额")
   	@Column(columnDefinition = "decimal(20,5) comment '应还金额'")
	private BigDecimal shouldRepayAmount;

	@ApiModelProperty("最低应还金额")
   	@Column(columnDefinition = "decimal(20,5) comment '最低应还金额'")
	private BigDecimal minShouldRepayAmount;

	@ApiModelProperty("逾期金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期金额'")
	private BigDecimal overdueAmount;

	@ApiModelProperty("逾期最低应还金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期最低应还金额'")
	private BigDecimal minOverdueAmount;

	@ApiModelProperty("逾期本金")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期本金'")
	private BigDecimal overdueCapital;

	@ApiModelProperty("逾期利息")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期利息'")
	private BigDecimal overdueInterest;

	@ApiModelProperty("逾期罚息")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期罚息'")
	private BigDecimal overdueFine;

	@ApiModelProperty("逾期复利")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期复利'")
	private BigDecimal overdueCompound;

	@ApiModelProperty("逾期其他费用")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期其他费用'")
	private BigDecimal overdueOtherFee;

	@ApiModelProperty("逾期1-30天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期1-30天金额'")
	private BigDecimal m1Amount;

	@ApiModelProperty("逾期31-60天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期31-60天金额'")
	private BigDecimal m2Amount;

	@ApiModelProperty("逾期61-90天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期61-90天金额'")
	private BigDecimal m3Amount;

	@ApiModelProperty("逾期91-120天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期91-120天金额'")
	private BigDecimal m4Amount;

	@ApiModelProperty("逾期120-150天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期120-150天金额'")
	private BigDecimal m5Amount;

	@ApiModelProperty("逾期150-180天金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期150-180天金额'")
	private BigDecimal m6Amount;

	@ApiModelProperty("逾期180天以上金额")
   	@Column(columnDefinition = "decimal(20,5) comment '逾期180天以上金额'")
	private BigDecimal afterM6Amount;

	@ApiModelProperty("最近一次还款日期")
   	@Column(columnDefinition = "datetime comment '最近一次还款日期'")
	private Date latelyPayDate;

	@ApiModelProperty("最近一次还款金额")
   	@Column(columnDefinition = "decimal(20,5) comment '最近一次还款金额'")
	private BigDecimal latelyPayAmount;

	@ApiModelProperty("纯息费标识")
   	@Column(columnDefinition = "varchar(10) comment '纯息费标识'")
	private String netInterestFlag;

	@ApiModelProperty("历史最高逾期阶段")
   	@Column(columnDefinition = "varchar(10) comment '历史最高逾期阶段'")
	private String historyMaxOverdueStage;

	@ApiModelProperty("历史最高逾期阶段标识")
   	@Column(columnDefinition = "varchar(255) comment '历史最高逾期阶段标识'")
	private String historyMaxOverdueStageFlag;

	@ApiModelProperty("历史最高逾期阶段逾期金额")
   	@Column(columnDefinition = "decimal(20,5) comment '历史最高逾期阶段逾期金额'")
	private BigDecimal historyMaxOverdueAmount;

	@Column(columnDefinition = "int(4) comment '账户历史逾期最大天数'")
	@ApiModelProperty("历史最大逾期天数")
	private Integer historyMaxOverdueDays;

	@ApiModelProperty("账户下借据笔数(历史)")
   	@Column(columnDefinition = "int(4) comment '账户下借据笔数(历史)'")
	private Integer totalLoans;

	@ApiModelProperty("账户下有余额借据笔数")
   	@Column(columnDefinition = "int(4) comment '账户下有余额借据笔数'")
	private Integer balanceLoans;

	@ApiModelProperty("账户下延滞借据笔数")
   	@Column(columnDefinition = "int(4) comment '账户下延滞借据笔数'")
	private Integer delayLoans;

	@ApiModelProperty("首次逾期M2阶段日期")
   	@Column(columnDefinition = "datetime comment '首次逾期M2阶段日期'")
	private Date firstOverdueM2Date;

	@ApiModelProperty("首次逾期M2时金额")
   	@Column(columnDefinition = "decimal(20,5) comment '首次逾期M2时金额'")
	private BigDecimal firstOverdueM2Amount;

	@ApiModelProperty("首次逾期M3阶段日期")
   	@Column(columnDefinition = "datetime comment '首次逾期M3阶段日期'")
	private Date firstOverdueM3Date;

	@ApiModelProperty("首次逾期M3时金额")
   	@Column(columnDefinition = "decimal(20,5) comment '首次逾期M3时金额'")
	private BigDecimal firstOverdueM3Amount;

	@ApiModelProperty("首次逾期M7阶段日期")
   	@Column(columnDefinition = "datetime comment '首次逾期M7阶段日期'")
	private Date firstOverdueM7Date;

	@ApiModelProperty("首次逾期M7时金额")
   	@Column(columnDefinition = "decimal(20,5) comment '首次逾期M7时金额'")
	private BigDecimal firstOverdueM7Amount;

	@ApiModelProperty("逾期天数")
   	@Column(columnDefinition = "int(4) comment '逾期天数'")
	private Integer overdueDays;

	@ApiModelProperty("担保类型")
   	@Column(columnDefinition = "varchar(10) comment '担保类型'")
	private String guarantyType;

	@ApiModelProperty("担保物")
   	@Column(columnDefinition = "varchar(100) comment '担保物'")
	private String guaranty;

	@ApiModelProperty("担保人姓名")
   	@Column(columnDefinition = "varchar(100) comment '担保人姓名'")
	private String guaranteeName;

	@ApiModelProperty("担保人证件号")
   	@Column(columnDefinition = "varchar(25) comment '担保人证件号'")
	private String guaranteeIdCard;

	@ApiModelProperty("担保人客户号")
   	@Column(columnDefinition = "varchar(40) comment '担保人客户号'")
	private String guaranteeNo;

	@ApiModelProperty("担保人联系方式")
   	@Column(columnDefinition = "varchar(25) comment '担保人联系方式'")
	private String guaranteePhone;

	@ApiModelProperty("担保人地址")
   	@Column(columnDefinition = "varchar(255) comment '担保人地址'")
	private String guaranteeAdress;

	@ApiModelProperty("担保额度")
   	@Column(columnDefinition = "decimal(20,5) comment '担保额度'")
	private BigDecimal quarantyLimit;

	@ApiModelProperty("授信合同号")
   	@Column(columnDefinition = "varchar(40) comment '授信合同号'")
	private String contractNumber;

	@ApiModelProperty("授信额度")
   	@Column(columnDefinition = "decimal(20,5) comment '授信额度'")
	private BigDecimal creditLimit;

	@ApiModelProperty("当前额度")
   	@Column(columnDefinition = "decimal(20,5) comment '当前额度'")
	private BigDecimal currentLimit;

	@ApiModelProperty("已用额度")
   	@Column(columnDefinition = "decimal(20,5) comment '已用额度'")
	private BigDecimal usedLimit;

	@ApiModelProperty("可用额度")
   	@Column(columnDefinition = "decimal(20,5) comment '可用额度'")
	private BigDecimal availableLimit;

	@ApiModelProperty("应还额度使用率")
   	@Column(columnDefinition = "int(3) comment '应还额度使用率'")
	private Integer shouldRepayLimitRate;

	@ApiModelProperty("总额度使用率")
   	@Column(columnDefinition = "int(3) comment '总额度使用率'")
	private Integer totalLimitRate;

	@ApiModelProperty("首次使用日期")
   	@Column(columnDefinition = "datetime comment '首次使用日期'")
	private Date firstUseDate;

	@ApiModelProperty("历史延滞标记")
   	@Column(columnDefinition = "varchar(2) comment '历史延滞标记'")
	private String historyDelayFlag;

	@ApiModelProperty("近6个月逾期还款次数")
   	@Column(columnDefinition = "int(3) comment '近6个月逾期还款次数'")
	private Integer halfYearRepayTimes;

	@ApiModelProperty("转呆月份")
   	@Column(columnDefinition = "int(3) comment '转呆月份'")
	private Integer firstM7Months;

	@ApiModelProperty("本次出账天数")
   	@Column(columnDefinition = "int(3) comment '本次出账天数'")
	private Integer outDays;

	@ApiModelProperty("本次出账日M-LEVEL")
   	@Column(columnDefinition = "varchar(10) comment '本次出账日M-LEVEL'")
	private String outDateStage;

	@ApiModelProperty("从未还款标记")
   	@Column(columnDefinition = "varchar(10) comment '从未还款标记'")
	private String noRepayFlag;

	@ApiModelProperty(value = "创建时间")
	@Column(columnDefinition = "datetime comment '创建时间'")
	private Date timeCreated;

	@ApiModelProperty(value = "修改时间")
	@Column(columnDefinition = "datetime comment '修改时间'")
	private Date timeModified;

	@ApiModelProperty("未到期金额")
	@Column(columnDefinition = "decimal(20,5) comment '未到期金额'")
	private BigDecimal undueAmount;

	@Column(columnDefinition = "varchar(100) comment '产品名称'")
	@ApiModelProperty(notes = "产品名称")
	private String productName;

	@Override
	public String toString() {
		return "{" +
					"id='" + id + '\'' +
					"batchNo='" + batchNo + '\'' +
					"personalNo='" + personalNo + '\'' +
					"productType='" + productType + '\'' +
					"productNo='" + productNo + '\'' +
					"productChannel='" + productChannel + '\'' +
					"accountNo='" + accountNo + '\'' +
					"reasonCode='" + reasonCode + '\'' +
					"billDate='" + billDate + '\'' +
					"payDate='" + payDate + '\'' +
					"preBillDate='" + preBillDate + '\'' +
					"nextBillDate='" + nextBillDate + '\'' +
					"prePayDate='" + prePayDate + '\'' +
					"nextPayDate='" + nextPayDate + '\'' +
					"overdueStage='" + overdueStage + '\'' +
					"repayRating='" + repayRating + '\'' +
					"overdueLoans='" + overdueLoans + '\'' +
					"deductionCardNumber='" + deductionCardNumber + '\'' +
					"deductionCardBank='" + deductionCardBank + '\'' +
					"deductionCardFlag='" + deductionCardFlag + '\'' +
					"replaceCardNumber='" + replaceCardNumber + '\'' +
					"monitorFlag='" + monitorFlag + '\'' +
					"riskControlCode='" + riskControlCode + '\'' +
					"riskControlUpdateTime='" + riskControlUpdateTime + '\'' +
					"preRiskControlCode='" + preRiskControlCode + '\'' +
					"preRiskControlUpdateTime='" + preRiskControlUpdateTime + '\'' +
					"riskStatus='" + riskStatus + '\'' +
					"riskStatusUpdateDate='" + riskStatusUpdateDate + '\'' +
					"riskStatusUpdateAgent='" + riskStatusUpdateAgent + '\'' +
					"riskStatusUpdateReason='" + riskStatusUpdateReason + '\'' +
					"planBalance='" + planBalance + '\'' +
					"caseMoney='" + caseMoney + '\'' +
					"smallAmountFlag='" + smallAmountFlag + '\'' +
					"capitalBalance='" + capitalBalance + '\'' +
					"interestBalance='" + interestBalance + '\'' +
					"fineBalance='" + fineBalance + '\'' +
					"compoundBalance='" + compoundBalance + '\'' +
					"otherFeeBalance='" + otherFeeBalance + '\'' +
					"shouldRepayAmount='" + shouldRepayAmount + '\'' +
					"minShouldRepayAmount='" + minShouldRepayAmount + '\'' +
					"overdueAmount='" + overdueAmount + '\'' +
					"minOverdueAmount='" + minOverdueAmount + '\'' +
					"overdueCapital='" + overdueCapital + '\'' +
					"overdueInterest='" + overdueInterest + '\'' +
					"overdueFine='" + overdueFine + '\'' +
					"overdueCompound='" + overdueCompound + '\'' +
					"overdueOtherFee='" + overdueOtherFee + '\'' +
					"m1Amount='" + m1Amount + '\'' +
					"m2Amount='" + m2Amount + '\'' +
					"m3Amount='" + m3Amount + '\'' +
					"m4Amount='" + m4Amount + '\'' +
					"m5Amount='" + m5Amount + '\'' +
					"m6Amount='" + m6Amount + '\'' +
					"afterM6Amount='" + afterM6Amount + '\'' +
					"latelyPayDate='" + latelyPayDate + '\'' +
					"latelyPayAmount='" + latelyPayAmount + '\'' +
					"netInterestFlag='" + netInterestFlag + '\'' +
					"historyMaxOverdueStage='" + historyMaxOverdueStage + '\'' +
					"historyMaxOverdueStageFlag='" + historyMaxOverdueStageFlag + '\'' +
					"historyMaxOverdueAmount='" + historyMaxOverdueAmount + '\'' +
					"totalLoans='" + totalLoans + '\'' +
					"balanceLoans='" + balanceLoans + '\'' +
					"delayLoans='" + delayLoans + '\'' +
					"firstOverdueM2Date='" + firstOverdueM2Date + '\'' +
					"firstOverdueM2Amount='" + firstOverdueM2Amount + '\'' +
					"firstOverdueM3Date='" + firstOverdueM3Date + '\'' +
					"firstOverdueM3Amount='" + firstOverdueM3Amount + '\'' +
					"firstOverdueM7Date='" + firstOverdueM7Date + '\'' +
					"firstOverdueM7Amount='" + firstOverdueM7Amount + '\'' +
					"overdueDays='" + overdueDays + '\'' +
					"guarantyType='" + guarantyType + '\'' +
					"guaranty='" + guaranty + '\'' +
					"guaranteeName='" + guaranteeName + '\'' +
					"guaranteeIdCard='" + guaranteeIdCard + '\'' +
					"guaranteeNo='" + guaranteeNo + '\'' +
					"guaranteePhone='" + guaranteePhone + '\'' +
					"guaranteeAdress='" + guaranteeAdress + '\'' +
					"quarantyLimit='" + quarantyLimit + '\'' +
					"contractNumber='" + contractNumber + '\'' +
					"creditLimit='" + creditLimit + '\'' +
					"currentLimit='" + currentLimit + '\'' +
					"usedLimit='" + usedLimit + '\'' +
					"availableLimit='" + availableLimit + '\'' +
					"shouldRepayLimitRate='" + shouldRepayLimitRate + '\'' +
					"totalLimitRate='" + totalLimitRate + '\'' +
					"firstUseDate='" + firstUseDate + '\'' +
					"historyDelayFlag='" + historyDelayFlag + '\'' +
					"halfYearRepayTimes='" + halfYearRepayTimes + '\'' +
					"firstM7Months='" + firstM7Months + '\'' +
					"outDays='" + outDays + '\'' +
					"outDateStage='" + outDateStage + '\'' +
					"noRepayFlag='" + noRepayFlag + '\'' +
				'}';
	}

}
