package cn.caijiajia.collectionchannel.dto.vo.Repay;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 还款
 *
 * @author shijianpeng
 */
@Data
public class RepayVO implements Serializable {
    private static final long serialVersionUID = -7341460432420412851L;
    /**
     * 订单号
     */
    private String loanNo;
    /**
     * 还款申请时间
     */
    private Date createAt;
    /**
     * 还款申请更新时间
     */
    private Date updateAt;
    /**
     * 总金额
     */
    private BigDecimal repayAmount;
    /**
     * 成功金额
     */
    private BigDecimal repaySuccessAmount;
    /**
     * 失败金额
     */
    private BigDecimal repayFailureAmount;
    /**
     * 还款状态
     */
    private String repayStatus;
    /**
     * 还款状态描述
     */
    private String statusDesc;
    /**
     * 还款途径
     */
    private String repayWay;
    /**
     * 失败原因
     */
    private String failDesc;
    /**
     * 交易日志编号
     */
    private String repayApplyNo;
    /**
     * 扣款通道
     */
    private String deductChannel;
    /**
     * 还款卡银行
     */
    private String bankName;
    /**
     * 还款卡卡号
     */
    private String cardNo;
}
