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
 * @date 2021/7/8 15:24
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChannelUpdateRequest", description = "渠道编辑请求实体")
public class ChannelUpdateRequest {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户号")
    private String tenant;

    @NotNull
    @ApiModelProperty("渠道名称")
    private String channelName;

    @NotNull
    @ApiModelProperty("渠道码")
    private String channelCode;

    @NotNull
    @ApiModelProperty("渠道状态，0：禁用    1：不禁用")
    private String status;
}
