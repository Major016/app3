package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 获取测试场景详情请求。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioDetailReq", description = "获取测试场景详情请求")
public class ScenarioDetailReq {

    /**
     * 流程编码。
     */
    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;

    /**
     * 场景编码。
     */
    @NotBlank(message = "场景编码不能为空")
    @ApiModelProperty(value = "场景编码", required = true)
    private String scenarioCode;
}
