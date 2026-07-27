package cn.caijiajia.aresplus.domain.bo.negotiate;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 协商还款审批内容
 *
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentApprovalBO implements Serializable {
    private static final long serialVersionUID = -6564141448704055589L;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 客户姓名
     */
    private String name;
    /**
     * 签署赋强公证
     */
    private String notaryFlagDesc;
    /**
     * 协商还款订单
     */
    private String orderNo;
    /**
     * 协商还款金额
     */
    private BigDecimal negotiateAmount;
    /**
     * 减免金额
     */
    private BigDecimal deductAmount;
    /**
     * 协商还款期数
     */
    private Integer negotiateStage;
    /**
     * 首期还款日
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date firstRepaymentDate;
    /**
     * 备注
     */
    private String remark;
    /**
     * 协商还款计划
     */
    private List<NegotiateRepaymentOrderPlanBO> orderPlans;
    /**
     * 附件
     */
    private List<FileInfo> attachments;

    // 交互用
    /**
     * 协商还款编号
     */
    private String negotiateNo;
}
