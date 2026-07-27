package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author 客户联系人信息
 */
@Data
@Entity
@Table(name = "plc_personal_contact")
@org.hibernate.annotations.Table(appliesTo = "plc_personal_contact", comment = "客户联系人信息表")
public class PersonalContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) comment '客户号'")
    private String caseNumber ;

    @ApiModelProperty("客户姓名")
    @Column(name = "customer_name", columnDefinition = "varchar(100) comment '客户姓名'")
    private String customerName;

    @ExcelAnno(cellName = "联系人姓名", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(columnDefinition = "varchar(100) comment '联系人姓名'")
    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ExcelAnno(cellName = "联系人信息值", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(columnDefinition = "varchar(100) comment '联系人信息值'")
    @ApiModelProperty(value = "联系人信息值")
    private String contValue;

    @ExcelAnno(cellName = "社会关系（亲属)", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(name = "social_relation",columnDefinition = "varchar(100) comment '社会关系（亲属)'")
    @ApiModelProperty(value = "社会关系（亲属)")
    private String socialRelation;

    @ExcelAnno(cellName = "号码关系：本人、紧急联系人、一般联系人", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(name = "contact_relation",columnDefinition = "varchar(100) comment '号码关系：本人、紧急联系人、一般联系人'")
    @ApiModelProperty(value = "号码关系：本人、紧急联系人、一般联系人")
    private String contactRelation;

    @ExcelAnno(cellName = "号码新旧类型", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(columnDefinition = "varchar(20) comment '号码新旧类型'")
    @ApiModelProperty(value = "号码新旧类型")
    private String type;

    @ExcelAnno(cellName = "批次号", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(name = "batch_no",columnDefinition = "varchar(50) comment '批次号'")
    @ApiModelProperty(value = "批次号")
    private String batchNo;

    @ExcelAnno(cellName = "联系人电话类型", fieldDataType = ExcelAnno.FieldDataType.STRING, fieldType = ExcelAnno.FieldType.PERSONAL_CONTACT)
    @Column(columnDefinition = "varchar(25) comment '联系人电话类型'")
    @ApiModelProperty(value = "联系人电话类型")
    @Enumerated(EnumType.STRING)
    private PhoneType phoneType;

    @ApiModelProperty(value = "最近联系时间")
    @Column(columnDefinition = "datetime COMMENT '最近联系时间'")
    private Date latelyContactTime;

    @ApiModelProperty(value = "最近接通时间")
    @Column(columnDefinition = "datetime COMMENT '最近接通时间'")
    private Date latelyAnswerTime;

    @ApiModelProperty("最近电话码")
    @Column(columnDefinition = "varchar(64) comment '最近电话码'")
    private String phoneCode;

    @Column(columnDefinition = "varchar(50) COMMENT '停催短信标记'")
    @ApiModelProperty(value = "停催短信标记")
    @Enumerated(EnumType.STRING)
    private CommonFlag pauseSms;

    @Column(columnDefinition = "datetime COMMENT '停催短信时间'")
    @ApiModelProperty(value = "停催短信时间")
    private Date pauseSmsDate;

    @Column(columnDefinition = "datetime COMMENT '停催短信到期时间'")
    @ApiModelProperty(value = "停催短信到期时间")
    private Date pauseSmsDueDate;


    @Column(columnDefinition = "varchar(50) COMMENT '停催电话标记'")
    @ApiModelProperty(value = "停催电话标记")
    @Enumerated(EnumType.STRING)
    private CommonFlag pausePhone;

    @Column(columnDefinition = "datetime COMMENT '停催电话时间'")
    @ApiModelProperty(value = "停催电话时间")
    private Date pausePhoneDate;

    @Column(columnDefinition = "datetime COMMENT '停催电话到期时间'")
    @ApiModelProperty(value = "停催电话到期时间")
    private Date pausePhoneDueDate;

    @ApiModelProperty("催记同步标志")
    @Column(columnDefinition = "varchar(64) comment '催记同步标志'")
    private String syncFlag;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("亲密度分")
    @Column(columnDefinition = "decimal(18,6) NOT NULL DEFAULT '0.000000' COMMENT '亲密度分'")
    private BigDecimal relationScore;

    @ApiModelProperty("贷款状态")
    @Column(columnDefinition = "varchar(350) comment '贷款状态 1-注册未申完、2-申完未授信通过、3-睡眠户（已授信未交易）、4-在贷户1（当前在贷未逾期）、5-在贷户2（当前在贷且正在逾期）、6-流失户（历史在贷且结清）'")
    private String relationLoanStt;

    @ApiModelProperty("关联号码类型")
    @Column(columnDefinition = "varchar(350) comment '关联号码类型（自填联系人，非自填联系人）'")
    private String relationType;

    @ApiModelProperty("号码来源")
    @Column(columnDefinition = "varchar(10) comment '号码来源ori_sys(原始)/phn_sys（号码平台）'")
    private String source;

    @ApiModelProperty("号码场景")
    @Column(columnDefinition = "varchar(100) comment '号码平台号码的号码场景，开放api中的sourceScene字段'")
    private String sourceScene;

    @ApiModelProperty("号码平台的主键id")
    @Column(columnDefinition = "varchar(100) comment '号码平台的主键id'")
    private String contactServiceId;

    @ApiModelProperty("号码平台的号码类型")
    @Column(columnDefinition = "varchar(100) comment '号码平台的号码类型'")
    private String phnSystemPhoneType;

    @ApiModelProperty("号码平台的号码状态")
    @Column(columnDefinition = "tinyint(4) comment '是否参与策略展示1:参与，0不参与'")
    private Integer showStrategyFlag;

    @Override
    public String toString() {
        return "PersonalContact{" +
                "id=" + id +
                ", caseNumber='" + caseNumber + '\'' +
                ", customerName='" + customerName + '\'' +
                ", contName='" + contName + '\'' +
                ", contValue='" + contValue + '\'' +
                ", socialRelation='" + socialRelation + '\'' +
                ", contactRelation='" + contactRelation + '\'' +
                ", type='" + type + '\'' +
                ", batchNo='" + batchNo + '\'' +
                ", phoneType=" + phoneType +
                ", latelyContactTime=" + latelyContactTime +
                ", latelyAnswerTime=" + latelyAnswerTime +
                ", phoneCode='" + phoneCode + '\'' +
                ", pauseSms=" + pauseSms +
                ", pauseSmsDate=" + pauseSmsDate +
                ", pauseSmsDueDate=" + pauseSmsDueDate +
                ", pausePhone=" + pausePhone +
                ", pausePhoneDate=" + pausePhoneDate +
                ", pausePhoneDueDate=" + pausePhoneDueDate +
                ", syncFlag='" + syncFlag + '\'' +
                ", operatorId=" + operatorId +
                ", operatorRealName='" + operatorRealName + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", relationScore=" + relationScore +
                ", relationLoanStt='" + relationLoanStt + '\'' +
                ", relationType='" + relationType + '\'' +
                ", source='" + source + '\'' +
                ", sourceScene='" + sourceScene + '\'' +
                ", contactServiceId='" + contactServiceId + '\'' +
                ", phnSystemPhoneType='" + phnSystemPhoneType + '\'' +
                ", showStrategyFlag=" + showStrategyFlag +
                '}';
    }
}
