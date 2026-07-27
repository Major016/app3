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
 * @Date 2020-12-15 16:08:15 
 */
@Data
@Entity
@Table (name ="plc_personal_temp")
@org.hibernate.annotations.Table(appliesTo = "plc_personal_temp",comment = "客户中间表")
public class PlcPersonalTemp  implements Serializable {

	private static final long serialVersionUID =  5672700083733552041L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
   	@Column(columnDefinition = "bigint(20) comment 'null'")
	private Long id;

	@ApiModelProperty("用户编号")
	@Column(columnDefinition = "varchar(60) comment '用户编号'")
	private String userId;

	@ApiModelProperty("批次号")
   	@Column(columnDefinition = "varchar(40) comment '批次号'")
	private String batchNo;

	@ApiModelProperty("客户类型 个人｜企业")
   	@Column(columnDefinition = "varchar(10) comment '客户类型 个人｜企业'")
	private String personalType;

	@ApiModelProperty("个人编号或企业编号")
   	@Column(columnDefinition = "varchar(40) comment '个人编号或企业编号'")
	private String personalNo;

	@ApiModelProperty("个人姓名或企业名称")
   	@Column(columnDefinition = "varchar(100) comment '个人姓名或企业名称'")
	private String personalName;

	@ApiModelProperty("证件类型 身份证ID_CARD 企业统一码CREDIT_CODE")
   	@Column(columnDefinition = "varchar(50) comment '证件类型 身份证ID_CARD 企业统一码CREDIT_CODE'")
	private String idType;

	@ApiModelProperty("证件号码")
   	@Column(columnDefinition = "varchar(100) comment '证件号码'")
	private String idCard;

	@ApiModelProperty("英文名")
   	@Column(columnDefinition = "varchar(60) comment '英文名'")
	private String englishName;

	@ApiModelProperty("性别")
   	@Column(columnDefinition = "varchar(50) comment '性别'")
	private String sex;

	@ApiModelProperty("生日")
   	@Column(columnDefinition = "date comment '生日'")
	private Date birthday;

	@ApiModelProperty("国籍")
   	@Column(columnDefinition = "varchar(50) comment '国籍'")
	private String nationality;

	@ApiModelProperty("语言")
   	@Column(columnDefinition = "varchar(40) comment '语言'")
	private String language;

	@ApiModelProperty("民族")
   	@Column(columnDefinition = "varchar(40) comment '民族'")
	private String nation;

	@ApiModelProperty("学历")
   	@Column(columnDefinition = "varchar(50) comment '学历'")
	private String education;

	@ApiModelProperty("毕业院校")
   	@Column(columnDefinition = "varchar(30) comment '毕业院校'")
	private String graduateSchool;

	@ApiModelProperty("入学时间")
   	@Column(columnDefinition = "datetime comment '入学时间'")
	private Date enrollmentTime;

	@ApiModelProperty("毕业时间")
   	@Column(columnDefinition = "datetime comment '毕业时间'")
	private Date graduationTime;

	@ApiModelProperty("收入")
   	@Column(columnDefinition = "varchar(20) comment '收入'")
	private String income;

	@ApiModelProperty("身份证归属地")
   	@Column(columnDefinition = "varchar(255) comment '身份证归属地'")
	private String idCardAddress;

	@ApiModelProperty("手机号归属地")
   	@Column(columnDefinition = "varchar(255) comment '手机号归属地'")
	private String mobileNoAddress;

	@ApiModelProperty("IP归属地")
   	@Column(columnDefinition = "varchar(255) comment 'IP归属地'")
	private String ipAddress;

	@ApiModelProperty("在网状态")
   	@Column(columnDefinition = "varchar(25) comment '在网状态'")
	private String onlineStatus;

	@ApiModelProperty("客户等级")
   	@Column(columnDefinition = "varchar(10) comment '客户等级'")
	private String personalRank;

	@ApiModelProperty("往来年月")
   	@Column(columnDefinition = "datetime comment '往来年月'")
	private Date firstDate;

	@ApiModelProperty("往来月数")
   	@Column(columnDefinition = "int(4) comment '往来月数'")
	private Integer upMonths;

	@ApiModelProperty("单位名称")
   	@Column(columnDefinition = "varchar(100) comment '单位名称'")
	private String companyName;

	@ApiModelProperty("行业")
   	@Column(columnDefinition = "varchar(60) comment '行业'")
	private String industry;

	@ApiModelProperty("单位类型")
   	@Column(columnDefinition = "varchar(60) comment '单位类型'")
	private String companyType;

	@ApiModelProperty("职业等级")
   	@Column(columnDefinition = "varchar(60) comment '职业等级'")
	private String occupation;

	@ApiModelProperty("婚姻状况")
   	@Column(columnDefinition = "varchar(50) comment '婚姻状况'")
	private String marital;

	@ApiModelProperty("住房情况")
   	@Column(columnDefinition = "varchar(10) comment '住房情况'")
	private String houseType;

	@ApiModelProperty("家庭电话区号")
   	@Column(columnDefinition = "varchar(25) comment '家庭电话区号'")
	private String localPhoneAreaCode;

