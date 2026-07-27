package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 保存测试场景请求。
 * <p>
 * 接收完整的场景 YAML 内容进行保存。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ScenarioSaveReq", description = "保存测试场景请求")
public class ScenarioSaveReq {

    /**
     * 场景 YAML 内容。
     * <p>
     * 完整的 YAML 文本，包含所有场景定义。
     * 格式为场景列表，每个场景包含 name、desc、default、message、vendorParams、startInputs、mocks 等字段。
     */
    @NotBlank(message = "场景内容不能为空")
    @ApiModelProperty(value = "场景YAML内容", required = true)
    private String scenarioContent;
}
