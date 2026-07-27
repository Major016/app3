package cn.caijiajia.textengine.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.textengine.common.domain.log.RobotLatencyMetrics;
import cn.caijiajia.textengine.common.enums.OpenAiRoleEnum;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.common.resp.api.ChatCompletionResp;
import cn.caijiajia.textengine.common.resp.api.OpenAiErrorResp;
import cn.caijiajia.textengine.config.Configs;
import cn.caijiajia.textengine.config.configbean.OpenAiChatApiConfig;
import cn.caijiajia.textengine.enums.OpenAiErrorEnum;
import cn.caijiajia.textengine.exp.OpenAiBizException;
import cn.caijiajia.textengine.util.ChatParserUtil;
import cn.caijiajia.textengine.util.MonitorMetricsReport;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 聊天完成服务
 * 核心业务逻辑：认证、创建上下文、执行流程链、返回响应
 */
@Slf4j
@Service
public class ChatCompletionService {

    @Resource
    private AuthService authService;


    @Resource
    private ChatCompletionEngine chatCompletionEngineService;

    @Resource
    private Configs configs;

    @Resource
    private MonitorMetricsReport monitorMetricsReport;


    /**
     * 处理聊天完成请求
     *
     * @param request      request
     * @param accessorCode accessorCode
     * @param apiKey       apiKey
     * @return Object
     */
    public Object chatCompletion(ChatCompletionReq request, String accessorCode, String apiKey) {
        long startTime = System.currentTimeMillis();
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        log.info("[ChatCompletionService][chatCompletion][{}] request accessorCode = {} apiKey = {} request = {}",
                traceId, accessorCode, apiKey, JSON.toJSONString(request));


       try{
           String realApiKey = ChatParserUtil.parseApiKeyFromHeader(apiKey);

           if(Objects.isNull(request) || StringUtils.isBlank(request.getModel())
                   || CollectionUtils.isEmpty(request.getMessages())) {
               log.error("[ChatCompletionService][chatCompletion] 缺少接口必传请求参数（如未传 model、messages 核心参数）");
               throw new OpenAiBizException(OpenAiErrorEnum.MISSING_PARAM,"缺少接口必传请求参数（如未传 model、messages 核心参数）");
           }

           // 【认证耗时】
           long authStart = System.currentTimeMillis();
           boolean authResult = authService.authenticateByApiKey(accessorCode, realApiKey);
           long authCost = System.currentTimeMillis() - authStart;
           if (!authResult) {
               log.error("[ChatCompletionService][chatCompletion][{}] 认证失败，耗时={}ms, accessorCode = {}", traceId, authCost, accessorCode);
               throw new OpenAiBizException(OpenAiErrorEnum.INVALID_API_KEY,"Api-Key 非法或未携带，未在请求头中检测到有效 Api-Key");
           }
           if (log.isDebugEnabled()) {
               log.debug("[ChatCompletionService][chatCompletion][{}] 认证成功，耗时={}ms", traceId, authCost);
           }

           // 【模型授权检查耗时】
           long modelAuthStart = System.currentTimeMillis();
           boolean modelAuthResult = authService.checkModelAuth(accessorCode, request.getModel());
           long modelAuthCost = System.currentTimeMillis() - modelAuthStart;
           if(!modelAuthResult){
               log.error("[ChatCompletionService][chatCompletion][{}] 模型授权检查失败，耗时={}ms, accessorCode={}, model={}",
                       traceId, modelAuthCost, accessorCode, request.getModel());
               throw new OpenAiBizException(OpenAiErrorEnum.INSUFFICIENT_PERMISSIONS,"模型未授权");
           }
           if (log.isDebugEnabled()) {
               log.debug("[ChatCompletionService][chatCompletion][{}] 模型授权检查通过，耗时={}ms", traceId, modelAuthCost);
           }

           // 【引擎执行耗时】
           long engineStart = System.currentTimeMillis();
           Flux<ChatCompletionResp> stream = chatCompletionEngineService.execute(request, accessorCode);
           if (log.isDebugEnabled()) {
               log.debug("[ChatCompletionService][chatCompletion][{}] 引擎 execute 启动，耗时={}ms", traceId, System.currentTimeMillis() - engineStart);
           }

           if (request.getStream()) {
               return handleStreamRequest(stream, request, startTime);
           }

           ChatCompletionResp chatCompletionResp = handleNonStreamRequest(stream);

           monitorMetricsReport.latencyMetricsReport("open_chat", RobotLatencyMetrics.builder()

                   .latencyMs(System.currentTimeMillis() - startTime)
                   .build());

           return chatCompletionResp;

       }catch (OpenAiBizException openAiBizException){
           long totalCost = System.currentTimeMillis() - startTime;
           log.error("[ChatCompletionService][chatCompletion][openAiBizException][{}] accessorCode = {}, totalCost={}ms, error={}",
                   traceId, accessorCode, totalCost, openAiBizException.getMessage());
           return  this.buildErrorResponse(openAiBizException.getErrorEnum(),openAiBizException.getMessage());
       }catch (Exception e){
           long totalCost = System.currentTimeMillis() - startTime;
           log.error("[ChatCompletionService][chatCompletion][Exception][{}] accessorCode = {}, totalCost={}ms, error={}",
                   traceId, accessorCode, totalCost, e.getMessage(), e);
           return  this.buildErrorResponse(OpenAiErrorEnum.INTERNAL_SERVER_ERROR,"服务端内部错误");
       }

    }


