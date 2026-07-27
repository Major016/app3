package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 交互式短信策略模板编辑请求体
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/23 18:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsStrategyTemplateEditRequest", description = "交互式短信策略模板编辑请求体")
public class AiSmsStrategyTemplateEditRequest {

    @NotNull(message = "策略模板id不能为空")
    @ApiModelProperty("策略模板id")
    private Long id;

    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("计划描述信息")
    private String comment;

    @ApiModelProperty("nlu模型code")
    private String nluCode;

    @ApiModelProperty("nlu模型名称")
    private String nluName;

    @ApiModelProperty("短信发送对象code")
    private String sendTargetCode;

    @ApiModelProperty("有效期类型")
    private String periodType;

    @ApiModelProperty("有效期值")
    private String periodTime;

    @ApiModelProperty("时间类型")
    private String timeType;

    @ApiModelProperty("租户")
    private String tenent;

    @ApiModelProperty("创建人")
    private String updatedBy;

}
