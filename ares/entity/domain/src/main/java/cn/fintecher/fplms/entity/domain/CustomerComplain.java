package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Table(name = "plc_customer_complain")
@org.hibernate.annotations.Table(appliesTo = "plc_customer_complain",comment = "客诉表")
public class CustomerComplain {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("流水号")
    @Column(columnDefinition = "varchar(64) comment '流水号'")
    private String serialNo;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String custNo;

    @ApiModelProperty("客户姓名")
    @Column(columnDefinition = "varchar(128) comment '客户姓名'")
    private String custName;

    @ApiModelProperty(notes = "投诉人类型")
    @Column(columnDefinition = "varchar(16) comment '投诉人类型 ALL:所有 SELF:本人 NOT_SELF:非本人'")
    @Enumerated(EnumType.STRING)
    private ComplainPersonType complainPersonType;

    @ApiModelProperty("投诉人姓名")
    @Column(columnDefinition = "varchar(128) comment '投诉人姓名'")
    private String complainPersonName;

    @ApiModelProperty("联系电话")
    @Column(columnDefinition = "varchar(16) comment '联系电话'")
    private String contractPhone;

    @ApiModelProperty(notes = "投诉来源")
    @Column(columnDefinition = "varchar(16) comment '投诉来源 ALL:所有 BANK_SUPERVISE:银监 CUST_SERVICE:客服'")
    @Enumerated(EnumType.STRING)
    private ComplainSource complainSource;

    @ApiModelProperty(notes = "投诉类型")
    @Column(columnDefinition = "varchar(16) comment '投诉类型 ALL:所有 MANNER:态度类 SERVICE:服务类 CHARGE:收费类'")
    @Enumerated(EnumType.STRING)
    private ComplainType complainType;

    @ApiModelProperty(notes = "投诉模块")
    @Column(columnDefinition = "varchar(16) comment '投诉模块 电催 外包 法诉 AI 轻渠道'")
    @Enumerated(EnumType.STRING)
    private ComplainModule complainModule;

    @ApiModelProperty("被投诉人员")
    @Column(columnDefinition = "varchar(64) comment '被投诉人员'")
    private String complainedPerson;

    @ApiModelProperty("跟进情况")
    @Column(columnDefinition = "text comment '跟进情况'")
    private String followUp;

    @ApiModelProperty(notes = "处理状态")
    @Column(columnDefinition = "varchar(16) comment '处理状态 WAIT:待处理 HANDLING:跟进中 OVER(Y):结案(接收) OVER(N):结案(不接受)'")
    @Enumerated(EnumType.STRING)
    private ComplainStatus complainStatus;

    @ApiModelProperty("创建人代号")
    @Column(columnDefinition = "bigint(20) comment '创建人代号'")
    private Long createPersonNo;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createPersonName;

    @ApiModelProperty("最近处理人代号")
    @Column(columnDefinition = "bigint(20) comment '最近处理人代号'")
    private Long latestHandleNo;

    @ApiModelProperty("最近处理人姓名")
    @Column(columnDefinition = "varchar(64) comment '最近处理人姓名'")
    private String latestHandleName;

    @ApiModelProperty("最近处理时间")
    @Column(columnDefinition = "datetime comment '最近处理时间'")
    private Date latestHandleTime;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createTime;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

}
