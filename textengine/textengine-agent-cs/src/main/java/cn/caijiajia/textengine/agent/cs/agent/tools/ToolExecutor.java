package cn.caijiajia.textengine.agent.cs.agent.tools;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentContextHolder;
import cn.caijiajia.textengine.agent.cs.event.AgentEventPublisher;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentToolCall;
import cn.caijiajia.textengine.agent.cs.tool.ToolRegistry;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 工具执行器
 *
 * <p>负责执行 LLM 调用的工具，并管理工具执行的完整生命周期</p>
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>执行工具调用</li>
 *   <li>处理工具执行异常</li>
 *   <li>记录工具执行日志</li>
 *   <li>发布工具执行事件</li>
 *   <li>管理 ThreadLocal 上下文</li>
 * </ul>
 *
 * <p>设计目标：</p>
 * <ul>
 *   <li>降低 CsAgentRobotExecutor 的复杂度</li>
 *   <li>集中管理工具执行逻辑</li>
 *   <li>便于扩展（重试、超时、并行执行等）</li>
 *   <li>便于测试和维护</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolExecutor {

    private final ToolRegistry toolRegistry;
    private final AgentEventPublisher eventPublisher;

    /**
     * 执行工具列表
     *
     * <p>执行流程：</p>
     * <ol>
     *   <li>设置 AgentContext 到 ThreadLocal</li>
     *   <li>遍历执行每个工具</li>
     *   <li>构建工具执行结果消息</li>
     *   <li>记录工具执行日志</li>
     *   <li>发布工具执行事件</li>
     *   <li>清理 ThreadLocal</li>
     * </ol>
     *
     * @param toolRequests 工具请求列表
     * @param context      Agent 上下文
     * @return 工具执行结果消息列表
     */
    public List<ToolExecutionResultMessage> executeTools(
            List<ToolExecutionRequest> toolRequests,
            AgentContext context
    ) {
        List<ToolExecutionResultMessage> results = new ArrayList<>();
        String llmTraceId = context.getCurrentLlmTraceId();

        try {
            // 设置上下文到 ThreadLocal，供工具方法使用
            AgentContextHolder.set(context);

            for (ToolExecutionRequest request : toolRequests) {
                long startTime = System.currentTimeMillis();

                try {
                    log.debug("执行工具: name={}, arguments={}", request.name(), request.arguments());

                    // 1. 执行工具
                    String result = toolRegistry.executeTool(request);
                    long duration = System.currentTimeMillis() - startTime;

                    // 2. 构建结果消息
                    ToolExecutionResultMessage resultMessage =
                            ToolExecutionResultMessage.from(request, result);
                    results.add(resultMessage);

                    // 3. 记录工具执行日志
                    CsAgentToolCall toolCall = buildSuccessToolCall(
                            request, result, context, llmTraceId, duration
                    );
                    context.addToolExecutionLog(toolCall);

                    // 4. 发布工具执行事件（异步持久化）
                    eventPublisher.publishToolCall(toolCall);

                    log.info("工具执行成功: name={}, duration={}ms", request.name(), duration);

                } catch (Exception e) {
                    long duration = System.currentTimeMillis() - startTime;

                    // 工具执行失败
                    log.error("工具执行失败: tool={}, error={}",
                            request.name(), e.getMessage(), e);

                    // 将错误信息反馈给 LLM
                    String errorMessage = String.format(
                            "工具执行失败: %s。错误信息: %s",
                            request.name(),
                            e.getMessage()
                    );
                    ToolExecutionResultMessage errorResult =
                            ToolExecutionResultMessage.from(request, errorMessage);
                    results.add(errorResult);

                    // 记录失败日志
                    CsAgentToolCall failedToolCall = buildFailedToolCall(
                            request, e, context, llmTraceId, duration
                    );
                    context.addToolExecutionLog(failedToolCall);

                    // 发布失败事件
                    eventPublisher.publishToolCall(failedToolCall);
                }
            }
        } finally {
            // 清理 ThreadLocal，避免内存泄漏
            AgentContextHolder.clear();
        }

        return results;
    }

    /**
     * 构建成功的工具执行日志
     *
     * @param request     工具请求
     * @param result      执行结果
     * @param context     Agent 上下文
     * @param llmTraceId  LLM Trace ID
     * @param duration    执行时长
     * @return 工具执行日志
     */
    private CsAgentToolCall buildSuccessToolCall(
            ToolExecutionRequest request,
            String result,
            AgentContext context,
            String llmTraceId,
            long duration
    ) {
        return CsAgentToolCall.builder()
                .traceId(request.id())
                .llmTraceId(llmTraceId)
                .sessionId(context.getSessionId())
                .messageId(context.getMessageId())
                .reactNum(context.getCurrentReactNum())
                .toolName(request.name())
                .toolType(determineToolType(request.name()))
                .reqArgs(request.arguments())
                .respResult(result)
                .success(true)
                .execTimeMs(duration)
                .retryCount(0)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();
    }

    /**
     * 构建失败的工具执行日志
     *
     * @param request     工具请求
     * @param e           异常
     * @param context     Agent 上下文
     * @param llmTraceId  LLM Trace ID
     * @param duration    执行时长
     * @return 工具执行日志
     */
    private CsAgentToolCall buildFailedToolCall(
            ToolExecutionRequest request,
            Exception e,
            AgentContext context,
            String llmTraceId,
            long duration
    ) {
        return CsAgentToolCall.builder()
                .traceId(request.id())
                .llmTraceId(llmTraceId)
                .sessionId(context.getSessionId())
                .messageId(context.getMessageId())
                .reactNum(context.getCurrentReactNum())
                .toolName(request.name())
                .toolType(determineToolType(request.name()))
                .reqArgs(request.arguments())
                .success(false)
                .errorCode("TOOL_EXECUTION_ERROR")
                .errorMsg(e.getMessage())
                .execTimeMs(duration)
                .retryCount(0)
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .build();
    }

    /**
     * 判断工具类型
     *
     * @param toolName 工具名称
     * @return 工具类型（control / skill / business）
     */
    private String determineToolType(String toolName) {
        if (ToolsBuilder.isControlFlowTool(toolName)) {
            return "control";
        } else if ("i_set_skill_tool".equals(toolName)) {
            return "skill";
        } else {
            return "business";
        }
    }
}
