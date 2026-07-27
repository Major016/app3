package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 获取测试场景请求。
 * <p>
 * 根据流程编码获取该流程下所有测试场景的 YAML 内容。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioGetReq", description = "获取测试场景请求")
public class ScenarioGetReq {

    /**
     * 流程编码。
     */
    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;
}