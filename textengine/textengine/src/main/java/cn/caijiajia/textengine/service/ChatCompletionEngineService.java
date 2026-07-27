package cn.caijiajia.textengine.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.textengine.common.constants.Constants;
import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.common.domain.*;
import cn.caijiajia.textengine.common.enums.OpenAiRoleEnum;
import cn.caijiajia.textengine.core.executor.RobotExecutor;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.common.resp.api.ChatCompletionResp;
import cn.caijiajia.textengine.converter.ChatCompletionParamsConverter;
import cn.caijiajia.textengine.repository.pojo.TextEngineMessage;
import cn.caijiajia.textengine.util.OpenAiIdGeneratorUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 对话引擎服务类
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class ChatCompletionEngineService implements ChatCompletionEngine {

    @Autowired
    protected CacheService cacheService;


    @Autowired
    private MessageService messageService;


    @Autowired
    private List<RobotExecutor> robotExecutorList;


    private Map<String, RobotExecutor> robotExecutorMap;


    /**
     * init
     */
    @PostConstruct
    public void init() {
        robotExecutorMap = robotExecutorList.stream()
                .collect(Collectors.toMap(RobotExecutor::getRobotType, Function.identity(), (o, n) -> n));
    }



    @Override
    public Flux<ChatCompletionResp> execute(ChatCompletionReq request, String accessorCode) {
        long startTime = System.currentTimeMillis();
        String traceId = "engine_execute_" + UUID.randomUUID().toString().substring(0, 8);
        log.info("[ChatCompletionEngineService][{}][START] model={}, stream={}", traceId, request.getModel(), request.getStream());

        //1.初始化上下文（轻量级操作，可同步）
        Context context = this.intContext(request, accessorCode);

        //2.异步获取历史消息和机器人配置（并行执行）
        return Mono.fromCallable(() -> messageService.chatContent(context, request))
                .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic())
                .zipWith(
                    Mono.fromCallable(() -> cacheService.getRobotConfigCache(context.getRobotUuid()))
                        .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic())
                )
                .flatMapMany(tuple -> {
                    List<TextEngineMessage> textEngineMessages = tuple.getT1();
                    RobotInfo robotConfigCache = tuple.getT2();

                    long setupCost = System.currentTimeMillis() - startTime;
                    log.debug("[ChatCompletionEngineService][{}] async setup done, cost={}ms", traceId, setupCost);

                    List<ChatMessage> chatMessageList = new ArrayList<>();

                    String greetingUid = context.getExtendData("greetingUid", String.class);
                    String greetingMsg = cacheService.getGreetingMsg(greetingUid);

                    if (StringUtils.isNotBlank(greetingMsg)) {
                        ChatMessage robotMessage = ChatMessage.builder()
                                .role(OpenAiRoleEnum.ASSISTANT.getRoleValue())
                                .content(StringUtils.defaultString(greetingMsg)).build();
                        chatMessageList.add(robotMessage);
                    }

                    // 处理历史消息
                    if (CollectionUtils.isNotEmpty(textEngineMessages)) {
                        JSONObject extendData;
                        String emotion;
                        String content;


                        for (TextEngineMessage textEngineMessage : textEngineMessages) {
                            extendData = Optional.ofNullable(JSON.parseObject(textEngineMessage.getExtendedData())).orElse(new JSONObject());
                            emotion = StringUtils.defaultString(textEngineMessage.getEmotion());

                            //历史已经有挂断了，直接返回
                            if (extendData.getBooleanValue(ExtendDataParams.HANGUP_FLAG)) {
                                content = textEngineMessage.getModelContent();
                                if (StringUtils.isNotBlank(emotion) && !Constants.NO.equals(emotion)) {
                                    content = String.format(Constants.ROBOT_EMOTION_CONTENT_TPL, emotion, textEngineMessage.getModelContent());
                                }
                                return Flux.just(buildFinalChunkResponse(OpenAiIdGeneratorUtils.generateChatCompletionId(),
                                        context.getRobotUuid(), System.currentTimeMillis() / 1000, content, true));
                            }

                            ChatMessage userMessage = ChatMessage.builder()
                                    .role(OpenAiRoleEnum.USER.getRoleValue())
                                    .content(StringUtils.defaultString(textEngineMessage.getUserContent())).build();
                            userMessage.getExtendData().putAll(extendData);
                            userMessage.addExtendData(ExtendDataParams.INTENTION, StringUtils.defaultString(textEngineMessage.getIntention()));
                            chatMessageList.add(userMessage);

                            if (StringUtils.isNotBlank(textEngineMessage.getRobotContent())) {
                                ChatMessage robotMessage = ChatMessage.builder()
                                        .role(OpenAiRoleEnum.ASSISTANT.getRoleValue())
                                        .content(StringUtils.defaultString(textEngineMessage.getRobotContent())).build();
                                robotMessage.getExtendData().putAll(extendData);
                                robotMessage.addExtendData(ExtendDataParams.EMOTION, emotion);
                                chatMessageList.add(robotMessage);
                            }

                        }

                        ChatMessage lastMsg = chatMessageList.get(chatMessageList.size() - 1);
                        String currUserInput = StringUtils.EMPTY;
                        List<ChatMessage> hisChatMessageList = chatMessageList;
                        if (OpenAiRoleEnum.USER.getRoleValue().equals(lastMsg.getRole())) {
                            currUserInput = lastMsg.getContent();
                            hisChatMessageList = chatMessageList.subList(0, chatMessageList.size() - 1);
                        }

                        context.setUserCurrChatMessage(currUserInput);
                        context.setHisChatMessageList(hisChatMessageList);

                    }

                    // 获取执行器并执行
                    RobotExecutor robotExecutor = this.getRobotExecutor(robotConfigCache.getRobotType());
                    Flux<FlowResult> flowResultFlux = robotExecutor.execute(context);

                    return request.getStream() ? convertStream(context, flowResultFlux, traceId)
                            : convertNonStream(context, flowResultFlux, traceId);
                });
    }



    /**
     * 初始化上下文
     *
     * @param request      request
     * @param accessorCode accessorCode
     * @return 上下文信息
     */
    private Context intContext(ChatCompletionReq request, String accessorCode) {
        //创建引擎执行上下文
        Context context = new Context();
        context.setAccessorCode(accessorCode);
        context.setRobotUuid(request.getModel());
        context.setStream(request.getStream());

        //解析参数
        ExtendDataInfo extendDataInfo = ChatCompletionParamsConverter.convert(request, context.getAccessorCode());
        //将解析参数设置到上下文中
        context.setSessionId(extendDataInfo.getSessionId());
        context.setMessageId(extendDataInfo.getMessageId());

        //将自定义信息设置到上下文扩展信息中去
        context.getExtendData().putAll(Optional.ofNullable(extendDataInfo.getUserData()).orElse(new JSONObject()));

        String isFirstChat = Optional.ofNullable(request.getMessages()).orElse(Collections.emptyList())
                .stream().filter(msg -> OpenAiRoleEnum.USER.getRoleValue().equals(msg.getRole()))
                .toList().size() == 1 ? NumberUtils.BYTE_ONE.toString() : NumberUtils.BYTE_ZERO.toString();

        context.addExtendData(ExtendDataParams.IS_FIRST_CHAT, isFirstChat);
        return context;
    }


    /**
     * 获取执行器
     *
     * @param robotType robotType
     * @return FlowExecutor
     */
    private RobotExecutor getRobotExecutor(String robotType) {
        return Objects.requireNonNull(robotExecutorMap.get(robotType), String.format("[%s] 不支持", robotType));
    }


    /**
     * 非流式返回转换（收集所有结果为完整响应）
     *
     * @param context        context
     * @param flowResultFlux flowResultFlux
     * @param traceId        追踪 ID
     * @return Flux<ChatCompletionResp>
     */
    private Flux<ChatCompletionResp> convertNonStream(Context context, Flux<FlowResult> flowResultFlux, String traceId) {
        log.debug("[ChatCompletionEngineService][convertNonStream][{}] START", traceId);

        // 1. 收集所有 FlowResult 为完整文本（非流式只有 1 个元素，收集后拼接）
        return flowResultFlux
                .collectList() // 收集所有结果到列表
                .flatMap(results -> {
                    // 拼接所有 FlowResult 的 content
                    StringBuilder fullContent = new StringBuilder();
                    // 合并所有 FlowResult 的 extendData
                    JSONObject mergedExtendData = new JSONObject();
                    for (FlowResult result : results) {
                        if (result.getExtendData() != null && !result.getExtendData().isEmpty()) {
                            mergedExtendData.putAll(result.getExtendData());
                        }
                        fullContent.append(StringUtils.defaultString(result.getContent()));
                    }
                    String fullContentStr = fullContent.toString();

                    String robotChatUuid = context.getExtendData(ExtendDataParams.ROBOT_CHAT_UUID, String.class);


                    TextEngineMessage message = TextEngineMessage.builder().sessionId(context.getSessionId())
                            .robotChatUuid(robotChatUuid)
                            .messageId(context.getMessageId())
                            .modelContent(fullContentStr)
                            .robotContent(fullContentStr)
                            .build();

                    // 步骤 2：更新数据库
                    messageService.updateMessagesByMessageId(message);

                    // 返回包含完整内容和扩展数据的元组
                    return Mono.just(new Object[]{message, mergedExtendData});
                })
                .map(tuple -> {
                    TextEngineMessage message = (TextEngineMessage) tuple[0];
                    JSONObject mergedExtendData = (JSONObject) tuple[1];

                    log.debug("[ChatCompletionEngineService][convertNonStream][{}] build response", traceId);
                    // 2. 构建 OpenAI 非流式响应
                    ChatCompletionResp resp = new ChatCompletionResp();
                    resp.setId(message.getRobotChatUuid());
                    resp.setObject("chat.completion"); // 非流式对象类型
                    resp.setCreated(System.currentTimeMillis() / 1000);
                    resp.setModel(message.getRobotUuid());

                    // 【新增】设置 userData（来自 FlowResult 的 extendData）
                    if (!mergedExtendData.isEmpty()) {
                        resp.setUserData(mergedExtendData);
                        log.debug("[ChatCompletionEngineService][convertNonStream][{}] set userData, size={}",
                                traceId, mergedExtendData.size());
                    }

                    // 构建 choice
                    ChatCompletionResp.Choice choice = new ChatCompletionResp.Choice();
                    choice.setIndex(0);
                    choice.setFinishReason("stop"); // 非流式结束原因固定为 stop

                    // 非流式：设置完整 message（delta 为空）
                    ChatCompletionResp.Message choiceMessage = new ChatCompletionResp.Message();
                    choiceMessage.setRole(OpenAiRoleEnum.ASSISTANT.getRoleValue());
                    choiceMessage.setContent(message.getRobotContent());
                    choice.setMessage(choiceMessage);

                    resp.setChoices(Collections.singletonList(choice));
                    return resp;
                })
                .flux(); // Mono 转 Flux（保持返回类型统一）
    }

    /**
     * 流式返回转换（逐段返回增量响应）- 性能优化版
     *
     * @param context        context
     * @param flowResultFlux flowResultFlux
     * @param traceId        追踪 ID
     * @return Flux<ChatCompletionResp>
     */
    private Flux<ChatCompletionResp> convertStream(Context context, Flux<FlowResult> flowResultFlux, String traceId) {

        long created = System.currentTimeMillis() / 1000;
        String sessionId = context.getSessionId();

        log.info("[ChatCompletionEngineService][convertStream][{}] START, sessionId={}", traceId, sessionId);

        // 性能优化：提前获取不变的值，避免重复读取
        String robotChatUuid = context.getExtendData(ExtendDataParams.ROBOT_CHAT_UUID, String.class);
        String robotUuid = context.getRobotUuid();
        // 线程安全变量定义（��中管理，提升可读性）
        AtomicReference<StringBuilder> fullContentBuilder = new AtomicReference<>(new StringBuilder());
        // 性能优化：获取 StringBuilder 引用，避免每次调用 get()
        StringBuilder contentBuilder = fullContentBuilder.get();

        AtomicBoolean isCancelled = new AtomicBoolean(false);
        AtomicBoolean isEmotionProcessed = new AtomicBoolean(false);
        AtomicLong chunkIndex = new AtomicLong(0);
        AtomicBoolean isCompleted = new AtomicBoolean(false);

        return flowResultFlux
                .doOnSubscribe(subscription -> {
                    if (log.isInfoEnabled()) {
                        log.info("[ChatCompletionEngineService][convertStream][{}] subscribed, sessionId={}", traceId, sessionId);
                    }
                })
                .doOnNext(flowResult -> {
                    if (log.isDebugEnabled()) {
                        log.debug("[ChatCompletionEngineService][convertStream][{}] chunk received, index={}, contentLength={}",
                                traceId, chunkIndex.get(), flowResult.getContent() != null ? flowResult.getContent().length() : 0);
                    }
                })
                .doOnCancel(() -> {
                    isCancelled.set(true);
                    fullContentBuilder.set(null);
                    if (log.isInfoEnabled()) {
                        log.info("[ChatCompletionEngineService][convertStream][{}] client disconnect, sessionId={}", traceId, sessionId);
                    }
                })
                .doOnComplete(() -> {
                    isCompleted.set(true);
                    String fullContent = contentBuilder.toString();
                    if (log.isInfoEnabled()) {
                        log.info("[ChatCompletionEngineService][convertStream][{}] flux complete, totalChunks={}, totalContentLength={}, sessionId={}",
                                traceId, chunkIndex.get(), fullContent.length(), sessionId);
                    }

                    // 异步保存完整内容到数据库
                    if (StringUtils.isNotBlank(fullContent)) {
                        try {
                            saveFullContentToStorage(context, fullContent);
                        } catch (Exception e) {
                            log.error("[ChatCompletionEngineService][convertStream][{}] save full content failed, sessionId={}", traceId, sessionId, e);
                        }
                    }
                    fullContentBuilder.set(null);
                })
                .doOnError(e -> {
                    fullContentBuilder.set(null);
                    log.error("[ChatCompletionEngineService][convertStream][{}] error, sessionId={}", traceId, sessionId, e);
                })
                .takeWhile(flowResult -> !isCancelled.get())
                .map(flowResult -> {
                    long index = chunkIndex.getAndIncrement();
                    String rawContent = flowResult.getContent();

                    // 累加完整内容（性能优化：直接使用引用，避免重复 get()）
                    if (StringUtils.isNotBlank(rawContent)) {
                        contentBuilder.append(rawContent);
                    }

                    // 处理情绪内容（仅第一个分片添加情绪模板）
                    String chunkContent = rawContent;
                    if (index == 0 && !isEmotionProcessed.getAndSet(true)) {
                        String emotion = StringUtils.defaultString(context.getExtendData(ExtendDataParams.EMOTION, String.class));
                        boolean hasEmotion = StringUtils.isNotBlank(emotion) && !Constants.NO.equals(emotion);
                        if (hasEmotion) {
                        // 使用 String.format()，格式为 "{{emotion=%s}}%s"
                        chunkContent = String.format(Constants.ROBOT_EMOTION_CONTENT_TPL, emotion, rawContent);
                            isEmotionProcessed.set(true);
                        }
                    }

                    // 性能优化：复用对象创建逻辑
                    return buildChunkResponse(robotChatUuid, robotUuid, created, chunkContent);
                })
                // 在流完成时添加最后一个分片（带 finish_reason=stop）
                .concatWith(Mono.defer(() -> {
                    if (!isCompleted.get()) {
                        return Mono.empty();
                    }

                    Boolean hangupFlag = context.getExtendData(ExtendDataParams.HANGUP_FLAG, Boolean.class);
                    return Mono.just(buildFinalChunkResponse(robotChatUuid, robotUuid, created, StringUtils.EMPTY, hangupFlag));
                }))
                .onErrorResume(e -> {
                    log.error("[ChatCompletionEngineService][convertStream][{}] handle error, sessionId={}", traceId, sessionId, e);
                    return buildErrorChunkResponse(e, robotChatUuid, robotUuid, created);
                });
    }

    /**
     * 性能优化：提取构建 chunk 响应的方法，减少重复代码
     */
    private ChatCompletionResp buildChunkResponse(String robotChatUuid, String robotUuid, long created, String content) {
        ChatCompletionResp resp = new ChatCompletionResp();
        resp.setId(robotChatUuid);
        resp.setObject("chat.completion.chunk");
        resp.setCreated(created);
        resp.setModel(robotUuid);

        ChatCompletionResp.Choice choice = new ChatCompletionResp.Choice();
        choice.setIndex(0);
        choice.setFinishReason(null);

        ChatCompletionResp.Message delta = new ChatCompletionResp.Message();
        delta.setRole(OpenAiRoleEnum.ASSISTANT.getRoleValue());
        delta.setContent(content);
        choice.setDelta(delta);

        resp.setChoices(Collections.singletonList(choice));
        return resp;
    }

    /**
     * buildFinalChunkResponse
     *
     * @param robotChatUuid robotChatUuid
     * @param robotUuid     robotUuid
     * @param created       created
     * @param content       content
     * @param hangupFlag    hangupFlag
     * @return ChatCompletionResp
     */
    private ChatCompletionResp buildFinalChunkResponse(String robotChatUuid, String robotUuid, long created,
                                                       String content, Boolean hangupFlag) {
        ChatCompletionResp finalResp = new ChatCompletionResp();
        finalResp.setId(robotChatUuid);
        finalResp.setObject("chat.completion.chunk");
        finalResp.setCreated(created);
        finalResp.setModel(robotUuid);

        ChatCompletionResp.Choice finalChoice = new ChatCompletionResp.Choice();
        finalChoice.setIndex(0);
        finalChoice.setFinishReason("stop");

        ChatCompletionResp.Message finalDelta = new ChatCompletionResp.Message();
        finalDelta.setRole(OpenAiRoleEnum.ASSISTANT.getRoleValue());
        finalDelta.setContent(content);
        finalChoice.setDelta(finalDelta);

        // 处理挂断
        if (Boolean.TRUE.equals(hangupFlag)) {
            finalDelta.setToolCalls(Collections.singletonList(ChatCompletionResp.ToolCall.builder()
                    .id(OpenAiIdGeneratorUtils.generateFunctionCallId())
                    .type("function")
                    .function(ChatCompletionResp.Function.builder()
                            .arguments(new JSONObject().toJSONString())
                            .name("sh_hangup")
                            .build())
                    .build()));
        }

        finalResp.setChoices(Collections.singletonList(finalChoice));
        return finalResp;
    }


    /**
     * 抽离：构建错误分片响应（符合 OpenAI 规范）
     */
    private Flux<ChatCompletionResp> buildErrorChunkResponse(Throwable e, String robotChatUuid, String robotUuid, long created) {
        // 提取详细错误信息
        String errorMessage = getDetailedErrorMessage(e);

        log.error("[ChatCompletionEngineService][buildErrorChunkResponse] robotChatUuid={}, errorMessage={}", robotChatUuid, errorMessage, e);

        // 1. 构建错误响应
        ChatCompletionResp errorResp = new ChatCompletionResp();
        errorResp.setId(robotChatUuid);
        errorResp.setObject("chat.completion.chunk");
        errorResp.setCreated(created);
        errorResp.setModel(robotUuid);

        ChatCompletionResp.Choice errorChoice = new ChatCompletionResp.Choice();
        errorChoice.setIndex(0);
        errorChoice.setFinishReason("error");

        ChatCompletionResp.Message errorDelta = new ChatCompletionResp.Message();
        errorDelta.setRole(OpenAiRoleEnum.ASSISTANT.getRoleValue());
        errorDelta.setContent(StringUtils.EMPTY);
        errorChoice.setDelta(errorDelta);

        errorResp.setChoices(Collections.singletonList(errorChoice));

        // 2. 返回错误分片 + [DONE] 标识（符合规范）
        return Flux.just(errorResp)
                .concatWith(Flux.just(buildFinalChunkResponse(robotChatUuid, robotUuid, created, StringUtils.EMPTY, false)));
    }

    /**
     * 获取详细的错误信息
     */
    private String getDetailedErrorMessage(Throwable error) {
        if (error == null) {
            return "未知错误";
        }

        // 1. 获取根因异常
        Throwable rootCause = error;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }

        // 2. 提取错误消息
        String message = rootCause.getMessage();
        if (StringUtils.isBlank(message)) {
            message = rootCause.getClass().getSimpleName();
        }

        // 3. 添加异常类型（便于排查）
        String exceptionType = rootCause.getClass().getSimpleName();

        // 4. 添加发生位置（可选）
        String location = "";
        StackTraceElement[] stackTrace = rootCause.getStackTrace();
        if (stackTrace != null && stackTrace.length > 0) {
            StackTraceElement firstElement = stackTrace[0];
            // 只取类名的最后一部分
            String className = firstElement.getClassName();
            className = className.substring(className.lastIndexOf('.') + 1);
            location = String.format(" [%s.%s:%d]",
                    className,
                    firstElement.getMethodName(),
                    firstElement.getLineNumber());
        }

        return String.format("%s: %s%s", exceptionType, message, location);
    }


    /**
     * 保存完整内容到数据库和缓存（异步执行，不阻塞流式返回）
     *
     * @param context     会话唯一标识
     * @param fullContent 完整的响应内容
     * @return Mono<Boolean> 保存结果（成功返回 true，失败返回 false）
     */
    private void saveFullContentToStorage(Context context, String fullContent) {
        long startTime = System.currentTimeMillis();
        String sessionId = context.getSessionId();
        log.debug("[ChatCompletionEngineService][saveFullContentToStorage] START, sessionId={}", sessionId);

        try {

            String emotion = StringUtils.defaultString(
                    context.getExtendData(ExtendDataParams.EMOTION, String.class));
            String intention = StringUtils.defaultString(
                    context.getExtendData(ExtendDataParams.INTENTION, String.class));

            String execModel = StringUtils.defaultString(
                    context.getExtendData(ExtendDataParams.INTENT_EXECMODEL, String.class));


            Boolean hangupFlag = context.getExtendData(ExtendDataParams.HANGUP_FLAG, Boolean.class);

            TextEngineMessage message = TextEngineMessage.builder()
                    .sessionId(context.getSessionId())
                    .messageId(context.getMessageId())
                    .build();
            JSONObject extendData = new JSONObject();

            if (StringUtils.isNotBlank(execModel)) {
                extendData.put(ExtendDataParams.INTENT_EXECMODEL, execModel);
            }

            if (Boolean.TRUE.equals(hangupFlag)) {
                extendData.put(ExtendDataParams.HANGUP_FLAG, true);
            }

            if (MapUtils.isNotEmpty(extendData)) {
                message.setExtendedData(extendData.toJSONString());
            }

            message.setEmotion(emotion);
            message.setIntention(intention);
            message.setModelContent(fullContent);
            // 步骤 2：更新数据库
            messageService.updateMessagesByMessageId(message);

            log.info("[ChatCompletionEngineService][saveFullContentToStorage] END, sessionId={}, fullContentLength={}, cost={}ms",
                    sessionId, fullContent.length(), System.currentTimeMillis() - startTime);

        } catch (Exception e) {
            log.error("[ChatCompletionEngineService][saveFullContentToStorage] ERROR, sessionId={}, cost={}ms",
                    context.getSessionId(), System.currentTimeMillis() - startTime, e);
            throw new CjjServerException(500, "保存完整内容到存储失败", e);
        }

    }
}
