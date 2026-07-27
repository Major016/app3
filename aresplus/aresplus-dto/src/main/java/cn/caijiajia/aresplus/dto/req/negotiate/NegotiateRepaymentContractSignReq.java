package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 协商还款-签署协议请求
 *
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentContractSignReq implements Serializable {
    private static final long serialVersionUID = 3249377945151450400L;
    @ApiModelProperty(value = "协商还款编号")
    @NotBlank(message = "协商还款编号不能为空")
    private String negotiateNo;
    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;
}
