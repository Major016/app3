package cn.caijiajia.themis.domain.med;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 调解案件
 *
 * @author shijianpeng
 */
@Data
public class MedCaseBO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 业务批次号
     */
    private String batchNo;
    /**
     * 渠道信息
     */
    private String channel;
    /**
     * 渠道客户唯一标识
     */
    private String channelCustNo;
    /**
     * 调解流水号
     */
    private String medSerial;
    /**
     * 调解编号
     */
    private String medNo;
    /**
     * 申请人姓名
     */
    private String applyName;
    /**
     * 申请人证件号
     */
    private String applyIdCard;
    /**
     * 申请人联系电话
     */
    private String applyPhone;
    /**
     * 被申请人姓名
     */
    private String respondentName;
    /**
     * 被申请人证件号
     */
    private String respondentIdCard;
    /**
     * 被申请人电话
     */
    private String respondentPhone;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * 调解员id
     */
    private Long medOperatorId;
    /**
     * 调解员姓名
     */
    private String medOperatorName;
    /**
     * 机构ID
     */
    private Long deptId;
    /**
     * 案件状态：待审核AUDIT,已立案FILING,已过期EXPIRED,已撤案WITHDRAWN,已结案RESOLVED,已拒绝REJECTED,结案审批中RESOLVED_APPLYING,撤案审批中WITHDRAWN_APPLYING
     */
    private String caseStatus;
    /**
     * 分案时间
     */
    private Date allotDate;
    /**
     * 分配状态: 已分配 ALLOT，未分配 UNALLOT
     */
    private String allotStatus;
    /**
     * 调解状态：调解成功 SUCCESS 调解失败 FAIL
     */
    private String medStatus;
    /**
     * 调解金额-分
     */
    private BigDecimal medMoney;
    /**
     * 调解受理日期
     */
    private Date medAcceptDate;
    /**
     * 调解立案日期
     */
    private Date medFilingDate;
    /**
     * 调解截至日期
     */
    private Date medExpiryDate;
    /**
     * 案由
     */
    private String medReason;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 结案时间
     */
    private Date resolvedDate;
    /**
     * 结案申请人姓名
     */
    private String resolvedOperatorName;
    /**
     * 结案方式：MANUAL_CLOSING-人工结案，AUTO_CLOSING-自动结案
     */
    private String resolvedWay;
    /**
     * 结案申请人id
     */
    private Long resolvedOperatorId;
    /**
     * 结案说明
     */
    private String resolvedMsg;
    /**
     * 调解中心Code:wytj-万音调解;sytj-数源
     */
    private String medCenterCode;
    /**
     * 作业系统租户
     */
    private String tenantCode;
}
