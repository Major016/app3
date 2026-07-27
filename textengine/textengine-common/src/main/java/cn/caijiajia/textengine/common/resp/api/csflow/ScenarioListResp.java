package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 测试场景列表响应。
 * <p>
 * 用于运行测试面板的场景下拉列表，返回场景编码、名称和默认标记。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioListResp", description = "测试场景列表响应")
public class ScenarioListResp {

    /**
     * 场景编码。
     */
    @ApiModelProperty(value = "场景编码")
    private String scenarioCode;

    /**
     * 场景名称。
     */
    @ApiModelProperty(value = "场景名称")
    private String name;

    /**
     * 是否为默认场景。
     */
    @ApiModelProperty(value = "是否为默认场景")
    private Boolean isDefault;
}
