package cn.caijiajia.collectionchannel.domain.deduct;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 人工单个用户扣款
 *
 * @author shijianpeng
 */
@Data
public class SingleManualDeductLoan implements Serializable {
    private static final long serialVersionUID = -305890214230792026L;
    /**
     * 订单号
     */
    private String loanNo;
    /**
     * 订单扣款金额
     */
    private BigDecimal orderDeductAmount;
}
