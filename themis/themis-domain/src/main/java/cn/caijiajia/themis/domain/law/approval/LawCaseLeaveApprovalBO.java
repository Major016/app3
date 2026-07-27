
package cn.caijiajia.themis.domain.law.approval;

import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.law.LawLeaveCaseInfoBO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 留案审批-数据
 *
 * @author shijianpeng
 */
@Data
public class LawCaseLeaveApprovalBO implements Serializable {
    private static final long serialVersionUID = -4151590986009307320L;
    // 页面展示用
    /**
     * 委案批次
     */
    private String batchNo;
    /**
     * 留案客户数
     */
    private Integer customerCount;
    /**
     * 案件笔数
     */
    private Integer caseCount;
    /**
     * 案件总额
     */
    private String totalUnpaidPrincipal;
    /**
     * 留案时间-描述
     */
    private String entrustDurationDesc;
    /**
     * 留案原因
     */
    private String reason;
    /**
     * 留案案件
     */
    private List<LawLeaveCaseInfoBO> cases;

    // 服务交互用
    /**
     * 订单号
     */
    private List<String> orderNos;
    /**
     * 留案到期日
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date entrustEndDate;
}
