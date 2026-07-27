package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * 交互式短信策略模板添加请求体
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/22 15:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "aismsStrategyTemplateAddRequest", description = "交互式短信策略模板请求体")
public class AiSmsStrategyTemplateAddRequest {

    @NotEmpty(message = "名称不能为空")
    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @NotEmpty(message = "经营计划编号不能为空")
    @ApiModelProperty("经营计划key")
    private String bizKey;

    @NotEmpty(message = "计划描述信息不能为空")
    @ApiModelProperty("计划描述信息")
    private String comment;

    @NotEmpty(message = "nlu模型不能为空")
    @ApiModelProperty("nlu模型code")
    private String nluCode;

    @NotEmpty(message = "nlu模型名称不能为空")
    @ApiModelProperty("nlu模型名称")
    private String nluName;

    @NotEmpty(message = "短信发送对象code不能为空")
    @ApiModelProperty("短信发送对象code")
    private String sendTargetCode;

    @NotEmpty(message = "有效期类型不能为空")
    @ApiModelProperty("有效期类型")
    private String periodType;

    @NotEmpty(message = "有效期值不能为空")
    @ApiModelProperty("有效期值")
    private String periodTime;

    @ApiModelProperty("时间类型")
    private String timeType;

    @NotEmpty(message = "租户code不能为空")
    @ApiModelProperty("租户")
    private String tenent;

    @ApiModelProperty("创建人")
    private String createdBy;

}
