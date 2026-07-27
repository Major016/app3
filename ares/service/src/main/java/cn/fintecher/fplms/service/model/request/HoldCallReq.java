package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 保持请求
 *
 * @ClassName HoldCallReq
 * @Author liuyafei
 * @Date 2025/6/30 20:03
 * @Version 1.0
 */
@Data
public class HoldCallReq {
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

    /**
     * type
     */
    @ApiModelProperty(value = "呼叫保持类型OPEN 打开，CLOSE 关闭")
    @NotBlank(message = "呼叫保持不能为空")
    private String  type;
}
