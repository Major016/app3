package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentApplyViewReq implements Serializable {
    private static final long serialVersionUID = 6515382806464269383L;
    @ApiModelProperty(value = "客户号")
    @NotBlank
    private String caseNumber;
}

