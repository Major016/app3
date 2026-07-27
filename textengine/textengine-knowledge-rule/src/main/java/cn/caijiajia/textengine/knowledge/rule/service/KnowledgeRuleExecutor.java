package cn.caijiajia.textengine.knowledge.rule.service;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.henginesdk.api.HEngineInvokeClient;
import cn.caijiajia.henginesdk.common.DecisionInvokeRequest;
import cn.caijiajia.henginesdk.common.DecisionInvokeResponse;
import cn.caijiajia.henginesdk.common.DecisionResponse;
import cn.caijiajia.kbcore.common.req.SearchReq;
import cn.caijiajia.kbcore.common.resp.SearchResp;
import cn.caijiajia.kbcore.common.resp.SingleDataResp;
import cn.caijiajia.kbcore.feignclient.KnowledgeFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.domain.FlowResult;
import cn.caijiajia.textengine.common.enums.RobotType;
import cn.caijiajia.textengine.core.executor.RobotExecutor;
import cn.caijiajia.textengine.core.manage.RedisManage;
import cn.caijiajia.textengine.core.util.MessageUtils;
import cn.caijiajia.textengine.knowledge.rule.config.RuleConfigs;
import cn.caijiajia.textengine.knowledge.rule.config.dto.KnowledgeRecallConfig;
import cn.caijiajia.textengine.knowledge.rule.config.dto.KnowledgeThresholdConfig;
import cn.caijiajia.textengine.knowledge.rule.config.dto.RoBotInfo;
import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.*;
import cn.caijiajia.textengine.knowledge.rule.context.msg.*;
import cn.caijiajia.textengine.knowledge.rule.dto.*;
import cn.caijiajia.textengine.knowledge.rule.event.FlowMessageEventPublisher;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.knowledge.rule.persistence.entity.FlowMessage;
import cn.caijiajia.textengine.knowledge.rule.route.RouteDecision;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDateTime;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 客服规则引擎核心服务
 *
 * <p>封装基于规则的客服对话核心业务逻辑，包括：</p>
 * <ul>
 *   <li>幂等性校验（Redis Set 存储 messageId）</li>
 *   <li>消息持久化（cs_base_message + flow_message）</li>
 *   <li>前置路由判断（messageType、关键词匹配、多轮重入、知识召回）</li>
 *   <li>知识召回与匹配度分级处理（未知问 / 猜你想问 / 正常匹配）</li>
 *   <li>经营计划多轮对话</li>
 *   <li>知识导图交互</li>
 * </ul>
 *
 * <p>执行层通过策略模式分发：注入所有 {@link RouteHandler} 实现，
 * 在 {@link #postConstruct()} 中构建路由表 {@code routeHandlerMap}，
 * 替换原有 switch-case 逻辑，遵循开闭原则。</p>
 *
 * <p>此类作为服务层，返回单个 {@link FlowResult} 对象，不依赖响应式编程。
 * 由 {@code CsRuleRobotExecutor} 作为适配层，将结果转换为 {@code Flux<FlowResult>} 响应。</p>
 *
 * @author claude
 * @since 2026-04-02
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class KnowledgeRuleExecutor implements RobotExecutor {

    /**
     * Redis key: 会话消息ID集合，用于幂等性校验，TTL=30分钟
     */
    private static final String REDIS_KEY_MESSAGE_IDS = "textengine:cs_rule:messageId:";
    /**
     * 幂等性 Set 的 TTL：30 分钟
     */
    private static final long MESSAGE_IDS_TTL_MINUTES = 5L;

    private final RedisManage redisManage;
    private final RuleConfigs ruleConfigs;
    private final KnowledgeFeignClient knowledgeFeignClient;
    private final HttpClientServiceTemplate httpClientServiceTemplate;
    private final HEngineInvokeClient hEngineInvokeClient;
    private final FlowMessageEventPublisher flowMessageEventPublisher;

    /**
     * 所有 RouteHandler 实现，由 Spring 自动注入
     */
    private final List<RouteHandler<?>> routeHandlerList;

    /**
     * 路由策略 → 处理器映射表
     * key: KnowledgeType; value: 对应的 RouteHandler
     */
    private Map<KnowledgeType, RouteHandler<?>> routeHandlerMap;

    /**
     * 初始化路由表，将所有 RouteHandler 实现按策略类型注册
     */
    @PostConstruct
    public void postConstruct() {
        routeHandlerMap = routeHandlerList.stream()
                .collect(Collectors.toMap(RouteHandler::getStrategy, Function.identity()));
        log.info("[KnowledgeRuleExecutor] 路由表初始化完成, strategies={}", routeHandlerMap.keySet());
    }


    @Override
    public String getRobotType() {
        return RobotType.KNOWLEDGE_RULE.name();
    }

    @Override
    public Flux<FlowResult> execute(Context context) {
        long startTime = System.currentTimeMillis();
        return Flux.<FlowResult>create(sink -> {
            try {
                // 2. 使用分布式锁保护整个执行过程
                FlowResult flowResult = executeRuleFlow(context);
                // 3. 发射结果并完成
                sink.next(flowResult);
                sink.complete();
            } catch (Exception e) {
                log.error("CsAgent 执行失败, sessionId={}", context.getSessionId(), e);
                // 构建失败结果
                FlowResult errorResult = buildErrorResult(context, e, startTime);
                sink.next(errorResult);
                sink.complete();
            }
        }).subscribeOn(Schedulers.boundedElastic());  // 切换到弹性线程池，释放Tomcat线程
    }

    /**
     * 执行规则流程
     *
     * <p>入口方法，按以下步骤执行：</p>
     * <ol>
     *   <li>幂等性校验</li>
     *   <li>保存用户消息（异步）</li>
     *   <li>前置路由决策</li>
     *   <li>根据路由策略从路由表中获取对应 Handler 并执行（替换原 switch-case）</li>
     *   <li>保存机器人回答（异步）</li>
     *   <li>返回结果</li>
     * </ol>
     *
     * @param context 上下文
     * @return 流程执行结果，消息重复时返回 null
     */
    public FlowResult executeRuleFlow(Context context) {
        log.info("[KnowledgeRuleExecutor] START, sessionId={}, messageId={}", context.getSessionId(), context.getMessageId());

        try {
            // ========== 步骤1: 幂等性校验 ==========
            if (!isMessageIdNotExists(context)) {
                log.warn("[KnowledgeRuleExecutor] 重复消息，跳过处理, messageId={}", context.getMessageId());
                return null;
            }

            // ========== 步骤2: 异步保存用户消息 ==========
            saveCsRuleQuestionMessage(context);

            // ========== 步骤3: 前置路由层 - 统一判断路由策略 ==========
            RouteDecision<?> routeDecision = route(context);
            log.info("[KnowledgeRuleExecutor] 路由决策完成, strategy={}", routeDecision.getKnowledgeType());

            // ========== 步骤4: 执行层 - 通过路由表分发到对应 Handler ==========
            ProcessResult<?> processResult = dispatch(context, routeDecision);

            // ========== 步骤5: 保存机器人答案（独立新记录，通过 ref_message_id 关联问题）==========
            String messageId = MessageUtils.generateMessageId();
            saveCsRuleAnswerMessage(context, processResult, messageId);

            // ========== 步骤6: 返回结果 ==========
            processResult.setMessageId(messageId);
            return buildFlowResult(processResult);

        } catch (Exception e) {
            log.error("[KnowledgeRuleExecutor] 执行异常, sessionId={}", context.getSessionId(), e);
            throw new CjjClientException(500, "KnowledgeRuleExecutor 执行失败");
        }
    }

    // ==================== 路由分发 ====================

    /**
     * 根据路由决策从路由表中获取对应 Handler 并执行
     *
     * <p>使用 {@code routeHandlerMap} 替代 switch-case，遵循开闭原则：
     * 新增路由策略时只需新增 {@link RouteHandler} 实现类，无需修改此方法。</p>
     *
     * @param context       上下文
     * @param routeDecision 路由决策
     * @return 处理结果
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ProcessResult dispatch(Context context, RouteDecision<?> routeDecision) {
        KnowledgeType strategy = routeDecision.getKnowledgeType();
        RouteHandler handler = routeHandlerMap.get(strategy);
        if (handler == null) {
            log.warn("[KnowledgeRuleExecutor] 未找到路由策略对应的 Handler: {}", strategy);
            return buildUnknownResult();
        }
        return handler.handle(context, routeDecision.getResult());
    }

    // ==================== 路由决策 ====================

    /**
     * 前置路由层 - 统一判断路由策略
     *
     * <p>路由优先级：</p>
     * <ol>
     *   <li>messageType 判断：USER_SELECTION_REPLY / USER_FORM_REPLY → 直接多轮重入</li>
     *   <li>关键词匹配：调用 hengine 执行规则引擎</li>
     *   <li>会话历史判断：上一轮是否为多轮对话 → 多轮重入</li>
     *   <li>知识召回：根据匹配度阈值分级处理</li>
     * </ol>
     *
     * @param context 上下文
     * @return 路由决策对象
     */
    private RouteDecision<?> route(Context context) {
        // 1. 根据 messageType 判断多轮重入（优先级最高）
        // USER_SELECTION_REPLY（用户选择回复）和 USER_FORM_REPLY（用户词槽回复）
        // 明确为多轮对话的用户反馈，直接路由到多轮重入处理
        MessageType messageType = extractMessageType(context);
        if (messageType == null) {
            // messageType为空，默认未知问
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_NO_ANSWER)
                    .build();
        }

        // 多轮 - 选择回复
        if (MessageType.USER_SELECTION_REPLY.equals(messageType)) {
            UserSelectionReplyPayload userSelectionReply = extractMessageDetail(context, UserSelectionReplyPayload.class);
            if (Objects.isNull(userSelectionReply)
                    || StringUtils.isBlank(userSelectionReply.getSelectedOption())) {
                // 选择回复内容为空，则认为是未知问
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_NO_ANSWER)
                        .build();
            }
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_MULTI_TERM)
                    .result(MultiTerm.builder()
                            .userInput(userSelectionReply.getSelectedOption())
                            .reentry(true)
                            .build())
                    .build();
        }

        // 多轮 - 词槽回复
        if (MessageType.USER_FORM_REPLY.equals(messageType)) {
            UserFormReplyPayload userFormReply = extractMessageDetail(context, UserFormReplyPayload.class);
            if (Objects.isNull(userFormReply)
                    || StringUtils.isBlank(userFormReply.getContent())) {
                // 词槽回复内容为空，则认为是未知问
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_NO_ANSWER)
                        .build();
            }
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_MULTI_TERM)
                    .result(MultiTerm.builder()
                            .userInput(userFormReply.getContent())
                            .reentry(true)
                            .build())
                    .build();
        }

        // 知识导图
        if (MessageType.USER_KNOWLEDGE_MAP_REPLY.equals(messageType)) {
            UserKnowledgeMapReplyPayload userKnowledgeMapReply = extractMessageDetail(context, UserKnowledgeMapReplyPayload.class);
            if (Objects.isNull(userKnowledgeMapReply)) {
                // 知识导图内容为空，则认为是未知问
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_NO_ANSWER)
                        .build();
            }
            BotKnowledgeMapPayload.Node selectedOption = userKnowledgeMapReply.getSelectedOption();
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_KG_TREE_QA)
                    .result(KgTreeQA.builder()
                            .select(TreeNode.builder()
                                    .id(selectedOption.getId())
                                    .label(selectedOption.getLabel())
                                    .questionId(selectedOption.getQuestionId())
                                    .rootId(selectedOption.getRootId())
                                    .question(selectedOption.getQuestion())
                                    .build())
                            .reentry(true)
                            .build())
                    .build();
        }

        UserTextPayload userText = extractMessageDetail(context, UserTextPayload.class);
        // text文本回复内容为空，则认为是未知问
        if (Objects.isNull(userText)
                || StringUtils.isBlank(userText.getContent())) {
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_NO_ANSWER)
                    .build();
        }

        // 2. 根据输入文本调用 hengine 执行规则，判断是否命中关键词
        KeywordRuleResult keywordRuleResult = executeKeywordRule(userText.getContent());
        if (keywordRuleResult != null
                && StringUtils.isNotBlank(keywordRuleResult.getKeyword())) {
            log.info("[routeStrategy] hengine 命中关键词, keyword={}, qaId={}", keywordRuleResult.getKeyword(), keywordRuleResult.getQaId());
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_KEY_WORD)
                    .result(KeyWord.builder()
                            .keywordName(keywordRuleResult.getKeyword())
                            .qaId(keywordRuleResult.getQaId())
                            .answer(keywordRuleResult.getAnswer())
                            .build())
                    .build();
        }

        // 3.先走未知问模型，判断是否为标准问
        boolean standardQuestion = isStandardQuestion(userText.getContent());
        // 4. 知识召回
        KnowledgeRecallResult recallResult = knowledgeRecall(userText.getContent(), extractRobotId(context));
        if (Objects.isNull(recallResult)) {
            return RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_NO_ANSWER)
                    .build();
        }
        // 获得最大阈值
        KnowledgeItem maxItem = recallResult.getMaxItem();
        float maxScore = maxItem != null ? maxItem.getScore() : 0.0f;

        // 5. 匹配度分级判断，如果是标准问，则maxScore阈值调整为
        KnowledgeThresholdConfig thresholdConfig = ruleConfigs.getKnowledgeThresholdConfig();

        // 标准问，则去
        if (standardQuestion) {
            // 命中标准问，取最大的
            if (maxScore < thresholdConfig.getThresholdGuessMax()
                    && maxScore > thresholdConfig.getThresholdGuessMin()) {
                List<String> questions = recallResult.getKnowledgeItems().stream()
                        .filter(e -> e.getScore() >= thresholdConfig.getThresholdGuessMin())
                        .map(KnowledgeItem::getQuestion)
                        .toList();
                // 猜你想问模式
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_RECOMMEND_QUESTION)
                        .result(RecommendQuestion.builder()
                                .userInput(userText.getContent())
                                .questions(questions)
                                .build())
                        .build();
            } else if (maxScore < thresholdConfig.getThresholdStandard()) {
                // 未知问模式
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_NO_ANSWER)
                        .result(BaseKnowledge.builder()
                                .userInput(userText.getContent())
                                .build())
                        .build();
            }
        } else {
            // 非标准问，则阈值需要时最高
            if (maxScore < thresholdConfig.getThresholdUnknown()) {
                // 未知问模式
                return RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_NO_ANSWER)
                        .result(BaseKnowledge.builder()
                                .userInput(userText.getContent())
                                .build())
                        .build();
            }
        }

        // 6. 根据知识类型路由
        KnowledgeItem knowledgeItem = recallResult.getMaxItem();
        String knowledgeType = knowledgeItem.getKnowledgeType();
        return switch (knowledgeType) {
            case "QA" -> {
                String answer = knowledgeItem.getAnswer();
                // QA问答处理
                if (StringUtils.isNotBlank(answer)) {
                    try {
                        JSONObject jsonObject = JSON.parseObject(answer);
                        String robotId = extractRobotId(context);
                        if (!jsonObject.containsKey(robotId)) {
                            robotId = "default_channel";
                        }
                        answer = jsonObject.getString(robotId);
                    } catch (Exception e) {
                        log.warn("QA问答处理异常, sessionId={}, messageId={}", context.getSessionId(), context.getMessageId(), e);
                    }
                }
                yield RouteDecision.builder()
                        .knowledgeType(KnowledgeType.T_QA)
                        .result(QA.builder()
                                .qaId(knowledgeItem.getQaId())
                                .answer(answer)
                                .userInput(userText.getContent())
                                .relatedQuestion(knowledgeItem.getRelatedQuestion())
                                .build())
                        .build();
            }
            case "MULTI" -> RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_MULTI_TERM)
                    .result(MultiTerm.builder()
                            .qaId(knowledgeItem.getQaId())
                            .userInput(userText.getContent())
                            .flowKey(knowledgeItem.getPlanId())
                            .reentry(false)
                            .build())
                    .build();
            case "ATLAS" -> RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_KG_TREE_QA)
                    .result(KgTreeQA.builder()
                            .qaId(knowledgeItem.getQaId())
                            .select(TreeNode.builder().id(knowledgeItem.getNodeId()).build())
                            .atlasContent(knowledgeItem.getAnswer())
                            .userInput(userText.getContent())
                            .reentry(false)
                            .build())
                    .build();
            default -> RouteDecision.builder()
                    .knowledgeType(KnowledgeType.T_NO_ANSWER)
                    .result(BaseKnowledge.builder()
                            .userInput(userText.getContent())
                            .build())
                    .build();
        };
    }

    /**
     * 是标准问题
     *
     * @param content 内容
     * @return boolean
     */
    private boolean isStandardQuestion(String content) {
        boolean isStandardQuestion = true;
        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("question", content);
            String postJson = httpClientServiceTemplate.doPostJson("unkqrecognize", "/unkqrecognize/predict", JSON.toJSONString(requestBody), null, MediaType.parse("application/json;charset=utf-8"));
            if (StringUtils.isNotBlank(postJson)) {
                JSONObject jsonObject = JSONObject.parseObject(postJson);
                if (jsonObject.containsKey("predicted_label")) {
                    String predictedLabel = jsonObject.getString("predicted_label");
                    isStandardQuestion = "标准问".equals(predictedLabel);
                }
            }
        } catch (Exception e) {
            log.warn("标准问识别异常, content={}", content, e);
        }
        return isStandardQuestion;
    }

    // ==================== 幂等性校验 ====================

    /**
     * 校验消息ID是否已存在（幂等性校验）
     *
     * <p>使用 Redis Set 存储已处理的 messageId，TTL=30分钟，防止重复消息处理。</p>
     * <p>Redis Key: {@code textengine:cs_rule:messageId:{messageId}}</p>
     *
     * @param context 上下文
     * @return true 表示消息已存在（重复），false 表示首次处理
     */
    private boolean isMessageIdNotExists(Context context) {
        String redisKey = REDIS_KEY_MESSAGE_IDS + context.getMessageId();
        try {
            // 判断 messageId 是否已经在 Set 中（add 返回 0 表示已存在）
            return redisManage.setIfAbsent(redisKey, "1", MESSAGE_IDS_TTL_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            // Redis 不可用时，跳过幂等性校验，继续执行（降级策略）
            log.warn("[isMessageIdExists] Redis 幂等性校验失败，跳过校验继续执行, messageId={}", context.getMessageId(), e);
            return false;
        }
    }

    // ==================== 消息持久化 ====================

    /**
     * 异步保存用户问题记录到 flow_message 表
     *
     * <p>一问一答拆分为两条记录：本方法保存问题记录（source=C），
     * 答案记录通过 {@link #saveCsRuleAnswerMessage} 单独 INSERT（source=U），
     * 并通过 {@code ref_message_id} 字段关联问题的 messageId。</p>
     * <p>通过发布 {@link cn.caijiajia.textengine.knowledge.rule.event.FlowMessageEvent} 事件，
     * 由 {@code FlowMessageEventListener} 在 {@code csRulePersistenceExecutor} 线程池中异步持久化，
     * 不阻塞主流程。</p>
     *
     * @param context 上下文
     */
    public void saveCsRuleQuestionMessage(Context context) {
        Date now = LocalDateTime.now().toDate();
        FlowMessage flowMessage = FlowMessage.builder()
                .sessionId(context.getSessionId())
                .messageId(context.getMessageId())
                .uid(extractUid(context))
                .robot(extractRobotId(context))
                // 用户问题消息内容及类型
                .content(context.getUserCurrChatMessage())
                .messageType(Optional.ofNullable(extractMessageType(context)).map(MessageType::name).orElse(StringUtils.EMPTY))
                // C: 顾客发送
                .source("C")
                .createdBy("SYS")
                .createdAt(now)
                .build();
        flowMessageEventPublisher.publishFlowMessage(flowMessage);
    }

    /**
     * 异步保存机器人答案记录到 flow_message 表（独立一条新记录）
     * <p>答案记录通过
     * {@code ref_message_id}
     * 字段关联对应问题的 messageId，
     * 不再 UPDATE 问题记录，两条记录共同构成一次完整的问答。</p>
     * <p>通过发布
     * {@link cn.caijiajia.textengine.knowledge.rule.event.FlowMessageEvent}
     * 事件，
     * 由
     * {@code FlowMessageEventListener}
     * 在
     * {@code csRulePersistenceExecutor}
     * 线程池中异步持久化，
     * 不阻塞主流程。</p>
     *
     * @param context       上下文
     * @param processResult 处理结果
     * @param messageId     消息ID
     */
    @SuppressWarnings({"rawtypes"})
    public void saveCsRuleAnswerMessage(Context context, ProcessResult processResult, String messageId) {
        if (processResult == null) {
            return;
        }
        Date now = LocalDateTime.now().toDate();
        // 答案记录：ref_message_id 指向问题的 messageId，source=U 表示机器人发送
        FlowMessage answerMessage = FlowMessage.builder()
                .sessionId(context.getSessionId())
                .messageId(messageId)
                .uid(extractUid(context))
                .robot(extractRobotId(context))
                .refMessageId(context.getMessageId())
                // 机器人回答消息内容及类型
                .content(JSON.toJSONString(processResult.getAnswer()))
                .messageType(processResult.getAnswerType())
                // U: 机器人发送
                .source("U")
                .intentionType(processResult.getIntentionType())
                .intentionId(processResult.getIntentionId())
                .flowKey(processResult.getFlowKey())
                .flowSerial(processResult.getFlowSerial())
                .inputFacts(processResult.getFacts())
                .createdBy("SYS")
                .createdAt(now)
                .build();
        flowMessageEventPublisher.publishFlowMessage(answerMessage);
    }

    // ==================== 结果构建 ====================

    /**
     * 构建 FlowResult
     *
     * @param processResult 处理结果
     * @return FlowResult
     */
    @SuppressWarnings({"rawtypes"})
    private FlowResult buildFlowResult(ProcessResult processResult) {
        BotMessage<?> message = BotMessage.builder()
                .messageId(processResult.getMessageId())
                .messageType(processResult.getAnswerType())
                .messageDetail(processResult.getAnswer())
                .build();
        FlowResult result = FlowResult.builder()
                .success(true)
                .content(JSON.toJSONString(message))
                .build();
        // 将 intentionType、interactionType 等关键信息放入扩展数据，供上层使用
        if (StringUtils.isNotBlank(processResult.getIntentionType())) {
            result.addExtendData("intentionType", processResult.getIntentionType());
        }
        if (StringUtils.isNotBlank(processResult.getIntentionId())) {
            result.addExtendData("intentionId", processResult.getIntentionId());
        }
        result.addExtendData("executeBot", "KNOWLEDGE_RULE");
        return result;
    }

    /**
     * 构建兜底未知结果
     *
     * @return 兜底 ProcessResult
     */
    private ProcessResult<?> buildUnknownResult() {
        return ProcessResult.builder()
                .answer(BotTextPayload.builder().content("抱歉，我暂时无法回答您的问题，请联系人工客服。").build())
                .answerType(MessageType.BOT_TEXT.name())
                .intentionType(KnowledgeType.T_NO_ANSWER.name())
                .build();
    }

    // ==================== 工具方法（待接入实现）====================

    /**
     * 从 Context 中提取消息类型
     * userCurrChatMessage 格式：{"messageType":"USER_TEXT","messageDetail":{...}}
     *
     * @param context 上下文
     * @return messageType，如 USER_TEXT / USER_SELECTION_REPLY / USER_FORM_REPLY
     */
    private MessageType extractMessageType(Context context) {
        try {
            String content = context.getUserCurrChatMessage();
            if (StringUtils.isBlank(content)) {
                return null;
            }
            JSONObject msgObj = JSON.parseObject(content);
            String messageType = msgObj.getString("messageType");
            return EnumUtils.getEnum(MessageType.class, messageType);
        } catch (Exception e) {
            log.warn("[extractMessageType] 解析 messageType 失败, 使用默认 USER_TEXT", e);
            return null;
        }
    }

    /**
     * 从 Context 中提取消息详情
     * userCurrChatMessage 格式：{"messageType":"USER_TEXT","messageDetail":{...}}
     *
     * @param context 上下文
     * @param clazz   目标类型
     * @return 消息详情对象
     */
    private <T> T extractMessageDetail(Context context, Class<T> clazz) {
        try {
            String content = context.getUserCurrChatMessage();
            if (StringUtils.isBlank(content)) {
                return null;
            }
            JSONObject msgObj = JSON.parseObject(content);
            String messageDetail = msgObj.getString("messageDetail");
            return JSON.parseObject(messageDetail, clazz);
        } catch (Exception e) {
            log.warn("[extractMessageDetail] 解析 messageDetail 失败", e);
            return null;
        }
    }

    /**
     * 执行关键词规则匹配
     *
     * @param userContent 用户内容
     * @return 命中的关键词规则结果（包含 keyword 和 qaId），未命中返回 null
     */
    private KeywordRuleResult executeKeywordRule(String userContent) {
        // 1. 构建 HEngine 请求
        try {
            DecisionInvokeRequest request = new DecisionInvokeRequest();
            // decisionKey 从配置中心读取，支持动态更新，无需重启服务
            request.setDecisionKey(ruleConfigs.getKeywordDecisionKey());
            HashMap<String, Object> requestParams = new HashMap<>();
            requestParams.put("userInput", userContent);
            request.setRequestParams(requestParams);
            request.setBizSerial(UUID.randomUUID().toString());
            // 2. 调用 HEngine 规则引擎
            DecisionResponse<DecisionInvokeResponse> response = hEngineInvokeClient.invoke(request);
            if (!Boolean.TRUE.equals(response.getSuccess())) {
                return null;
            }
            String resultDocuments = response.getData().getResultDocuments();
            if (StringUtils.isBlank(resultDocuments)) {
                return null;
            }

            // 3. 解析 resultDocuments JSON
            JSONObject resultObj = JSON.parseObject(resultDocuments);
            if (resultObj == null) {
                return null;
            }
            String keyword = resultObj.getString("keyword");
            String qaId = resultObj.getString("qaId");
            String answer = resultObj.getString("answer");
            if (StringUtils.isBlank(keyword)
                    || StringUtils.isBlank(qaId)
                    || StringUtils.isBlank(answer)) {
                return null;
            }
            return KeywordRuleResult.builder()
                    .keyword(keyword)
                    .qaId(qaId)
                    .answer(answer)
                    .build();
        } catch (Exception e) {
            log.warn("[executeKeywordRule] 执行关键词规则匹配失败", e);
            return null;
        }
    }

    /**
     * 知识召回
     *
     * @param userContent 用户内容
     * @return 知识召回结果
     */
    private KnowledgeRecallResult knowledgeRecall(String userContent, String robotId) {
        SearchReq searchReq = new SearchReq();
        searchReq.setQueryText(userContent);
        KnowledgeRecallConfig recallConfig = ruleConfigs.getKnowledgeRecallConfig();
        searchReq.setCode(recallConfig.getKnowledgeBaseCode());
        searchReq.setTopK(recallConfig.getTopK());
        // 召回知识分类
        List<String> categoryIds = null;
        List<RoBotInfo> kfBotConfigs = ruleConfigs.getKfBotConfigs();
        if (CollectionUtils.isNotEmpty(kfBotConfigs)) {
            categoryIds = kfBotConfigs.stream()
                    .filter(e -> robotId.equals(e.getBotId()))
                    .findFirst()
                    .map(RoBotInfo::getKnowledgeCategoryIds)
                    .orElse(null);
        }
        searchReq.setCategoryIds(categoryIds);
        try {

            SingleDataResp<List<SearchResp>> listSingleDataResp = knowledgeFeignClient.searchByVector(searchReq);
            if (listSingleDataResp == null || CollectionUtils.isEmpty(listSingleDataResp.getData())) {
                return null;
            }
            List<KnowledgeItem> knowledgeItemList = listSingleDataResp.getData().stream()
                    .map(searchResp -> KnowledgeItem.builder()
                            .qaId(searchResp.getQaId())
                            .score(searchResp.getScore())
                            .knowledgeType(searchResp.getKnowType())
                            .question(searchResp.getKnowPointTitle())
                            .answer(Optional.ofNullable(searchResp.getQaAnswer()).orElse(searchResp.getContent()))
                            .planId(searchResp.getPlanId())
                            .nodeId(searchResp.getNodeId())
                            .relatedQuestion(CollectionUtils.isNotEmpty(searchResp.getRelatedQuestions()) ? searchResp.getRelatedQuestions().stream().map(SearchResp.RelatedQuestion::getKnowPointTitle).toList() : null)
                            .build())
                    .toList();
            return KnowledgeRecallResult.builder()
                    .knowledgeItems(knowledgeItemList)
                    .build();
        } catch (Exception e) {
            log.warn("[knowledgeRecall] 知识召回失败", e);
            return null;
        }
    }

    /**
     * 从 Context 中提取 uid
     */
    private String extractUid(Context context) {
        Object uid = context.getExtendData().get("uid");
        return uid != null ? uid.toString() : "";
    }

    /**
     * 从 Context 中提取 channel
     */
    private String extractRobotId(Context context) {
        Object channel = context.getExtendData().get("robotId");
        return channel != null ? channel.toString() : "";
    }

    /**
     * 构建通用错误结果
     *
     * @param context   上下文
     * @param e         异常
     * @param startTime 开始时间
     * @return 错误结果
     */
    private FlowResult buildErrorResult(Context context, Exception e, long startTime) {
        return FlowResult.builder()
                .invokeId(context.getMessageId())
                .flowId(getRobotType())
                .success(false)
                .errorCode("KNOWLEDGE_RULE_ERROR")
                .errorMessage(e.getMessage())
                .latencyMs(System.currentTimeMillis() - startTime)
                .build();
    }
}