    /**
     *  构建错误信息
     * @param openAiErrorEnum openAiErrorEnum
     * @param message message
     * @return Flux<OpenAiErrorResp>
     */
    private Flux<OpenAiErrorResp>  buildErrorResponse(OpenAiErrorEnum openAiErrorEnum,String message){
        OpenAiErrorResp error = OpenAiErrorResp.builder()
                .error(OpenAiErrorResp.OpenAiError
                        .builder().message(message)
                .type(openAiErrorEnum.getErrorType())
                .code(openAiErrorEnum.getErrorCode())
                .build()).build();
        return Flux.just(error);

    }


    /**
     * 处理非流式请求（核心逻辑）
     * @param respFlux respFlux
     * @return ChatCompletionResp
     */
    private ChatCompletionResp handleNonStreamRequest(Flux<ChatCompletionResp> respFlux) {
        // 2. 提取 Flux 中的唯一元素（非流式时 convertNonStream 仅返回 1 个元素）
        // blockFirst()：阻塞获取第一个元素（非流式场景允许阻塞，因数据已完整生成）
        // 超时时间：避免无限阻塞，建议和业务超时一致
        ChatCompletionResp fullResp = respFlux
                .timeout(java.time.Duration.ofSeconds(configs.getOpenAiChatApiConfig().getNonStreamTimeOut()))
                .blockFirst();

        // 3. 空值兜底（防止 Flux 为空）
        if (Objects.isNull(fullResp)) {
            throw new CjjServerException(500, "请求处理失败，未获取到响应数据");
        }

        log.info("[ChatCompletionService][handleNonStreamRequest] 非流式请求处理完成，响应内容：{}", JSON.toJSONString(fullResp));
        return fullResp;
    }


