package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 减免规则比例配置请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleProportionRequest", description = "减免规则比例配置请求")
@Data
public class ReductionRuleProportionRequest {
    @ApiModelProperty(value = "客户评级", required = true)
    @NotBlank
    private String customerLevel;
    @ApiModelProperty(value = "减免计划", required = true)
    @NotNull
    private Integer planType;
    @ApiModelProperty(value = "息费类型", required = true)
    @NotNull
    private Integer interestExpenseType;
    @ApiModelProperty(value = "减免比例", required = true)
    @NotNull
    private BigDecimal reductionProportion;
}
