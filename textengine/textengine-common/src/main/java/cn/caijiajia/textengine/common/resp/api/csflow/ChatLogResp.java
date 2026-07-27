package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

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
public class ChatLogResp {

    @ApiModelProperty(value = "消息来源：C-顾客,U-机器人,S-系统")
    private String source;

    @ApiModelProperty(value = "消息类型：USER_TEXT,USER_SELECTION_REPLY,USER_FORM_REPLY,USER_KNOWLEDGE_MAP_REPLY,BOT_TEXT,BOT_OPTIONS,BOT_FORM,BOT_KNOWLEDGE_MAP,BOT_RECOMMEND_QUESTION")
    private String messageType;

    @ApiModelProperty(value = "消息内容")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
}
