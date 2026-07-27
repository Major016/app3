package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 创建会话响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "SessionCreateResp", description = "创建会话响应")
public class SessionCreateResp {

    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    @ApiModelProperty(value = "会话状态：WAITING_INPUT-等待用户输入, COMPLETED-已完成, ERROR-异常")
    private String status;

    @ApiModelProperty(value = "结束原因（仅当 status=COMPLETED 或 ERROR 时返回），参见 FinishReason 枚举")
    private String endMessage;

    @ApiModelProperty(value = "流程实例id")
    private String instancesId;

    @ApiModelProperty(value = "首轮对话消息列表，场景未带 initMessage 时为空")
    private List<ChatLogResp> messages;

    /**
     * 对话日志行（对应 flow_message 表）
     *
     * @author shijianpeng
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "ChatLogResp", description = "对话日志行")
    public static class ChatLogResp {

        @ApiModelProperty(value = "消息来源：C-顾客,U-机器人,S-系统")
        private String source;

        @ApiModelProperty(value = "消息类型：USER_TEXT,BOT_TEXT,")
        private String messageType;

        @ApiModelProperty(value = "消息内容")
        private String content;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "创建时间")
        private Date createdAt;
    }
}
