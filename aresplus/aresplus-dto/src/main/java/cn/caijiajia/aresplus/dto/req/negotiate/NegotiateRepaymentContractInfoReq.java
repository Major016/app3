package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 协商还款-获取协议信息请求
 *
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentContractInfoReq implements Serializable {
    private static final long serialVersionUID = -4894217823407842212L;
    @ApiModelProperty(value = "协商还款编号")
    @NotBlank(message = "协商还款编号不能为空")
    private String negotiateNo;
    @ApiModelProperty(value = "协议Code")
    @NotBlank(message = "协议Code不能为空")
    private String contractCode;
}
