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
 * @date 2021/7/8 16:48
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChannelAccountAddRequest", description = "AI渠道账户添加请求实体")
public class ChannelAccountAddRequest {

    @ApiModelProperty("租户号")
    private String tenant;

    @NotNull
    @ApiModelProperty("渠道码")
    private String channelCode;

    @NotNull
    @ApiModelProperty("渠道账户")
    private String accountName;

    @ApiModelProperty("备注")
    private String memo;
}
