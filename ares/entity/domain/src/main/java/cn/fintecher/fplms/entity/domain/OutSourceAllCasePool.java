package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.OutCustomerStatus;
import cn.fintecher.fplms.common.enums.RuleCategory;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_out_source_customer")
@org.hibernate.annotations.Table(appliesTo = "plc_out_source_customer",comment = "委外客户")
public class OutSourceAllCasePool implements Serializable {

    private static final long serialVersionUID = 865238977226404125L;
    @Id
    @Column(nullable = false,columnDefinition = "bigint(20) comment 主键ID",unique = true)
    private Long id;

//    @ApiModelProperty("客户号")
//    @Column(columnDefinition = "varchar(350) comment '客户号'")
//    private String caseNumber;

    @ApiModelProperty("客户号")
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "caseNumber", columnDefinition = "varchar(100) comment '客户号'",referencedColumnName = "case_number")
    private CaseInfo caseInfo;

    @Column(name = "customer_name", columnDefinition = "varchar(100) COMMENT '客户姓名'")
    @ApiModelProperty(notes = "客户姓名")
    private String customerName;

    @ApiModelProperty
    @Column(columnDefinition = "varchar(350) '用户ID'")
    private String uid;

    @ApiModelProperty("批次号")
    @Column(name="batch_no",nullable = false,columnDefinition = "varchar(100) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("批次手别")
    @Column(columnDefinition = "varchar(100) comment '批次手别'")
    private String handLevel;

    @ApiModelProperty(notes = "客户状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(64) comment '客户状态'")
    private OutCustomerStatus customerStatus;

    @ApiModelProperty("逾期总金额")
    @Column(columnDefinition = "decimal(18,6)comment '逾期总金额'")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("欠款总金额")
    @Column(columnDefinition = "decimal(18,6) comment '欠款总金额'")
    private BigDecimal totalUnpaidAmount;

    @Column(name = "overdue_status", columnDefinition = "varchar(64) COMMENT '逾期状态'")
    @ApiModelProperty(notes = "逾期状态")
    private String overdueStatus;

    @ApiModelProperty("逾期天数")
    @Column(columnDefinition = "bigint(20) comment '逾期天数'")
    private Integer overdueDays;

    @ApiModelProperty("实际回收时间")
    @Column(columnDefinition = "date comment '实际回收时间'")
    @JSONField(format = "yyyy-MM-dd")
    private Date realityRecycleDate;

    @ApiModelProperty("委外开始时间")
    @Column(columnDefinition = "date comment '委外开始时间'")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustStartDate;

    @ApiModelProperty("委外到期时间")
    @Column(columnDefinition = "date comment '委外到期时间'")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("审批日期")
    @Column(columnDefinition = "date comment '审批日期'")
    @JSONField(format = "yyyy-MM-dd")
    private Date approvalAt;

    @ApiModelProperty(value = "规则码code")
    @Column(columnDefinition = "varchar(50) comment '规则码code'")
    private String ruleCode;

    @ApiModelProperty("规则码名称")
    @Column(columnDefinition = "varchar(64) comment '规则码名称'")
    private String ruleName;

    @ApiModelProperty("催收方式")
    @Column(columnDefinition = "varchar(64) comment '催收方式'")
    @Enumerated(EnumType.STRING)
    private RuleCategory ruleCategory;

    @ApiModelProperty("订单笔数")
    @Column(columnDefinition = "int(20) comment '订单笔数'")
    private Integer orderCount;

    @ApiModelProperty("公司code")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '公司code'")
    private String companyCode;

    @ApiModelProperty("公司名称")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '公司名称'")
    private String companyName;

    @ApiModelProperty("人工标识")
    @Column(columnDefinition = "varchar(150) comment '人工标识'")
    private String manualFlag;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("创建人ID")
    @Column(columnDefinition = "bigint(20) comment '创建人ID'")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(150) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("修改人ID")
    @Column(columnDefinition = "bigint(20) comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(150) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("机构id")
    @Column(columnDefinition = "bigint comment '机构id'")
    private Long deptId;

    @ApiModelProperty("机构渠道")
    @Column(columnDefinition = "varchar(50) comment '机构渠道'")
    private String tenantCode;
}
