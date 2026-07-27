package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class ReductionContractInfoReq implements Serializable {

    private static final long serialVersionUID = 3758101018458355784L;

    @ApiModelProperty(value = "减免编号")
    @NotBlank(message = "减免编号不能为空")
    private String reductionNo;

    @ApiModelProperty(value = "订单编号")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @ApiModelProperty(value = "协议Code列表")
    @NotNull(message = "协议Code列表")
    private List<String> contractCode;
}
