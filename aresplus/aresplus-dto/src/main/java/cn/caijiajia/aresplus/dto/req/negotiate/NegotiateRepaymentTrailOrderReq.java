package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentTrailOrderReq implements Serializable {
    private static final long serialVersionUID = -1284573346440927305L;
    @ApiModelProperty(value = "客户号")
    @NotBlank
    private String caseNumber;
    @ApiModelProperty(value = "订单号")
    @NotBlank
    private String orderNo;
}
