package cn.caijiajia.textengine.chat.graph.engine.node.callapi;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.node.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectHelper;
import cn.caijiajia.textengine.chat.graph.engine.node.param.ParamCollectResult;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.log.detail.ServiceCallDetail;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.VarChangeDetail;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

/**
 * API 调用节点执行器，解析参数后调用外部服务并写入 svc 变量。
 * <p>
 * 支持三种参数绑定模式：REF（引用变量）、LITERAL（字面量）、COLLECT（运行期采集）。
 * COLLECT 参数未收齐时进入多轮采集流程，跨轮等待时从节点状态恢复已有快照。
 * API 调用失败时按 exceptionHandling 策略分流，默认转人工。
 * API 失败自动重试，重试次数由 {@link ApiServiceCache} 按 serviceCode 从数据库配置读取。
 * 成功后 svc 变量存储 {input: callParams, output: responseBody} 结构。
 * <p>
 * Mock 路由已收口至 {@link ApiServiceCaller}，本执行器仅负责参数采集、调用编排与结果处理。
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class CallApiNodeExecutor extends AbstractFlowNodeExecutor {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(CallApiNodeExecutor.class);

    /** 参数采集辅助类 */
    @Autowired
    private ParamCollectHelper paramCollectHelper;

    /** API 服务调用器 */
    @Autowired
    private ApiServiceCaller apiServiceCaller;

    /** 变量路径解析器 */
    @Autowired
    private VariablePathResolver variablePathResolver;

    /** 模板渲染器，用于渲染 exceptionReply 等模板文本 */
    @Autowired
    private TemplateRenderer templateRenderer;

    /** API 服务配置缓存 */
    @Autowired
    private ApiServiceCache apiServiceCache;

    /**
     * 返回节点类型：API 调用。
     *
     * @return CALL_API
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.CALL_API;
    }

    /**
     * 执行 API 调用逻辑。
     * <p>
     * 1. 校验配置
     * 2. 恢复或初始化 COLLECT 参数快照（跨轮不能丢失已采集值）
     * 3. 未收齐则调用 LLM 提取参数并写入 slot，未收齐等待输入、超限则结束
     * 4. 参数收齐后解析所有参数绑定
     * 5. 调用 API 服务（含 mock 路由，失败按配置重试）
     * 6. 成功写入 svc（{input, output}），失败按异常策略处理
     * </p>
     *
     * @param context 流程执行上下文
     * @param node    编译后节点
     * @return 节点执行结果
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        CallApiNodeConfig config = null;
        if (node.getConfig() != null) {
            config = node.getConfigAs(CallApiNodeConfig.class);
        }

        if (config == null || config.getService() == null || config.getService().isEmpty()) {
            markFinalReplyMode(context);
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        List<FlowLogEvent> llmLogs = new ArrayList<>();

        CollectedParamsSnapshot snapshot = restoreOrInitSnapshot(context, config);

        if (!paramCollectHelper.isAllFilled(snapshot)) {
            ParamCollectResult collectResult = paramCollectHelper.extractAndUpdate(
                    snapshot, context.getVariableContext(), config.getCollectPrompt(),
                    true, context, Constants.LLM_REPLY_MODE_FOLLOW_UP);
            snapshot = collectResult.getSnapshot();
            llmLogs.addAll(collectResult.getExecutionLogs());

            if (!paramCollectHelper.isAllFilled(snapshot)) {
                NodeExecutionState state = ensureNodeState(context);
                int stayCount = state.getStayCount() + 1;
                state.setStayCount(stayCount);
                syncCollectedParams(state, snapshot);
                state.setReplyMode(Constants.LLM_REPLY_MODE_FOLLOW_UP);
                state.setMaxStayCount(config.getMaxStayCount() == null ? 0 : config.getMaxStayCount());

                if (paramCollectHelper.isStayCountExceeded(stayCount, config.getMaxStayCount())) {
                    ParamCollectResult finalResult = paramCollectHelper.extractAndUpdate(
                            snapshot, context.getVariableContext(), config.getCollectPrompt(),
                            true, context, Constants.LLM_REPLY_MODE_FINAL);
                    syncCollectedParams(state, finalResult.getSnapshot());
                    state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
                    llmLogs.addAll(finalResult.getExecutionLogs());

                    String replyText = pickReplyText(finalResult.getReplyText(),
                            collectResult.getReplyText(), config, context);
                    NodeExecuteResult result = NodeExecuteResult.finished(node.getId(), node.getType(),
                            FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
                    result.getExecutionLogs().addAll(llmLogs);
                    return result;
                }

                String replyText = pickReplyText(collectResult.getReplyText(),
                        null, config, context);
                NodeExecuteResult result = NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
                result.getExecutionLogs().addAll(llmLogs);
                return result;
            }
            NodeExecutionState state = ensureNodeState(context);
            syncCollectedParams(state, snapshot);
            state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
        }

        Map<String, Object> callParams = paramCollectHelper.resolveParamBindings(
                config.getParams(), snapshot, context.getVariableContext());

        // API 调用：通过 apiServiceCaller.call 统一处理 mock 路由与真实调用
        int retryCount = apiServiceCache.getRetryCount(config.getService());
        RetryCallResult callResult = callWithRetry(
                config.getService(), callParams, retryCount,
                context.getUid(), context.getFlowCode(), context.getInstanceId());
        llmLogs.addAll(callResult.getLogs());
        ApiCallResponse response = callResult.getResponse();

        if (response.isSuccess()) {
            Map<String, Object> svcValue = new HashMap<>();
            svcValue.put(Constants.SVC_FIELD_INPUT, callParams);
            svcValue.put(Constants.SVC_FIELD_OUTPUT, buildSvcOutput(response.getResponseBody()));
            context.getVariableContext().setSvcVariable(config.getService(), svcValue);
            markFinalReplyMode(context);
            NodeExecuteResult result = NodeExecuteResult.completed(node.getId(), node.getType());
            result.getExecutionLogs().addAll(llmLogs);
            result.getExecutionLogs().add(buildSvcVarChangeLog(context, config.getService(),
                    Constants.SVC_FIELD_INPUT, callParams));
            result.getExecutionLogs().add(buildSvcVarChangeLog(context, config.getService(),
                    Constants.SVC_FIELD_OUTPUT, svcValue.get(Constants.SVC_FIELD_OUTPUT)));
            return result;
        }

        markFinalReplyMode(context);
        NodeExecuteResult errorResult = handleApiError(node, config, response, context);
        errorResult.getExecutionLogs().addAll(llmLogs);
        return errorResult;
    }

    /**
     * 构建单次服务调用日志。
     *
     * @param serviceCode 服务编码
     * @param callParams  调用参数
     * @param response    API 调用响应
     * @param attempt     当前尝试序号
     * @param maxAttempts 最大尝试次数
     * @return 服务调用日志
     */
    private FlowLogEvent buildServiceCallLog(String serviceCode, Map<String, Object> callParams,
                                             ApiCallResponse response, int attempt, int maxAttempts) {
        ServiceCallDetail detail = ServiceCallDetail.builder()
                .serviceCode(serviceCode)
                .serviceName(resolveServiceName(serviceCode))
                .method(resolveMethod(serviceCode))
                .url(resolveUrl(serviceCode))
                .request(JSON.toJSONString(callParams))
                .response(response != null && response.isSuccess() ? JSON.toJSONString(response.getResponseBody()) : null)
                .success(response != null && response.isSuccess())
                .attempt(attempt)
                .maxAttempts(maxAttempts)
                .callErrorType(response != null && response.getErrorType() != null
                        ? response.getErrorType().getCode() : "")
                .errorMessage(response != null ? response.getErrorMessage() : "")
                .httpStatus(response != null ? response.getHttpStatus() : null)
                .build();
        return FlowLogEvent.builder()
                .seqNo(attempt)
                .logType(DebugLogType.SERVICE_CALL)
                .title(resolveServiceCallTitle(response != null && response.isSuccess(),
                        attempt, maxAttempts, serviceCode, resolveServiceName(serviceCode)))
                .durationMs(response != null && response.getDurationMs() != null
                        ? response.getDurationMs().intValue() : 0)
                .logDetail(detail)
                .build();
    }

    /**
     * 解析服务名称。
     *
     * @param serviceCode 服务编码
     * @return 服务名称
     */
    private String resolveServiceName(String serviceCode) {
        ApiServiceCache.ApiServiceConfigEntry entry = apiServiceCache.getConfigEntry(serviceCode);
        if (entry == null || entry.getApiService() == null) {
            return "";
        }
        return defaultString(entry.getApiService().getServiceName());
    }

    /**
     * 解析请求方法。
     *
     * @param serviceCode 服务编码
     * @return 请求方法
     */
    private String resolveMethod(String serviceCode) {
        ApiServiceCache.ApiServiceConfigEntry entry = apiServiceCache.getConfigEntry(serviceCode);
        if (entry == null || entry.getApiService() == null) {
            return "";
        }
        return defaultString(entry.getApiService().getMethod());
    }

    /**
     * 解析请求地址。
     *
     * @param serviceCode 服务编码
     * @return 请求地址
     */
    private String resolveUrl(String serviceCode) {
        ApiServiceCache.ApiServiceConfigEntry entry = apiServiceCache.getConfigEntry(serviceCode);
        if (entry == null || entry.getApiService() == null) {
            return "";
        }
        return defaultString(entry.getApiService().getUrl());
    }

    /**
     * 获取非空字符串。
     *
     * @param value 原始值
     * @return 非空字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 构建 svc.service.output 的输出内容。
     * <p>
     * API 调用器已经将统一响应 envelope 解包为 data，这里对对象型 data 做一层 Map 拷贝，
     * 避免把 code/message/data 外壳写入 svc 输出；列表型 data 保持原结构。
     *
     * @param responseBody API 调用响应中的 data 内容
     * @return 写入 svc.service.output 的内容
     */
    @SuppressWarnings("unchecked")
    private Object buildSvcOutput(Object responseBody) {
        if (responseBody == null) {
            return new HashMap<>();
        }
        if (responseBody instanceof Map) {
            Map<String, Object> output = new HashMap<>();
            output.putAll((Map<String, Object>) responseBody);
            return output;
        }
        return responseBody;
    }

    /**
     * 带重试的 API 调用：首次调用失败时按配置的 retryCount 重试，全部失败则返回最后一次响应。
     * <p>
     * 总调用次数 = 1 + retryCount。retryCount 为 0 表示不重试。
     * null 响应视为 Failure，保证返回值非 null。
     * </p>
     *
     * @param serviceCode 服务标识
     * @param callParams  调用参数
     * @param retryCount  重试次数（0 表示不重试）
     * @param uid         用户ID（mock 路由用）
     * @param flowCode    流程编码（mock 路由用）
     * @param instanceId  流程实例ID（mock 路由用）
     * @return API 调用响应，保证非 null
     */
    private RetryCallResult callWithRetry(String serviceCode, Map<String, Object> callParams,
                                          int retryCount, String uid, String flowCode, String instanceId) {
        List<FlowLogEvent> logs = new ArrayList<>();
        ApiCallResponse lastResponse = null;
        int totalAttempts = 1 + retryCount;

        for (int attempt = 1; attempt <= totalAttempts; attempt++) {
            long startTime = System.currentTimeMillis();
            try {
                ApiCallResponse response = apiServiceCaller.call(serviceCode, callParams, uid, flowCode, instanceId);
                fillMeasuredDuration(response, startTime);
                logs.add(buildServiceCallLog(serviceCode, callParams, response, attempt, totalAttempts));
                if (response != null && response.isSuccess()) {
                    return new RetryCallResult(response, logs);
                }
                lastResponse = response;
                if (attempt < totalAttempts) {
                    log.warn("[CallApiNodeExecutor] API 第{}次调用失败，将重试: service={}", attempt, serviceCode);
                }
            } catch (RuntimeException e) {
                ApiCallResponse runtimeFailure = buildRuntimeErrorResponse(e);
                fillMeasuredDuration(runtimeFailure, startTime);
                logs.add(buildServiceCallLog(serviceCode, callParams, runtimeFailure, attempt, totalAttempts));
                if (attempt < totalAttempts) {
                    log.warn("[CallApiNodeExecutor] API 第{}次调用异常，将重试: service={}", attempt, serviceCode);
                } else {
                    log.error("[CallApiNodeExecutor] API 第{}次调用异常（已耗尽重试）: service={}", attempt, serviceCode);
                }
            }
        }

        if (lastResponse == null) {
            log.warn("[CallApiNodeExecutor] API 所有调用均返回 null: service={}", serviceCode);
            return new RetryCallResult(buildErrorResponse(), logs);
        }
        return new RetryCallResult(lastResponse, logs);
    }

    /**
     * 构建 API 调用最终失败响应。
     *
     * @return 失败响应
     */
    private ApiCallResponse buildErrorResponse() {
        return ApiCallResponse.builder()
                .success(false)
                .errorType(CallErrorType.UNKNOWN)
                .errorMessage("API call failed after retry")
                .build();
    }

    /**
     * 构建运行时异常失败响应。
     *
     * @param exception 运行时异常
     * @return 失败响应
     */
    private ApiCallResponse buildRuntimeErrorResponse(RuntimeException exception) {
        return ApiCallResponse.builder()
                .success(false)
                .errorType(CallErrorType.UNKNOWN)
                .errorMessage(exception == null ? "API call failed" : exception.getMessage())
                .build();
    }

    /**
     * 补齐实际调用耗时。
     *
     * @param response API 调用响应
     * @param startTime 调用开始时间
     */
    private void fillMeasuredDuration(ApiCallResponse response, long startTime) {
        if (response == null || response.getDurationMs() != null && response.getDurationMs() > 0) {
            return;
        }
        response.setDurationMs(Math.max(1L, System.currentTimeMillis() - startTime));
    }

    /**
     * 构建服务调用标题。
     *
     * @param success 是否成功
     * @param attempt 当前尝试序号
     * @param maxAttempts 最大尝试次数
     * @param serviceCode 服务编码
     * @param serviceName 服务名称
     * @return 服务调用标题
     */
    private String resolveServiceCallTitle(boolean success, int attempt, int maxAttempts,
                                           String serviceCode, String serviceName) {
        String title = success ? "成功" : "失败";
        if (maxAttempts > 1) {
            title = title + " · 第" + attempt + "次";
        }
        return title + " · " + serviceCode + "（" + defaultString(serviceName) + "）";
    }

    /**
     * 构建服务变量变更日志。
     *
     * @param context 执行上下文
     * @param serviceCode 服务编码
     * @param field 字段名
     * @param value 写入值
     * @return 变量变更日志
     */
    private FlowLogEvent buildSvcVarChangeLog(FlowExecutionContext context, String serviceCode,
                                              String field, Object value) {
        String varPath = serviceCode + "." + field;
        return FlowLogEvent.builder()
                .nodeInstanceId(context == null ? null : context.getCurrentNodeInstanceId())
                .nodeCode(context == null ? null : context.getCurrentNodeCode())
                .nodeName(null)
                .nodeType(context == null || context.getCurrentNodeType() == null ? "" : context.getCurrentNodeType().getCode())
                .flowCode(context == null ? null : context.getFlowCode())
                .flowName(context == null ? null : context.getFlowName())
                .flowVersion(context == null || context.getFlowVersion() == null ? "" : String.valueOf(context.getFlowVersion()))
                .runMode(context == null || context.getInstanceType() == null ? "" : context.getInstanceType().getCode())
                .seqNo(0)
                .logType(DebugLogType.VAR_CHANGE)
                .title("svc." + varPath)
                .durationMs(0)
                .logDetail(VarChangeDetail.builder()
                        .oldValue("")
                        .newValue(value == null ? "" : JSON.toJSONString(value))
                        .scopePath("svc")
                        .varSource("svc")
                        .varPath(varPath)
                        .changeType("SET")
                        .writerType("svc")
                        .build())
                .build();
    }

    /**
     * 处理 API 调用失败，按异常策略分流。
     *
     * @param node     编译后节点
     * @param config   API 调用节点配置
     * @param response API 调用响应（最后一次）
     * @param context  流程执行上下文
     * @return 错误结束结果
     */
    private NodeExecuteResult handleApiError(CompiledNode node, CallApiNodeConfig config,
                                              ApiCallResponse response, FlowExecutionContext context) {
        ExceptionHandlingStrategy strategy = config.getExceptionHandling();
        if (strategy == null) {
            strategy = ExceptionHandlingStrategy.TRANSFER_TO_HUMAN;
        }
        String replyText = "";
        if (config.getExceptionReply() != null && !config.getExceptionReply().isEmpty()) {
            replyText = templateRenderer.render(config.getExceptionReply(), context.getVariableContext());
        }

        if (ExceptionHandlingStrategy.TRANSFER_TO_HUMAN.equals(strategy)) {
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_TRANSFER_TO_HUMAN, replyText);
        }
        return NodeExecuteResult.finished(node.getId(), node.getType(),
                FlowEndReason.ERROR_EXIT_FLOW, replyText);
    }

    /**
     * 重试调用结果。
     */
    private static final class RetryCallResult {

        /** 调用响应。 */
        private final ApiCallResponse response;

        /** 调用日志。 */
        private final List<FlowLogEvent> logs;

        /**
         * 构造重试调用结果。
         *
         * @param response 调用响应
         * @param logs 调用日志
         */
        private RetryCallResult(ApiCallResponse response, List<FlowLogEvent> logs) {
            this.response = response;
            this.logs = logs;
        }

        /**
         * 获取调用响应。
         *
         * @return 调用响应
         */
        private ApiCallResponse getResponse() {
            return response;
        }

        /**
         * 获取调用日志。
         *
         * @return 调用日志
         */
        private List<FlowLogEvent> getLogs() {
            return logs;
        }
    }

    /**
     * 从强类型节点上下文恢复参数快照，不存在时按节点配置初始化。
     *
     * @param context 流程执行上下文
     * @param config  API 调用节点配置
     * @return 参数快照
     */
    private CollectedParamsSnapshot restoreOrInitSnapshot(FlowExecutionContext context,
                                                           CallApiNodeConfig config) {
        NodeExecutionState state = context.getCurrentNodeState();
        if (state != null) {
            CallApiNodeContext nodeContext = state.getNodeContextAs(CallApiNodeContext.class);
            if (nodeContext != null && nodeContext.getCollectedParams() != null) {
                return nodeContext.getCollectedParams();
            }
        }
        return paramCollectHelper.initFromCollectBindings(config.getParams());
    }

    /**
     * 选择回复文本，按优先级降级。
     *
     * @param primaryReply   首选回复文本（可为 null）
     * @param secondaryReply 次选回复文本（可为 null）
     * @param config         节点配置
     * @param context        流程执行上下文
     * @return 选择的回复文本，保证非 null
     */
    private String pickReplyText(String primaryReply, String secondaryReply,
                                  CallApiNodeConfig config, FlowExecutionContext context) {
        if (primaryReply != null && !primaryReply.isEmpty()) {
            return primaryReply;
        }
        if (secondaryReply != null && !secondaryReply.isEmpty()) {
            return secondaryReply;
        }
        return paramCollectHelper.renderCollectPrompt(
                config.getCollectPrompt(), context.getVariableContext());
    }

    /**
     * 确保当前节点执行状态存在。
     *
     * @param context 流程执行上下文
     * @return 节点执行状态
     */
    private NodeExecutionState ensureNodeState(FlowExecutionContext context) {
        if (context.getCurrentNodeState() == null) {
            context.setCurrentNodeState(NodeExecutionState.builder()
                    .flowInstanceId(context.getInstanceId())
                    .nodeInstanceId(context.getCurrentNodeInstanceId())
                    .stayCount(0)
                    .build());
        }
        return context.getCurrentNodeState();
    }

    /**
     * 标记当前节点已经进入最终话术模式。
     * <p>
     * CALL_API 节点只有等待用户补参数时保留 follow_up，其余成功、失败或收尾离开节点场景统一落 final，
     * 便于 flow_node_instance.reply_mode 表达节点最终状态。
     *
     * @param context 流程执行上下文
     */
    private void markFinalReplyMode(FlowExecutionContext context) {
        NodeExecutionState state = ensureNodeState(context);
        state.setReplyMode(Constants.LLM_REPLY_MODE_FINAL);
    }

    /**
     * 同步 API 参数采集快照到强类型上下文和落库摘要字段。
     *
     * @param state    节点执行状态
     * @param snapshot 参数采集快照
     */
    private void syncCollectedParams(NodeExecutionState state, CollectedParamsSnapshot snapshot) {
        CallApiNodeContext nodeContext = state.getOrCreateNodeContext(CallApiNodeContext.class,
                CallApiNodeContext::new);
        nodeContext.setCollectedParams(snapshot);
        state.setCollectedParams(JSON.toJSONString(snapshot));
        state.syncNodeContextJson();
    }
}
