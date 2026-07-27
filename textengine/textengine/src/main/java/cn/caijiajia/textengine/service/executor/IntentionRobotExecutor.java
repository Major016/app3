package cn.caijiajia.textengine.service.executor;

import cn.caijiajia.textengine.acl.collectioncallservice.CollectionCallServiceAcl;
import cn.caijiajia.textengine.acl.kbcore.KbCoreAcl;
import cn.caijiajia.textengine.acl.req.collectioncallservice.DialogueGenerateReq;
import cn.caijiajia.textengine.acl.req.collectioncallservice.IntentRecognizeReq;
import cn.caijiajia.textengine.acl.req.kbcore.KnowledgeResourceSearchReq;
import cn.caijiajia.textengine.acl.resp.collectioncallservice.IntentRecognizeResp;
import cn.caijiajia.textengine.acl.resp.kbcore.KnowledgeResourceItem;
import cn.caijiajia.textengine.common.constants.Constants;
import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.common.constants.MqConstants;
import cn.caijiajia.textengine.common.domain.*;
import cn.caijiajia.textengine.common.domain.log.RobotLatencyMetrics;
import cn.caijiajia.textengine.common.enums.OpenAiRoleEnum;
import cn.caijiajia.textengine.common.enums.RobotRelationModelType;
import cn.caijiajia.textengine.common.enums.RobotType;
import cn.caijiajia.textengine.common.resp.inner.RobotPromptInfoResp;
import cn.caijiajia.textengine.core.executor.RobotExecutor;
import cn.caijiajia.textengine.config.Configs;
import cn.caijiajia.textengine.config.configbean.CollectionCallServiceConfig;
import cn.caijiajia.textengine.config.configbean.KbcoreConfig;
import cn.caijiajia.textengine.enums.IntentionRobotScene;
import cn.caijiajia.textengine.mq.RabbitProduct;
import cn.caijiajia.textengine.mq.msg.IntentionMsg;
import cn.caijiajia.textengine.mq.msg.RabbitMessage;
import cn.caijiajia.textengine.service.CacheService;
import cn.caijiajia.textengine.util.ChatParserUtil;
import cn.caijiajia.textengine.util.ExpUtil;
import cn.caijiajia.textengine.util.MonitorMetricsReport;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 意图机器人流程
 * 流程：意图识别 -> 话术查询 -> 对话生成（流式）
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class IntentionRobotExecutor implements RobotExecutor {


    /**
     * 目标打断标识
     */
    private static final String TARGET_INTERRUPTED_TAG = "<ims_agent_interrupted>";

    /**
     * 结果打断标识
     */
    private static final String REPLACE_INTERRUPTED_TAG = "#interrupted#";

    /**
     * 情绪标记正则表达式，用于匹配 {{emotion=xxx}} 格式
     */
    private static final Pattern EMOTION_TAG_PATTERN = Pattern.compile("\\{\\{emotion=[^}]*\\}\\}");

    /**
     * 情绪提示词模板
     */
    private static final String EMOTION_PROMPT_TPL = "- **%s**：%s";


    @Resource
    private CollectionCallServiceAcl collectionCallServiceAcl;

    @Resource
    private KbCoreAcl kbCoreAcl;

    @Resource
    private Configs configs;

    @Resource
    private RabbitProduct rabbitProduct;

    @Resource(name = "ioAsyncExecutor")
    private Executor executor;


    @Resource
    private MonitorMetricsReport monitorMetricsReport;

    @Resource
    private CacheService cacheService;



    @Override
    public Flux<FlowResult> execute(Context context) {
        long startTime = System.currentTimeMillis();
        String invokeId = UUID.randomUUID().toString();
        String flowId = "flow_" + invokeId;
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String sessionId = context.getSessionId();

        String isFirstChat = context.getExtendData(ExtendDataParams.IS_FIRST_CHAT, String.class);

        String robotRelationId = StringUtils.defaultString(context.getExtendData(ExtendDataParams.LLM_ID, String.class),context.getRobotUuid());


        log.info("[IntentionRobotExecutor][{}] START, sessionId={}", traceId, sessionId);

        // 获取超时配置
        long intentTimeout = configs.getOpenAiChatApiConfig().getIntentRecognitionTimeout();

        // 状态标记
        AtomicBoolean isEmotionSet = new AtomicBoolean(false);
        AtomicBoolean isIntentSet = new AtomicBoolean(false);
        AtomicBoolean isHangupFlagSet = new AtomicBoolean(false);
        AtomicBoolean isFistContent = new AtomicBoolean(false);
        AtomicBoolean isReSetOutBondTarget = new AtomicBoolean(false);

        this.reSetOutBondTarget(StringUtils.EMPTY, context, isReSetOutBondTarget);

        // 执行流程：意图识别 -> 话术查询 -> 对话生成
        return executeIntentRecognition(context, traceId, sessionId, intentTimeout, isReSetOutBondTarget, isIntentSet, robotRelationId)
                .flatMapMany(tuple -> executeDialogueGeneration(
                        context, tuple, traceId, sessionId, startTime,
                        isEmotionSet, isIntentSet, isHangupFlagSet, isFistContent,
                        invokeId, flowId, isFirstChat, robotRelationId))
                .onErrorResume(error -> handleExecutionError(
                        context, error, sessionId, traceId, startTime, invokeId, flowId));
    }


    /**
     * 执行意图识别和话术查询
     *
     * @param context              context
     * @param traceId              traceId
     * @param sessionId            sessionId
     * @param intentTimeout        intentTimeout
     * @param isReSetOutBondTarget isReSetOutBondTarget
     * @param isIntentSet          isIntentSet
     * @param robotRelationId          robotRelationId
     * @return Mono<Object [ ]> - [0]: intent (String), [1]: scripts (List<KnowledgeResourceItem>)
     */
    private Mono<Object[]> executeIntentRecognition(Context context, String traceId, String sessionId,
                                                    long intentTimeout, AtomicBoolean isReSetOutBondTarget, AtomicBoolean isIntentSet, String robotRelationId) {
        long step1Start = System.currentTimeMillis();

        RobotRelationConfigInfo robotModelConfigCache = cacheService.getRobotModelConfigCache(robotRelationId, RobotRelationModelType.INTENT.name());

        if (Objects.isNull(robotModelConfigCache)) {
            CollectionCallServiceConfig.CollectionCallServiceUrl collectionCallServiceUrl = configs.getCollectionCallServiceConfig().getRobotModelMap()
                    .getOrDefault(robotRelationId, null);

            robotModelConfigCache = Optional.ofNullable(collectionCallServiceUrl).map(collectionCallServiceConf -> RobotRelationConfigInfo.builder()
                            .relationUuid(robotRelationId)
                            .isSystem(Boolean.TRUE)
                            .modelUrl(collectionCallServiceUrl.getIntentRecognizeUrl())
                            .build())
                    .orElse(null);

        }


        if (Objects.isNull(robotModelConfigCache)) {
            log.warn("[IntentionRobotExecutor][executeIntentRecognition] 意图模型关系配置不存在");
            return Mono.just(new Object[]{null, new ArrayList<KnowledgeResourceItem>()});
        }

        // 1. 意图识别（带超时）
        RobotRelationConfigInfo finalRobotModelConfigCache = robotModelConfigCache;
        return Mono.fromCallable(() -> Optional.ofNullable(recognizeIntent(context, finalRobotModelConfigCache)).orElse(new IntentRecognizeResp()))
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(java.time.Duration.ofSeconds(intentTimeout))
                .onErrorResume(error -> {
                    log.warn("[IntentionRobotExecutor][{}] 意图识别超时或失败（{}），跳过意图识别继续执行, sessionId={}, timeout={}s",
                            traceId, error.getClass().getSimpleName(), sessionId, intentTimeout);
                    return Mono.just(new IntentRecognizeResp());
                })
                .flatMap(intentResp -> {
                    // 保存 execModel
                    String execModel = Optional.ofNullable(intentResp)
                            .map(IntentRecognizeResp::getExecModel)
                            .orElse(StringUtils.EMPTY);

                    context.addExtendData(ExtendDataParams.INTENT_EXECMODEL, execModel);

                    // 记录意图识别延迟
                    monitorMetricsReport.latencyMetricsReport("query_intent", RobotLatencyMetrics.builder()
                            .latencyMs(System.currentTimeMillis() - step1Start)
                            .build());

                    // 提取意图
                    String intent = Optional.ofNullable(intentResp)
                            .map(IntentRecognizeResp::getIntent)
                            .orElse(StringUtils.EMPTY);

                    // 2. 如果有意图，异步查询话术；否则返回空列表
                    if (StringUtils.isNotBlank(intent)) {
                        // 重新设置拨打对象（仅在未设置时）
                        if (!isReSetOutBondTarget.get()) {
                            this.reSetOutBondTarget(intent, context, isReSetOutBondTarget);
                        }

                        // 保存意图
                        context.addExtendData(ExtendDataParams.INTENTION, intent);
                        isIntentSet.set(true);

                        log.info("[IntentionRobotExecutor][{}] 意图识别成功, sessionId={}, intent={}", traceId, sessionId, intent);

                        //发送意图
                        this.asyncSendIntent(sessionId, context.getMessageId(), intent, context.getUserCurrChatMessage(), traceId);


                        // 异步查询话术
                        long step2Start = System.currentTimeMillis();
                        return Mono.fromCallable(() -> searchScripts(context, intent))
                                .subscribeOn(Schedulers.boundedElastic())
                                .doOnNext(scripts -> {
                                    // 记录话术查询延迟
                                    monitorMetricsReport.latencyMetricsReport("query_scripts", RobotLatencyMetrics.builder()
                                            .latencyMs(System.currentTimeMillis() - step2Start)
                                            .build());

                                    // 记录话术查询数量
                                    monitorMetricsReport.latencyMetricsReport("query_scripts_count",
                                            CollectionUtils.isNotEmpty(scripts) ?
                                                    NumberUtils.BYTE_ONE.toString() : NumberUtils.BYTE_ZERO.toString());
                                })
                                .map(scripts -> new Object[]{intent, scripts});
                    } else {
                        // 没有意图，直接返回空话术列表
                        monitorMetricsReport.latencyMetricsReport("query_scripts_count", "2");
                        return Mono.just(new Object[]{null, new ArrayList<KnowledgeResourceItem>()});
                    }
                });
    }

    /**
     * 执行对话生成（流式）
     *
     * @param context         context
     * @param tuple           tuple
     * @param traceId         traceId
     * @param sessionId       sessionId
     * @param startTime       startTime
     * @param isEmotionSet    isEmotionSet
     * @param isIntentSet     isIntentSet
     * @param isHangupFlagSet isHangupFlagSet
     * @param isFistContent   isFistContent
     * @param invokeId        invokeId
     * @param flowId          flowId
     * @param isFirstChat          isFirstChat
     * @param robotRelationId          robotRelationId
     * @return Flux<FlowResult>
     */
    private Flux<FlowResult> executeDialogueGeneration(Context context, Object[] tuple, String traceId,
                                                       String sessionId, long startTime,
                                                       AtomicBoolean isEmotionSet, AtomicBoolean isIntentSet,
                                                       AtomicBoolean isHangupFlagSet, AtomicBoolean isFistContent, String invokeId, String flowId, String isFirstChat, String robotRelationId) {

        RobotRelationConfigInfo robotModelConfigCache = cacheService.getRobotModelConfigCache(robotRelationId, RobotRelationModelType.DIALOGUE.name());

        if (Objects.isNull(robotModelConfigCache)) {
            CollectionCallServiceConfig.CollectionCallServiceUrl collectionCallServiceUrl = configs.getCollectionCallServiceConfig().getRobotModelMap()
                    .getOrDefault(robotRelationId, null);

            robotModelConfigCache = Optional.ofNullable(collectionCallServiceUrl).map(collectionCallServiceConf -> RobotRelationConfigInfo.builder()
                            .relationUuid(robotRelationId)
                            .isSystem(Boolean.TRUE)
                            .modelUrl(collectionCallServiceUrl.getGenerateDialogueUtl())
                            .build())
                    .orElse(null);

        }


        if (Objects.isNull(robotModelConfigCache)) {
            log.error("[IntentionRobotExecutor][executeDialogueGeneration] 对话模型关系配置不存在");
            return Flux.error(ExpUtil.of(500, "对话模型关系配置不存在").unchecked());
        }

        String intent = (String) tuple[0];
        @SuppressWarnings("unchecked")
        List<KnowledgeResourceItem> scripts = (List<KnowledgeResourceItem>) tuple[1];

        // 构建对话请求
        DialogueGenerateReq dialogueReq = buildDialogueRequest(context, intent, scripts, robotModelConfigCache.getIsSystem());

        // 流式生成对话（返回 Flux<String>，每个 String 是 JSON 格式）
        long dialogueStartTime = System.currentTimeMillis();
        Flux<String> dialogueFlux = collectionCallServiceAcl.generateDialogue(dialogueReq, robotModelConfigCache);

        // 首包超时时间
        long firstPacketTimeoutSeconds = configs.getOpenAiChatApiConfig().getFirstPacketTimeout();

        // 首包超时检测：publish 共享同一上游订阅，对 next() 单独加 timeout
        // 首包到达后剩余流直接续上，不受包间隔超时约束
        Flux<String> timedDialogueFlux = dialogueFlux.publish(shared ->
                shared.next()
                        .timeout(java.time.Duration.ofSeconds(firstPacketTimeoutSeconds))
                        .flatMapMany(first -> Flux.concat(Flux.just(first), shared)));

        // 将流式 JSON 字符串转换为 FlowResult
        return timedDialogueFlux
                .map(jsonChunk -> processDialogueChunk(jsonChunk, context, traceId, sessionId, startTime,
                        dialogueStartTime, isEmotionSet, isIntentSet, isHangupFlagSet, isFistContent,
                        invokeId, flowId, isFirstChat))
                .filter(result -> StringUtils.isNotBlank(result.getContent()))
                .doOnComplete(() -> monitorMetricsReport.latencyMetricsReport("intent_chat_stream",
                        RobotLatencyMetrics.builder()
                                .isFistChat(isFirstChat)
                                .latencyMs(System.currentTimeMillis() - startTime)
                                .build()))
                .onErrorResume(java.util.concurrent.TimeoutException.class, e -> {
                    log.warn("[IntentionRobotExecutor][{}][FIRST-PACKET-TIMEOUT] 首包超时，sessionId={}, timeout={}s",
                            traceId, sessionId, firstPacketTimeoutSeconds);
                    return handleExecutionError(context, e, sessionId, traceId, startTime, invokeId, flowId);
                });
    }

    /**
     * 处理单个对话数据块
     *
     * @param jsonChunk         jsonChunk
     * @param context           context
     * @param traceId           traceId
     * @param sessionId         sessionId
     * @param startTime         startTime
     * @param dialogueStartTime dialogueStartTime
     * @param isEmotionSet      isEmotionSet
     * @param isIntentSet       isIntentSet
     * @param isHangupFlagSet   isHangupFlagSet
     * @param isFistContent     isFistContent
     * @param invokeId          invokeId
     * @param flowId            flowId
     * @return FlowResult
     */
    private FlowResult processDialogueChunk(String jsonChunk, Context context, String traceId, String sessionId,
                                            long startTime, long dialogueStartTime,
                                            AtomicBoolean isEmotionSet, AtomicBoolean isIntentSet,
                                            AtomicBoolean isHangupFlagSet, AtomicBoolean isFistContent,
                                            String invokeId, String flowId,String isFirstChat) {
        long latency = System.currentTimeMillis() - startTime;

        log.info("[IntentionRobotExecutor][{}] 收到数据块，sessionId={}, data={}", traceId, sessionId, jsonChunk);

        String returnChunk = StringUtils.EMPTY;

        try {
            // 处理 text 字段（最频繁，优先处理）
            if (jsonChunk.contains("\"text\"")) {
                JSONObject jsonObject = JSON.parseObject(jsonChunk);
                returnChunk = StringUtils.defaultString(jsonObject.getString("text"));

                if (StringUtils.isNotBlank(returnChunk) && !isFistContent.get()) {
                    isFistContent.set(true);
                    monitorMetricsReport.latencyMetricsReport("intent_chat_stream_first",
                            RobotLatencyMetrics.builder()
                                    .isFistChat(isFirstChat)
                                    .latencyMs(System.currentTimeMillis() - dialogueStartTime)
                                    .build());
                }
            }

            // 处理意图（兜底逻辑，仅在意图识别失败时从流中解析）
            if (!isIntentSet.get() && jsonChunk.contains("\"intent\"")) {
                processIntentFromStream(jsonChunk, context, traceId, sessionId, isIntentSet);
            }

            // 处理情绪
            if (!isEmotionSet.get() && jsonChunk.contains("\"emotion\"")) {
                processEmotionFromStream(jsonChunk, context, traceId, sessionId, isEmotionSet);
            }

            // 处理挂断标识
            if (!isHangupFlagSet.get() && jsonChunk.contains("\"hangup\"")) {
                processHangupFromStream(jsonChunk, context, traceId, sessionId, isHangupFlagSet);
            }

        } catch (Exception e) {
            log.error("[IntentionRobotExecutor][{}] 解析 JSON 数据失败，sessionId={}, data={}", traceId, sessionId, jsonChunk, e);
        }

        return FlowResult.builder()
                .invokeId(invokeId)
                .flowId(flowId)
                .success(true)
                .content(returnChunk)
                .latencyMs(latency)
                .build();
    }

    /**
     * 从流中处理意图
     *
     * @param jsonChunk   jsonChunk
     * @param context     context
     * @param traceId     traceId
     * @param sessionId   sessionId
     * @param isIntentSet isIntentSet
     */
    private void processIntentFromStream(String jsonChunk, Context context, String traceId,
                                         String sessionId, AtomicBoolean isIntentSet) {
        JSONObject jsonObject = JSON.parseObject(jsonChunk);
        String intentFromStream = jsonObject.getString("intent");

        if (StringUtils.isNotBlank(intentFromStream)) {
            context.addExtendData(ExtendDataParams.INTENTION, intentFromStream);
            isIntentSet.set(true);

            log.info("[IntentionRobotExecutor][{}] 从流中设置意图到 Context, sessionId={}, intent={}",
                    traceId, sessionId, intentFromStream);

            //发送意图
            this.asyncSendIntent(sessionId, context.getMessageId(), intentFromStream, context.getUserCurrChatMessage(), traceId);
        }
    }

    /**
     * 从流中处理情绪
     *
     * @param jsonChunk    jsonChunk
     * @param context      context
     * @param traceId      traceId
     * @param sessionId    sessionId
     * @param isEmotionSet isEmotionSet
     */
    private void processEmotionFromStream(String jsonChunk, Context context, String traceId,
                                          String sessionId, AtomicBoolean isEmotionSet) {
        JSONObject jsonObject = JSON.parseObject(jsonChunk);
        String emotionFromStream = jsonObject.getString("emotion");

        if (StringUtils.isNotBlank(emotionFromStream)) {
            context.addExtendData(ExtendDataParams.EMOTION, emotionFromStream);
            isEmotionSet.set(true);

            log.info("[IntentionRobotExecutor][{}] 设置情绪到 Context, sessionId={}, emotion={}",
                    traceId, sessionId, emotionFromStream);
        }
    }


    /**
     * 从流中处理挂断标识
     *
     * @param jsonChunk       jsonChunk
     * @param context         context
     * @param traceId         traceId
     * @param sessionId       sessionId
     * @param isHangupFlagSet isHangupFlagSet
     */
    private void processHangupFromStream(String jsonChunk, Context context, String traceId,
                                         String sessionId, AtomicBoolean isHangupFlagSet) {
        JSONObject jsonObject = JSON.parseObject(jsonChunk);
        String hangupFlag = jsonObject.getString("hangup");

        if (StringUtils.isNotBlank(hangupFlag)) {
            boolean isHangup = "挂断".equals(hangupFlag) || "挂机".equals(hangupFlag);
            context.addExtendData(ExtendDataParams.HANGUP_FLAG, isHangup);
            isHangupFlagSet.set(true);

            log.info("[IntentionRobotExecutor][{}] 设置挂断标识到 Context, sessionId={}, hangupFlag={}, isHangup={}",
                    traceId, sessionId, hangupFlag, isHangup);
        }
    }

    /**
     * 处理执行错误，返回兜底话术
     *
     * @param context   context
     * @param error     error
     * @param sessionId sessionId
     * @param traceId   traceId
     * @param startTime startTime
     * @param invokeId  invokeId
     * @param flowId    flowId
     * @return Flux<FlowResult>
     */
    private Flux<FlowResult> handleExecutionError(Context context, Throwable error, String sessionId,
                                                  String traceId, long startTime, String invokeId, String flowId) {

        monitorMetricsReport.errorReport("generate_dialogue_error");

        long totalCost = System.currentTimeMillis() - startTime;
        log.error("[IntentionRobotExecutor][{}][EXCEPTION] 执行失败，sessionId={}, totalCost={}ms, error={}",
                traceId, sessionId, totalCost, error.getMessage(), error);

        // 智能兜底策略：根据异常次数决定返回空话术还是兜底话术
        int errorCount = cacheService.incrementErrorCount(sessionId);
        int maxEmptyCount = configs.getOpenAiChatApiConfig().getMaxEmptyResponseCount();

        String responseContent;
        if (errorCount < maxEmptyCount) {
            // 异常次数未超过阈值
            responseContent = configs.getOpenAiChatApiConfig().getFallbackMessage();
            log.warn("[IntentionRobotExecutor][{}][FALLBACK-EMPTY] sessionId={}, errorCount={}/{}, 返回兜底话术1",
                    traceId, sessionId, errorCount, maxEmptyCount);
        } else {
            // 异常次数超过阈值，返回兜底话术（提示用户 + 挂断）
            responseContent = configs.getOpenAiChatApiConfig().getFinalFallbackMessage();
            context.addExtendData(ExtendDataParams.HANGUP_FLAG, true);

            log.warn("[IntentionRobotExecutor][{}][FALLBACK-MESSAGE] sessionId={}, errorCount={}/{}, 返回兜底话术2（提示用户）并设置挂断标识",
                    traceId, sessionId, errorCount, maxEmptyCount);
        }

        return Flux.just(FlowResult.builder()
                .invokeId(invokeId)
                .flowId(flowId)
                .success(true)
                .content(responseContent)
                .latencyMs(totalCost)
                .build());
    }

    /**
     * 意图识别
     * @param context context
     * @param robotModelConfigCache robotModelConfigCache
     * @return IntentRecognizeResp
     */
    private IntentRecognizeResp recognizeIntent(Context context, RobotRelationConfigInfo robotModelConfigCache) {
        String userInput = context.getUserCurrChatMessage();

        if (Constants.NO_SOUND.equals(userInput)) {
            return IntentRecognizeResp.builder().intent(Constants.NO_SOUND_INTENT)
                    .execModel("-999")
                    .build();
        }
        // 构建历史消息
        String historyMessage = this.buildHistoryMessage(context);

        String queue = context.getExtendData("OverdueStatus", String.class);

        JSONObject userData = JSON.parseObject(JSON.toJSONString(context.getExtendData()));

        IntentRecognizeReq request = IntentRecognizeReq.builder()
                .historyMessage(historyMessage)
                .userInput(userInput)
                .queue(queue)
                .userData(userData)
                .build();

        return collectionCallServiceAcl.intentRecognize(request, robotModelConfigCache);
    }

    /**
     * 查询话术
     * @param context context
     * @param intent intent
     * @return List<KnowledgeResourceItem>
     */
    private List<KnowledgeResourceItem> searchScripts(Context context, String intent) {
        KbcoreConfig kbcoreConfig = configs.getKbcoreConfig();
        // 从扩展信息中获取业务线和业务类型
        String tenant = kbcoreConfig.getTenantMap().getOrDefault(
                StringUtils.defaultString(context.getExtendData("tenant", String.class)), "postLoan");

         String businessType = context.getExtendData("robotBusinessType", String.class);

         if(StringUtils.isBlank(businessType)){
             //业务类型
             String overdueStatus = context.getExtendData("OverdueStatus", String.class);
             //本人 BR、SF
             String outbondTarget = context.getExtendData("outbondTarget", String.class);

             businessType = kbcoreConfig.getIntentBusinessTypeMap().get(overdueStatus + "_" + outbondTarget);

         }

        KnowledgeResourceSearchReq searchReq = KnowledgeResourceSearchReq.builder()
                .resourceType("SCRIPT")  // 话术类型
                .intent(intent)
                .tenant(tenant)
                .businessType(businessType)
                .limit(kbcoreConfig.getSearchIntentLimit())
                .random(true)
                .build();

        return kbCoreAcl.searchResources(searchReq);
    }


    /**
     * 构建对话生成
     * @param context context
     * @param intent intent
     * @param scripts scripts
     * @return DialogueGenerateReq
     */
    private DialogueGenerateReq buildDialogueRequest(Context context, String intent,
                                                     List<KnowledgeResourceItem> scripts, Boolean isSystem) {

        // 从 Context 扩展信息中获取业务参数
        String scene = Optional.ofNullable(IntentionRobotScene.of(context.getExtendData("tenant", String.class)))
                .map(IntentionRobotScene::getDesc).orElse(StringUtils.EMPTY);
        //业务类型
        String queue = context.getExtendData("OverdueStatus", String.class);

        //是否 API
        boolean isApi = StringUtils.equals("Y", context.getExtendData("IsApi", String.class));

        //历史沟通结果
        List<HistoryCommunication> historyCommunicationList = JSON.parseArray(context.getExtendData("summary", String.class), HistoryCommunication.class);

        String historyCommunicationStr = this.buildHistoryCommunicationString(historyCommunicationList);

        //客户信息
        JSONObject customerInfo = JSON.parseObject(JSON.toJSONString(context.getExtendData()));


        // 构建历史消息
        String historyMessage = this.buildHistoryMessage(context);

        // 提取话术内容列表
        List<String> scriptList = null;
        if (CollectionUtils.isNotEmpty(scripts)) {
            scriptList = scripts.stream()
                    .map(KnowledgeResourceItem::getContent)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toList());
        }

        DialogueGenerateReq result = DialogueGenerateReq.builder()
                .scene(scene)
                .queue(queue)
                .historyCommunication(historyCommunicationStr)
                .historyMessage(historyMessage)
                .userInput(context.getUserCurrChatMessage())
                .customerInformation(customerInfo)
                .isApi(isApi)
                .intent(intent)
                .scriptList(scriptList)
                .build();

        if (!isSystem) {
            result.setRolePersonality(StringUtils.defaultString(context.getExtendData("personalityType", String.class)));
            result.setEmotionRules(this.buildEmotionString(JSON.parseArray(Optional.ofNullable(context.getExtendData("emotions", String.class))
                    .orElse(JSON.toJSONString(new ArrayList<>())), RobotPromptInfoResp.Emotion.class)));

            Optional<RobotPromptInfoResp.RobotDialogueRule> robotDialogueRuleOpt = Optional.ofNullable(context.getExtendData("robotDialogueRule", String.class))
                    .map(str -> JSON.parseObject(str,RobotPromptInfoResp.RobotDialogueRule.class));
            result.setHangupCondition(robotDialogueRuleOpt.map(RobotPromptInfoResp.RobotDialogueRule::getHangup).orElse(StringUtils.EMPTY));
            result.setOtherRules(robotDialogueRuleOpt.map(RobotPromptInfoResp.RobotDialogueRule::getOtherRule).orElse(StringUtils.EMPTY));
            result.setDialogueStrategy(robotDialogueRuleOpt.map(RobotPromptInfoResp.RobotDialogueRule::getDialogueRule).orElse(StringUtils.EMPTY));

            result.setDialogueRestriction(StringUtils.defaultString(context.getExtendData("aiRobotDialogueLimit", String.class)));
            result.setSpecialScenario(StringUtils.defaultString(context.getExtendData("aiRobotSpecialScene", String.class)));
        }


        return result;
    }

    /**
     * 构建历史消息字符串
     * 格式：
     * AI1:XXXX
     * 客户 1:XXXX（意图）
     * AI2:XXX
     * 客户 2:XXXX（意图）
     *
     * @param context 上下文
     * @return 格式化的历史上下文字符串
     */
    private String buildHistoryMessage(Context context) {
        long startTime = System.currentTimeMillis();
        List<ChatMessage> historyList = context.getHisChatMessageList();
        if (CollectionUtils.isEmpty(historyList)) {
            return StringUtils.EMPTY;
        }

        StringBuilder sb = new StringBuilder();
        int aiCounter = 0;
        int customerCounter = 0;

        String roleName;
        String modelContent;
        int idx;
        for (ChatMessage msg : historyList) {
            String role = msg.getRole();
            String content = msg.getContent();

            if (OpenAiRoleEnum.USER.getRoleValue().equals(role)) {
                // 客户消息
                customerCounter++;
                idx = customerCounter;
                roleName = "客户";
                modelContent = content;
                try {
                    String intent = msg.getExtendData(ExtendDataParams.INTENTION, String.class);
                    if (StringUtils.isNotBlank(intent)) {
                        modelContent = content + "(" + intent + ")";
                    }
                } catch (Exception e) {
                    log.error("[IntentionRobotExecutor] 获取历史消息意图失败：{}", e.getMessage());
                }
            } else {
                aiCounter++;
                idx = aiCounter;
                roleName = "AI";
                // 处理内容：去掉情绪标记、替换打断标识
                modelContent = EMOTION_TAG_PATTERN.matcher(content).replaceAll("");
                modelContent = modelContent.replace(TARGET_INTERRUPTED_TAG, REPLACE_INTERRUPTED_TAG);
            }

            sb.append(roleName).append(idx).append(":").append(modelContent).append("\n");
        }

        // 移除最后一个换行符
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }

        log.debug("[IntentionRobotExecutor][buildHistoryMessage] END, cost={}ms, historyLength={}",
                System.currentTimeMillis() - startTime, sb.length());

        return sb.toString();
    }

    /**
     * 构建历史沟通结果字符串
     * 格式：通话 (下标): 结果时间；沟通结果；沟通小结。
     * 格式：通话 1:2025-10-01 20:00:00; 拒绝还款 - 首次；客户明确表示手里没钱，暂时无法还款，并主动挂断。
     * 通话 2:2025-10-02 10:00:00; 承诺还款；客户承诺在本周内还款。
     *
     * @param historyCommunicationList 历史沟通结果列表
     * @return 格式化的历史沟通字符串
     */
    public String buildHistoryCommunicationString(List<HistoryCommunication> historyCommunicationList) {
        if (CollectionUtils.isEmpty(historyCommunicationList)) {
            return StringUtils.EMPTY;
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < historyCommunicationList.size(); i++) {
            HistoryCommunication comm = historyCommunicationList.get(i);

            // 通话 (下标): 结果时间；沟通结果；沟通小结
            sb.append("通话").append(i + 1).append(":");
            sb.append(StringUtils.defaultString(comm.getResultDateTime(), "")).append(";");
            sb.append(StringUtils.defaultString(comm.getResult(), "")).append(";");
            sb.append(StringUtils.defaultString(comm.getResultDesc(), "")).append("。");

            // 每个需要换行符，最后一个不用
            if (i < historyCommunicationList.size() - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }


    /**
     * 重新设置拨打对象
     * @param currIntent currIntent
     * @param context context
     * @param isReSetOutBondTarget isReSetOutBondTarget
     */
    public void reSetOutBondTarget(String currIntent, Context context, AtomicBoolean isReSetOutBondTarget) {

        if (StringUtils.isNotBlank(currIntent)) {
            String sf = ChatParserUtil.getCallUserTypeByIntent(currIntent, configs.getSfIntentConfig());
            if (StringUtils.isNotBlank(sf)) {
                context.addExtendData("outbondTarget", sf);
                isReSetOutBondTarget.set(true);
                return;
            }
        }

        List<ChatMessage> chatMessageList = Optional.ofNullable(context.getHisChatMessageList()).orElse(Collections.emptyList());

        for (ChatMessage chatMessage : chatMessageList) {
            if (!OpenAiRoleEnum.USER.getRoleValue().equals(chatMessage.getRole())) {
                continue;
            }

            String oldIntention = chatMessage.getExtendData(ExtendDataParams.INTENTION, String.class);
            String sf = ChatParserUtil.getCallUserTypeByIntent(oldIntention, configs.getSfIntentConfig());
            if (StringUtils.isNotBlank(sf)) {
                context.addExtendData("outbondTarget", sf);
                isReSetOutBondTarget.set(true);
                return;
            }
        }
    }


    /**
     * asyncSendIntent
     *
     * @param sessionId sessionId
     * @param messageId messageId
     * @param intent    intent
     * @param userInput userInput
     * @param traceId   traceId
     */
    private void asyncSendIntent(String sessionId, String messageId, String intent, String userInput, String traceId) {
        if (Constants.NO_SOUND.equals(userInput) && !Boolean.parseBoolean(configs.getNoSoundSendIntentConfig())) {
            return;
        }

        // 异步发送意图消息
        CompletableFuture.runAsync(() -> {
            try {
                rabbitProduct.send(RabbitMessage.builder()
                        .exchange(MqConstants.VOICE_INTENTION_EXCHANGE)
                        .body(IntentionMsg.builder()
                                .sessionId(sessionId)
                                .messageId(messageId)
                                .intention(intent)
                                .build())
                        .build());
            } catch (Exception e) {
                log.error("[IntentionRobotExecutor][{}] 发送意图消息失败，sessionId={}", traceId, sessionId, e);
            }
        }, executor);
    }


    /**
     * 构建情绪提示词
     *
     * @param emotions emotions
     * @return String
     */
    private String buildEmotionString(List<RobotPromptInfoResp.Emotion> emotions) {
        if (CollectionUtils.isEmpty(emotions)) {
            return StringUtils.EMPTY;
        }
        return emotions.stream()
                .map(emotion -> String.format(EMOTION_PROMPT_TPL, emotion.getEmotionType(), emotion.getEmotionScene()))
                .collect(Collectors.joining("\n"));


    }



    @Override
    public String getRobotType() {
        return RobotType.INTENTION.name();
    }
}
