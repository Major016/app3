
package cn.caijiajia.themis.domain.law.approval;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 批次委案审批-数据
 *
 * @author shijianpeng
 */
@Data
public class LawBatchApprovalBO implements Serializable {
    private static final long serialVersionUID = -4151590986009307320L;
    // 页面展示用
    /**
     * 委案批次
     */
    private String batchNo;
    /**
     * 债权主体-描述
     */
    private String transferSubjectDesc;
    /**
     * 公司简称
     */
    private String companyShortName;
    /**
     * 案件客户数
     */
    private Long customerCount;
    /**
     * 案件笔数
     */
    private Long caseCount;
    /**
     * 案件总额
     */
    private String totalUnpaidPrincipal;
    /**
     * 业务模式-描述
     */
    private String lawsuitModeDesc;
    /**
     * 受让主体
     */
    private String assignedSubject;
    /**
     * 委案时间-描述
     */
    private String entrustTimeDesc;
    /**
     * 备注
     */
    private String remark;

    // 服务交互用
    /**
     * 债权主体
     */
    private String transferSubject;
    /**
     * 业务模式
     */
    private String lawsuitMode;
    /**
     * 委案到期日
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date entrustEndDate;
    /**
     * 委案时间
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date entrustTime;
}
