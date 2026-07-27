package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentNotaryRetryReq implements Serializable {
    private static final long serialVersionUID = 4343400455565718604L;
    @ApiModelProperty(value = "协商还款编号")
    @NotBlank(message = "协商还款编号不能为空")
    private String negotiateNo;
    @ApiModelProperty(value = "类型")
    @NotBlank(message = "类型不能为空")
    private String type;
}
