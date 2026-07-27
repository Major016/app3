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
 * @date 2021/7/8 17:38
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChannelAccountUpdateRequest", description = "渠道账户编辑请求实体")
public class ChannelAccountUpdateRequest {

    @NotNull
    @ApiModelProperty("主键")
    private Long id;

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

    @NotNull
    @ApiModelProperty("渠道状态，0：禁用    1：不禁用")
    private String status;
}
