package cn.caijiajia.textengine.feignclient.openai.client;

import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.common.resp.api.ChatCompletionResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * TextEngine OpenAI协议兼容API的Feign Client
 * <p>
 * 提供符合OpenAI API规范的聊天接口调用能力
 *
 * @author caijiajia
 * @since 2026-03-09
 */
@FeignClient(
        name = "textengine",
        path = "/textengine/openai/v1/chat"
)
public interface OpenAIFeignClient {

    /**
     * 聊天完成接口（非流式模式）
     * <p>
     * 调用TextEngine的OpenAI兼容聊天接口，获取完整的聊天响应。
     * 注意：此方法仅支持非流式响应（stream=false），流式响应需要使用SSE客户端直接调用。
     *
     * @param authorization API密钥，格式：Bearer {apiKey}
     * @param request 聊天请求参数，必须设置stream=false或不设置stream字段
     * @return 聊天完成响应对象
     */
    @PostMapping(
            value = "/completions",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    ChatCompletionResp chatCompletions(
            @RequestHeader("Authorization") String authorization,
            @RequestBody ChatCompletionReq request
    );
}
