package cn.caijiajia.textengine.common.req.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 对话日志查询请求
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ChatLogReq", description = "对话日志查询请求")
public class ChatLogReq {

    @NotBlank(message = "会话ID不能为空")
    @ApiModelProperty(value = "会话ID", required = true)
    private String sessionId;
}
