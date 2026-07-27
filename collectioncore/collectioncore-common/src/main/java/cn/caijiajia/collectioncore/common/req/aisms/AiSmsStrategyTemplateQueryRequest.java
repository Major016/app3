package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;

/**
 * 交互式短信策略模板分页查询
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 18:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsStrategyTemplateQueryRequest", description = "交互式短信策略模板分页查询")
public class AiSmsStrategyTemplateQueryRequest {
    @NotNull(message = "查询页数不能为空")
    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @NotNull(message = "查询数量不能为空")
    @ApiModelProperty("查询数量")
    private Integer pageSize;

    @ApiModelProperty("排序规则")
    private String sortCondition;

    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("策略模板code")
    private String strategyTemplateCode;

    @ApiModelProperty("经营计划key")
    private String bizKey;

    @NotNull(message = "查询条件租户不能为空")
    @ApiModelProperty("租户")
    private String tenent;

    @ApiModelProperty("创建人")
    private String createdBy;

}
