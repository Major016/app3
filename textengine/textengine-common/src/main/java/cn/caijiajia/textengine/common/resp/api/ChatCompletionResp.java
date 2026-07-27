package cn.caijiajia.textengine.common.resp.api;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OpenAI聊天完成响应对象
 *
 * @author caijiajia
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "ChatCompletionResponse", description = "OpenAI聊天完成响应对象")
public class ChatCompletionResp {

    /**
     * 响应ID
     */
    @ApiModelProperty(value = "响应ID", example = "chatcmpl-123456789")
    private String id;

    /**
     * 对象类型: chat.completion
     */
    @ApiModelProperty(value = "对象类型", example = "chat.completion")
    private String object;

    /**
     * 创建时间戳
     */
    @ApiModelProperty(value = "创建时间戳", example = "1677652288")
    private Long created;

    /**
     * 使用的模型
     */
    @ApiModelProperty(value = "使用的模型", example = "gpt-3.5-turbo")
    private String model;

    /**
     * 选择列表
     */
    @ApiModelProperty(value = "选择列表")
    private List<Choice> choices;

    /**
     * token使用统计
     */
    @ApiModelProperty(value = "token使用统计")
    private Usage usage;


    @ApiModelProperty(value = "用户自定的扩展参数")
    private JSONObject userData;


    /**
     * 选择对象
     */

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel(value = "Choice", description = "选择对象")
    public static class Choice {
        /**
         * 索引
         */
        @ApiModelProperty(value = "索引", example = "0")
        private Integer index;

        /**
         * 非消息内容
         */
        @ApiModelProperty(value = "消息内容")
        private Message message;


        /**
         * 流式消息内容
         */
        @ApiModelProperty(value = "消息内容")
        private Message delta;


        /**
         * 结束原因: stop, length, content_filter, tool_calls
         */
        @ApiModelProperty(value = "结束原因: stop, length, content_filter, tool_calls", example = "stop")
        @JSONField(name = "finish_reason")
        private String finishReason;
    }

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
         * 角色: assistant
         */
        @ApiModelProperty(value = "角色", example = "assistant")
        private String role;

        /**
         * 消息内容
         */
        @ApiModelProperty(value = "消息内容", example = "你好！有什么我可以帮助你的吗？")
        private String content;

        /**
         * 工具调用列表
         */
        @ApiModelProperty(value = "工具调用列表")
        @JSONField(name = "tool_calls")
        private List<ToolCall> toolCalls;
    }

    /**
     * 工具调用对象
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel(value = "ToolCall", description = "工具调用对象")
    public static class ToolCall {
        /**
         * 工具调用ID
         */
        @ApiModelProperty(value = "工具调用ID", example = "call_abc123")
        private String id;

        /**
         * 类型: function
         */
        @ApiModelProperty(value = "类型", example = "function")
        private String type;

        /**
         * 函数调用信息
         */
        @ApiModelProperty(value = "函数调用信息")
        private Function function;
    }

    /**
     * 函数调用对象
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel(value = "Function", description = "函数调用对象")
    public static class Function {
        /**
         * 函数名称
         */
        @ApiModelProperty(value = "函数名称", example = "get_weather")
        private String name;

        /**
         * 函数参数(JSON字符串)
         */
        @ApiModelProperty(value = "函数参数(JSON字符串)", example = "{\"location\":\"北京\"}")
        private String arguments;
    }

    /**
     * token使用统计
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel(value = "Usage", description = "token使用统计")
    public static class Usage {
        /**
         * 提示词token数
         */
        @ApiModelProperty(value = "提示词token数", example = "10")
        @JSONField(name = "prompt_tokens")
        private Integer promptTokens;

        /**
         * 完成token数
         */
        @ApiModelProperty(value = "完成token数", example = "20")
        @JSONField(name = "completion_tokens")
        private Integer completionTokens;

        /**
         * 总token数
         */
        @ApiModelProperty(value = "总token数", example = "30")
        @JSONField(name = "total_tokens")
        private Integer totalTokens;
    }
}
