package cn.caijiajia.collectionchannel.dto.vo.deduct;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 扣款订单
 *
 * @author shijianpeng
 */
@ApiModel("扣款订单")
@Data
public class DeductLoanVO implements Serializable {
    private static final long serialVersionUID = 7319470866793958767L;
    @ApiModelProperty(value = "订单号")
    private String loanNo;
    @ApiModelProperty(value = "订单扣款金额-最小可扣款范围")
    private BigDecimal orderDeductAmountMin;
    @ApiModelProperty(value = "订单扣款金额-最大可扣款范围")
    private BigDecimal orderDeductAmountMax;
    @ApiModelProperty(value = "是否默认选中：NO-否，YES-是")
    private String isDefaultSelect;
    @ApiModelProperty(value = "扣款类型：cn.caijiajia.collectionchannel.dto.constant.deduct.DeductType")
    private String deductType;
}