    /**
     * sse 处理流式返回
     * @param respFlux respFlux
     * @param request request
     * @param startTime startTime
     * @return SseEmitter
     */
    private SseEmitter handleStreamRequest(Flux<ChatCompletionResp> respFlux, ChatCompletionReq request, long startTime) {
        OpenAiChatApiConfig openAiChatApiConfig = configs.getOpenAiChatApiConfig();
        // 1. 创建 SseEmitter，设置 120 秒超时（根据实际 AI 生成时长调整）
        SseEmitter emitter = new SseEmitter(ObjectUtils.defaultIfNull(openAiChatApiConfig.getStreamTimeOut(), 5L) * 1000L);

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        log.info("[ChatCompletionService][handleStreamRequest][{}] START", traceId);

        // 2. 自定义状态标记（替代高版本内置方法）
        AtomicBoolean isEmitterCompleted = new AtomicBoolean(false);
        AtomicBoolean isEmitterTimeout = new AtomicBoolean(false);
        AtomicBoolean isEmitterError = new AtomicBoolean(false);
        // 【改进】客户端断开标志：断开后停止发送数据，但不取消 Flux 订阅（确保数据保存等后续操作继续执行）
        AtomicBoolean isClientDisconnected = new AtomicBoolean(false);

        AtomicBoolean isFistContent = new AtomicBoolean(false);


        String isFirstChat = Optional.ofNullable(request.getMessages()).orElse(Collections.emptyList())
                .stream().filter(msg -> OpenAiRoleEnum.USER.getRoleValue().equals(msg.getRole()))
                .toList().size() == 1 ? NumberUtils.BYTE_ONE.toString() : NumberUtils.BYTE_ZERO.toString();


        // 3. 设置 SSE 核心响应头
        setSseResponseHeaders();

        // 4. 先初始化 disposable 引用
        AtomicReference<Disposable> disposableRef = new AtomicReference<>();

        // 4. 订阅 Flux 推送分片（无重试）
        Disposable disposable = respFlux.subscribe(
                // 成功推送分片（无重试，仅判断状态 + 客户端断开）
                chunk -> {
                    // 【改进】客户端断开后仅跳过发送，不取消订阅，让 Flux 自然完成
                    if (isClientDisconnected.get()) {
                        if (log.isDebugEnabled()) {
                            log.debug("[ChatCompletionService][handleStreamRequest][{}] 客户端已断开，跳过分片推送，会话 ID：{}", traceId, chunk.getId());
                        }
                        return;
                    }

                    // 前置检查：连接已失效则直接返回
                    if (isEmitterCompleted.get() || isEmitterTimeout.get() || isEmitterError.get()) {
                        log.warn("[ChatCompletionService][handleStreamRequest][{}] SSE 连接已失效，跳过分片推送，会话 ID：{}", traceId, chunk.getId());
                        return;
                    }

                    try {
                        // 直接推送分片，无重试
                        String jsonString = JSON.toJSONString(chunk);

                        emitter.send(SseEmitter.event()
                                .data(jsonString, MediaType.APPLICATION_JSON));

                        //首包
                        if (!isFistContent.get()) {

                            isFistContent.set(true);
                            monitorMetricsReport.latencyMetricsReport("open_chat_stream_fist", RobotLatencyMetrics.builder()
                                    .isFistChat(isFirstChat)
                                    .latencyMs(System.currentTimeMillis() - startTime)
                                    .build());

                            // count (latency)
                            // count (调用次数)
                        }

                        if (log.isDebugEnabled()) {
                            log.debug("[ChatCompletionService][handleStreamRequest][{}] sendData, sessionId={}, contentLength={}",
                                    traceId, chunk.getId(), jsonString.length());
                        }

                    } catch (IOException e) {
                        String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
                        // 仅客户端主动断开时，终止推送 + 关闭连接
                        boolean isClientDisconnect = errorMsg.contains("broken pipe")
                                || errorMsg.contains("connection reset")
                                || errorMsg.contains("client closed");

                        if (isClientDisconnect) {
                            // 客户端断开是正常场景，仅记录简洁日志，不打印异常堆栈
                            log.warn("[ChatCompletionService][handleStreamRequest][{}] 客户端主动断开连接 ({}), 停止推送但允许 Flux 继续完成数据处理，会话 ID: {}",
                                    traceId, errorMsg, chunk.getId());
                            // 【重要修复】仅设置断开标志，不在此处调用 emitter.complete()，也不修改 isEmitterCompleted。
                            // 原因：在 Flux onNext 回调中调用 emitter.complete() 会触发 AsyncContext.complete()，
                            // 可能导致 Servlet 容器终止异步上下文，进而中断 Flux 管道，造成 DB 写入等后续操作无法执行。
                            // Flux 会继续消费所有元素直到自然完成，由 onComplete 回调统一关闭 emitter。
                            isClientDisconnected.set(true);
                        } else {
                            // 其他 IO 错误：打印完整堆栈用于排查问题
                            log.error("[ChatCompletionService][handleStreamRequest][{}] 推送 SSE 分片失败（非客户端断开），会话 ID：{}", traceId, chunk.getId(), e);
                        }
                    }
                },
                // 异常处理：推送错误事件 + 关闭连接
                error -> {
                    long cost = System.currentTimeMillis() - startTime;
                    log.error("[ChatCompletionService][handleStreamRequest][{}][ERROR] 流式处理异常，总耗时={}ms", traceId, cost, error);

                    // 先推送错误消息，再设置状态
                    try {
                        if (!isEmitterCompleted.get() && !isEmitterTimeout.get() && !isEmitterError.get() && !isClientDisconnected.get()) {
                            // 构建包含错误详情的响应
                            ChatCompletionResp errorResp = buildErrorChunk(
                                    "服务端异常：" + getErrorMessage(error), request.getModel());
                            String errorData = JSON.toJSONString(errorResp);

                            emitter.send(SseEmitter.event()
                                    .data(errorData, MediaType.APPLICATION_JSON));
                            log.error("[ChatCompletionService][handleStreamRequest][{}] sendErrorData={}", traceId, errorData);

                        }
                    } catch (Exception e) {
                        // 【修复】捕获所有异常：IOException (网络断开) 和 IllegalStateException (emitter 已关闭)
                        log.warn("[ChatCompletionService][handleStreamRequest][{}] 推送错误事件失败（emitter 可能已关闭）: {}",
                                traceId, e.getMessage());
                    }

                    // 推送完错误消息后再设置状态
                    isEmitterError.set(true);
                    safeCompleteWithError(emitter, error, isEmitterCompleted);
                    safeDispose(disposableRef.get()); // 从原子引用获取
                },
                // 完成处理：推送结束事件 + 关闭连接
                () -> {

                    monitorMetricsReport.latencyMetricsReport("open_chat_stream", RobotLatencyMetrics.builder()
                            .isFistChat(isFirstChat)
                            .latencyMs(System.currentTimeMillis() - startTime)
                            .build());

                    // 使用 CAS 确保只执行一次
                    boolean casResult = isEmitterCompleted.compareAndSet(false, true);
                    if (log.isDebugEnabled()) {
                        log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] CAS 结果={}, timeout={}, error={}",
                                traceId, casResult, isEmitterTimeout.get(), isEmitterError.get());
                    }

                    if (casResult) {
                        try {
                            if (!isEmitterTimeout.get() && !isEmitterError.get() && !isClientDisconnected.get()) {
                                if (log.isDebugEnabled()) {
                                    log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 准备推送 [DONE]", traceId);
                                }
                                emitter.send(SseEmitter.event().data("[DONE]"));
                                log.info("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 已推送 [DONE] 结束标记", traceId);
                            } else {
                                log.warn("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 跳过 [DONE] 推送，timeout={}, error={}, clientDisconnected={}",
                                        traceId, isEmitterTimeout.get(), isEmitterError.get(), isClientDisconnected.get());
                            }
                        } catch (Exception e) {
                            // 【修复】捕获所有异常：IOException (网络断开) 和 IllegalStateException (emitter 已关闭/超时)
                            log.warn("[ChatCompletionService][handleStreamRequest][{}] 推送 [DONE] 失败（emitter 可能已关闭）: {}",
                                    traceId, e.getMessage());
                        }

                        // 主动关闭 SseEmitter（会触发 onCompletion 回调）
                        if (log.isDebugEnabled()) {
                            log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 准备调用 emitter.complete()", traceId);
                        }
                        try {
                            emitter.complete();
                            log.info("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 已主动关闭 SSE 连接（调用 emitter.complete() 成功）", traceId);
                        } catch (Exception e) {
                            // 客户端断开时 emitter 可能已失效，属正常场景用 warn，其他情况用 error
                            if (isClientDisconnected.get()) {
                                log.warn("[ChatCompletionService][handleStreamRequest][{}] 关闭 SSE 连接时异常（客户端已断开，属正常）: {}", traceId, e.getMessage());
                            } else {
                                log.error("[ChatCompletionService][handleStreamRequest][{}] 关闭 SSE 连接时异常", traceId, e);
                            }
                        }
                    } else {
                        if (log.isDebugEnabled()) {
                            log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] CAS 失败，跳过完成处理（可能已经处理过）", traceId);
                        }
                    }

