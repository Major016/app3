package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * HccAgentCreateCallSessionResp
 *
 * @author shijianpeng
 */
@Data
public class HccAgentCreateCallSessionResp {
    @ApiModelProperty("会话Id")
    private String sessionId;
}
