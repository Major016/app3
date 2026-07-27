package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author qml
 * @Date 2024/9/19 20:36
 * @description 调解案件实体
 */
@Data
@Entity
@Table(name = "med_case_info")
@org.hibernate.annotations.Table(appliesTo = "med_case_info",comment = "调解案件表")
public class MedCaseInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(64) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "渠道")
    @JoinColumn(columnDefinition = "varchar(50) comment '渠道'")
    private String channel;

    @ApiModelProperty(value = "渠道客户唯一标识")
    @Column(columnDefinition = "varchar(64) comment '渠道客户唯一标识'")
    private String channelCustNo;

    @ApiModelProperty(value = "调解编号")
    @JoinColumn(columnDefinition = "varchar(64) comment '调解编号'")
    private String medNo;

    @ApiModelProperty(value = "申请人姓名")
    @JoinColumn(columnDefinition = "varchar(100) comment '申请人姓名'")
    private String applyName;

    @ApiModelProperty(value = "调解员id")
    @JoinColumn(columnDefinition = "bigint(20) comment '调解员id'")
    private Long medOperatorId;

    @ApiModelProperty(value = "调解员姓名")
    @JoinColumn(columnDefinition = "varchar(64) comment '调解员姓名'")
    private String medOperatorName;

    @ApiModelProperty(value = "助理调解员id")
    @JoinColumn(columnDefinition = "bigint(20) comment '助理调解员id'")
    private Long assistOperatorId;

    @ApiModelProperty(value = "助理调解员姓名")
    @JoinColumn(columnDefinition = "varchar(64) comment '助理调解员姓名'")
    private String assistOperatorName;

    @ApiModelProperty(value = "案件状态")
    @JoinColumn(columnDefinition = "varchar(30) comment '案件状态'")
    private String caseStatus;

    @ApiModelProperty(value = "调解状态")
    @JoinColumn(columnDefinition = "varchar(11) comment '调解状态：调解成功 SUCCESS 调解失败 FAIL'")
    private String medStatus;

    @ApiModelProperty(value = "调解金额-分")
    @JoinColumn(columnDefinition = "decimal(18,6) comment '调解金额-分'")
    private BigDecimal medMoney;

    @ApiModelProperty(value = "案由")
    @Column(columnDefinition = "varchar(500) comment '案由'")
    private String medReason;

    @ApiModelProperty("调解受理日期")
    @Column(columnDefinition = "timestamp comment '调解受理日期'")
    private Date medAcceptDate;

    @ApiModelProperty("调解立案日期")
    @Column(columnDefinition = "timestamp comment '调解立案日期'")
    private Date medFilingDate;

    @ApiModelProperty("调解截至日期")
    @Column(columnDefinition = "datetime comment '调解截至日期'")
    private Date medExpiryDate;
}
