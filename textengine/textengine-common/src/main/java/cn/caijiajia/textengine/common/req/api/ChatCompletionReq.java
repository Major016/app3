package cn.caijiajia.textengine.common.req.api;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OpenAI聊天完成请求对象
 *
 * @author caijiajia
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "ChatCompletionReq", description = "OpenAI聊天完成请求对象")
public class ChatCompletionReq {

    /**
     * 模型名称
     */
    @ApiModelProperty(value = "模型名称", example = "gpt-3.5-turbo", required = true)
    private String model;

    /**
     * 消息列表
     */
    @ApiModelProperty(value = "消息列表", required = true)
    private List<Message> messages;

    /**
     * 是否流式返回
     */
    @ApiModelProperty(value = "是否流式返回", example = "false")
    private Boolean stream;

    /**
     * 扩展数据
     */
    @ApiModelProperty(value = "扩展数据(JSON格式)")
    private JSONObject extendData;





    /**
     * 消息对象
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel(value = "Message", description = "消息对象")
    public static class Message {
        /**
         * 角色: system, user, assistant
         */
        @ApiModelProperty(value = "角色: system, user, assistant", example = "user", required = true)
        private String role;

        /**
         * 消息内容
         */
        @ApiModelProperty(value = "消息内容", example = "你好", required = true)
        private String content;

        /**
         * 消息名称(可选)
         */
        @ApiModelProperty(value = "消息名称(可选)", example = "user1")
        private String name;
    }
}
