package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 创建会话
 */
@Data
public class AssistCreateSessionRequest {

    @ApiModelProperty("ares内部产生的通话唯一ID")
    private String callId;
    @ApiModelProperty("易迅内部通话唯一id")
    @NotNull(message = "易迅内部通话唯一id不能为空")
    private String callUuid;

    @ApiModelProperty("亿讯外呼唯一标识")
    private String connId;

}
