package cn.caijiajia.textengine.service;

import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.common.resp.api.ChatCompletionResp;
import reactor.core.publisher.Flux;

/**
 * 对话引擎，openAi协议
 *
 * @author yaosongbing
 **/
public interface ChatCompletionEngine {



    /**
     * 一次性返回
     *
     * @param request      request
     * @param accessorCode accessorCode
     * @return Mono<ChatCompletionResp>
     */
    Flux<ChatCompletionResp> execute(ChatCompletionReq request, String accessorCode);
}
