package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 机器人回复节点执行器。
 * <p>
 * 根据回复节点配置生成固定话术或调用 LLM 生成动态回复。
 * 当节点存在 USER_SAY 出边时，首次执行回复并等待用户输入，
 * 续执行时调用 LLM classifyIntent 进行意图分类与追问。
 * <p>
 * <b>状态语义</b>：使用 {@link NodeExecutionState#getReplyMode()} 标记"已等待"，与
 * {@link NodeExecutionState#getStayCount()}（追问次数）分离，解决 stayCount=0 的歧义。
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
     * 有 USER_SAY 出边时：以 {@link NodeExecutionState#getReplyMode()} 判定首次/续执行：
     * 首次（replyMode 非 WAITING_USER_SAY）→ 回复并 waitingInput；
     * 续执行（replyMode=WAITING_USER_SAY）→ classifyIntent。
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        if (node.getConfig() == null) {
            return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), "");
        }
        ReplyNodeConfig config = node.getConfigAs(ReplyNodeConfig.class);

        // 检查是否存在 USER_SAY 出边
        boolean hasUserSay = hasUserSayOutgoingEdges(context.getDefinition(), node.getId());

        if (!hasUserSay) {
            // 无 USER_SAY 出边，正常回复
            String replyText = buildReplyText(config, context);
            return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), replyText);
        }

        // ==================== USER_SAY 出边逻辑 ====================
        NodeExecutionState state = getOrCreateNodeState(context, node.getId());

        if (!isWaitingUserSay(state)) {
            // 首次执行：回复并等待用户输入，stayCount 保持 0
            String replyText = buildReplyText(config, context);
            state.setNodeStatus(FlowNodeStatus.WAITING_INPUT);
            state.setReplyMode(Constants.REPLY_MODE_WAITING_USER_SAY);
            state.setStayCount(0);
            state.setMaxStayCount(getMaxStayCount(config));
            context.setCurrentNodeState(state);
            return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
        }

        // 续执行（replyMode=WAITING_USER_SAY）：调用 LLM 进行意图分类
        return executeClassifyIntent(node.getId(), node.getType(), config, context, state);
    }

    /**
     * 判断当前节点是否为 USER_SAY 已等待状态（续执行）。
     * <p>
     * 使用 replyMode 字段判定，与 stayCount 解耦：
     * replyMode=WAITING_USER_SAY → 已等待过 → 续执行；
     * 其他情况 → 首次进入。
     *
     * @param state 当前节点执行状态
     * @return true 续执行（已等待），false 首次进入
     */
    private boolean isWaitingUserSay(NodeExecutionState state) {
        if (state == null) {
            return false;
        }
        return Constants.REPLY_MODE_WAITING_USER_SAY.equals(state.getReplyMode())
                && FlowNodeStatus.WAITING_INPUT.equals(state.getNodeStatus());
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
            return generateLlmReply(config, context);
        }
        return renderConfigReply(config, context);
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
     * 使用 LlmMessageBuilder 构造历史消息，失败时降级返回渲染后的 prompt。
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return LLM 生成的回复内容，失败时返回渲染后的 prompt
     */
    private String generateLlmReply(ReplyNodeConfig config, FlowExecutionContext context) {
        String prompt = renderConfigPrompt(config, context);
        try {
            List<Map<String, String>> messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);

            LlmRequest request = LlmRequest.builder()
                    .purpose(LlmPurpose.REPLY_GENERATION)
                    .tenantCode(context.getTenantCode())
                    .userPrompt(prompt)
                    .messages(messages)
                    .build();

            LlmResponse response = llmService.generateReply(request);
            if (response.isSuccess() && response.getReply() != null) {
                return response.getReply();
            }
            log.warn("[ReplyNodeExecutor] LLM回复生成失败，降级返回prompt");
        } catch (RuntimeException runtimeException) {
            log.warn("[ReplyNodeExecutor] LLM回复生成异常，降级返回prompt, errorType={}",
                    runtimeException.getClass().getSimpleName());
        }
        return prompt;
    }

    /**
     * 执行 LLM 意图分类。
     * <p>
     * 命中时返回 completed 并设置 edgeLabel 为目标节点ID；
     * 未命中时返回 waitingInput 并记录追问（stayCount +1）；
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
        String prompt = renderConfigPrompt(config, context);

        try {
            List<Map<String, String>> messages = llmMessageBuilder.buildRecentHistoryMessages(context, null);

            LlmRequest request = LlmRequest.builder()
                    .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                    .tenantCode(context.getTenantCode())
                    .userPrompt(buildIntentUserPrompt(prompt, context))
                    .messages(messages)
                    .build();

            LlmResponse response = llmService.classifyIntent(request);

            if (response.isSuccess()) {
                // 意图匹配成功
                String matchedTo = response.getMatchedTo();
                if (StringUtils.isNotBlank(matchedTo)) {
                    return NodeExecuteResult.builder()
                            .nodeId(nodeId)
                            .nodeType(nodeType)
                            .nodeStatus(FlowNodeStatus.COMPLETED)
                            .edgeLabel(matchedTo)
                            .finished(false)
                            .waitingInput(false)
                            .build();
                }

                // 意图未匹配：追问，stayCount 递增
                int stayCount = state.getStayCount() + 1;
                state.setStayCount(stayCount);
                int maxStayCount = getMaxStayCount(config);
                String followUpReply = StringUtils.isNotBlank(response.getReply())
                        ? response.getReply()
                        : buildReplyText(config, context);

                if (stayCount >= maxStayCount) {
                    context.setCurrentNodeState(state);
                    return NodeExecuteResult.finished(nodeId, nodeType,
                            FlowEndReason.STAY_COUNT_EXCEEDED, followUpReply);
                }

                // 保持 replyMode 和 nodeStatus 以便下次续执行识别
                state.setReplyMode(Constants.REPLY_MODE_WAITING_USER_SAY);
                state.setNodeStatus(FlowNodeStatus.WAITING_INPUT);
                context.setCurrentNodeState(state);
                return NodeExecuteResult.waitingInput(nodeId, nodeType, followUpReply);
            } else {
                // classifyIntent 调用失败：转人工
                String fallbackReply = StringUtils.isNotBlank(response.getReply())
                        ? response.getReply()
                        : buildReplyText(config, context);
                return NodeExecuteResult.finished(nodeId, nodeType,
                        FlowEndReason.ERROR_TRANSFER_TO_HUMAN, fallbackReply);
            }
        } catch (RuntimeException runtimeException) {
            // classifyIntent 异常：转人工
            log.warn("[ReplyNodeExecutor] classifyIntent异常，转人工, errorType={}",
                    runtimeException.getClass().getSimpleName());
            String fallbackReply = buildReplyText(config, context);
            return NodeExecuteResult.finished(nodeId, nodeType,
                    FlowEndReason.ERROR_TRANSFER_TO_HUMAN, fallbackReply);
        }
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
     * 若上下文中已有 currentNodeState，校验其 replyMode 是否为本节点的
     * USER_SAY 等待状态；不匹配则创建新状态，防止跨节点污染。
     *
     * @param context 流程执行上下文
     * @param nodeId  当前节点ID（用于日志）
     * @return 当前节点执行状态，保证非 null
     */
    private NodeExecutionState getOrCreateNodeState(FlowExecutionContext context, String nodeId) {
        NodeExecutionState state = context.getCurrentNodeState();
        if (state != null) {
            // 校验 state 是否属于当前节点的 USER_SAY 等待，非匹配则丢弃
            if (isWaitingUserSay(state) && isSameNodeInstance(context, state)) {
                return state;
            }
            log.debug("[ReplyNodeExecutor] currentNodeState replyMode 不匹配，丢弃并创建新状态, "
                    + "nodeId={}, oldReplyMode={}", nodeId, state.getReplyMode());
        }
        return NodeExecutionState.builder()
                .flowInstanceId(context.getInstanceId())
                .stayCount(0)
                .build();
    }

    /**
     * 判断节点执行状态是否属于当前节点实例。
     * <p>
     * 缓存状态恢复后必须与当前节点实例一致才能复用，避免同一流程中其他 Reply 节点的状态污染当前节点。
     * 当上下文或状态缺少节点实例ID时，保留兼容行为，由 replyMode 与 nodeStatus 兜底识别。
     *
     * @param context 流程执行上下文
     * @param state   节点执行状态
     * @return true 表示可复用，false 表示节点实例不匹配
     */
    private boolean isSameNodeInstance(FlowExecutionContext context, NodeExecutionState state) {
        String currentNodeInstanceId = context.getCurrentNodeInstanceId();
        String stateNodeInstanceId = state.getNodeInstanceId();
        if (StringUtils.isBlank(currentNodeInstanceId) && StringUtils.isBlank(stateNodeInstanceId)) {
            return true;
        }
        if (StringUtils.isBlank(currentNodeInstanceId) || StringUtils.isBlank(stateNodeInstanceId)) {
            return false;
        }
        return currentNodeInstanceId.equals(stateNodeInstanceId);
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
}
