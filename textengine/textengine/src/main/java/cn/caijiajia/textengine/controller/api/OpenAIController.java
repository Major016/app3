package cn.caijiajia.textengine.controller.api;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.service.ChatCompletionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * OpenAI协议兼容的API控制器
 * 提供符合OpenAI API规范的聊天接口
 *
 * @author caijiajia
 */
@Slf4j
@RestController
@RequestMapping("/openai/v1/chat")
@Api(tags = "OpenAI兼容接口", description = "提供符合OpenAI API规范的聊天接口")
public class OpenAIController {

    @Resource
    private ChatCompletionService chatCompletionService;

    /**
     * 聊天完成接口
     * 根据请求参数中的stream字段自动判断返回JSON响应或流式响应
     *
     * @param apiKey apiKey
     * @param request 聊天请求参数
     * @return 聊天响应结果或SSE流式响应
     */
    @ApiOperation(value = "聊天完成接口", notes = "支持JSON和流式两种模式，通过stream参数控制")
    @PostMapping(value = "/completions", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_EVENT_STREAM_VALUE})
    public Object chatCompletions(
            @ApiParam(value = "apiKey", required = true) @RequestHeader("Authorization") String apiKey,
            @ApiParam(value = "聊天请求参数", required = true) @RequestBody ChatCompletionReq request) {
        String accessorCode = ParameterThreadLocal.getRequestChannel();
        return chatCompletionService.chatCompletion(request, accessorCode, apiKey);
    }
}
