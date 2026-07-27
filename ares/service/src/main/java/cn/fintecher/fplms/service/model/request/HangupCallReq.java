package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 挂断请求
 *
 * @ClassName HangupCallReq
 * @Author liuyafei
 * @Date 2025/6/30 20:00
 * @Version 1.0
 */

@Data
public class HangupCallReq {
    /**
     * sessionId
     */
    @ApiModelProperty(value = "当前会话Id")
    @NotBlank(message = "当前会话Id不能为空")
    private String  sessionId;

    /**
     * connId
     */
    @ApiModelProperty(value = "呼叫流水号")
    @NotBlank(message = "呼叫流水号不能为空")
    private String  connId;
}