	@ApiModelProperty("家庭电话")
   	@Column(columnDefinition = "varchar(25) comment '家庭电话'")
	private String localPhone;

	@ApiModelProperty("单位电话区号")
   	@Column(columnDefinition = "varchar(25) comment '单位电话区号'")
	private String companyPhoneAreaCode;

	@ApiModelProperty("单位电话")
   	@Column(columnDefinition = "varchar(25) comment '单位电话'")
	private String companyPhone;

	@ApiModelProperty("户籍电话区号")
   	@Column(columnDefinition = "varchar(25) comment '户籍电话区号'")
	private String registerPhoneAreaCode;

	@ApiModelProperty("户籍电话")
   	@Column(columnDefinition = "varchar(25) comment '户籍电话'")
	private String registerPhone;

	@ApiModelProperty("我行储蓄户标记")
   	@Column(columnDefinition = "varchar(10) comment '我行储蓄户标记'")
	private String depositAccountFlag;

	@ApiModelProperty("是否有微信号")
   	@Column(columnDefinition = "varchar(5) comment '是否有微信号'")
	private String wechatNoFlag;

	@ApiModelProperty("是否有email")
   	@Column(columnDefinition = "varchar(5) comment '是否有email'")
	private String emailFlag;

	@ApiModelProperty("风险状态字")
   	@Column(columnDefinition = "varchar(10) comment '风险状态字'")
	private String riskFlag;

	@ApiModelProperty("最近一次还款日期")
   	@Column(columnDefinition = "date comment '最近一次还款日期'")
	private Date latelyPayDate;

	@ApiModelProperty("最近一次还款金额")
   	@Column(columnDefinition = "decimal(20,5) comment '最近一次还款金额'")
	private BigDecimal latelyPayAmount;

	@ApiModelProperty("总账户数")
   	@Column(columnDefinition = "int(4) comment '总账户数'")
	private Integer totalAccounts;

	@ApiModelProperty("归并账户数")
   	@Column(columnDefinition = "int(4) comment '归并账户数'")
	private Integer mergeAccounts;

	@ApiModelProperty("纯息费标记")
   	@Column(columnDefinition = "varchar(10) comment '纯息费标记'")
	private String netInterestFlag;

	@ApiModelProperty("归并延滞最高账户编号")
   	@Column(columnDefinition = "varchar(40) comment '归并延滞最高账户编号'")
	private String delayMaxAccountNo;

	@ApiModelProperty("归并延滞最高账户类型")
   	@Column(columnDefinition = "varchar(25) comment '归并延滞最高账户类型'")
	private String delayMaxAccountType;

	@ApiModelProperty("归并历史最高逾期阶段 ")
   	@Column(columnDefinition = "varchar(10) comment '归并历史最高逾期阶段 '")
	private String historyMaxOverdueStage;

	@ApiModelProperty("统一社会信用代码")
   	@Column(columnDefinition = "varchar(40) comment '统一社会信用代码'")
	private String creditCode;

	@ApiModelProperty("组织机构代码")
   	@Column(columnDefinition = "varchar(40) comment '组织机构代码'")
	private String orgCode;

	@ApiModelProperty("纳税人识别号")
   	@Column(columnDefinition = "varchar(40) comment '纳税人识别号'")
	private String texpayerId;

	@ApiModelProperty("企业成立日期")
   	@Column(columnDefinition = "datetime comment '企业成立日期'")
	private Date establishmentDate;

	@ApiModelProperty("执照起始时间")
   	@Column(columnDefinition = "datetime comment '执照起始时间'")
	private Date licenseStartTime;

	@ApiModelProperty("注册资本")
   	@Column(columnDefinition = "decimal(20,5) comment '注册资本'")
	private BigDecimal registeredCapital;

	@ApiModelProperty("工商注册时间")
   	@Column(columnDefinition = "datetime comment '工商注册时间'")
	private Date registrationTime;

	@ApiModelProperty("对公户银行卡号")
   	@Column(columnDefinition = "varchar(40) comment '对公户银行卡号'")
	private String publicBankCardNumber;

	@ApiModelProperty("对公户开户行名称")
   	@Column(columnDefinition = "varchar(100) comment '对公户开户行名称'")
	private String publicBankName;

	@ApiModelProperty("经营范围")
   	@Column(columnDefinition = "varchar(500) comment '经营范围'")
	private String businessScope;

	@ApiModelProperty("法人姓名")
   	@Column(columnDefinition = "varchar(25) comment '法人姓名'")
	private String legalName;

	@ApiModelProperty("法人身份证")
   	@Column(columnDefinition = "varchar(25) comment '法人身份证'")
	private String legalIdCard;

	@ApiModelProperty("法人性别")
   	@Column(columnDefinition = "varchar(10) comment '法人性别'")
	private String legalSex;

	@ApiModelProperty("法人银行卡号")
   	@Column(columnDefinition = "varchar(25) comment '法人银行卡号'")
	private String legalCardNumber;

