package cn.caijiajia.aresplus.infrastructure.pojo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 委外客户信息
 * @TableName plc_out_source_customer
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "plc_out_source_customer")
public class PlcOutSourceCustomer implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * 委外批次号
     */
    private String batchNo;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 客户号
     */
    private String caseNumber;

    /**
     * 订单笔数
     */
    private Integer orderCount;

    /**
     * 客户总欠款金额
     */
    private BigDecimal totalUnpaidAmount;

    /**
     * 客户逾期总金额
     */
    private BigDecimal totalOverdueAmount;

    /**
     * 逾期天数
     */
    private Long overdueDays;

    /**
     * 逾期阶段
     */
    private String overdueStatus;

    /**
     * 实际回收时间
     */
    private Date realityRecycleDate;

    /**
     * 客户状态 IN_TEH_OUTSOURCING委外中 LEAVE_A_CASE已留案 RECOVERED已收回
     */
    private String customerStatus;

    /**
     * 规则码code
     */
    private String ruleCode;

    /**
     * 规则码名称
     */
    private String ruleName;

    /**
     * 催收方式 OUTER委外
     */
    private String ruleCategory;

    /**
     * 委外开始时间
     */
    private Date entrustStartDate;

    /**
     * 委外到期时间
     */
    private Date entrustEndDate;

    /**
     * 委外公司
     */
    private String companyName;

    /**
     * 委外公司code
     */
    private String companyCode;

    /**
     * 批次手别
     */
    private String handLevel;

    /**
     * 人工标识
     */
    private String manualFlag;

    /**
     * 审批时间
     */
    private Date approvalAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人ID
     */
    private Long createdId;

    /**
     * 创建人姓名
     */
    private String createdRealName;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 更新人ID
     */
    private Long updatedId;

    /**
     * 更新人姓名
     */
    private String updatedRealName;

    /**
     * 委外公司机构id
     */
    private Long deptId;

    /**
     * 机构渠道
     */
    private String tenantCode;

    private static final long serialVersionUID = 1L;
}