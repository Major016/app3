package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 减免规则配置响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleResponse", description = "减免规则配置响应")
@Data
public class ReductionRuleResponse implements Serializable {
    private static final long serialVersionUID = -6395505322480491717L;
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "规则代码")
    private String code;
    @ApiModelProperty(value = "规则名称")
    private String name;
    @ApiModelProperty(value = "状态")
    private Integer status;
    @ApiModelProperty(value = "减免比例配置")
    private List<ReductionRuleProportionResponse> reductionRuleProportions;
}