	@ApiModelProperty("法人手机号")
   	@Column(columnDefinition = "varchar(25) comment '法人手机号'")
	private String legalMobileNo;

	@ApiModelProperty("核心企业编号")
   	@Column(columnDefinition = "varchar(40) comment '核心企业编号'")
	private String coreEnterpriseNo;

	@ApiModelProperty("核心企业名称")
   	@Column(columnDefinition = "varchar(100) comment '核心企业名称'")
	private String coreEnterpriseName;

	@ApiModelProperty("核心企业地址")
   	@Column(columnDefinition = "varchar(255) comment '核心企业地址'")
	private String coreEnterpriseAdress;

	@ApiModelProperty("手机号 多个用｜分割")
   	@Column(columnDefinition = "varchar(100) comment '手机号 多个用｜分割'")
	private String phone;

	@ApiModelProperty("邮箱 多个用｜分割")
   	@Column(columnDefinition = "varchar(100) comment '邮箱 多个用｜分割'")
	private String email;

	@ApiModelProperty("微信号 多个用｜分隔")
   	@Column(columnDefinition = "varchar(100) comment '微信号 多个用｜分隔'")
	private String wechat;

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
					"batchNo='" + batchNo + '\'' +
					"personalType='" + personalType + '\'' +
					"personalNo='" + personalNo + '\'' +
					"personalName='" + personalName + '\'' +
					"idType='" + idType + '\'' +
					"idCard='" + idCard + '\'' +
					"englishName='" + englishName + '\'' +
					"sex='" + sex + '\'' +
					"birthday='" + birthday + '\'' +
					"nationality='" + nationality + '\'' +
					"language='" + language + '\'' +
					"nation='" + nation + '\'' +
					"education='" + education + '\'' +
					"graduateSchool='" + graduateSchool + '\'' +
					"enrollmentTime='" + enrollmentTime + '\'' +
					"graduationTime='" + graduationTime + '\'' +
					"income='" + income + '\'' +
					"idCardAddress='" + idCardAddress + '\'' +
					"mobileNoAddress='" + mobileNoAddress + '\'' +
					"ipAddress='" + ipAddress + '\'' +
					"onlineStatus='" + onlineStatus + '\'' +
					"personalRank='" + personalRank + '\'' +
					"firstDate='" + firstDate + '\'' +
					"upMonths='" + upMonths + '\'' +
					"companyName='" + companyName + '\'' +
					"industry='" + industry + '\'' +
					"companyType='" + companyType + '\'' +
					"occupation='" + occupation + '\'' +
					"marital='" + marital + '\'' +
					"houseType='" + houseType + '\'' +
					"localPhoneAreaCode='" + localPhoneAreaCode + '\'' +
					"localPhone='" + localPhone + '\'' +
					"companyPhoneAreaCode='" + companyPhoneAreaCode + '\'' +
					"companyPhone='" + companyPhone + '\'' +
					"registerPhoneAreaCode='" + registerPhoneAreaCode + '\'' +
					"registerPhone='" + registerPhone + '\'' +
					"depositAccountFlag='" + depositAccountFlag + '\'' +
					"wechatNoFlag='" + wechatNoFlag + '\'' +
					"emailFlag='" + emailFlag + '\'' +
					"riskFlag='" + riskFlag + '\'' +
					"latelyPayDate='" + latelyPayDate + '\'' +
					"latelyPayAmount='" + latelyPayAmount + '\'' +
					"totalAccounts='" + totalAccounts + '\'' +
					"mergeAccounts='" + mergeAccounts + '\'' +
					"netInterestFlag='" + netInterestFlag + '\'' +
					"delayMaxAccountNo='" + delayMaxAccountNo + '\'' +
					"delayMaxAccountType='" + delayMaxAccountType + '\'' +
					"historyMaxOverdueStage='" + historyMaxOverdueStage + '\'' +
					"creditCode='" + creditCode + '\'' +
					"orgCode='" + orgCode + '\'' +
					"texpayerId='" + texpayerId + '\'' +
					"establishmentDate='" + establishmentDate + '\'' +
					"licenseStartTime='" + licenseStartTime + '\'' +
					"registeredCapital='" + registeredCapital + '\'' +
					"registrationTime='" + registrationTime + '\'' +
					"publicBankCardNumber='" + publicBankCardNumber + '\'' +
					"publicBankName='" + publicBankName + '\'' +
					"businessScope='" + businessScope + '\'' +
					"legalName='" + legalName + '\'' +
					"legalIdCard='" + legalIdCard + '\'' +
					"legalSex='" + legalSex + '\'' +
					"legalCardNumber='" + legalCardNumber + '\'' +
					"legalMobileNo='" + legalMobileNo + '\'' +
					"coreEnterpriseNo='" + coreEnterpriseNo + '\'' +
					"coreEnterpriseName='" + coreEnterpriseName + '\'' +
					"coreEnterpriseAdress='" + coreEnterpriseAdress + '\'' +
					"phone='" + phone + '\'' +
					"email='" + email + '\'' +
					"wechat='" + wechat + '\'' +
				'}';
	}

}
