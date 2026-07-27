package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 企业信息
 * Created by liang on 2020/12/05.
 */
@Data
@Entity
@Table(name = "plc_enterprise_info")
@org.hibernate.annotations.Table(appliesTo = "plc_enterprise_info",comment = "企业信息表")
public class EnterpriseInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("企业编号")
    @Column(columnDefinition = "varchar(40) comment '企业编号'")
    private String personalNo;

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
    @Column(columnDefinition = "decimal(19,2) comment '注册资本'")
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

    @ApiModelProperty("注册地所在城市")
    @Column(columnDefinition = "varchar(25) comment '注册地所在城市'")
    private String registeredCity;

    @ApiModelProperty("经营地所在城市")
    @Column(columnDefinition = "varchar(25) comment '经营地所在城市'")
    private String businessCity;

    @ApiModelProperty("核心企业编号")
    @Column(columnDefinition = "varchar(40) comment '核心企业编号'")
    private String coreEnterpriseNo;

    @ApiModelProperty("核心企业名称")
    @Column(columnDefinition = "varchar(100) comment '核心企业名称'")
    private String coreEnterpriseName;

    @ApiModelProperty("核心企业地址")
    @Column(columnDefinition = "varchar(255) comment '核心企业地址'")
    private String coreEnterpriseAdress;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;
}
