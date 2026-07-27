package cn.caijiajia.textengine.chat.graph.engine;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowInstanceStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FrameStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.InstanceType;
import cn.caijiajia.textengine.chat.graph.engine.cache.FlowDefinitionCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.FinishResult;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowContextManage;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowTestCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.InternalExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.FlowNodeExecutorRegistry;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.router.EdgeRouter;
import cn.caijiajia.textengine.chat.graph.engine.router.EdgeRouter.RouteResult;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.ErrorDetail;
import cn.caijiajia.textengine.common.enums.csflow.FinishReason;
import cn.caijiajia.textengine.common.log.detail.SessionCloseDetail;
import cn.caijiajia.textengine.common.log.detail.UserInputDetail;
import cn.caijiajia.textengine.common.log.detail.BotReplyDetail;
import cn.caijiajia.textengine.common.log.detail.VendorParamDetail;
import cn.caijiajia.textengine.common.log.detail.VarChangeDetail;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;

/**
 * 流程执行引擎。
 * <p>
 * 暴露两个公共方法：
 * <ul>
 *   <li>{@link #executeProd(FlowExecuteCommand)} — 生产执行，通过 flowCode + uid 灰度路由寻找生效版本</li>
 *   <li>{@link #executeTest(FlowTestCommand)} — 测试执行，直接指定 flowVersionId</li>
 * </ul>
 * <p>
 * 灰度路由逻辑由 {@link FlowDefinitionCache#loadByFlowCode(String, String)} 完成，
 * 返回 {@link CompiledFlowDefinition}，instanceType 由 {@code flowVersionStatus} 推断。
 * 引擎入口根据路由结果构建 {@link InternalExecuteCommand}，后续执行链路完全一致。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowExecutionEngine {

    private static final Logger log = LoggerFactory.getLogger(FlowExecutionEngine.class);

    /** 节点执行主循环的最大步数限制，防止死循环。 */
    private static final int MAX_EXECUTION_STEPS = Constants.MAX_EXECUTION_STEPS;

    /** 流程定义缓存，用于加载和获取编译后的流程定义 */
    @Autowired
    private FlowDefinitionCache flowDefinitionCache;
    /** 节点执行器注册表，路由节点到对应执行器 */
    @Autowired
    private FlowNodeExecutorRegistry executorRegistry;
    /** 流程上下文管理器，负责上下文的创建、持久化和恢复 */
    @Autowired
    private FlowContextManage flowContextManage;
    /** 边路由器，根据节点执行结果选择下一条出边 */
    @Autowired
    private EdgeRouter edgeRouter;
    /** 节点实例日志服务，异步提交执行日志 */
    @Autowired
    private FlowNodeInstanceLogService flowNodeInstanceLogService;
    /** 节点实例记录服务，补充路由阶段才能确定的节点快照字段 */
    @Autowired
    private FlowNodeInstanceRecordService nodeInstanceRecordService;

    /**
     * 生产模式执行流程。
     * <p>
     * 根据 flowCode + uid 进行灰度路由寻找到生效版本后执行。
     *
     * @param command 生产执行命令
     * @return 流程执行结果
     */
    public FlowExecuteResult executeProd(FlowExecuteCommand command) {
        CompiledFlowDefinition definition = flowDefinitionCache.loadByFlowCode(
                command.getFlowCode(), command.getUid());

        InternalExecuteCommand internal = InternalExecuteCommand.fromProd(command);
        internal.setInstanceType(InstanceType.fromVersionStatus(definition.getFlowVersionStatus()));
        internal.setFlowVersionId(definition.getFlowVersionId());

        return doExecute(internal, definition);
    }

    /**
     * 测试模式执行流程。
     * <p>
     * 直接指定 flowVersionId，跳过灰度路由。
     *
     * @param command 测试执行命令
     * @return 流程执行结果
     */
    public FlowExecuteResult executeTest(FlowTestCommand command) {
        CompiledFlowDefinition definition = flowDefinitionCache.loadByFlowVersionId(
                command.getFlowCode(), command.getFlowVersionId());

        InternalExecuteCommand internal = InternalExecuteCommand.fromTest(command);

        return doExecute(internal, definition);
    }

    /**
     * 执行流程主入口，区分续执行和新启动。
     */
    private FlowExecuteResult doExecute(InternalExecuteCommand cmd, CompiledFlowDefinition definition) {
        if (cmd.isResuming()) {
            return resumeExecution(cmd, definition);
        }
        return startNewExecution(cmd, definition);
    }

    /**
     * 启动新流程执行，创建实例和上下文后进入主循环。
     */
    private FlowExecuteResult startNewExecution(InternalExecuteCommand cmd, CompiledFlowDefinition definition) {
        String instanceId = generateInstanceId();
        FlowExecutionContext context = buildNewContext(instanceId, cmd, definition);

        CompiledNode startNode = definition.getNode(definition.getStartNodeId());
        if (startNode == null) {
            return handleEngineError(context, instanceId, "开始节点不存在: " + definition.getStartNodeId());
        }
        context.moveTo(startNode.getId(), startNode.getType());

        flowContextManage.createContext(context, cmd.getInstanceType());
        submitExecutionLogs(context, buildSessionStartLogs(context));
        recordUserInput(context, cmd, instanceId);

        log.info("启动新流程, instanceId={}, flowCode={}, versionId={}, startNode={}, instanceType={}",
                instanceId, definition.getFlowCode(), definition.getFlowVersionId(),
                definition.getStartNodeId(), cmd.getInstanceType());

        try {
            return executeMainLoop(context, instanceId);
        } catch (RuntimeException runtimeException) {
            log.error("流程执行异常, instanceId={}, flowCode={}, errorType={}",
                    instanceId, definition.getFlowCode(), runtimeException.getClass().getSimpleName());
            return handleEngineError(context, instanceId, runtimeException.getMessage());
        }
    }

    /**
     * 续执行已有流程，从缓存恢复上下文后进入主循环。
     */
    private FlowExecuteResult resumeExecution(InternalExecuteCommand cmd, CompiledFlowDefinition definition) {
        String instanceId = cmd.getFlowInstanceId();
        log.info("续执行流程, instanceId={}, flowCode={}, versionId={}",
                instanceId, cmd.getFlowCode(), definition.getFlowVersionId());

        FlowExecutionContext context = flowContextManage.restoreContext(instanceId, definition, cmd);
        if (context == null) {
            log.warn("续执行实例不存在或已过期, instanceId={}, 降级为新流程", instanceId);
            return startNewExecution(cmd, definition);
        }
        if (context.isFinished()) {
            log.info("续执行实例已结束, instanceId={}", instanceId);
            return context.toResult(null);
        }

        Map<String, Object> oldVendorParams = collectChangedVendorParamOldValues(context, cmd.getVendorParams());
        Map<String, Object> changedVendorParams = mergeVendorParams(context, cmd.getVendorParams());
        submitExecutionLogs(context, buildVendorParamLogs(context, changedVendorParams, oldVendorParams, false));

        recordUserInput(context, cmd, instanceId);

        try {
            return executeMainLoop(context, instanceId);
        } catch (RuntimeException runtimeException) {
            log.error("续执行异常, instanceId={}, flowCode={}, errorType={}",
                    instanceId, cmd.getFlowCode(), runtimeException.getClass().getSimpleName());
            return handleEngineError(context, instanceId, runtimeException.getMessage());
        }
    }

    /**
     * 流程节点执行主循环，按步数限制逐节点执行直到流程结束或等待输入。
     */
    private FlowExecuteResult executeMainLoop(FlowExecutionContext context, String instanceId) {
        int stepCount = 0;
        while (!context.isFinished() && stepCount < MAX_EXECUTION_STEPS) {
            stepCount++;

            String currentNodeCode = context.getCurrentNodeCode();
            CompiledFlowDefinition currentDefinition = context.getCurrentDefinition();
            CompiledNode currentNode = currentDefinition.getNode(currentNodeCode);
            if (currentNode == null) {
                return handleEngineError(context, instanceId, "节点不存在: " + currentNodeCode);
            }

            log.debug("执行节点: nodeCode={}, nodeType={}, step={}, instanceId={}",
                    currentNodeCode, currentNode.getType(), stepCount, instanceId);

            NodeExecuteResult nodeResult = executorRegistry.execute(context, currentNode);

            if (Boolean.TRUE.equals(nodeResult.getWaitingInput())) {
                submitExecutionLogs(context, nodeResult);
                return handleWaitingInput(context, instanceId, nodeResult);
            }

            if (Boolean.TRUE.equals(nodeResult.getFinished())) {
                return handleFlowFinished(context, instanceId, nodeResult);
            }

            submitExecutionLogs(context, nodeResult);

            RouteResult routeResult = edgeRouter.next(context.getCurrentDefinition(), context);
            recordRouteTarget(nodeResult, routeResult);
            submitExecutionLogs(context, routeResult.getLogs());

            if (context.isFinished()) {
                return handleTopologyFinished(context, instanceId, nodeResult);
            }
        }

        if (stepCount >= MAX_EXECUTION_STEPS) {
            log.error("流程执行超过最大步数限制, instanceId={}, maxSteps={}", instanceId, MAX_EXECUTION_STEPS);
            return handleEngineError(context, instanceId,
                    "流程执行超过最大步数限制(" + MAX_EXECUTION_STEPS + ")，可能存在环路");
        }

        return handleTopologyFinished(context, instanceId, null);
    }

    /**
     * 记录节点路由阶段最终选中的目标节点。
     *
     * @param nodeResult  节点执行结果
     * @param routeResult 路由结果
     */
    private void recordRouteTarget(NodeExecuteResult nodeResult, RouteResult routeResult) {
        if (nodeInstanceRecordService == null
                || nodeResult == null || routeResult == null || routeResult.getSelectedEdge() == null) {
            return;
        }
        nodeInstanceRecordService.recordEdgeTakenTo(
                nodeResult.getNodeInstanceId(), routeResult.getSelectedEdge().getTarget());
    }

    /**
     * 处理节点等待用户输入的情况，记录回复并保存帧栈后返回等待结果。
     */
    private FlowExecuteResult handleWaitingInput(FlowExecutionContext context,
                                                   String instanceId,
                                                   NodeExecuteResult nodeResult) {
        log.debug("节点等待用户输入, nodeCode={}, instanceId={}", context.getCurrentNodeCode(), instanceId);

        recordBotReply(context, instanceId, nodeResult.getNodeInstanceId(), nodeResult.getReplyText());
        flowContextManage.saveExecutionProgress(context, FlowInstanceStatus.PAUSED);
        flowContextManage.saveFrameStack(instanceId, context.getFrameStack(), context.getTenantCode());
        // 持久化 NodeExecutionState 以保留 stayCount，跨请求恢复上下文可继续计数
        flowContextManage.cacheCurrentNodeState(instanceId, context.getCurrentNodeState());

        return context.toWaitingResult(nodeResult);
    }

    /**
     * 处理流程正常结束，记录结束原因并持久化后返回结果。
     */
    private FlowExecuteResult handleFlowFinished(FlowExecutionContext context,
                                                  String instanceId,
                                                  NodeExecuteResult nodeResult) {
        FlowEndReason endReason = resolveEndReason(nodeResult);

        log.info("流程结束, instanceId={}, endReason={}, nodeCode={}",
                instanceId, endReason, context.getCurrentNodeCode());

        FinishResult finishResult = buildFinishResult(context, nodeResult, endReason);
        context.finish(finishResult);

        recordBotReply(context, instanceId, nodeResult.getNodeInstanceId(), nodeResult.getReplyText());
        submitExecutionLogs(context, nodeResult);
        submitExecutionLogs(context, buildSessionCloseLog(context, endReason.getCode()));
        flowContextManage.saveFrameStack(instanceId, context.getFrameStack(), context.getTenantCode());
        flowContextManage.markAllFramesCompleted(instanceId);
        flowContextManage.markEnded(context, instanceId, endReason.getCode(), finishResult);

        return context.toResult(nodeResult.getReplyText());
    }

    /**
     * 构建流程结束结果。
     *
     * @param context    流程执行上下文
     * @param nodeResult 节点执行结果
     * @param endReason  结束原因
     * @return 流程结束结果
     */
    private FinishResult buildFinishResult(FlowExecutionContext context,
                                           NodeExecuteResult nodeResult,
                                           FlowEndReason endReason) {
        FinishResult finishResult = nodeResult.getFinishResult() == null
                ? FinishResult.builder().build() : nodeResult.getFinishResult();
        finishResult.setEndTime(new Date());
        finishResult.setEndReason(endReason);
        finishResult.setFinishNodeCode(context.getCurrentNodeCode());
        if (finishResult.getTransferReason() == null || finishResult.getTransferReason().isEmpty()) {
            finishResult.setTransferReason(resolveTransferReason(endReason));
        }
        return finishResult;
    }

    /**
     * 处理流程隐式结束（无终点节点触发的自然结束）。
     */
    private FlowExecuteResult handleTopologyFinished(FlowExecutionContext context,
                                                     String instanceId,
                                                     NodeExecuteResult nodeResult) {
        log.info("流程拓扑结束, instanceId={}", instanceId);

        FinishResult finishResult = FinishResult.builder()
                .endTime(new Date())
                .endReason(FlowEndReason.COMPLETED)
                .finishNodeCode(context.getCurrentNodeCode())
                .build();
        context.finish(finishResult);

        String replyText = nodeResult == null ? null : nodeResult.getReplyText();
        String nodeInstanceId = nodeResult == null ? null : nodeResult.getNodeInstanceId();
        recordBotReply(context, instanceId, nodeInstanceId, replyText);
        submitExecutionLogs(context, buildSessionCloseLog(context, FlowEndReason.COMPLETED.getCode()));
        flowContextManage.saveFrameStack(instanceId, context.getFrameStack(), context.getTenantCode());
        flowContextManage.markAllFramesCompleted(instanceId);
        flowContextManage.markEnded(context, instanceId, FlowEndReason.COMPLETED.getCode(), finishResult);
        return context.toResult(replyText);
    }

    /**
     * 处理引擎执行错误，记录错误信息并结束流程。
     */
    private FlowExecuteResult handleEngineError(FlowExecutionContext context,
                                                  String instanceId,
                                                  String errorMessage) {
        log.error("引擎执行错误, instanceId={}, error={}", instanceId, errorMessage);

        FinishResult finishResult = FinishResult.builder()
                .endTime(new Date())
                .endReason(FlowEndReason.ERROR)
                .finishNodeCode(context.getCurrentNodeCode())
                .errorType(FlowErrorType.ENGINE_ERROR)
                .errorDetail(errorMessage)
                .build();
        context.finish(finishResult);

        submitExecutionLogs(context, buildErrorLog(context, errorMessage));
        submitExecutionLogs(context, buildSessionCloseLog(context, FlowEndReason.ERROR.getCode()));
        flowContextManage.markAllFramesCompleted(instanceId);
        flowContextManage.markEnded(context, instanceId, FlowEndReason.ERROR.getCode(), finishResult);

        return context.toResult(null);
    }

    /**
     * 解析节点执行结果中的结束原因，为空时默认 COMPLETED。
     */
    private FlowEndReason resolveEndReason(NodeExecuteResult nodeResult) {
        FlowEndReason finishReason = nodeResult.getFinishReason();
        return finishReason != null ? finishReason : FlowEndReason.COMPLETED;
    }

    /**
     * 记录用户输入消息到数据库。
     */
    private void recordUserInput(FlowExecutionContext context, InternalExecuteCommand cmd, String instanceId) {
        if (cmd.getUserInput() != null && !cmd.getUserInput().isEmpty()) {
            appendConversationMessage(context, Constants.MESSAGE_SOURCE_USER, cmd.getUserInput(), null,
                    context == null ? null : context.getCurrentNodeCode());
            submitExecutionLogs(context, buildUserInputLog(context, cmd.getUserInput()));
        }
    }

    /**
     * 记录机器人回复消息到数据库。
     */
    private void recordBotReply(FlowExecutionContext context,
                                  String instanceId,
                                  String nodeInstanceId,
                                  String replyText) {
        if (replyText != null && !replyText.isEmpty()) {
            appendConversationMessage(context, Constants.MESSAGE_SOURCE_BOT, replyText, nodeInstanceId,
                    context == null ? null : context.getCurrentNodeCode());
            submitExecutionLogs(context, buildBotReplyLog(context, replyText));
        }
    }

    /**
     * 将消息追加到当前对话历史。
     *
     * @param context          流程执行上下文
     * @param role             消息角色
     * @param content          消息内容
     * @param nodeInstanceId   节点实例ID
     * @param nodeCode         节点编码
     */
    private void appendConversationMessage(FlowExecutionContext context,
                                           String role,
                                           String content,
                                           String nodeInstanceId,
                                           String nodeCode) {
        if (context == null || context.getConversationHistory() == null || content == null || content.isEmpty()) {
            return;
        }
        context.getConversationHistory().addMessage(ConversationMessage.builder()
                .role(role)
                .content(content)
                .nodeInstanceId(nodeInstanceId)
                .nodeCode(nodeCode)
                .createdAt(new Date())
                .build());
    }

    /**
     * 将节点执行产生的日志补齐执行上下文后提交到日志服务。
     *
     * @param context    流程执行上下文
     * @param nodeResult 节点执行结果
     */
    private void submitExecutionLogs(FlowExecutionContext context, NodeExecuteResult nodeResult) {
        List<FlowLogEvent> logs = nodeResult.getExecutionLogs();
        if (logs == null || logs.isEmpty()) {
            return;
        }
        List<FlowLogEvent> preparedLogs = new ArrayList<>();
        for (FlowLogEvent logEvent : logs) {
            enrichLogEvent(context, logEvent);
            if (nodeResult.getNodeInstanceId() != null) {
                logEvent.setNodeInstanceId(nodeResult.getNodeInstanceId());
            }
            assignGlobalLogSeqNo(context, logEvent);
            preparedLogs.add(logEvent);
        }
        flowNodeInstanceLogService.submit(preparedLogs);
    }

    /**
     * 提交路由阶段日志。
     *
     * @param context 当前执行上下文
     * @param logs 路由日志列表
     */
    private void submitExecutionLogs(FlowExecutionContext context, List<FlowLogEvent> logs) {
        if (logs == null || logs.isEmpty()) {
            return;
        }
        List<FlowLogEvent> preparedLogs = new ArrayList<>();
        for (FlowLogEvent logEvent : logs) {
            enrichLogEvent(context, logEvent);
            assignGlobalLogSeqNo(context, logEvent);
            preparedLogs.add(logEvent);
        }
        flowNodeInstanceLogService.submit(preparedLogs);
    }

    /**
     * 提交单条日志。
     *
     * @param context 当前执行上下文
     * @param logEvent 日志事件
     */
    private void submitExecutionLogs(FlowExecutionContext context, FlowLogEvent logEvent) {
        if (logEvent == null) {
            return;
        }
        enrichLogEvent(context, logEvent);
        assignGlobalLogSeqNo(context, logEvent);
        flowNodeInstanceLogService.submit(logEvent);
    }

    /**
     * 分配实例级日志序号。
     *
     * @param context 当前执行上下文
     * @param logEvent 日志事件
     */
    private void assignGlobalLogSeqNo(FlowExecutionContext context, FlowLogEvent logEvent) {
        int seqNo = context.nextLogSeqNo();
        logEvent.setSeqNo(seqNo);
    }


    /**
     * 构建用户输入日志。
     *
     * @param context 当前执行上下文
     * @param userInput 用户输入
     * @return 用户输入日志
     */
    private FlowLogEvent buildUserInputLog(FlowExecutionContext context, String userInput) {
        boolean hasCurrentNode = context.getCurrentNodeCode() != null && !context.getCurrentNodeCode().isEmpty()
                && context.getCurrentNodeType() != null && !FlowNodeType.START.equals(context.getCurrentNodeType());
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(hasCurrentNode ? context.getCurrentNodeCode() : Constants.SESSION_START_NODE_CODE)
                .nodeName(hasCurrentNode ? resolveCurrentNodeName(context) : Constants.SESSION_START_NODE_NAME)
                .nodeType(hasCurrentNode ? resolveCurrentNodeType(context) : "SESSION_START")
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.USER_INPUT)
                .title(userInput)
                .durationMs(0)
                .logDetail(UserInputDetail.builder()
                        .userInput(userInput)
                        .build())
                .build();
    }

    /**
     * 构建机器人回复日志。
     *
     * @param context 当前执行上下文
     * @param replyText 回复文本
     * @return 机器人回复日志
     */
    private FlowLogEvent buildBotReplyLog(FlowExecutionContext context, String replyText) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.BOT_REPLY)
                .title(replyText)
                .durationMs(0)
                .logDetail(BotReplyDetail.builder()
                        .botReply(replyText)
                        .replyMode(resolveCurrentReplyMode(context))
                        .build())
                .build();
    }

    /**
     * 构建会话关闭日志。
     *
     * @param context 当前执行上下文
     * @param reason 结束原因
     * @return 会话关闭日志
     */
    private FlowLogEvent buildSessionCloseLog(FlowExecutionContext context, String reason) {
        return FlowLogEvent.builder()
                .nodeInstanceId("")
                .nodeCode(Constants.SESSION_END_NODE_CODE)
                .nodeName(Constants.SESSION_END_NODE_NAME)
                .nodeType("SESSION_END")
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.SESSION_CLOSE)
                .title(resolveFinishReasonTitle(reason))
                .durationMs(0)
                .logDetail(SessionCloseDetail.builder()
                        .sessionCloseReason(reason)
                        .build())
                .build();
    }

    /**
     * 构建错误日志。
     *
     * @param context 当前执行上下文
     * @param errorMessage 错误信息
     * @return 错误日志
     */
    private FlowLogEvent buildErrorLog(FlowExecutionContext context, String errorMessage) {
        return FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(context.getCurrentNodeCode())
                .nodeName(resolveCurrentNodeName(context))
                .nodeType(resolveCurrentNodeType(context))
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.ERROR)
                .title("引擎异常")
                .durationMs(0)
                .logDetail(ErrorDetail.builder()
                        .flowErrorType(FlowErrorType.ENGINE_ERROR.getCode())
                        .errorMessage(errorMessage)
                        .build())
                .build();
    }

    /**
     * 根据结束原因解析转人工原因。
     *
     * @param endReason 结束原因
     * @return 转人工原因，非转人工场景返回空字符串
     */
    private String resolveTransferReason(FlowEndReason endReason) {
        if (FlowEndReason.TRANSFER_TO_HUMAN.equals(endReason)
                || FlowEndReason.ERROR_TRANSFER_TO_HUMAN.equals(endReason)) {
            return endReason.getCode();
        }
        return "";
    }

    /**
     * 生成会话开始日志。
     *
     * @param context 当前执行上下文
     * @return 会话开始相关日志
     */
    private List<FlowLogEvent> buildSessionStartLogs(FlowExecutionContext context) {
        List<FlowLogEvent> logs = new java.util.ArrayList<>();
        Map<String, Object> vendorParams = context.getCurrentFrame() == null
                ? java.util.Collections.emptyMap() : context.getCurrentFrame().getVendorParams();
        if (vendorParams == null || vendorParams.isEmpty()) {
            return logs;
        }
        logs.add(FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(Constants.SESSION_START_NODE_CODE)
                .nodeName(Constants.SESSION_START_NODE_NAME)
                .nodeType("SESSION_START")
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.VENDOR_PARAM)
                .title("随路参数创建")
                .durationMs(0)
                .logDetail(new VendorParamDetail())
                .build());
        int seq = 1;
        for (Map.Entry<String, Object> entry : vendorParams.entrySet()) {
            logs.add(FlowLogEvent.builder()
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .nodeCode(Constants.SESSION_START_NODE_CODE)
                    .nodeName(Constants.SESSION_START_NODE_NAME)
                    .nodeType("SESSION_START")
                    .flowCode(context.getFlowCode())
                    .flowName(context.getFlowName())
                    .flowVersion(String.valueOf(context.getFlowVersion()))
                    .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                    .seqNo(seq++)
                    .logType(DebugLogType.VAR_CHANGE)
                    .title("vendorParam." + entry.getKey())
                    .durationMs(0)
                    .logDetail(VarChangeDetail.builder()
                            .oldValue("")
                            .newValue(entry.getValue() == null ? "" : String.valueOf(entry.getValue()))
                            .scopePath("vendorParam")
                            .varSource("vendorParam")
                            .varPath(entry.getKey())
                            .changeType("SET")
                            .writerType("vendorParam")
                            .build())
                    .build());
        }
        return logs;
    }

    /**
     * 生成随路参数重入日志。
     *
     * @param context 当前执行上下文
     * @param vendorParams 随路参数
     * @param startNode 是否属于会话创建
     * @return 日志列表
     */
    private List<FlowLogEvent> buildVendorParamLogs(FlowExecutionContext context,
                                                    Map<String, Object> vendorParams,
                                                    boolean startNode) {
        return buildVendorParamLogs(context, vendorParams, java.util.Collections.emptyMap(), startNode);
    }

    /**
     * 生成随路参数日志。
     *
     * @param context         当前执行上下文
     * @param vendorParams    随路参数新值
     * @param oldVendorParams 随路参数旧值
     * @param startNode       是否属于会话创建
     * @return 日志列表
     */
    private List<FlowLogEvent> buildVendorParamLogs(FlowExecutionContext context,
                                                    Map<String, Object> vendorParams,
                                                    Map<String, Object> oldVendorParams,
                                                    boolean startNode) {
        List<FlowLogEvent> logs = new java.util.ArrayList<>();
        if (vendorParams == null || vendorParams.isEmpty()) {
            return logs;
        }
        String nodeCode = startNode ? Constants.SESSION_START_NODE_CODE : context.getCurrentNodeCode();
        String nodeName = startNode ? Constants.SESSION_START_NODE_NAME : resolveCurrentNodeName(context);
        String nodeType = startNode ? "SESSION_START" : resolveCurrentNodeType(context);
        logs.add(FlowLogEvent.builder()
                .nodeInstanceId(context.getCurrentNodeInstanceId())
                .nodeCode(nodeCode)
                .nodeName(nodeName)
                .nodeType(nodeType)
                .flowCode(context.getFlowCode())
                .flowName(context.getFlowName())
                .flowVersion(String.valueOf(context.getFlowVersion()))
                .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.VENDOR_PARAM)
                .title(startNode ? "随路参数创建" : "随路参数更新")
                .durationMs(0)
                .logDetail(new VendorParamDetail())
                .build());
        int seq = 1;
        for (Map.Entry<String, Object> entry : vendorParams.entrySet()) {
            logs.add(FlowLogEvent.builder()
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .nodeCode(nodeCode)
                    .nodeName(nodeName)
                    .nodeType(nodeType)
                    .flowCode(context.getFlowCode())
                    .flowName(context.getFlowName())
                    .flowVersion(String.valueOf(context.getFlowVersion()))
                    .runMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                    .seqNo(seq++)
                    .logType(DebugLogType.VAR_CHANGE)
                    .title("vendorParam." + entry.getKey())
                    .durationMs(0)
                    .logDetail(VarChangeDetail.builder()
                            .oldValue(resolveOldVendorParamValue(oldVendorParams, entry.getKey()))
                            .newValue(entry.getValue() == null ? "" : String.valueOf(entry.getValue()))
                            .scopePath("vendorParam")
                            .varSource("vendorParam")
                            .varPath(entry.getKey())
                            .changeType("SET")
                            .writerType("vendorParam")
                            .build())
                    .build());
        }
        return logs;
    }

    /**
     * 解析随路参数旧值。
     *
     * @param oldVendorParams 随路参数旧值集合
     * @param key             参数键
     * @return 旧值文本
     */
    private String resolveOldVendorParamValue(Map<String, Object> oldVendorParams, String key) {
        if (oldVendorParams == null || !oldVendorParams.containsKey(key)) {
            return "";
        }
        Object value = oldVendorParams.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * 收集发生变化的随路参数旧值。
     *
     * @param context      当前执行上下文
     * @param vendorParams 请求携带的随路参数
     * @return 发生变化的随路参数旧值
     */
    private Map<String, Object> collectChangedVendorParamOldValues(FlowExecutionContext context,
                                                                   Map<String, Object> vendorParams) {
        Map<String, Object> oldVendorParams = new java.util.LinkedHashMap<>();
        if (context == null || context.getCurrentFrame() == null
                || vendorParams == null || vendorParams.isEmpty()) {
            return oldVendorParams;
        }
        Map<String, Object> currentVendorParams = context.getCurrentFrame().getVendorParams();
        for (Map.Entry<String, Object> entry : vendorParams.entrySet()) {
            Object oldValue = currentVendorParams.get(entry.getKey());
            if (!java.util.Objects.equals(oldValue, entry.getValue())) {
                oldVendorParams.put(entry.getKey(), oldValue);
            }
        }
        return oldVendorParams;
    }

    /**
     * 合并重入时的随路参数。
     *
     * @param context 当前执行上下文
     * @param vendorParams 随路参数
     */
    private Map<String, Object> mergeVendorParams(FlowExecutionContext context, Map<String, Object> vendorParams) {
        Map<String, Object> changedVendorParams = new java.util.LinkedHashMap<>();
        if (context == null || vendorParams == null || vendorParams.isEmpty()) {
            return changedVendorParams;
        }
        if (context.getCurrentFrame() != null) {
            Map<String, Object> currentVendorParams = context.getCurrentFrame().getVendorParams();
            for (Map.Entry<String, Object> entry : vendorParams.entrySet()) {
                Object oldValue = currentVendorParams.get(entry.getKey());
                Object newValue = entry.getValue();
                if (!java.util.Objects.equals(oldValue, newValue)) {
                    changedVendorParams.put(entry.getKey(), newValue);
                }
                currentVendorParams.put(entry.getKey(), newValue);
            }
        }
        return changedVendorParams;
    }

    /**
     * 补齐日志公共字段。
     *
     * @param context 当前执行上下文
     * @param logEvent 日志事件
     */
    private void enrichLogEvent(FlowExecutionContext context, FlowLogEvent logEvent) {
        if (logEvent.getTenantCode() == null) {
            logEvent.setTenantCode(context.getTenantCode());
        }
        if (logEvent.getInstanceId() == null) {
            logEvent.setInstanceId(context.getInstanceId());
        }
        if (logEvent.getNodeInstanceId() == null) {
            logEvent.setNodeInstanceId(context.getCurrentNodeInstanceId());
        }
        if (logEvent.getNodeCode() == null) {
            logEvent.setNodeCode(context.getCurrentNodeCode());
        }
        CompiledFlowDefinition ownerDefinition = resolveLogOwnerDefinition(context, logEvent);
        CompiledNode ownerNode = resolveLogOwnerNode(ownerDefinition, logEvent);
        if (logEvent.getNodeName() == null) {
            logEvent.setNodeName(ownerNode == null ? resolveCurrentNodeName(context) : ownerNode.getName());
        }
        if (logEvent.getNodeType() == null) {
            logEvent.setNodeType(ownerNode == null ? resolveCurrentNodeType(context) : toPrdNodeType(ownerNode.getType()));
        } else {
            logEvent.setNodeType(toPrdNodeType(logEvent.getNodeType()));
        }
        if (ownerDefinition != null) {
            logEvent.setFlowCode(ownerDefinition.getFlowCode());
            logEvent.setFlowName(ownerDefinition.getFlowName());
            logEvent.setFlowVersion(ownerDefinition.getVersion() == null ? "" : String.valueOf(ownerDefinition.getVersion()));
        } else if (logEvent.getFlowCode() == null) {
            logEvent.setFlowCode(context.getFlowCode());
        }
        if (logEvent.getFlowName() == null) {
            logEvent.setFlowName(context.getFlowName());
        }
        if (logEvent.getFlowVersion() == null || logEvent.getFlowVersion().isEmpty()) {
            logEvent.setFlowVersion(context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()));
        }
        if (logEvent.getRunMode() == null) {
            logEvent.setRunMode(context.getInstanceType() == null ? "" : context.getInstanceType().getCode());
        }
    }

    /**
     * 解析当前节点名称。
     *
     * @param context 当前执行上下文
     * @return 节点名称
     */
    private String resolveCurrentNodeName(FlowExecutionContext context) {
        if (context == null || context.getCurrentDefinition() == null || context.getCurrentNodeCode() == null) {
            return "";
        }
        CompiledNode node = context.getCurrentDefinition().getNode(context.getCurrentNodeCode());
        return node == null || node.getName() == null ? "" : node.getName();
    }

    /**
     * 解析当前节点类型。
     *
     * @param context 当前执行上下文
     * @return 节点类型
     */
    private String resolveCurrentNodeType(FlowExecutionContext context) {
        return context == null || context.getCurrentNodeType() == null ? "" : toPrdNodeType(context.getCurrentNodeType());
    }

    /**
     * 根据日志节点解析所属流程定义。
     *
     * @param context 当前执行上下文
     * @param logEvent 日志事件
     * @return 节点所属流程定义
     */
    private CompiledFlowDefinition resolveLogOwnerDefinition(FlowExecutionContext context, FlowLogEvent logEvent) {
        if (context == null || logEvent == null || logEvent.getNodeCode() == null) {
            return null;
        }
        for (ExecutionFrame frame : context.getFrameStack()) {
            CompiledFlowDefinition frameDefinition = frame.getDefinition();
            if (frameDefinition != null && frameDefinition.getNode(logEvent.getNodeCode()) != null) {
                return frameDefinition;
            }
        }
        if (context.getDefinition() != null && context.getDefinition().getNode(logEvent.getNodeCode()) != null) {
            return context.getDefinition();
        }
        return null;
    }

    /**
     * 解析日志节点定义。
     *
     * @param definition 节点所属流程定义
     * @param logEvent 日志事件
     * @return 编译后节点
     */
    private CompiledNode resolveLogOwnerNode(CompiledFlowDefinition definition, FlowLogEvent logEvent) {
        if (definition == null || logEvent == null || logEvent.getNodeCode() == null) {
            return null;
        }
        return definition.getNode(logEvent.getNodeCode());
    }

    /**
     * 将内部节点类型转换为 PRD 节点类型。
     *
     * @param nodeType 节点类型
     * @return PRD 节点类型编码
     */
    private String toPrdNodeType(FlowNodeType nodeType) {
        return nodeType == null ? "" : nodeType.name();
    }

    /**
     * 将内部节点类型编码转换为 PRD 节点类型。
     *
     * @param nodeType 节点类型编码
     * @return PRD 节点类型编码
     */
    private String toPrdNodeType(String nodeType) {
        if (nodeType == null || nodeType.isEmpty() || nodeType.startsWith("SESSION_")) {
            return nodeType == null ? "" : nodeType;
        }
        try {
            return FlowNodeType.fromCode(nodeType).name();
        } catch (IllegalArgumentException illegalArgumentException) {
            return nodeType;
        }
    }

    /**
     * 解析结束原因中文标题。
     *
     * @param reason 结束原因编码
     * @return 中文标题
     */
    private String resolveFinishReasonTitle(String reason) {
        for (FinishReason finishReason : FinishReason.values()) {
            if (finishReason.getCode().equals(reason)) {
                return finishReason.getDesc();
            }
        }
        return reason == null ? "" : reason;
    }

    /**
     * 解析当前回复模式。
     *
     * @param context 当前执行上下文
     * @return 回复模式
     */
    private String resolveCurrentReplyMode(FlowExecutionContext context) {
        if (context == null || context.getCurrentNodeState() == null
                || context.getCurrentNodeState().getReplyMode() == null) {
            return "";
        }
        return context.getCurrentNodeState().getReplyMode();
    }

    /**
     * 构建新的流程执行上下文，包含根帧和初始参数。
     */
    private FlowExecutionContext buildNewContext(String instanceId,
                                                  InternalExecuteCommand cmd,
                                                  CompiledFlowDefinition definition) {
        ExecutionFrame rootFrame = ExecutionFrame.builder()
                .instanceId(instanceId)
                .scopePath(definition.getFlowCode())
                .stackOrder(0)
                .flowCode(definition.getFlowCode())
                .definition(definition)
                .frameStatus(FrameStatus.ACTIVE)
                .build();
        if (cmd.getVendorParams() != null && !cmd.getVendorParams().isEmpty()) {
            rootFrame.getVendorParams().putAll(cmd.getVendorParams());
        }

        FlowExecutionContext context = FlowExecutionContext.builder()
                .definition(definition)
                .instanceId(instanceId)
                .sessionId(cmd.getSessionId())
                .flowCode(definition.getFlowCode())
                .flowName(definition.getFlowName())
                .flowVersion(definition.getVersion())
                .flowLevel(definition.getFlowLevel())
                .uid(cmd.getUid())
                .instanceType(cmd.getInstanceType())
                .tenantCode(cmd.getTenantCode())
                .startTime(new Date())
                .userInput(cmd.getUserInput())
                .build();
        context.pushFrame(rootFrame);
        return context;
    }

    /**
     * 生成流程实例 ID（FI + 时间戳 + UUID 前 8 位）。
     */
    private String generateInstanceId() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return Constants.FLOW_INSTANCE_ID_PREFIX + System.currentTimeMillis() + uuid.substring(0, 8);
    }
}
