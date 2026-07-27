package cn.caijiajia.collectionchannel.dto.req.deduct;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DeductLoanReq
 *
 * @author shijianpeng
 */
@Data
public class DeductLoanReq implements Serializable {
    private static final long serialVersionUID = 3718298708162637136L;
    @ApiModelProperty(value = "订单号")
    private String loanNo;
    @ApiModelProperty(value = "订单扣款金额")
    private BigDecimal orderDeductAmount;
    @ApiModelProperty(value = "扣款类型：cn.caijiajia.collectionchannel.dto.constant.deduct.DeductType")
    private String deductType;
}
