package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

/**
 * @Author: jian.li
 * @Description: 客户信息
 * @Date 2018/9/6
 */
@Data
@Entity
@Table(name = "plc_personal")
@org.hibernate.annotations.Table(appliesTo = "plc_personal",comment = "客户信息表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Personal implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty("客户信息id")
    @Column(columnDefinition = "bigint(20) comment '客户信息id'")
    private Long id;

    @ApiModelProperty("用户编号")
    @Column(columnDefinition = "varchar(60) comment '用户编号'")
    private String userId;

    @ApiModelProperty(value = "公司CODE")
    @Column(columnDefinition = "varchar(10) comment '公司CODE'")
    private String companyCode;

    @Column(columnDefinition = "varchar(10) comment '客户类型 个人｜企业'")
    @ExcelAnno(cellName = "客户类型 个人｜企业", fieldDataType = ExcelAnno.FieldDataType.ENUM, fieldType = ExcelAnno.FieldType.PERSONAL)
    @ApiModelProperty(value = "客户类型 个人｜企业")
    @Enumerated(EnumType.STRING)
    private PersonalType personalType;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "personal_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "null"))
    private Set<PersonalContact> personalContacts;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "personal_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "null"))
    private Set<PersonalAddress> personalAddresses;

    @OneToOne(targetEntity = EnterpriseInfo.class)
    @JoinColumn(name = "enterprise_id", referencedColumnName = "id")
    private EnterpriseInfo enterpriseInfo;

    @Column(columnDefinition = "varchar(20) comment '证件类型'")
    @ExcelAnno(cellName = "证件类型", fieldDataType = ExcelAnno.FieldDataType.ENUM, fieldType = ExcelAnno.FieldType.PERSONAL)
    @ApiModelProperty(value = "证件类型")
    @Enumerated(EnumType.STRING)
    private PersonalIdType idType;

    @Column(columnDefinition = "varchar(10) comment '性别'")
    @ExcelAnno(cellName = "性别", fieldDataType = ExcelAnno.FieldDataType.ENUM, fieldType = ExcelAnno.FieldType.PERSONAL)
    @ApiModelProperty(value = "性别")
    @Enumerated(EnumType.STRING)
    private Sex sex;

    @Column(columnDefinition = "varchar(40) comment '学历'")
    @ExcelAnno(cellName = "学历", fieldDataType = ExcelAnno.FieldDataType.ENUM, fieldType = ExcelAnno.FieldType.PERSONAL)
    @ApiModelProperty(value = "学历")
    @Enumerated(EnumType.STRING)
    private Education education;

    @Column(columnDefinition = "varchar(50) comment '婚姻状况'")
    @ExcelAnno(cellName = "婚姻状况", fieldDataType = ExcelAnno.FieldDataType.ENUM, fieldType = ExcelAnno.FieldType.PERSONAL)
    @ApiModelProperty(value = "婚姻状况")
    @Enumerated(EnumType.STRING)
    private Marital marital;

    @ApiModelProperty(value = "客户层标签")
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(name = "plc_personal_tag", joinColumns = @JoinColumn(name = "personal_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<UserTag> userTags;

    @Column(columnDefinition = "varchar(10) COMMENT '风险状态'")
    @ApiModelProperty(value = "风险状态")
    @Enumerated(EnumType.STRING)
    private CommonFlag riskFlag;

    @Column(columnDefinition = "varchar(5) comment '是否有微信号'")
    @ApiModelProperty("是否有微信号")
    @Enumerated(EnumType.STRING)
    private CommonFlag wechatNoFlag = CommonFlag.YES;

    @Column(columnDefinition = "varchar(5) comment '是否有EMAIL'")
    @ApiModelProperty("是否有EMAIL")
    @Enumerated(EnumType.STRING)
    private CommonFlag emailFlag = CommonFlag.YES;

    @ApiModelProperty("个人编号或企业编号")
    @Column(columnDefinition = "varchar(40) comment '个人编号或企业编号'")
    private String personalNo;

    @ApiModelProperty("个人姓名或企业名称")
    @Column(columnDefinition = "varchar(100) comment '个人姓名或企业名称'")
    private String personalName;

    @ApiModelProperty("证件号码")
    @Column(columnDefinition = "varchar(100) comment '证件号码'")
    private String idCard;

    @ApiModelProperty("英文名")
    @Column(columnDefinition = "varchar(60) comment '英文名'")
    private String englishName;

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

    @ApiModelProperty("住房情况")
    @Column(columnDefinition = "varchar(10) comment '住房情况'")
    private String houseType;

    @ApiModelProperty("家庭电话区号")
    @Column(columnDefinition = "varchar(25) comment '家庭电话区号'")
    private String localPhoneAreaCode;

    @ApiModelProperty("家庭电话")
    @Column(columnDefinition = "varchar(25) comment '家庭电话'")
    private String localPhone;

    @ApiModelProperty("家庭地址城市")
    @Column(columnDefinition = "varchar(25) comment '家庭地址城市'")
    private String localAddressCity;

    @ApiModelProperty("单位电话区号")
    @Column(columnDefinition = "varchar(25) comment '单位电话区号'")
    private String companyPhoneAreaCode;

    @ApiModelProperty("单位电话")
    @Column(columnDefinition = "varchar(25) comment '单位电话'")
    private String companyPhone;

    @ApiModelProperty("单位地址城市")
    @Column(columnDefinition = "varchar(25) comment '单位地址城市'")
    private String companyAddressCity;

    @ApiModelProperty("户籍电话区号")
    @Column(columnDefinition = "varchar(25) comment '户籍电话区号'")
    private String registerPhoneAreaCode;

    @ApiModelProperty("户籍电话")
    @Column(columnDefinition = "varchar(25) comment '户籍电话'")
    private String registerPhone;

    @ApiModelProperty("户籍地址城市")
    @Column(columnDefinition = "varchar(25) comment '户籍地址城市'")
    private String registerAddressCity;

    @ApiModelProperty("我行储蓄户标记")
    @Column(columnDefinition = "varchar(10) comment '我行储蓄户标记'")
    private String depositAccountFlag;

    @ApiModelProperty("最近一次还款日期")
    @Column(columnDefinition = "date comment '最近一次还款日期'")
    private Date latelyPayDate;

    @ApiModelProperty("最近一次还款金额")
    @Column(columnDefinition = "decimal(19,2) comment '最近一次还款金额'")
    private BigDecimal latelyPayAmount;

    @ApiModelProperty("总账户数")
    @Column(columnDefinition = "int(4) comment '总账户数'")
    private Integer totalAccounts;

    @ApiModelProperty("归并账户数")
    @Column(columnDefinition = "int(4) comment '归并账户数'")
    private Integer mergeAccounts;

    @ApiModelProperty("归并余额大于零账户数")
    @Column(columnDefinition = "int(4) comment '归并余额大于零账户数'")
    private Integer mergeGreZeroAccounts;

    @ApiModelProperty("纯息费标记")
    @Column(columnDefinition = "varchar(10) comment '纯息费标记'")
    private String netInterestFlag;

    @ApiModelProperty("客户归并延滞阶段(不带M)")
    @Column(columnDefinition = "int(4) comment '客户归并延滞阶段(不带M)'")
    private Integer overduePeriod;

    @ApiModelProperty("客户归并总金额")
    @Column(columnDefinition = "decimal(20,5) comment '客户归并逾期总金额'")
    private BigDecimal caseMoney;

    @ApiModelProperty("客户归并逾期总金额")
    @Column(columnDefinition = "decimal(20,5) comment '客户归并逾期总金额'")
    private BigDecimal overdueAmount;

    @ApiModelProperty("归并延滞最高账户编号")
    @Column(columnDefinition = "varchar(40) comment '归并延滞最高账户编号'")
    private String delayMaxAccountNo;

    @ApiModelProperty("归并延滞最高账户类型")
    @Column(columnDefinition = "varchar(25) comment '归并延滞最高账户类型'")
    private String delayMaxAccountType;

    @ApiModelProperty("归并历史最高逾期阶段")
    @Column(columnDefinition = "varchar(10) comment '归并历史最高逾期阶段'")
    private String historyMaxOverdueStage;

    @ApiModelProperty("归并历史最高逾期期数")
    @Column(columnDefinition = "int(4) comment '归并历史最高逾期期数'")
    private Integer historyMaxOverduePeriod;

    @ApiModelProperty("邮箱 多个用｜分割")
    @Column(columnDefinition = "varchar(100) comment '邮箱 多个用｜分割'")
    private String email;

    @ApiModelProperty("微信号 多个用｜分隔")
    @Column(columnDefinition = "varchar(100) comment '微信号 多个用｜分隔'")
    private String wechat;

    @Column(columnDefinition = "varchar(30) COMMENT '手机号'")
    @ApiModelProperty(value = "手机号")
    private String  mobileNo;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) COMMENT '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(100) COMMENT '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
