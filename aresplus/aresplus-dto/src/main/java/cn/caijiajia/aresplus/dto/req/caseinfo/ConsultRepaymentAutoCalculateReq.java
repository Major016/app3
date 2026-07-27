package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 协商还款自动计算请求参数
 *
 * @author andone1024
 */
@Data
public class ConsultRepaymentAutoCalculateReq {
    @ApiModelProperty("客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;
    @ApiModelProperty("协商还款金额")
    private BigDecimal consultAmt;
    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
