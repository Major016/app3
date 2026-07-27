package cn.caijiajia.textengine.agent.cs.agent.llm;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.agent.tools.ToolsBuilder;
import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.agent.cs.config.LlmExtraParameters;
import cn.caijiajia.textengine.agent.cs.event.AgentEventPublisher;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentLlmTrace;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import dev.langchain4j.model.openai.OpenAiChatResponseMetadata;
import dev.langchain4j.model.openai.OpenAiTokenUsage;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.model.output.TokenUsage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * LLM 调用器
 *
 * <p>负责调用 LLM 并管理调用追踪</p>
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>构建 ChatRequest 并调用 LLM</li>
 *   <li>记录 LLM 调用日志（请求、响应、性能指标）</li>
 *   <li>发布 LLM Trace 事件（异步持久化）</li>
 *   <li>处理 LLM 调用异常</li>
 * </ul>
 *
 * <p>设计目标：</p>
 * <ul>
 *   <li>集中管理 LLM 调用逻辑</li>
 *   <li>便于扩展（重试、超时、降级等）</li>
 *   <li>便于测试和维护</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmCaller {

    private static final ObjectMapper mapper = new ObjectMapper();

    private final ChatModel chatModel;
    private final ToolsBuilder toolsBuilder;
    private final AgentEventPublisher eventPublisher;
    private final CsAgentProperties properties;
    private final LlmExtraParameters llmExtraParams;

    /**
     * 调用 LLM
     *
     * <p>执行流程：</p>
     * <ol>
     *   <li>过滤工具列表（根据当前 SKILL）</li>
     *   <li>构建 ChatRequest</li>
     *   <li>调用 LLM</li>
     *   <li>记录调用日志</li>
     *   <li>发布 LLM Trace 事件</li>
     *   <li>保存 LLM Trace ID 到上下文</li>
     * </ol>
     *
     * @param messages    消息列表
     * @param context     Agent 上下文
     * @param reactNum    ReAct 循环序号
     * @param isLastLoop  是否为最后一次循环
     * @return LLM 响应
     */
    public Response<AiMessage> callLlm(
            List<ChatMessage> messages,
            AgentContext context,
            int reactNum,
            boolean isLastLoop
    ) {
        String llmTraceId = UUID.randomUUID().toString();

        try {
            // 1. 构建调用工具列表
            List<ToolSpecification> tools = toolsBuilder.buildTools(context);

            // 2. 打印调用信息
            int maxLoops = getMaxLoops(context.getLevel());
            log.info("LLM调用: session={}, react={}/{}, tools={}, msgs={}, skills={}",
                    context.getSessionId(), reactNum, maxLoops, tools.size(),
                    messages.size(), getSkillKeys(context));

            // 3. 根据当前级别获取模型名称和供应商扩展参数
            String modelName = context.getLevel() == AgentLevel.L1
                    ? properties.getL1().getModel()
                    : properties.getL2().getModel();
            Map<String, Object> extraParams = llmExtraParams.resolve(context.getLevel());

            // 4. 构建 ChatRequest，按级别覆盖 modelName 和 customParameters
            ChatRequest chatRequest = ChatRequest.builder()
                    .messages(messages)
                    .parameters(OpenAiChatRequestParameters.builder()
                            .modelName(modelName)
                            .toolSpecifications(tools)
                            .customParameters(extraParams)
                            .build())
                    .build();

            // 4. 调用 LLM
            long startTime = System.currentTimeMillis();
            ChatResponse response = chatModel.chat(chatRequest);
            long duration = System.currentTimeMillis() - startTime;

            // 5. 将 ChatResponse 转换为 Response<AiMessage>
            AiMessage aiMessage = response.aiMessage();
            Response<AiMessage> result = Response.from(aiMessage);

            // 打印工具调用详情（DEBUG级别）
            logToolCallDetails(aiMessage);

            // INFO：关键指标
            log.info("LLM完成: session={}, react={}/{}, time={}ms, tools={}, msgs={}, skills={}",
                    context.getSessionId(), reactNum, maxLoops, duration,
                    aiMessage.hasToolExecutionRequests() ? aiMessage.toolExecutionRequests().size() : 0,
                    messages.size(), getSkillKeys(context));

            // 6. 发布 LLM Trace（包含 tokenUsage 和 缓存指标）
            publishLlmTrace(llmTraceId, context, reactNum, isLastLoop, messages,
                    aiMessage, duration, null, response);

            // 7. 保存 LLM Trace ID 到上下文
            context.setCurrentLlmTraceId(llmTraceId);

            return result;

        } catch (Exception e) {
            log.error("LLM 调用失败: sessionId={}, error={}",
                    context.getSessionId(), e.getMessage(), e);

            // 发布失败的 LLM Trace
            publishLlmTrace(llmTraceId, context, reactNum, isLastLoop, messages,
                    null, 0L, e.getMessage(), null);

            throw new RuntimeException("LLM 调用失败", e);
        }
    }

    /**
     * 发布 LLM 追踪
     *
     * <p>记录 LLM 调用的完整信息，包括请求、响应、性能指标等</p>
     *
     * @param llmTraceId  LLM Trace ID
     * @param context     Agent 上下文
     * @param reactNum    ReAct 步骤序号
     * @param isLastLoop  是否为最后一次循环
     * @param messages    请求消息列表
     * @param aiMessage   AI 响应消息（可能为 null，表示调用失败）
     * @param duration    响应时间（毫秒）
     * @param errorMsg    错误信息（可能为 null）
     * @param chatResponse ChatResponse（可能为 null，包含 tokenUsage 和 metadata）
     */
    private void publishLlmTrace(
            String llmTraceId,
            AgentContext context,
            int reactNum,
            boolean isLastLoop,
            List<ChatMessage> messages,
            AiMessage aiMessage,
            long duration,
            String errorMsg,
            ChatResponse chatResponse
    ) {
        try {
            // 提取工具名称（逗号分隔）
            String toolNames = null;
            boolean hasTools = false;
            int toolCount = 0;
            boolean isControl = false;
            boolean isFinal = false;
            String exitType = null;
            String respContent = null;
            String thinkingContent = null;

            if (aiMessage != null) {
                respContent = aiMessage.text();
                thinkingContent = aiMessage.thinking();
                hasTools = aiMessage.hasToolExecutionRequests();

                if (hasTools) {
                    List<ToolExecutionRequest> toolRequests = aiMessage.toolExecutionRequests();
                    toolCount = toolRequests.size();
                    toolNames = toolRequests.stream()
                            .map(ToolExecutionRequest::name)
                            .collect(Collectors.joining(","));

                    // 检查是否为控制流工具
                    isControl = toolRequests.stream()
                            .anyMatch(req -> ToolsBuilder.isControlFlowTool(req.name()));
                } else {
                    // 无工具调用，说明是最终答案
                    isFinal = true;
                    exitType = "final_answer";
                }
            }

            // 获取当前模型
            String llmModel = context.getLevel() == AgentLevel.L1
                    ? properties.getL1().getModel()
                    : properties.getL2().getModel();

            // 提取 Token 使用信息和缓存指标
            Integer promptTokens = null;
            Integer completionTokens = null;
            Integer totalTokens = null;
            Integer cachedTokens = null;
            Integer cacheCreationTokens = null;

            if (chatResponse != null) {
                TokenUsage tokenUsage = chatResponse.tokenUsage();
                if (tokenUsage != null) {
                    promptTokens = tokenUsage.inputTokenCount();
                    completionTokens = tokenUsage.outputTokenCount();
                    totalTokens = tokenUsage.totalTokenCount();

                    // 从 OpenAiTokenUsage 提取 cachedTokens（langchain4j 已解析）
                    if (tokenUsage instanceof OpenAiTokenUsage openAiUsage
                            && openAiUsage.inputTokensDetails() != null) {
                        cachedTokens = openAiUsage.inputTokensDetails().cachedTokens();
                    }
                }

                // 从原始 HTTP 响应提取 cache_creation_tokens（阿里特有，langchain4j 未解析）
                cacheCreationTokens = extractCacheCreationTokens(chatResponse);
            }

            if ((cachedTokens != null && cachedTokens > 0)
                    || (cacheCreationTokens != null && cacheCreationTokens > 0)) {
                log.info("Cache usage: cached={}, created={}", cachedTokens, cacheCreationTokens);
            }

            // 请求消息内容
            String reqContent = this.serializeMessages(messages);

            // 构建 LLM Trace
            CsAgentLlmTrace llmTrace = CsAgentLlmTrace.builder()
                    .traceId(llmTraceId)
                    .messageId(context.getMessageId())
                    .sessionId(context.getSessionId())
                    .reactNum(reactNum)
                    .llmModel(llmModel)
                    .reqMsgCount(messages.size())
                    .reqHasSkill(context.getActiveSkills() != null && !context.getActiveSkills().isEmpty())
                    .reqSkillName(context.getActiveSkills() != null && !context.getActiveSkills().isEmpty()
                            ? String.join(",", context.getActiveSkills().keySet())
                            : null)
                    .reqToolsCount(toolsBuilder.buildTools(context).size())
                    .reqContent(reqContent)
                    .isLastLoop(isLastLoop)
                    .respContent(respContent)
                    .respHasTools(hasTools)
                    .respToolCount(toolCount)
                    .respToolNames(toolNames)
                    .execTimeMs(duration)
                    .promptTokens(promptTokens)
                    .completionTokens(completionTokens)
                    .totalTokens(totalTokens)
                    .cachedTokens(cachedTokens)
                    .cacheCreationTokens(cacheCreationTokens)
                    .thinkingContent(thinkingContent)
                    .isFinal(isFinal)
                    .isControl(isControl)
                    .exitType(exitType)
                    .errorMsg(errorMsg)
                    .createdBy("SYSTEM")
                    .updatedBy("SYSTEM")
                    .createdAt(LocalDateTime.now())
                    .build();

            // 发布事件
            eventPublisher.publishLlmTrace(llmTrace);

        } catch (Exception e) {
            log.error("发布 LLM 追踪失败: sessionId={}, reactNum={}, error={}",
                    context.getSessionId(), reactNum, e.getMessage(), e);
            // 发布失败不影响主流程
        }
    }

    /**
     * 从 ChatResponse 的原始 HTTP 响应中提取 cache_creation_tokens
     *
     * <p>此字段为阿里 Qwen 显式缓存特有，langchain4j 未解析，需要从原始响应体中手动提取。</p>
     * <p>实际响应结构（prompt_tokens_details 节点）：</p>
     * <pre>
     * {
     *   "cached_tokens": 0,
     *   "cache_creation_tokens": 5292,
     *   "cache_creation_token_details": { "ephemeral_5m_input_tokens": 5292 }
     * }
     * </pre>
     *
     * @param chatResponse ChatResponse
     * @return cache_creation_tokens 值，无法提取时返回 null
     */
    private Integer extractCacheCreationTokens(ChatResponse chatResponse) {
        try {
            if (chatResponse.metadata() instanceof OpenAiChatResponseMetadata openAiMeta) {
                SuccessfulHttpResponse raw = openAiMeta.rawHttpResponse();
                if (raw != null && raw.body() != null) {
                    JsonNode details = mapper.readTree(raw.body())
                            .path("usage").path("prompt_tokens_details");
                    if (!details.isMissingNode()) {
                        int value = details.path("cache_creation_tokens").asInt(0);
                        return value > 0 ? value : null;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("提取 cache_creation_tokens 失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取最大循环次数
     *
     * @param level Agent 能力级别
     * @return 最大循环次数
     */
    private int getMaxLoops(AgentLevel level) {
        return level == AgentLevel.L1
                ? properties.getL1().getMaxLoops()
                : properties.getL2().getMaxLoops();
    }

    /**
     * 打印工具调用详情
     *
     * @param aiMessage AI 消息
     */
    private void logToolCallDetails(AiMessage aiMessage) {
        if (log.isDebugEnabled()) {
            if (aiMessage.hasToolExecutionRequests()) {
                String toolDetails = aiMessage.toolExecutionRequests().stream()
                        .map(r -> r.name() + "(" + truncate(r.arguments(), 100) + ")")
                        .collect(Collectors.joining(", "));
                log.debug("工具调用详情: {}", toolDetails);
            } else {
                log.debug("LLM未返回工具调用, 文本内容: {}", truncate(aiMessage.text(), 200));
            }
        }
    }

    /**
     * 截断字符串
     *
     * @param text   原始文本
     * @param maxLen 最大长度
     * @return 截断后的文本
     */
    private static String truncate(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen) + "...";
    }

    /**
     * 序列化消息列表为 JSON 字符串
     *
     * @param messages 消息列表
     * @return JSON 字符串，序列化失败时返回 null
     */
    private String serializeMessages(List<ChatMessage> messages) {
        try {
            return ChatMessageSerializer.messagesToJson(messages);
        } catch (Exception e) {
            log.warn("序列化LLM请求消息失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 提取激活的 SKILL 名称
     *
     * @param context Agent 上下文
     * @return SKILL 名称（逗号分隔），无则返回 "无"
     */
    private static String getSkillKeys(AgentContext context) {
        Map<String, List<String>> skills = context.getActiveSkills();
        if (skills == null || skills.isEmpty()) {
            return "无";
        }
        return String.join(",", skills.keySet());
    }

}
