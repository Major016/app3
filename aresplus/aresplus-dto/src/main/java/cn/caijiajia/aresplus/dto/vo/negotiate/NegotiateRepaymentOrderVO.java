package cn.caijiajia.aresplus.dto.vo.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentOrderVO implements Serializable {
    private static final long serialVersionUID = 1744991365174094367L;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "是否支持赋强公证")
    private Boolean supportNotary;
    @ApiModelProperty(value = "是否赋强公证中")
    private Boolean inNotary;
}
