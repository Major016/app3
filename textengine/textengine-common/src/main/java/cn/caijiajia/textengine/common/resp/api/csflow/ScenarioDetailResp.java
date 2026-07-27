package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 测试场景详情响应。
 * <p>
 * 返回单个场景的完整 YAML 内容。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioDetailResp", description = "测试场景详情响应")
public class ScenarioDetailResp {

    /**
     * 场景编码。
     */
    @ApiModelProperty(value = "场景编码")
    private String scenarioCode;

    /**
     * 场景名称。
     */
    @ApiModelProperty(value = "场景名称")
    private String scenarioName;

    /**
     * 是否为默认场景。
     */
    @ApiModelProperty(value = "是否为默认场景")
    private Boolean isDefault;

    /**
     * 该场景的完整 YAML 内容。
     */
    @ApiModelProperty(value = "场景YAML内容")
    private String scenarioYaml;
}
