package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.common.req.api.csflow.ChatReq;
import cn.caijiajia.textengine.common.req.api.csflow.SessionCreateReq;
import cn.caijiajia.textengine.common.req.api.csflow.SessionListReq;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.csflow.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import javax.validation.Valid;

/**
 * 流程会话管理 Controller。
 * <p>
 * 提供流程会话的创建、对话、关闭、执行轨迹查询、原始日志查询接口。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@RestController
@RequestMapping("/flow-sessions")
@Api(tags = "流程会话管理")
public class CsFlowSessionController {

    /**
     * 分页查询会话列表。
     *
     * @param req 查询条件（包含 flowCode、version、instanceStatus、时间范围、分页参数）
     * @return 会话分页列表
     */
    @GetMapping
    @ApiOperation(value = "查询会话列表")
    public ResultResp<PageResp<SessionListResp>> listSessions(SessionListReq req) {
        return ResultResp.success(null);
    }

    /**
     * 创建流程会话。
     *
     * @param req 创建会话请求（包含 flowCode、version）
     * @return 会话信息
     */
    @PostMapping
    @ApiOperation(value = "创建测试会话")
    public ResultResp<SessionCreateResp> createSession(@RequestBody @Valid SessionCreateReq req) {
        return ResultResp.success(null);
    }

    /**
     * 发送用户消息。
     *
     * @param sessionId 会话ID
     * @param req       发送消息请求
     * @return 本轮执行结果
     */
    @PostMapping("/{sessionId}/chat")
    @ApiOperation(value = "发送用户消息")
    public ResultResp<ChatResp> chat(
            @PathVariable String sessionId,
            @RequestBody @Valid ChatReq req) {
        return ResultResp.success(null);
    }

    /**
     * 关闭流程会话。
     *
     * @param sessionId 会话ID
     * @return 无
     */
    @PostMapping("/{sessionId}/close")
    @ApiOperation(value = "关闭流程会话")
    public ResultResp<SessionCloseResp> closeSession(@PathVariable String sessionId) {
        return ResultResp.success(null);
    }

    /**
     * 获取执行轨迹。
     * <p>
     * 返回按节点聚合的执行轨迹，包含会话概览信息和节点实例列表。
     * 不分页，一次性返回全部数据。
     *
     * @param sessionId 会话ID
     * @return 执行轨迹
     */
    @GetMapping("/{sessionId}/trace")
    @ApiOperation(value = "获取执行轨迹")
    public ResultResp<FlowTraceResp> getTrace(@PathVariable String sessionId) {
        return ResultResp.success(null);
    }

    /**
     * 订阅原始日志（SSE）。
     * <p>
     * 以 Server-Sent Events 方式实时推送 debug 层原始日志，
     * 客户端连接后持续接收新产生的日志事件，直到会话关闭或连接断开。
     *
     * @param sessionId 会话ID
     * @return 日志事件流
     */
    @GetMapping(value = "/{sessionId}/logs", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation(value = "测试会话原始日志（SSE）")
    public Flux<ServerSentEvent<SseLogResp>> subscribeLogs(@PathVariable String sessionId) {
        // TODO: 实现日志SSE推送
        return Flux.empty();
    }

}
