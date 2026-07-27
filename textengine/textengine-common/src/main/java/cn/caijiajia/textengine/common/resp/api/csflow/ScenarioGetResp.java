package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取测试场景响应。
 * <p>
 * 返回完整的场景 YAML 内容。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioGetResp", description = "获取测试场景响应")
public class ScenarioGetResp {

    /**
     * 场景 YAML 内容。
     * <p>
     * 完整的 YAML 文本，包含所有场景定义。
     * 流程不存在场景时返回空字符串。
     */
    @ApiModelProperty(value = "场景YAML内容")
    private String scenarioContent;
}
