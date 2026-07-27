package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentDetailReq implements Serializable {
    private static final long serialVersionUID = 1951502429199573762L;
    @ApiModelProperty(value = "协商还款流水号")
    @NotBlank
    private String negotiateNo;
}
