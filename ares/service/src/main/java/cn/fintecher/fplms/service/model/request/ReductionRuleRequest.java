package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 减免规则配置请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleRequest", description = "减免规则配置请求")
@Data
public class ReductionRuleRequest implements Serializable {
    private static final long serialVersionUID = 3568475817469646917L;
    @ApiModelProperty(value = "规则代码", required = true)
    @NotBlank
    private String code;
    @ApiModelProperty(value = "规则名称", required = true)
    @NotBlank
    private String name;
    @ApiModelProperty(value = "状态", required = true)
    @NotNull
    private Integer status;
    @ApiModelProperty(value = "减免比例配置", required = true)
    @NotEmpty
    private List<ReductionRuleProportionRequest> reductionRuleProportions;
}
