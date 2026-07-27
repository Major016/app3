package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 关联流程信息
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "RelatedFlowResp", description = "关联流程信息")
public class RelatedFlowResp {

    @ApiModelProperty(value = "流程编码")
    private String flowCode;

    @ApiModelProperty(value = "流程名称")
    private String flowName;

    @ApiModelProperty(value = "启停状态：INITIALIZED-初始化,ENABLED-启用,DISABLED-停用")
    private String enableStatus;

}