                    if (log.isDebugEnabled()) {
                        log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 准备清理 Flux 订阅", traceId);
                    }
                    safeDispose(disposableRef.get());
                    log.info("[DEBUG][ChatCompletionService][handleStreamRequest][{}] Flux onComplete 回调执行完毕", traceId);
                }
        );

        // 将订阅结果存入原子引用
        disposableRef.set(disposable);

        // 5. 注册 SseEmitter 回调
        emitter.onCompletion(() -> {
            long cost = System.currentTimeMillis() - startTime;
            log.info("[ChatCompletionService][handleStreamRequest][{}] SSE 连接已关闭（complete() 触发），总耗时={}ms",
                    traceId, cost);
            // 【修复】移除 dispose：SSE 关闭不应影响 Flux 执行，让 Flux 在自己的 onComplete/onError 中清理
        });

        emitter.onTimeout(() -> {
            long cost = System.currentTimeMillis() - startTime;
            log.error("[ChatCompletionService][handleStreamRequest][{}] SSE 连接超时！当前时间戳：{}, 总耗时={}ms",
                    traceId, System.currentTimeMillis(), cost);
            if (log.isDebugEnabled()) {
                log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 超时时状态：completed={}, timeout={}, error={}",
                        traceId, isEmitterCompleted.get(), isEmitterTimeout.get(), isEmitterError.get());
            }

            // 使用 CAS 确保只执行一次
            if (isEmitterTimeout.compareAndSet(false, true)) {
                log.warn("[ChatCompletionService][handleStreamRequest][{}] SSE 连接超时（{}秒），但不中断 Flux 执行（确保数据保存完成）",
                        traceId, openAiChatApiConfig.getStreamTimeOut());

                // 【修复】移除 dispose：超时不应取消 Flux 订阅，让 Flux 继续执行数据保存等操作

                // 重要说明：
                // 1. 超时触发时，SseEmitter 已被框架自动标记为 completed 状态
                // 2. 此时调用 send() 会抛出 IllegalStateException: ResponseBodyEmitter has already completed
                // 3. 不需要调用 complete() 或 completeWithError()，框架会自动处理
                // 4. Flux 会继续执行直到自然完成，在 onComplete 中清理资源
                if (log.isDebugEnabled()) {
                    log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 超时处理完成，SseEmitter 已由框架自动关闭，Flux 继续执行", traceId);
                }
            } else {
                if (log.isDebugEnabled()) {
                    log.debug("[DEBUG][ChatCompletionService][handleStreamRequest][{}] 超时 CAS 失败，可能已经处理过", traceId);
                }
            }
        });

        emitter.onError(error -> {
            if (isEmitterError.compareAndSet(false, true)) {
                long cost = System.currentTimeMillis() - startTime;
                log.error("[ChatCompletionService][handleStreamRequest][{}] SSE 连接异常，总耗时={}ms", traceId, cost, error);
                // 【修复】移除 dispose：emitter 错误不应取消 Flux 订阅，让 Flux 在自己的 onComplete/onError 中清理
            }
        });

        // 6. 返回 SseEmitter
        log.info("[ChatCompletionService][handleStreamRequest][{}] END, 返回 SseEmitter", traceId);
        return emitter;
    }


    /**
     * 安全取消订阅（避免空指针 + 重复释放）
     * @param disposable disposable
     */
    private void safeDispose(Disposable disposable) {
        if (disposable != null && !disposable.isDisposed()) {
            disposable.dispose();
        }
    }


    /**
     * 安全标记连接异常完成
     * @param emitter emitter
     * @param error error
     * @param isCompleted isCompleted
     */
    private void safeCompleteWithError(SseEmitter emitter, Throwable error, AtomicBoolean isCompleted) {
        if (!isCompleted.get()) {
            try {
                emitter.completeWithError(error);
                isCompleted.set(true);
            } catch (Exception e) {
                log.warn("标记 SSE 连接异常完成时异常", e);
            }
        }
    }

    /**
     * 设置 SSE 核心响应头
     */
    private void setSseResponseHeaders() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) return;
        HttpServletResponse response = requestAttributes.getResponse();
        if (response == null) return;

        response.setContentType(MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        response.setHeader("Connection", "keep-alive");
        response.setHeader("X-Accel-Buffering", "no");
    }


    /**
     * 构建 OpenAI 格式的错误分片
     * @param errorMsg errorMsg
     * @param model model
     * @return ChatCompletionResp
     */
    private ChatCompletionResp buildErrorChunk(String errorMsg,String model) {
        // 按 OpenAI 协议构建错误分片（需匹配你的 ChatCompletionResp 结构）
        ChatCompletionResp chunk = new ChatCompletionResp();
        chunk.setObject("chat.completion.chunk");
        chunk.setCreated(System.currentTimeMillis() / 1000);
        chunk.setModel(model);

        ChatCompletionResp.Choice choice = new ChatCompletionResp.Choice();
        choice.setIndex(0);
        choice.setFinishReason("error");
        ChatCompletionResp.Message delta = new ChatCompletionResp.Message();
        delta.setRole(OpenAiRoleEnum.ASSISTANT.getRoleValue());
        delta.setContent(errorMsg);
        choice.setDelta(delta);
        chunk.setChoices(Collections.singletonList(choice));
        return chunk;
    }

    /**
     * 提取错误消息的辅助方法
     */
    private String getErrorMessage(Throwable error) {
        if (error == null) {
            return "未知错误";
        }

        // 提取最底层的异常信息
        Throwable rootCause = error;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }

        String message = rootCause.getMessage();
        if (StringUtils.isBlank(message)) {
            message = rootCause.getClass().getSimpleName();
        }

        // 添加异常堆栈的关键信息
        StackTraceElement[] stackTrace = rootCause.getStackTrace();
        if (stackTrace != null && stackTrace.length > 0) {
            StackTraceElement firstElement = stackTrace[0];
            String className = firstElement.getClassName();
            className = className.substring(className.lastIndexOf('.') + 1);
            message += String.format(" [%s.%s:%d]",
                    className,
                    firstElement.getMethodName(),
                    firstElement.getLineNumber());
        }

        return message;
    }

}
