package cn.caijiajia.aresplus.dto.vo.negotiate;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 协商还款信息
 *
 * @author shijianpeng
 */
@Data
public class NegotiateInfoVO implements Serializable {
    private static final long serialVersionUID = -3539558286247216859L;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "协商还款金额:单位元")
    private BigDecimal negotiateAmount;
    @ApiModelProperty(value = "减免金额:单位元")
    private BigDecimal deductAmount;
    @ApiModelProperty(value = "首期还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepaymentDate;
    @ApiModelProperty(value = "每月应还")
    private List<NegotiatePlanInfoVO> negotiateStagePlan;
}
