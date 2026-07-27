package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 服务定义响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ServiceDefResp", description = "服务定义响应")
public class ServiceDefResp {

    @ApiModelProperty(value = "服务名称")
    private String name;

    @ApiModelProperty(value = "服务描述")
    private String desc;

    @ApiModelProperty(value = "服务详情")
    private Map<String, Object> detail;
}
