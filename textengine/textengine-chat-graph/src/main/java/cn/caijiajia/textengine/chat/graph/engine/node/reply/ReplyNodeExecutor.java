package cn.caijiajia.textengine.chat.graph.engine.node.reply;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPromptConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPurposeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.node.reply.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.log.detail.LlmCallDetail;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 机器人回复节点执行器。
 * <p>
 * 根据回复节点配置生成固定话术或调用 LLM 生成动态回复。
 * 当节点存在 USER_SAY 出边时，首次执行回复并等待用户输入，
 * 续执行时调用 LLM classifyIntent 进行意图分类与追问。
 * <p>
 * <b>状态语义</b>：使用 {@link NodeExecutionState#getNodeStatus()} 标记是否等待用户输入，
 * {@link NodeExecutionState#getReplyMode()} 只记录话术模式。
 *
 * @author AI
 * @since 2026-05-07
 */
@Slf4j
@Component
public class ReplyNodeExecutor extends AbstractFlowNodeExecutor {

    /** LLM 服务，用于生成动态回复话术与意图分类 */
    @Autowired
    private LlmService llmService;

    /** 模板渲染器，用于渲染 {{source.path}} 变量占位符 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** LLM 消息构造器，从流程上下文中提取历史消息与当前用户输入 */
    @Autowired
    private LlmMessageBuilder llmMessageBuilder;

    /** 流程引擎动态配置，用于获取 LLM 失败兜底话术 */
    @Autowired
    private FlowConfigs flowConfigs;

    /**
     * LLM 调用日志序号生成器。
     * <p>
     * 每次节点执行递增，保证同一节点实例内日志序号唯一。
     */
    private final AtomicInteger logSeqNo = new AtomicInteger(0);

    /**
     * 当前执行中累积的 LLM 调用日志列表。
     * <p>
     * 每次 doExecute 开始时清空，LLM 调用后追加，
     * 最终合并到 NodeExecuteResult.executionLogs。
     */
    private final ThreadLocal<List<FlowLogEvent>> currentLlmLogs = ThreadLocal.withInitial(ArrayList::new);

    /**
     * 获取节点类型标识。
     *
     * @return 机器人回复节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.REPLY;
    }

    /**
     * 执行机器人回复节点。
     * <p>
     * 无 USER_SAY 出边时：生成回复文本并返回 completedWithReply。
     * 有 USER_SAY 出边时：以 {@link NodeExecutionState#getNodeStatus()} 判定首次/续执行：
     * 首次（非 WAITING_INPUT）→ 回复并 waitingInput；
     * 续执行（WAITING_INPUT）→ classifyIntent。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        currentLlmLogs.get().clear();
        logSeqNo.set(0);

        if (node.getConfig() == null) {
            return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), "");
        }
        ReplyNodeConfig config = node.getConfigAs(ReplyNodeConfig.class);

        // 检查是否存在 USER_SAY 出边
        boolean hasUserSay = hasUserSayOutgoingEdges(context.getCurrentDefinition(), node.getId());

        NodeExecuteResult result;
        if (!hasUserSay) {
            // 无 USER_SAY 出边，正常回复
            NodeExecutionState state = getOrCreateNodeState(context, node.getId());
            state.setReplyMode(resolveNoUserSayReplyMode(context, node.getId()));
            context.setCurrentNodeState(state);
            result = buildInitialReplyResult(node.getId(), node.getType(), config, context, false);
        } else {
            // ==================== USER_SAY 出边逻辑 ====================
            NodeExecutionState state = getOrCreateNodeState(context, node.getId());

            if (!isWaitingUserSay(state)) {
                // 首次执行：回复并等待用户输入，计入一次意图等待轮次。
                NodeExecuteResult initialReplyResult = buildInitialReplyResult(
                        node.getId(), node.getType(), config, context, true);
                if (initialReplyResult.getFinished()) {
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    context.setCurrentNodeState(state);
                    result = initialReplyResult;
                } else {
                    String replyText = initialReplyResult.getReplyText();
                    state.setNodeStatus(FlowNodeStatus.WAITING_INPUT);
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP);
                    state.setStayCount(1);
                    state.setMaxStayCount(getMaxStayCount(config));
                    context.setCurrentNodeState(state);
                    result = NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
                }
            } else {
                // 续执行等待态：调用 LLM 进行意图分类
                result = executeClassifyIntent(node.getId(), node.getType(), config, context, state);
            }
        }

        result.getExecutionLogs().addAll(currentLlmLogs.get());
        currentLlmLogs.remove();
        return result;
    }

    /**
     * 判断当前节点是否为 USER_SAY 已等待状态（续执行）。
     * <p>
     * 使用节点状态判定，与 replyMode 和 stayCount 解耦：
     * nodeStatus=WAITING_INPUT → 已等待过 → 续执行；
     * 其他情况 → 首次进入。
     *
     * @param state 当前节点执行状态
     * @return true 续执行（已等待），false 首次进入
     */
    private boolean isWaitingUserSay(NodeExecutionState state) {
        if (state == null) {
            return false;
        }
        return FlowNodeStatus.WAITING_INPUT.equals(state.getNodeStatus());
    }

    /**
     * 根据回复节点配置构造回复内容。
     * <p>
     * CONFIG 类型通过 TemplateRenderer 渲染 config.reply；
     * LLM 类型通过 TemplateRenderer 渲染 config.prompt 后调用 LLM 生成。
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return 回复内容
     */
    private String buildReplyText(ReplyNodeConfig config, FlowExecutionContext context) {
        if (config == null) {
            return "";
        }
        if (ReplyType.LLM.equals(config.getType())) {
            ReplyTextBuildResult result = buildReplyTextResult(config, context);
            if (result.isSuccess()) {
                return result.getReplyText();
            }
            return result.getReplyText();
        }
        return renderConfigReply(config, context);
    }

    /**
     * 根据回复节点配置构造回复文本结果。
     * <p>
     * LLM 类型会保留失败状态，便于调用方统一转人工；CONFIG 类型始终返回成功。
     * </p>
     *
     * @param config  回复节点配置
     * @param context 执行上下文
     * @return 回复文本构造结果
     */
    private ReplyTextBuildResult buildReplyTextResult(ReplyNodeConfig config, FlowExecutionContext context) {
        if (config == null) {
            return ReplyTextBuildResult.success("");
        }
        if (ReplyType.LLM.equals(config.getType())) {
            ReplyTextBuildResult llmResult = generateLlmReply(config, context);
            if (llmResult.isSuccess()) {
                return llmResult;
            }
            String fallbackReply = resolveFallbackReply(LlmPurpose.REPLY_GENERATION, context,
                    Constants.DEFAULT_LLM_REPLY_FAILURE_FALLBACK_REPLY);
            return ReplyTextBuildResult.failure(fallbackReply);
        }
        return ReplyTextBuildResult.success(renderConfigReply(config, context));
    }

    /**
     * 构造节点首次回复结果。
     * <p>
     * LLM 类型回复失败时直接结束流程并转人工，避免将 prompt 暴露给用户侧。
     * </p>
     *
     * @param nodeId       节点ID
     * @param nodeType     节点类型
     * @param config       回复节点配置
     * @param context      执行上下文
     * @param waitingInput 是否为等待用户输入场景
     * @return 节点首次回复结果
     */
    private NodeExecuteResult buildInitialReplyResult(String nodeId, FlowNodeType nodeType,
                                                       ReplyNodeConfig config,
                                                       FlowExecutionContext context,
                                                       boolean waitingInput) {
        if (config != null && ReplyType.LLM.equals(config.getType())) {
            ReplyTextBuildResult llmResult = buildReplyTextResult(config, context);
            if (!llmResult.isSuccess()) {
                return NodeExecuteResult.finished(nodeId, nodeType,
                        FlowEndReason.ERROR_TRANSFER_TO_HUMAN, llmResult.getReplyText());
            }
            if (waitingInput) {
                return NodeExecuteResult.waitingInput(nodeId, nodeType, llmResult.getReplyText());
            }
            return NodeExecuteResult.completedWithReply(nodeId, nodeType, llmResult.getReplyText());
        }
        String replyText = buildReplyText(config, context);
        if (waitingInput) {
            return NodeExecuteResult.waitingInput(nodeId, nodeType, replyText);
        }
        return NodeExecuteResult.completedWithReply(nodeId, nodeType, replyText);
    }

    /**
     * 渲染 CONFIG 型回复文本中的模板变量。
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return 渲染后的回复文本，reply 为 null 时返回空字符串
     */
    private String renderConfigReply(ReplyNodeConfig config, FlowExecutionContext context) {
        String reply = config.getReply();
        if (reply == null) {
            return "";
        }
        return templateRenderer.render(reply, context.getVariableContext());
    }

    /**
     * 渲染 LLM prompt 文本中的模板变量。
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return 渲染后的 prompt 文本，prompt 为 null 时返回空字符串
     */
    private String renderConfigPrompt(ReplyNodeConfig config, FlowExecutionContext context) {
        String prompt = config.getPrompt();
        if (prompt == null) {
            return "";
        }
        return templateRenderer.render(prompt, context.getVariableContext());
    }

    /**
     * 调用 LLM 服务生成回复。
     * <p>
     * 按 PRD 消息协议构造 LlmRequest，通过 templateVariables 传递
     * {{userInput}} 和 {{prompt}}，由 LlmServiceImpl 的 userTemplate 渲染最终 user message。
     * 失败时返回失败结果，由调用方决定是否转人工及返回何种兜底话术。
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return 回复文本构造结果
     */
    private ReplyTextBuildResult generateLlmReply(ReplyNodeConfig config, FlowExecutionContext context) {
        String prompt = renderConfigPrompt(config, context);
        long startTime = System.currentTimeMillis();
        try {
            List<Map<String, String>> messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);

            Map<String, Object> templateVariables = new HashMap<>();
            templateVariables.put("userInput", context.getUserInput() != null ? context.getUserInput() : "");
            templateVariables.put("prompt", prompt);

            LlmRequest request = LlmRequest.builder()
                    .purpose(LlmPurpose.REPLY_GENERATION)
                    .tenantCode(context.getTenantCode())
                    .userPrompt(prompt)
                    .messages(messages)
                    .templateVariables(LlmRequest.buildTemplateVariables(templateVariables, context))
                    .build();

            LlmResponse response = llmService.generateReply(request);
            recordLlmCallLog(context.getCurrentNodeInstanceId(), response,
                    LlmPurpose.REPLY_GENERATION.getCode(), System.currentTimeMillis() - startTime);
            if (response.isSuccess() && response.getReply() != null) {
                return ReplyTextBuildResult.success(response.getReply());
            }
            log.warn("[ReplyNodeExecutor] LLM回复生成失败，转人工");
        } catch (RuntimeException runtimeException) {
            log.warn("[ReplyNodeExecutor] LLM回复生成异常，转人工, errorType={}",
                    runtimeException.getClass().getSimpleName());
        }
        return ReplyTextBuildResult.failure(null);
    }

    /**
     * 执行 LLM 意图分类。
     * <p>
     * 按 PRD 消息协议构造 LlmRequest，通过 templateVariables 传递
     * {{userInput}}、{{candidates}}、{{replyMode}}，由 LlmServiceImpl 的 userTemplate 渲染最终 user message。
     * 无本轮有效用户输入时，禁止调用意图分类，直接走追问逻辑。
     * 命中时返回 completed 并设置 edgeLabel 为目标节点ID；
     * 每轮意图识别都会计入 stayCount，未命中时返回 waitingInput；
     * 超过 maxStayCount 时返回 STAY_COUNT_EXCEEDED；
     * 调用失败时返回 ERROR_TRANSFER_TO_HUMAN。
     *
     * @param nodeId   节点ID
     * @param nodeType 节点类型
     * @param config   回复节点配置
     * @param context  执行上下文
     * @param state    当前节点执行状态
     * @return 节点执行结果
     */
    private NodeExecuteResult executeClassifyIntent(String nodeId, FlowNodeType nodeType,
                                                     ReplyNodeConfig config,
                                                     FlowExecutionContext context,
                                                     NodeExecutionState state) {
        long startTime = System.currentTimeMillis();
        String prompt = renderConfigPrompt(config, context);
        int stayCount = defaultStayCount(state) + 1;
        state.setStayCount(stayCount);
        String replyMode = resolveReplyMode(stayCount, config);
        state.setReplyMode(replyMode);

        try {
            List<Map<String, String>> messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);

            // PRD 协议：无本轮有效用户输入时，禁止调用意图分类
            String userInput = context.getUserInput();
            if (StringUtils.isBlank(userInput)) {
                log.warn("[ReplyNodeExecutor] 无本轮有效用户输入，跳过意图分类，直接追问");
                ReplyTextBuildResult followUpResult = buildReplyTextResult(config, context);
                if (!followUpResult.isSuccess()) {
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.finished(nodeId, nodeType,
                            FlowEndReason.ERROR_TRANSFER_TO_HUMAN, followUpResult.getReplyText());
                }
                String followUpReply = followUpResult.getReplyText();
                if (stayCount >= getMaxStayCount(config)) {
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.finished(nodeId, nodeType,
                            FlowEndReason.STAY_COUNT_EXCEEDED, followUpReply);
                }
                state.setReplyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP);
                state.setNodeStatus(FlowNodeStatus.WAITING_INPUT);
                context.setCurrentNodeState(state);
                return NodeExecuteResult.waitingInput(nodeId, nodeType, followUpReply);
            }

            Map<String, Object> templateVariables = buildIntentTemplateVariables(
                    userInput, context, nodeId, replyMode);

            LlmRequest request = LlmRequest.builder()
                    .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                    .tenantCode(context.getTenantCode())
                    .userPrompt(buildIntentUserPrompt(prompt, context))
                    .messages(messages)
                    .templateVariables(templateVariables)
                    .build();

            LlmResponse response = llmService.classifyIntent(request);
            recordLlmCallLog(context.getCurrentNodeInstanceId(), response,
                    LlmPurpose.INTENT_CLASSIFICATION.getCode(), System.currentTimeMillis() - startTime);

            if (response.isSuccess()) {
                String matchedTo = response.getMatchedTo();
                if (StringUtils.isNotBlank(matchedTo)) {
                    state.setEdgeTakenTo(matchedTo);
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    state.setNodeStatus(FlowNodeStatus.COMPLETED);
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.builder()
                            .nodeId(nodeId)
                            .nodeType(nodeType)
                            .nodeStatus(FlowNodeStatus.COMPLETED)
                            .edgeLabel(matchedTo)
                            .finished(false)
                            .waitingInput(false)
                            .build();
                }

                ReplyTextBuildResult followUpResult = StringUtils.isNotBlank(response.getReply())
                        ? ReplyTextBuildResult.success(response.getReply())
                        : buildReplyTextResult(config, context);
                if (!followUpResult.isSuccess()) {
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.finished(nodeId, nodeType,
                            FlowEndReason.ERROR_TRANSFER_TO_HUMAN, followUpResult.getReplyText());
                }
                String followUpReply = followUpResult.getReplyText();

                if (stayCount >= getMaxStayCount(config)) {
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.finished(nodeId, nodeType,
                            FlowEndReason.STAY_COUNT_EXCEEDED, followUpReply);
                }

                state.setReplyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP);
                state.setNodeStatus(FlowNodeStatus.WAITING_INPUT);
                context.setCurrentNodeState(state);
                return NodeExecuteResult.waitingInput(nodeId, nodeType, followUpReply);
            } else {
                String fallbackReply = resolveFallbackReply(LlmPurpose.INTENT_CLASSIFICATION, context,
                        Constants.DEFAULT_LLM_INTENT_FAILURE_FALLBACK_REPLY);
                state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                context.setCurrentNodeState(state);
                return NodeExecuteResult.finished(nodeId, nodeType,
                        FlowEndReason.ERROR_TRANSFER_TO_HUMAN, fallbackReply);
            }
        } catch (RuntimeException runtimeException) {
            log.warn("[ReplyNodeExecutor] classifyIntent异常，转人工, errorType={}",
                    runtimeException.getClass().getSimpleName());
            String fallbackReply = resolveFallbackReply(LlmPurpose.INTENT_CLASSIFICATION, context,
                    Constants.DEFAULT_LLM_INTENT_FAILURE_FALLBACK_REPLY);
            state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
            context.setCurrentNodeState(state);
            return NodeExecuteResult.finished(nodeId, nodeType,
                    FlowEndReason.ERROR_TRANSFER_TO_HUMAN, fallbackReply);
        }
    }

    /**
     * 解析指定 LLM 用途的失败兜底话术。
     * <p>
     * 优先读取当前租户配置，未配置时回退 default 租户，仍为空时使用系统默认话术。
     * </p>
     *
     * @param purpose      LLM 调用用途
     * @param context      执行上下文
     * @param defaultReply 系统默认兜底话术
     * @return 可返回用户侧的兜底话术
     */
    private String resolveFallbackReply(LlmPurpose purpose, FlowExecutionContext context, String defaultReply) {
        LlmPurposeConfig purposeConfig = resolvePurposeConfig(purpose, context);
        if (purposeConfig != null && StringUtils.isNotBlank(purposeConfig.getFallbackReply())) {
            return purposeConfig.getFallbackReply();
        }
        return defaultReply;
    }

    /**
     * 解析指定 LLM 用途的提示词配置。
     * <p>
     * 复用 LlmServiceImpl 的租户回退语义：当前租户未配置时使用 default 租户配置。
     * </p>
     *
     * @param purpose LLM 调用用途
     * @param context 执行上下文
     * @return 指定用途的配置，未配置时返回 null
     */
    private LlmPurposeConfig resolvePurposeConfig(LlmPurpose purpose, FlowExecutionContext context) {
        if (purpose == null || flowConfigs == null) {
            return null;
        }
        LlmPromptConfig promptConfig = flowConfigs.getLlmPromptConfig();
        if (promptConfig == null || promptConfig.getPurposeConfigs() == null) {
            return null;
        }
        Map<String, Map<String, LlmPurposeConfig>> allConfigs = promptConfig.getPurposeConfigs();
        String tenantCode = context == null ? null : context.getTenantCode();
        LlmPurposeConfig purposeConfig = getPurposeConfig(allConfigs, tenantCode, purpose.getCode());
        if (purposeConfig != null) {
            return purposeConfig;
        }
        return getPurposeConfig(allConfigs, Constants.LLM_PROMPT_DEFAULT_TENANT_CODE, purpose.getCode());
    }

    /**
     * 从租户配置中读取指定 purpose 配置。
     *
     * @param allConfigs  全量租户配置
     * @param tenantCode  租户编码
     * @param purposeCode LLM 调用用途编码
     * @return 指定租户下的用途配置，未配置时返回 null
     */
    private LlmPurposeConfig getPurposeConfig(Map<String, Map<String, LlmPurposeConfig>> allConfigs,
                                               String tenantCode,
                                               String purposeCode) {
        if (StringUtils.isBlank(tenantCode) || StringUtils.isBlank(purposeCode)) {
            return null;
        }
        Map<String, LlmPurposeConfig> tenantConfigs = allConfigs.get(tenantCode);
        if (tenantConfigs == null) {
            return null;
        }
        return tenantConfigs.get(purposeCode);
    }

    /**
     * 构造意图分类模板变量映射。
     * <p>
     * candidates 从当前节点的 USER_SAY 出边构造，每条候选格式为 "target:label(userSay)"。
     * </p>
     *
     * @param userInput 用户输入
     * @param context   流程执行上下文
     * @param nodeId    当前节点ID
     * @param replyMode 话术模式
     * @return 模板变量映射
     */
    private Map<String, Object> buildIntentTemplateVariables(String userInput,
                                                              FlowExecutionContext context,
                                                              String nodeId,
                                                              String replyMode) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userInput", userInput);
        variables.put("replyMode", replyMode);
        variables.put("candidates", buildCandidatesString(context.getCurrentDefinition(), nodeId));
        return LlmRequest.buildTemplateVariables(variables, context);
    }

    /**
     * 从 USER_SAY 出边构造候选意图列表字符串。
     * <p>
     * 每条候选格式为 "目标节点ID:标签(示例说法)"，多条候选用换行分隔。
     * </p>
     *
     * @param definition 编译后的流程定义
     * @param nodeId     当前节点ID
     * @return 候选意图列表字符串
     */
    private String buildCandidatesString(CompiledFlowDefinition definition, String nodeId) {
        if (definition == null) {
            return "";
        }
        List<CompiledEdge> outgoingEdges = definition.getOutgoingEdges(nodeId);
        List<String> candidates = new ArrayList<>();
        for (CompiledEdge edge : outgoingEdges) {
            if (FlowEdgeType.USER_SAY.equals(edge.getType())) {
                StringBuilder candidate = new StringBuilder();
                candidate.append(edge.getTarget());
                if (StringUtils.isNotBlank(edge.getLabel())) {
                    candidate.append(":").append(edge.getLabel());
                }
                if (StringUtils.isNotBlank(edge.getUserSay())) {
                    candidate.append("(").append(edge.getUserSay()).append(")");
                }
                candidates.add(candidate.toString());
            }
        }
        return String.join("\n", candidates);
    }

    /**
     * 解析当前话术模式。
     *
     * @param stayCount 当前停留轮次
     * @param config    回复节点配置
     * @return follow_up 或 final
     */
    private String resolveReplyMode(int stayCount, ReplyNodeConfig config) {
        if (stayCount >= getMaxStayCount(config)) {
            return Constants.LLM_REPLY_MODE_FINAL;
        }
        return Constants.LLM_REPLY_MODE_FOLLOW_UP;
    }

    /**
     * 获取节点当前停留轮次。
     *
     * @param state 节点执行状态
     * @return 当前停留轮次，空值返回 0
     */
    private int defaultStayCount(NodeExecutionState state) {
        if (state == null || state.getStayCount() == null) {
            return 0;
        }
        return state.getStayCount();
    }

    /**
     * 构造意图分类最终 user prompt，将任务说明与本轮输入合并为最后一条用户消息。
     *
     * @param prompt  已渲染的节点提示词
     * @param context 流程执行上下文
     * @return 意图分类 user prompt
     */
    private String buildIntentUserPrompt(String prompt, FlowExecutionContext context) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(prompt)) {
            sb.append(prompt);
        }
        String userInput = context == null ? null : context.getUserInput();
        if (StringUtils.isNotBlank(userInput)) {
            if (sb.length() > 0) {
                sb.append("\n\n");
            }
            sb.append("本轮用户输入: ").append(userInput);
        }
        sb.append("\n请根据历史对话和本轮用户输入完成意图分类，并只输出 JSON。");
        return sb.toString();
    }

    /**
     * 获取或创建当前节点执行状态。
     * <p>
     * 若上下文中已有 currentNodeState，校验其状态是否为本节点的 USER_SAY 等待状态；
     * 重入会为同一画布节点创建新的 nodeInstanceId，因此归属判断以 nodeCode 为准。
     *
     * @param context 流程执行上下文
     * @param nodeId  当前节点ID（用于日志）
     * @return 当前节点执行状态，保证非 null
     */
    private NodeExecutionState getOrCreateNodeState(FlowExecutionContext context, String nodeId) {
        NodeExecutionState state = context.getCurrentNodeState();
        if (state != null) {
            // 校验 state 是否属于当前节点的 USER_SAY 等待，非匹配则丢弃
            if (isWaitingUserSay(state) && isSameNode(context, state, nodeId)) {
                return state;
            }
            log.debug("[ReplyNodeExecutor] currentNodeState 状态不匹配，丢弃并创建新状态, "
                    + "nodeId={}, oldStatus={}", nodeId, state.getNodeStatus());
        }
        return NodeExecutionState.builder()
                .flowInstanceId(context.getInstanceId())
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(nodeId)
                .stayCount(0)
                .build();
    }

    /**
     * 解析无 USER_SAY 出边回复节点的话术模式。
     *
     * @param context 流程执行上下文
     * @param nodeId  当前节点ID
     * @return follow_up 或 final
     */
    private String resolveNoUserSayReplyMode(FlowExecutionContext context, String nodeId) {
        if (context == null || context.getCurrentDefinition() == null) {
            return Constants.LLM_REPLY_MODE_FINAL;
        }
        List<CompiledEdge> outgoingEdges = context.getCurrentDefinition().getOutgoingEdges(nodeId);
        if (outgoingEdges == null || outgoingEdges.isEmpty()) {
            return Constants.LLM_REPLY_MODE_FINAL;
        }
        return Constants.LLM_REPLY_MODE_FOLLOW_UP;
    }

    /**
     * 判断节点执行状态是否属于当前画布节点。
     * <p>
     * 缓存状态恢复后会进入新的节点实例，不能以 nodeInstanceId 判断是否同一轮等待。
     * nodeCode 为空时保守认为可复用，兼容历史缓存中尚未写入 nodeCode 的等待态。
     *
     * @param context 流程执行上下文
     * @param state   节点执行状态
     * @param nodeId  当前节点 ID
     * @return true 表示可复用，false 表示节点不匹配
     */
    private boolean isSameNode(FlowExecutionContext context, NodeExecutionState state, String nodeId) {
        String stateNodeCode = state.getNodeCode();
        if (StringUtils.isBlank(stateNodeCode)) {
            return true;
        }
        String currentNodeCode = StringUtils.defaultIfBlank(context.getCurrentNodeCode(), nodeId);
        return stateNodeCode.equals(currentNodeCode);
    }

    /**
     * 检查指定节点是否存在 USER_SAY 类型的出边。
     *
     * @param definition 编译后的流程定义
     * @param nodeId     节点ID
     * @return true 存在至少一条 USER_SAY 出边，false 不存在或 definition 为 null
     */
    private boolean hasUserSayOutgoingEdges(CompiledFlowDefinition definition, String nodeId) {
        if (definition == null) {
            return false;
        }
        List<CompiledEdge> outgoingEdges = definition.getOutgoingEdges(nodeId);
        for (CompiledEdge edge : outgoingEdges) {
            if (FlowEdgeType.USER_SAY.equals(edge.getType())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取最大停留次数。
     * <p>
     * config.maxStayCount 为空或非正数时，返回 {@link Constants#DEFAULT_MAX_STAY_COUNT}。
     *
     * @param config 回复节点配置
     * @return 最大停留次数，保证为正整数
     */
    private int getMaxStayCount(ReplyNodeConfig config) {
        if (config == null || config.getMaxStayCount() == null || config.getMaxStayCount() <= 0) {
            return Constants.DEFAULT_MAX_STAY_COUNT;
        }
        return config.getMaxStayCount();
    }

    /**
     * 记录 LLM 调用日志到当前执行上下文的日志列表。
     * <p>
     * 日志详情包含按消息协议实际发送的 messages，
     * 符合 PRD 对 LLM debug log 的要求。
     *
     * @param nodeInstanceId 节点实例ID
     * @param response       LLM 响应（含 requestMessages）
     * @param purpose        调用用途
     * @param durationMs     调用耗时（毫秒）
     */
    private void recordLlmCallLog(String nodeInstanceId, LlmResponse response,
                                     String purpose, long durationMs) {
        LlmCallDetail detail = LlmCallDetail.builder()
                .purpose(purpose)
                .success(response.isSuccess())
                .attempt(1)
                .maxAttempts(1)
                .build();
        if (response.getRequestMessages() != null) {
            detail.setRequest(com.alibaba.fastjson.JSON.toJSONString(response.getRequestMessages()));
        }
        if (response.getContent() != null) {
            detail.setResponse(response.getContent());
        }

        FlowLogEvent logEvent = FlowLogEvent.builder()
                .nodeInstanceId(nodeInstanceId)
                .seqNo(logSeqNo.getAndIncrement())
                .logType(DebugLogType.LLM_CALL)
                .title(resolveCallTitle(response.isSuccess(), 1, 1))
                .durationMs(response.getDurationMs() != null ? response.getDurationMs().intValue() : (int) durationMs)
                .logDetail(detail)
                .build();
        currentLlmLogs.get().add(logEvent);
    }

    /**
     * 构建外部调用日志标题。
     *
     * @param success 是否成功
     * @param attempt 当前尝试序号
     * @param maxAttempts 最大尝试次数
     * @return 调用日志标题
     */
    private String resolveCallTitle(boolean success, int attempt, int maxAttempts) {
        String title = success ? "成功" : "失败";
        if (maxAttempts <= 1) {
            return title;
        }
        return title + " · 第" + attempt + "次";
    }

    /**
     * 回复文本构造结果。
     * <p>
     * 用于区分 LLM 生成失败和生成空字符串成功，避免调用方把 prompt 当作兜底话术返回用户。
     * </p>
     */
    private static final class ReplyTextBuildResult {

        /** 回复文本是否构造成功 */
        private final boolean success;

        /** 回复文本 */
        private final String replyText;

        /**
         * 创建回复文本构造结果。
         *
         * @param success   回复文本是否构造成功
         * @param replyText 回复文本
         */
        private ReplyTextBuildResult(boolean success, String replyText) {
            this.success = success;
            this.replyText = replyText;
        }

        /**
         * 创建成功结果。
         *
         * @param replyText 回复文本
         * @return 成功的回复文本构造结果
         */
        private static ReplyTextBuildResult success(String replyText) {
            return new ReplyTextBuildResult(true, replyText);
        }

        /**
         * 创建失败结果。
         *
         * @param replyText 失败兜底回复文本
         * @return 失败的回复文本构造结果
         */
        private static ReplyTextBuildResult failure(String replyText) {
            return new ReplyTextBuildResult(false, replyText);
        }

        /**
         * 获取回复文本是否构造成功。
         *
         * @return true 表示成功，false 表示失败
         */
        private boolean isSuccess() {
            return success;
        }

        /**
         * 获取回复文本。
         *
         * @return 回复文本
         */
        private String getReplyText() {
            return replyText;
        }
    }
}
