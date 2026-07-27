package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 18:20
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChannelAddRequest", description = "渠道添加请求实体")
public class ChannelAddRequest {

    @ApiModelProperty("租户号")
    private String tenant;

    @NotNull
    @ApiModelProperty("渠道名称")
    private String channelName;

    @NotNull
    @ApiModelProperty("渠道码")
    private String channelCode;

}
