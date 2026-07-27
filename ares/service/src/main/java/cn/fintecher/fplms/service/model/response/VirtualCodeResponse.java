package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * The type Virtual code response.
 */
@Data
public class VirtualCodeResponse {
    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "联系人表唯一主键")
    private long contId = 0L;

    @ApiModelProperty(value = "虚拟码")
    private String virtualCode;
}
