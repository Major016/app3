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
 * @Date 2020-12-15 16:07:45 
 */
@Data
@Entity
@Table(name ="plc_loan_temp")
@org.hibernate.annotations.Table(appliesTo = "plc_loan_temp",comment = "借据中间表")
public class PlcLoanTemp  implements Serializable {

	private static final long serialVersionUID =  3139610375658838285L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
   	@Column(columnDefinition = "bigint(20) comment 'null'")
	private Long id;

	@ApiModelProperty("账号编号")
   	@Column(columnDefinition = "varchar(100) comment '账号编号'")
	private String accountNo;

	@ApiModelProperty("入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER")
   	@Column(columnDefinition = "varchar(25) comment '入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER'")
	private String reasonCode;

	@ApiModelProperty("批次号")
   	@Column(columnDefinition = "varchar(40) comment '批次号'")
	private String batchNo;

	@ApiModelProperty("客户编号")
   	@Column(columnDefinition = "varchar(40) comment '客户编号'")
	private String personalNo;

	@ApiModelProperty("产品编号")
   	@Column(columnDefinition = "varchar(40) comment '产品编号'")
	private String productNo;

	@ApiModelProperty("产品版本号")
   	@Column(columnDefinition = "varchar(40) comment '产品版本号'")
	private String productVersion;

	@ApiModelProperty("借据号")
   	@Column(columnDefinition = "varchar(40) comment '借据号'")
	private String loanNo;

	@ApiModelProperty("授信合同号")
   	@Column(columnDefinition = "varchar(40) comment '授信合同号'")
	private String contractNumber;

	@ApiModelProperty("应还未还日期-用于计算逾期期数")
	@Column(columnDefinition = "date comment '应还未还日期-用于计算逾期期数'")
	private Date overdueDate;

	@ApiModelProperty("贷款日期")
   	@Column(columnDefinition = "date comment '贷款日期'")
	private Date loanDate;

	@ApiModelProperty("贷款本金")
   	@Column(columnDefinition = "decimal(20,5) comment '贷款本金'")
	private BigDecimal loanCapital;

	@ApiModelProperty("贷款总期数")
   	@Column(columnDefinition = "int(4) comment '贷款总期数'")
	private Integer totalPeriods;

	@ApiModelProperty("贷款期限")
   	@Column(columnDefinition = "varchar(25) comment '贷款期限'")
	private String loanTerm;

	@ApiModelProperty("未还本金")
   	@Column(columnDefinition = "decimal(20,5) comment '未还本金'")
	private BigDecimal noRepayCapital;

	@ApiModelProperty("已还本金")
   	@Column(columnDefinition = "decimal(20,5) comment '已还本金'")
	private BigDecimal repaidCapital;

	@ApiModelProperty("当前逾期阶段")
   	@Column(columnDefinition = "varchar(10) comment '当前逾期阶段'")
	private String overdueStage;

	@ApiModelProperty("逾期天数")
   	@Column(columnDefinition = "int(4) comment '逾期天数'")
	private Integer overdueDays;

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

	@ApiModelProperty(value = "创建时间")
	@Column(columnDefinition = "datetime comment '创建时间'")
	private Date timeCreated;

	@ApiModelProperty(value = "修改时间")
	@Column(columnDefinition = "datetime comment '修改时间'")
	private Date timeModified;

	@Override
	public String toString() {
		return "{" +
					"id='" + id + '\'' +
					"accountNo='" + accountNo + '\'' +
					"reasonCode='" + reasonCode + '\'' +
					"batchNo='" + batchNo + '\'' +
					"personalNo='" + personalNo + '\'' +
					"productNo='" + productNo + '\'' +
					"productVersion='" + productVersion + '\'' +
					"loanNo='" + loanNo + '\'' +
					"contractNumber='" + contractNumber + '\'' +
					"loanDate='" + loanDate + '\'' +
					"loanCapital='" + loanCapital + '\'' +
					"totalPeriods='" + totalPeriods + '\'' +
					"loanTerm='" + loanTerm + '\'' +
					"noRepayCapital='" + noRepayCapital + '\'' +
					"repaidCapital='" + repaidCapital + '\'' +
					"overdueStage='" + overdueStage + '\'' +
					"overdueDays='" + overdueDays + '\'' +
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
				'}';
	}

}
