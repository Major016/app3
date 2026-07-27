package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 测试场景列表请求
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioListReq", description = "测试场景列表请求")
@Builder
public class ScenarioListReq {

    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;
}
