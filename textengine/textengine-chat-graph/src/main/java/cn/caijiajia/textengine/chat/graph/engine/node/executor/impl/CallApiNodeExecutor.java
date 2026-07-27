package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.CallApiNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ExceptionHandlingStrategy;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiCallResponse;
import cn.caijiajia.textengine.chat.graph.engine.service.ApiServiceCaller;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * API 调用节点执行器，解析参数后调用外部服务并写入 svc 变量。
 * <p>
 * 支持三种参数绑定模式：REF（引用变量）、LITERAL（字面量）、COLLECT（运行期采集）。
 * COLLECT 参数未收齐时进入多轮采集流程，跨轮等待时从节点状态恢复已有快照。
 * API 调用失败时按 exceptionHandling 策略分流，默认转人工。
 * API 首次失败自动重试一次。
 * 成功后 svc 变量存储 {input: callParams, output: responseBody} 结构。
 * </p>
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
     * 5. 调用 API 服务（失败重试一次）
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
            return NodeExecuteResult.finished(node.getId(), node.getType(),
                    FlowEndReason.ERROR_EXIT_FLOW, "");
        }

        // 恢复或初始化参数快照：跨轮等待时必须从节点状态恢复已有快照，避免重新初始化丢失已采集值
        CollectedParamsSnapshot snapshot = restoreOrInitSnapshot(context, config);

        if (!paramCollectHelper.isAllFilled(snapshot)) {
            // 以 followUp 模式调用 LLM 提取参数，并写入 slot 变量
            ParamCollectResult collectResult = paramCollectHelper.extractAndUpdate(
                    snapshot, context.getVariableContext(), config.getCollectPrompt(),
                    true, context, "followUp");
            snapshot = collectResult.getSnapshot();

            if (!paramCollectHelper.isAllFilled(snapshot)) {
                NodeExecutionState state = ensureNodeState(context);
                int stayCount = state.getStayCount() + 1;
                state.setStayCount(stayCount);
                // 持久化最新快照，供下一轮恢复
                state.setCollectedParams(JSON.toJSONString(snapshot));

                if (paramCollectHelper.isStayCountExceeded(stayCount, config.getMaxStayCount())) {
                    // 超限：以 final 模式二次调用 LLM 生成收口话术
                    ParamCollectResult finalResult = paramCollectHelper.extractAndUpdate(
                            snapshot, context.getVariableContext(), config.getCollectPrompt(),
                            true, context, "final");
                    state.setCollectedParams(JSON.toJSONString(finalResult.getSnapshot()));

                    // 话术优先级：final reply > followUp reply > 渲染采集提示
                    String replyText = pickReplyText(finalResult.getReplyText(),
                            collectResult.getReplyText(), config, context);
                    return NodeExecuteResult.finished(node.getId(), node.getType(),
                            FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
                }

                // 未收齐、未超限：话术优先级为 LLM reply > 渲染采集提示
                String replyText = pickReplyText(collectResult.getReplyText(),
                        null, config, context);
                return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
            }
            // 参数在本次提取中刚好收齐，持久化快照后继续执行 API 调用
            ensureNodeState(context).setCollectedParams(JSON.toJSONString(snapshot));
        }

        Map<String, Object> callParams = paramCollectHelper.resolveParamBindings(
                config.getParams(), snapshot, context.getVariableContext());

        // API 调用：失败时自动重试一次
        ApiCallResponse response = callWithRetry(config.getService(), callParams);

        if (response.isSuccess()) {
            // 成功：存储 {input: callParams, output: responseBody} 到 svc.<service>
            Map<String, Object> svcValue = new HashMap<>();
            svcValue.put("input", callParams);
            svcValue.put("output", response.getResponseBody());
            context.getVariableContext().setSvcVariable(config.getService(), svcValue);
            return NodeExecuteResult.completed(node.getId(), node.getType());
        }

        return handleApiError(node, config, response, context);
    }

    /**
     * 带重试的 API 调用：首次失败时自动重试一次，两次都失败则返回最后一次响应。
     * <p>
     * 捕获 apiServiceCaller.call 可能抛出的 RuntimeException，防止异常直接向上传播。
     * null 响应视为 Failure，保证返回值非 null。
     * 日志不输出原始 exception message，不记录敏感信息。
     * </p>
     *
     * @param serviceCode 服务标识
     * @param callParams  调用参数
     * @return API 调用响应，保证非 null
     */
    private ApiCallResponse callWithRetry(String serviceCode, Map<String, Object> callParams) {
        // 第一次调用，捕获 RuntimeException
        ApiCallResponse first;
        try {
            first = apiServiceCaller.call(serviceCode, callParams);
        } catch (RuntimeException e) {
            log.warn("[CallApiNodeExecutor] API 首次调用异常，将重试一次: service={}", serviceCode);
            first = null;
        }

        if (first != null && first.isSuccess()) {
            return first;
        }

        log.warn("[CallApiNodeExecutor] API 首次调用失败，将重试一次: service={}", serviceCode);

        // 第二次调用（重试），捕获 RuntimeException
        ApiCallResponse second;
        try {
            second = apiServiceCaller.call(serviceCode, callParams);
        } catch (RuntimeException e) {
            log.error("[CallApiNodeExecutor] API 重试调用异常: service={}", serviceCode);
            return buildErrorResponse();
        }

        // null response 视为失败响应
        if (second == null) {
            log.warn("[CallApiNodeExecutor] API 重试调用返回 null: service={}", serviceCode);
            return buildErrorResponse();
        }

        return second;
    }

    /**
     * 构建 API 调用最终失败响应。
     * <p>
     * 用于重试后仍然失败或异常的场景，保证返回值非 null。
     * </p>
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
     * 处理 API 调用失败，按异常策略分流。
     * <p>
     * 未配置异常策略时默认使用 {@link ExceptionHandlingStrategy#TRANSFER_TO_HUMAN}。
     * exceptionReply 通过 {@link TemplateRenderer} 渲染，防止模板变量未替换。
     * </p>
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
        // 通过模板渲染器渲染 exceptionReply，避免原始模板未替换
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
     * 恢复或初始化参数快照。
     * <p>
     * 优先从 currentNodeState.collectedParams JSON 恢复跨轮已采集值，
     * 反序列化失败则重新初始化（仅包含 COLLECT 模式参数）。
     * </p>
     *
     * @param context 流程执行上下文
     * @param config  API 调用节点配置
     * @return 参数快照
     */
    private CollectedParamsSnapshot restoreOrInitSnapshot(FlowExecutionContext context,
                                                           CallApiNodeConfig config) {
        NodeExecutionState state = context.getCurrentNodeState();
        if (state != null && state.getCollectedParams() != null && !state.getCollectedParams().isEmpty()) {
            CollectedParamsSnapshot restored = paramCollectHelper.restoreFromJson(state.getCollectedParams());
            if (restored != null) {
                return restored;
            }
        }
        return paramCollectHelper.initFromCollectBindings(config.getParams());
    }

    /**
     * 选择回复文本，按优先级降级。
     * <p>
     * 优先级：primaryReply（如 LLM reply） > secondaryReply（如前一轮 LLM reply） >
     * {@link ParamCollectHelper#renderCollectPrompt renders 采集提示模板}。
     * </p>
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
            context.setCurrentNodeState(NodeExecutionState.builder().stayCount(0).build());
        }
        return context.getCurrentNodeState();
    }
}
