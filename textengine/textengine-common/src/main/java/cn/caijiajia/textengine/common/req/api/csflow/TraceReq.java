package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 执行轨迹查询请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "TraceReq", description = "执行轨迹查询请求")
public class TraceReq {

    @NotBlank(message = "会话ID不能为空")
    @ApiModelProperty(value = "会话ID", required = true)
    private String sessionId;

    @ApiModelProperty(value = "偏移量，从第N条节点实例开始取", example = "0")
    private Integer since;

    @ApiModelProperty(value = "每页条数（按节点实例数）", example = "50")
    private Integer limit;
}
