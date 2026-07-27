package cn.caijiajia.textengine.agent.cs.service;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.agent.context.ExtendDataKeys;
import cn.caijiajia.textengine.agent.cs.agent.context.LoopResult;
import cn.caijiajia.textengine.agent.cs.agent.extension.RedisChatMemoryStore;
import cn.caijiajia.textengine.agent.cs.agent.extension.SessionLockManager;
import cn.caijiajia.textengine.agent.cs.agent.extension.SessionStateManager;
import cn.caijiajia.textengine.agent.cs.agent.llm.FlowController;
import cn.caijiajia.textengine.agent.cs.agent.llm.LlmCaller;
import cn.caijiajia.textengine.agent.cs.agent.prompt.PromptBuilder;
import cn.caijiajia.textengine.agent.cs.agent.tools.ToolExecutor;
import cn.caijiajia.textengine.agent.cs.agent.tools.ToolsBuilder;
import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import cn.caijiajia.textengine.agent.cs.event.AgentEventPublisher;
import cn.caijiajia.textengine.agent.cs.persistence.entity.CsAgentMessage;
import cn.caijiajia.textengine.agent.cs.service.hengine.DecisionRuleResultService;
import cn.caijiajia.textengine.agent.cs.tool.ToolRegistry;
import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.domain.FlowResult;
import cn.caijiajia.textengine.common.enums.RobotType;
import cn.caijiajia.textengine.core.executor.RobotExecutor;
import com.alibaba.fastjson.JSONObject;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.*;
import dev.langchain4j.model.output.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * 客服Agent执行器
 *
 * <p>实现 RobotExecutor 接口，基于 ReAct (Reasoning and Acting) 模式实现多轮对话 Agent</p>
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>双层能力架构：L1（基础能力）和 L2（高级能力）动态切换</li>
 *   <li>SKILL 动态加载：根据用户问题动态加载专业领域知识</li>
 *   <li>ReAct 循环控制：LLM 推理 → 工具调用 → 结果反馈 → 循环</li>
 *   <li>状态持久化：会话状态、对话历史、工具执行日志的完整记录</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-06
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CsAgentRobotExecutor implements RobotExecutor {

    private final ToolRegistry toolRegistry;
    private final SessionStateManager sessionStateManager;
    private final SessionLockManager sessionLockManager;
    private final RedisChatMemoryStore chatMemoryStore;
    private final DecisionRuleResultService decisionRuleResultService;
    private final PromptBuilder promptBuilder;
    private final ToolExecutor toolExecutor;
    private final FlowController controlFlowHandler;
    private final LlmCaller llmCaller;
    private final AgentEventPublisher eventPublisher;
    private final CsAgentProperties properties;
    private final Executor csAgentPersistenceExecutor;

    /**
     * 获取机器人类型
     *
     * @return INNER_AGENT
     */
    @Override
    public String getRobotType() {
        return RobotType.INNER_AGENT.name();
    }

    /**
     * 执行客服对话
     *
     * <p>使用分布式锁保护会话级并发，防止同一会话的并发请求导致状态不一致</p>
     *
     * @param context 上下文
     * @return 流程执行结果（非流式，只发射一个元素）
     */
    @Override
    public Flux<FlowResult> execute(Context context) {
        long startTime = System.currentTimeMillis();

        return Flux.<FlowResult>create(sink -> {
            try {
                // 1. 提取参数
                String sessionId = context.getSessionId();
                String userMessage = context.getUserCurrChatMessage();

                log.info("CsAgent开始: session={}, msg={}, level={}",
                        sessionId, truncate(userMessage, 50),
                        sessionStateManager.getLevel(sessionId) != null
                            ? sessionStateManager.getLevel(sessionId)
                            : AgentLevel.L1);

                // 2. 使用分布式锁保护整个执行过程
                FlowResult flowResult = executeWithLock(context, sessionId, userMessage, startTime);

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
     * 在分布式锁保护下执行 Agent 逻辑
     *
     * <p>防止同一会话的并发请求导致状态不一致</p>
     *
     * @param context      上下文
     * @param sessionId    会话ID
     * @param userMessage  用户消息
     * @param startTime    开始时间
     * @return 执行结果
     */
    private FlowResult executeWithLock(Context context, String sessionId, String userMessage, long startTime) {
        try {
            // 计算锁定时间（根据能力级别动态计算）
            AgentLevel level = sessionStateManager.getLevel(sessionId);
            if (level == null) {
                level = AgentLevel.L1;
            }
            long leaseTimeSeconds = calculateLeaseTime(level);

            // 使用分布式锁执行
            return sessionLockManager.executeWithLock(sessionId, 5, leaseTimeSeconds, () -> {
                // 获取当前能力级别
                AgentLevel currentLevel = sessionStateManager.getLevel(sessionId);
                if (currentLevel == null) {
                    currentLevel = AgentLevel.L1;
                    sessionStateManager.setLevel(sessionId, currentLevel);
                }
                log.debug("当前级别: level={}", currentLevel);

                // 执行 HEngine 规则并缓存结果
                decisionRuleResultService.executeRules(context);

                // 执行 ReAct 循环
                LoopResult loopResult = executeReActLoop(
                        context.getMessageId(), sessionId, userMessage, currentLevel, context);

                // 构建结果
                FlowResult result = buildFlowResult(context, loopResult, startTime);

                // 计算执行时间并发布对话消息事件（异步持久化）
                long execTimeMs = System.currentTimeMillis() - startTime;
                publishMessage(context, userMessage, loopResult, execTimeMs, currentLevel);

                return result;
            });

        } catch (RuntimeException e) {
            // 判断是否为并发锁冲突
            if (e.getMessage() != null && e.getMessage().contains("会话正在处理中")) {
                log.warn("会话并发冲突: sessionId={}", sessionId);
                return buildConcurrentErrorResult(context, startTime);
            }

            // 分布式锁故障，降级为无锁执行
            log.error("分布式锁异常，降级为无锁执行: sessionId={}", sessionId, e);
            return executeWithoutLock(context, sessionId, userMessage, startTime);
        }
    }

    /**
     * 无锁执行（降级方案）
     *
     * <p>当分布式锁不可用时的降级策略</p>
     *
     * @param context      上下文
     * @param sessionId    会话ID
     * @param userMessage  用户消息
     * @param startTime    开始时间
     * @return 执行结果
     */
    private FlowResult executeWithoutLock(Context context, String sessionId, String userMessage, long startTime) {
        try {
            // 获取当前能力级别
            AgentLevel level = sessionStateManager.getLevel(sessionId);
            if (level == null) {
                level = AgentLevel.L1;
                sessionStateManager.setLevel(sessionId, level);
            }

            log.debug("当前级别（无锁模式）: level={}", level);

            // 执行 ReAct 循环
            LoopResult loopResult = executeReActLoop(
                    context.getMessageId(), sessionId, userMessage, level, context);

            // 构建结果
            FlowResult result = buildFlowResult(context, loopResult, startTime);

            // 计算执行时间并发布对话消息事件
            long execTimeMs = System.currentTimeMillis() - startTime;
            publishMessage(context, userMessage, loopResult, execTimeMs, level);

            return result;

        } catch (Exception e) {
            log.error("无锁执行失败: sessionId={}", sessionId, e);
            return buildErrorResult(context, e, startTime);
        }
    }

    /**
     * 计算锁定时间
     *
     * <p>根据能力级别和配置的最大循环次数、LLM 超时时间动态计算</p>
     * <p>预留 20% 的缓冲时间，防止锁提前释放</p>
     *
     * @param level 能力级别
     * @return 锁定时间（秒）
     */
    private long calculateLeaseTime(AgentLevel level) {
        int maxLoops = level == AgentLevel.L1
                ? properties.getL1().getMaxLoops()
                : properties.getL2().getMaxLoops();

        long llmTimeoutMs = properties.getLlm().getTimeoutMs();

        // 预估总时间 = 最大循环次数 × LLM超时时间 × 1.2（缓冲）
        long estimatedTimeMs = (long) (maxLoops * llmTimeoutMs * 1.2);

        // 转换为秒，最小 30 秒
        long leaseTimeSeconds = estimatedTimeMs / 1000;
        return Math.max(leaseTimeSeconds, 30);
    }

    /**
     * 构建并发错误结果
     *
     * @param context   上下文
     * @param startTime 开始时间
     * @return 错误结果
     */
    private FlowResult buildConcurrentErrorResult(Context context, long startTime) {
        return FlowResult.builder()
                .invokeId(context.getMessageId())
                .flowId(getRobotType())
                .success(false)
                .errorCode("CONCURRENT_REQUEST")
                .errorMessage("您的上一条消息正在处理中，请稍后再试")
                .latencyMs(System.currentTimeMillis() - startTime)
                .build();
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
                .errorCode("AGENT_ERROR")
                .errorMessage(e.getMessage())
                .latencyMs(System.currentTimeMillis() - startTime)
                .build();
    }

    /**
     * 执行 ReAct 循环
     *
     * <p>ReAct (Reasoning and Acting) 模式的核心实现，通过多轮循环实现：</p>
     * <ol>
     *   <li>LLM 推理（Reasoning）：分析问题，决定下一步行动</li>
     *   <li>工具调用（Acting）：执行工具获取信息或执行操作</li>
     *   <li>结果反馈（Observation）：将工具执行结果反馈给 LLM</li>
     *   <li>循环迭代：重复上述过程，直到得出最终答案或达到最大循环次数</li>
     * </ol>
     *
     * <p>循环终止条件：</p>
     * <ul>
     *   <li>LLM 返回最终答案（无 tool_calls）</li>
     *   <li>调用控制流工具（escalateToL2、toHuman、outOfScope）</li>
     *   <li>达到最大循环次数（强制 LLM 输出答案）</li>
     * </ul>
     *
     * <p>特殊处理：</p>
     * <ul>
     *   <li>最后一次循环：修改 System Prompt，强制 LLM 输出答案，避免无限循环</li>
     *   <li>SKILL 动态加载：根据 i_set_skill_tool 调用结果，动态注入专业领域知识到 System Prompt</li>
     *   <li>SKILL 清除：LLM 可以调用 i_clear_skill_tool 清除当前激活的 SKILL</li>
     *   <li>工具过滤：如果有激活的 SKILL，只允许调用 SKILL 相关的工具 + 控制流工具</li>
     * </ul>
     *
     * @param messageId       消息 ID
     * @param sessionId       会话 ID
     * @param userMessage     用户消息
     * @param level           Agent 能力级别（L1 或 L2）
     * @param originalContext 原始上下文（用于提取 userId 等信息）
     * @return 循环结果（包含退出类型、最终答案、原因等信息）
     */
    private LoopResult executeReActLoop(
            String messageId,
            String sessionId,
            String userMessage,
            AgentLevel level,
            Context originalContext
    ) {
        log.debug("开始执行 ReAct 循环: session={}, level={}, msg={}",
                sessionId, level, truncate(userMessage, 50));

        // ========== 第一步：初始化 ==========
        // 1. 初始化上下文：加载会话状态（当前 SKILL、能力级别）、历史消息、可用工具列表
        AgentContext agentContext = initContext(messageId, sessionId, level, originalContext);

        // 2. 构建初始消息列表：System Prompt + 历史消息 + 当前用户消息
        //    - System Prompt 包含：基础 Prompt + SKILL 内容（如果有）
        //    - 历史消息从 Redis ChatMemory 加载，最多保留配置的最大消息数
        List<ChatMessage> messages = buildInitialMessages(agentContext, userMessage);

        // 3. 获取最大循环次数：L1 默认 3 次，L2 默认 3 次（可配置）
        int maxLoops = getMaxLoops(level);
        int loopCount = 0;

        // 4. 初始化 SKILLS 快照，用于后续检测 SKILLS 变更
        agentContext.snapshotSkillKeys();

        // 5. 初始化业务工具消息跟踪变量
        List<ChatMessage> toolCallMessages = new ArrayList<>();
        boolean skillChanged = false;
        int lastActionToolIndex = -1;

        // ========== 第二步：执行循环 ==========
        while (loopCount < maxLoops) {
            loopCount++;
            log.debug("ReAct循环: loop={}/{}", loopCount, maxLoops);

            // 设置当前循环序号
            agentContext.setCurrentReactNum(loopCount);

            // 4.1 判断是否为最后一次循环
            boolean isLastLoop = (loopCount == maxLoops);

            // 4.2 如果是最后一次循环，修改 System Prompt，强制 LLM 输出答案
            //     避免 LLM 继续调用工具导致无限循环
            if (isLastLoop) {
                log.debug("达到最大循环次数，强制输出答案");
                messages = forceAnswerInSystemPrompt(messages);
            }

            // 4.3 调用 LLM：传入消息列表和过滤后的工具列表
            //     LLM 会根据上下文决定：
            //     - 返回最终答案（无 tool_calls）
            //     - 调用工具获取信息（有 tool_calls）
            Response<AiMessage> response = llmCaller.callLlm(messages, agentContext, loopCount, isLastLoop);
            AiMessage aiMessage = response.content();
            agentContext.setLastAiMessage(aiMessage);

            // 4.4 处理 LLM 响应：检查是否有工具调用、是否为控制流工具
            //     返回 LoopResult 指示是否应该退出循环
            LoopResult result = controlFlowHandler.handleLlmResponse(aiMessage, agentContext);

            // 4.5 判断是否结束循环
            //     退出条件：
            //     - LLM 返回最终答案（FINAL_ANSWER）
            //     - 调用控制流工具（UPGRADE、TO_HUMAN、OUT_OF_SCOPE）
            if (result.isShouldExit()) {
                log.info("CsAgent完成: session={}, exit={}, loops={}, skills={}",
                        sessionId, result.getExitType(), loopCount, getActiveSkillNames(agentContext));

                // 4.5.1 标记循环结束时间
                agentContext.markEnd();

                // 4.5.2 保存对话历史到 ChatMemory（Redis）
                //       保存用户消息、业务工具调用过程和最终 AI 回复
                saveChatMemory(sessionId, userMessage, result, toolCallMessages, skillChanged, lastActionToolIndex);

                return result;
            }

            // 4.6 执行工具调用：并行执行所有工具，将结果反馈给 LLM
            //     工具执行失败时，将错误信息反馈给 LLM，让 LLM 决定如何处理
            List<ToolExecutionResultMessage> toolResults = toolExecutor.executeTools(
                    aiMessage.toolExecutionRequests(),
                    agentContext
            );

            // 4.7 将 AI 消息和工具结果添加到消息列表
            //     下一次循环时，LLM 会看到工具执行结果，继续推理
            messages.add(aiMessage);
            messages.addAll(toolResults);

            // 4.7.1 收集业务工具调用消息，用于循环结束后持久化到 ChatMemory
            int indexBeforeCollect = toolCallMessages.size();
            collectBusinessToolMessages(toolCallMessages, aiMessage, toolResults);

            // 4.7.2 检测 w_ 操作工具执行，更新 lastActionToolIndex
            boolean hasActionTool = aiMessage.toolExecutionRequests().stream()
                    .anyMatch(req -> ToolsBuilder.isActionTool(req.name()));
            if (hasActionTool) {
                lastActionToolIndex = indexBeforeCollect;
            }

            // 4.8 检查 SKILLS 是否变更，如果变更则更新 System Prompt
            //     当调用 i_set_skill_tool 或 i_clear_skill_tool 后，AgentContext 中的 activeSkills 会更新
            //     需要重新构建 System Prompt 并替换 messages 列表中的第一条 SystemMessage
            if (agentContext.hasSkillsChanged()) {
                skillChanged = true;
                Map<String, List<String>> currentSkills = agentContext.getActiveSkills();
                log.info("SKILL变更: session={}, skills={}",
                        sessionId, currentSkills != null ? currentSkills.keySet() : "无");
                updateSystemPrompt(messages, agentContext);
            }
        }

        // ========== 第三步：达到最大循环次数 ==========
        // 5. 达到最大循环次数但未得到最终答案
        //    这种情况通常是因为 LLM 在最后一次循环时仍然尝试调用工具
        //    返回最后一次 LLM 的回复作为最终答案
        log.warn("达到最大循环次数但未得到最终答案: sessionId={}, loopCount={}",
                sessionId, loopCount);
        agentContext.markEnd();

        String finalAnswer = agentContext.getLastAiMessage() != null
                && StringUtils.isNotBlank(agentContext.getLastAiMessage().text())
                ? agentContext.getLastAiMessage().text()
                : "抱歉，我暂时无法回答您的问题。";

        LoopResult result = LoopResult.finalAnswer(finalAnswer);

        // 保存对话历史
        saveChatMemory(sessionId, userMessage, result, toolCallMessages, skillChanged, lastActionToolIndex);

        return result;
    }

    /**
     * 初始化上下文
     *
     * @param messageId       消息 ID
     * @param sessionId       会话 ID
     * @param level           Agent 能力级别
     * @param originalContext 原始上下文（用于提取 userId 等信息）
     * @return AgentContext
     */
    private AgentContext initContext(String messageId, String sessionId, AgentLevel level, Context originalContext) {
        log.debug("初始化 AgentContext: messageId={}, sessionId={}, level={}", messageId, sessionId, level);

        AgentContext context = new AgentContext();
        context.setMessageId(messageId);
        context.setSessionId(sessionId);
        context.setLevel(level);

        // 从 Context.extendData 中提取 userId
        String userId = originalContext.getExtendData(ExtendDataParams.UID, String.class);
        context.setUserId(userId);
        log.debug("用户 ID: {}", userId);

        // 从 Redis 加载会话状态
        Map<String, List<String>> activeSkills = sessionStateManager.getActiveSkills(sessionId);
        context.setActiveSkills(activeSkills);
        log.debug("当前激活的 SKILLS: {}", activeSkills.keySet());

        // 从 Redis 加载 HEngine 规则提取的结果
        Map<String, String> promptParameter = getPromptParameter(messageId, sessionId);
        context.setPromptParameter(promptParameter);

        // 从 Redis 加载 ChatMemory
        List<ChatMessage> chatMemory = chatMemoryStore.getMessages(sessionId,
                properties.getMemory().getMaxMessages());
        context.setChatMemory(chatMemory);
        log.debug("加载历史消息数量: {}", chatMemory.size());

        // 初始化工具列表
        List<ToolSpecification> availableTools = toolRegistry.getAllToolSpecs();
        context.setAvailableTools(availableTools);
        log.debug("可用工具数量: {}", availableTools.size());

        return context;
    }

    /**
     * 获取提示参数
     *
     * @param messageId 消息ID
     * @param sessionId 会话编号
     * @return {@link Map }<{@link String }, {@link String }>
     */
    private Map<String, String> getPromptParameter(String messageId, String sessionId) {

        // 基于hengine生成提示词动态参数值
        Map<String, String> sessionCache = decisionRuleResultService.getCacheBySession(sessionId);
        Map<String, String> messageCache = decisionRuleResultService.getCacheByMessage(messageId);
        Map<String, String> promptParameter = new HashMap<>();
        // 将 sessionCache整个为1个值
        if (MapUtils.isNotEmpty(sessionCache)) {
            StringBuilder sessionCacheBuilder = new StringBuilder();
            for (Map.Entry<String, String> entry : sessionCache.entrySet()) {
                sessionCacheBuilder.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
            promptParameter.put("hengine_session_parameter", sessionCacheBuilder.toString());
        }
        // 将 messageCache 的 key 加上 message 前缀
        if (MapUtils.isNotEmpty(messageCache)) {
            StringBuilder messageCacheBuilder = new StringBuilder();
            for (Map.Entry<String, String> entry : messageCache.entrySet()) {
                messageCacheBuilder.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
            promptParameter.put("hengine_message_parameter", messageCacheBuilder.toString());
        }


        return promptParameter;
    }

    /**
     * 构建初始消息列表
     *
     * @param context     Agent 上下文
     * @param userMessage 用户消息
     * @return 消息列表
     */
    private List<ChatMessage> buildInitialMessages(
            AgentContext context,
            String userMessage
    ) {
        List<ChatMessage> messages = new ArrayList<>();

        // 1. 添加 System Prompt
        String systemPrompt = promptBuilder.buildSystemPrompt(context);
        messages.add(SystemMessage.from(systemPrompt));

        // 2. 添加历史消息（从 ChatMemory）
        messages.addAll(context.getChatMemory());

        // 3. 添加当前用户消息
        messages.add(UserMessage.from(userMessage));

        log.debug("构建初始消息列表完成: 总消息数={}", messages.size());
        return messages;
    }

    /**
     * 更新 System Prompt
     *
     * <p>当 SKILL 变更或级别变更时，重新构建 System Prompt 并替换 messages 列表中的第一条 SystemMessage</p>
     * <p>这样下一次循环时，LLM 会看到新的 SKILL 内容或级别信息</p>
     * <p>注意：升级到 L2 后，会在消息列表中添加系统通知，这里只更新第一条 SystemMessage</p>
     *
     * @param messages 消息列表
     * @param context  Agent 上下文
     */
    private void updateSystemPrompt(List<ChatMessage> messages, AgentContext context) {
        // 检查是否有 SystemMessage
        if (messages.isEmpty() || !(messages.get(0) instanceof SystemMessage)) {
            log.warn("消息列表为空或第一条消息不是 SystemMessage，跳过更新");
            return;
        }

        // 重新构建 System Prompt
        String newSystemPrompt = promptBuilder.buildSystemPrompt(context);

        // 替换第一条 SystemMessage
        messages.set(0, SystemMessage.from(newSystemPrompt));

        log.debug("System Prompt已更新: level={}, skills={}, length={}",
                context.getLevel(),
                context.getActiveSkills() != null ? context.getActiveSkills().keySet() : "无",
                newSystemPrompt.length());
    }

    /**
     * 强制输出答案
     *
     * <p>在最后一次循环时，修改 System Prompt，强制 LLM 输出答案</p>
     *
     * @param messages 消息列表
     * @return 修改后的消息列表
     */
    private List<ChatMessage> forceAnswerInSystemPrompt(List<ChatMessage> messages) {
        // 找到 System Message
        SystemMessage originalSystem = (SystemMessage) messages.get(0);

        // 添加强制输出指令
        String forcedPrompt = originalSystem.text() +
                "\n\n## 重要提示\n\n" +
                "这是本轮你的最后一次机会回答用户问题。" +
                "你必须在本次响应中给出明确的答案，不能再调用工具。" +
                "如果信息不足，请基于现有信息给出最佳建议，然后在下一轮用户回复后继续尝试解决。";

        // 替换 System Message
        List<ChatMessage> newMessages = new ArrayList<>(messages);
        newMessages.set(0, SystemMessage.from(forcedPrompt));

        return newMessages;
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
     * 收集业务工具调用消息
     *
     * <p>从 AI 的工具调用请求和工具执行结果中，过滤出业务工具（排���控制流和 SKILL 工具），
     * 构建只含业务工具请求的 AiMessage 和对应的 ToolExecutionResultMessage，添加到 toolCallMessages 列表</p>
     *
     * @param toolCallMessages 业务工具消息收集列表
     * @param aiMessage        AI 消息（含工具调用请求）
     * @param toolResults      工具执行结果列表
     */
    private void collectBusinessToolMessages(
            List<ChatMessage> toolCallMessages,
            AiMessage aiMessage,
            List<ToolExecutionResultMessage> toolResults
    ) {
        // 过滤出业务工具的 ToolExecutionRequest
        List<ToolExecutionRequest> businessRequests = aiMessage.toolExecutionRequests().stream()
                .filter(req -> ToolsBuilder.isBusinessTool(req.name()))
                .collect(Collectors.toList());

        if (businessRequests.isEmpty()) {
            return;
        }

        // 构建只含业务工具请求的 AiMessage
        toolCallMessages.add(AiMessage.from(businessRequests));

        // 收集对应的 ToolExecutionResultMessage
        Set<String> businessRequestIds = businessRequests.stream()
                .map(ToolExecutionRequest::id)
                .collect(Collectors.toSet());

        for (ToolExecutionResultMessage toolResult : toolResults) {
            if (businessRequestIds.contains(toolResult.id())) {
                toolCallMessages.add(toolResult);
            }
        }
    }

    /**
     * 保存对话历史到 ChatMemory（异步执行）
     *
     * <p>缓存操作是为下一轮对话服务的，当前 ReAct 循环中 messages 列表已包含完整的工具调用过程，
     * 不依赖 Redis 缓存。因此异步执行不影响当前轮对话结果。</p>
     *
     * <p>使用 csAgentPersistenceExecutor 线程池，拒绝策略为 CallerRunsPolicy（降级为同步执行）</p>
     *
     * <p>保存逻辑：</p>
     * <ol>
     *   <li>如果 SKILL 切换了，先清空所有工具缓存</li>
     *   <li>如果有 w_ 操作工具执行，清空前序工具缓存</li>
     *   <li>保存用户消息</li>
     *   <li>保存业务工具调用消息（如果有 w_ 工具，只保存 lastActionToolIndex 之后的消息）</li>
     *   <li>保存 AI 最终回复</li>
     * </ol>
     *
     * @param sessionId            会话 ID
     * @param userMessage          用户消息
     * @param loopResult           循环结果
     * @param toolCallMessages     业务工具调用消息列表
     * @param skillChanged         是否发生 SKILL 切换
     * @param lastActionToolIndex  最后一个 w_ 操作工具在 toolCallMessages 中的起始位置
     */
    private void saveChatMemory(String sessionId, String userMessage, LoopResult loopResult,
                                List<ChatMessage> toolCallMessages, boolean skillChanged,
                                int lastActionToolIndex) {
        // 预先构建存入 ChatMemory 的 AI 回复文本（升级场景使用内部摘要，其他场景与用户话术相同）
        String memoryResponse = buildMemoryMessage(loopResult);

        CompletableFuture.runAsync(() -> {
            try {
                // 1. 如果 SKILL 切换了，先清空所有工具缓存
                if (skillChanged) {
                    chatMemoryStore.clearToolResultMessages(sessionId);
                    log.debug("SKILL 切换，已清空工具缓存: sessionId={}", sessionId);
                }
                // 2. 如果有 w_ 操作工具执行，清空前序工具缓存
                else if (lastActionToolIndex >= 0) {
                    chatMemoryStore.clearToolResultMessages(sessionId);
                    log.debug("w_ 操作工具执行，已清空前序工具缓存: sessionId={}", sessionId);
                }

                // 3. 保存用户消息
                chatMemoryStore.addMessage(sessionId, UserMessage.from(userMessage));

                // 4. 保存业务工具调用消息
                if (!toolCallMessages.isEmpty()) {
                    List<ChatMessage> messagesToSave;
                    if (lastActionToolIndex >= 0) {
                        // 有 w_ 工具执行，只保存 lastActionToolIndex 及之后的消息
                        messagesToSave = toolCallMessages.subList(lastActionToolIndex, toolCallMessages.size());
                    } else {
                        messagesToSave = toolCallMessages;
                    }
                    for (ChatMessage msg : messagesToSave) {
                        chatMemoryStore.addMessage(sessionId, msg);
                    }
                    log.debug("保存业务工具消息: sessionId={}, count={}", sessionId, messagesToSave.size());
                }

                // 5. 保存 AI 最终回复（升级场景存入内部摘要，其他场景存入用户话术）
                chatMemoryStore.addMessage(sessionId, AiMessage.from(memoryResponse));

                log.debug("异步保存对话历史成功: sessionId={}", sessionId);

            } catch (Exception e) {
                log.error("异步保存对话历史失败: sessionId={}, error={}",
                        sessionId, e.getMessage(), e);
                // 不影响主流程，退化为下一轮重新调用工具
            }
        }, csAgentPersistenceExecutor);
    }

    /**
     * 根据循环结果构建 FlowResult
     *
     * @param context    上下文
     * @param loopResult 循环结果
     * @param startTime  开始时间
     * @return FlowResult
     */
    private FlowResult buildFlowResult(Context context, LoopResult loopResult, long startTime) {
        FlowResult.FlowResultBuilder builder = FlowResult.builder()
                .invokeId(context.getMessageId())
                .flowId(getRobotType())
                .latencyMs(System.currentTimeMillis() - startTime);

        // 根据退出类型生成响应消息
        String responseMessage = buildResponseMessage(loopResult);

        return switch (loopResult.getExitType()) {
            case FINAL_ANSWER, UPGRADE_TO_L2, TO_HUMAN, OUT_OF_SCOPE, CLEAR_SKILL -> {
                FlowResult result = builder
                        .success(true)
                        .content(responseMessage)
                        .build();

                // 添加执行状态到扩展字段
                result.addExtendData(ExtendDataKeys.EXEC_STATUS, loopResult.getExitType().name());

                yield result;
            }

            default -> {
                FlowResult result = builder
                        .success(false)
                        .errorCode("UNKNOWN_EXIT_TYPE")
                        .errorMessage("未知的退出类型: " + loopResult.getExitType())
                        .build();

                // 错误场景也添加执行状态，便于统一处理
                result.addExtendData(ExtendDataKeys.EXEC_STATUS,
                        loopResult.getExitType() != null
                                ? loopResult.getExitType().name()
                                : "UNKNOWN");

                yield result;
            }
        };
    }

    /**
     * 根据循环结果构建响应消息
     *
     * @param loopResult 循环结果
     * @return 响应消息
     */
    private String buildResponseMessage(LoopResult loopResult) {
        String aiAnswer = loopResult.getAnswer();
        return switch (loopResult.getExitType()) {
            case FINAL_ANSWER -> StringUtils.isNotBlank(aiAnswer) ? aiAnswer
                    : "抱歉，我暂时无法回答您的问题。";

            case UPGRADE_TO_L2 -> StringUtils.isNotBlank(aiAnswer) ? aiAnswer
                    : "抱歉，您的问题超出了我的处理范围，为更好的服务您，已为您转接专属客服处理，请你再描述一下您的问题...";

            case TO_HUMAN -> StringUtils.isNotBlank(aiAnswer) ? aiAnswer
                    : "抱歉，您的问题超出了我的处理范围，将为您转接人工客服处理...";

            case OUT_OF_SCOPE -> StringUtils.isNotBlank(aiAnswer) ? aiAnswer
                    : "抱歉，您的问题超出了我的处理范围。";

            case CLEAR_SKILL -> StringUtils.isNotBlank(aiAnswer) ? aiAnswer
                    : "好的，已为您处理。";

            default -> "处理完成。";
        };
    }

    /**
     * 构建存入 ChatMemory 的 AI 回复
     *
     * <p>与 buildResponseMessage 的区别：升级场景下存入包含升级原因和问题摘要的内部信息，
     * 而非面向用户的话术。这样 L2 从短期记忆中即可获取升级上下文，无需用户重新描述问题。</p>
     *
     * @param loopResult 循环结果
     * @return 存入 ChatMemory 的消息文本
     */
    private String buildMemoryMessage(LoopResult loopResult) {
        if (loopResult.getExitType() == LoopResult.ExitType.UPGRADE_TO_L2) {
            StringBuilder sb = new StringBuilder();
            sb.append("L1无法处理，升级到L2，你继续后续处理。");
            if (loopResult.getReason() != null) {
                sb.append("升级原因：").append(loopResult.getReason()).append("。");
            }
            if (loopResult.getSummary() != null) {
                sb.append("用户问题摘要：").append(loopResult.getSummary()).append("。");
            }
            return sb.toString();
        }

        // 非升级场景，与面向用户的消息一致
        return buildResponseMessage(loopResult);
    }

    /**
     * 发布对话消息事件(包含用户消息和 AI 回复)
     *
     * @param context     上下文
     * @param userMessage 用户消息
     * @param loopResult  循环结果
     * @param execTimeMs  端到端执行时间（毫秒）
     * @param agentLevel  Agent 能力级别（由调用方传入，避免转人工/超出范围清除 Redis 后读不到）
     */
    private void publishMessage(Context context, String userMessage, LoopResult loopResult, long execTimeMs, AgentLevel agentLevel) {
        try {
            // 从 extendData 中获取用户ID
            String userId = context.getExtendData(ExtendDataParams.UID, String.class);

            // 使用调用方传入的级别（避免转人工/超出范围场景下 Redis 已被清除导致读不到）
            AgentLevel level = agentLevel != null ? agentLevel : AgentLevel.L1;

            // 获取当前使用的 SKILLS（转人工/超出范围场景下 Redis 已清除，读不到返回 null 是预期行为）
            Map<String, List<String>> activeSkills = sessionStateManager.getActiveSkills(context.getSessionId());
            String skillNames = activeSkills != null && !activeSkills.isEmpty()
                    ? String.join(",", activeSkills.keySet())
                    : null;

            // 根据循环结果获取 AI 回复（使用统一的消息生成方法）
            String aiResponse = buildResponseMessage(loopResult);

            // 构建 context JSON
            String contextJson = buildContextJson(context);

            CsAgentMessage message = CsAgentMessage.builder()
                    .messageId(context.getMessageId())
                    .sessionId(context.getSessionId())
                    .userId(userId)
                    .level(level.name())
                    .skillName(skillNames)
                    .userMessage(userMessage)
                    .aiResponse(aiResponse)
                    .execTimeMs(execTimeMs)
                    .context(contextJson)
                    .createdBy("SYSTEM")
                    .updatedBy("SYSTEM")
                    .build();

            eventPublisher.publishMessage(message);
            log.debug("发布对话消息事件成功: sessionId={}, messageId={}, skillNames={}",
                    context.getSessionId(), context.getMessageId(), skillNames);
        } catch (Exception e) {
            log.error("发布对话消息事件失败: sessionId={}, messageId={}",
                    context.getSessionId(), context.getMessageId(), e);
            // 不影响主流程
        }
    }

    /**
     * 构建 context JSON 字符串
     *
     * <p>记录 LLM 参数（stream、temperature、max_tokens）到 context 字段</p>
     *
     * @param context 上下文对象
     * @return JSON 格式的 context 字符串
     */
    private String buildContextJson(Context context) {
        try {
            JSONObject contextObj = new JSONObject();

            // 构建 llm_params
            JSONObject llmParams = new JSONObject();
            llmParams.put("stream", context.getStream());
            llmParams.put("temperature", properties.getLlm().getTemperature());
            llmParams.put("max_tokens", properties.getLlm().getMaxTokens());

            contextObj.put("llm_params", llmParams);

            return contextObj.toJSONString();
        } catch (Exception e) {
            log.error("构建 context JSON 失败: sessionId={}, messageId={}",
                    context.getSessionId(), context.getMessageId(), e);
            // 返回 null，允许消息保存继续进行
            return null;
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
     * 提取激活的 SKILL 名称
     *
     * @param context Agent 上下文
     * @return SKILL 名称（逗号分隔），无则返回 "无"
     */
    private static String getActiveSkillNames(AgentContext context) {
        Map<String, List<String>> skills = context.getActiveSkills();
        if (skills == null || skills.isEmpty()) {
            return "无";
        }
        return String.join(",", skills.keySet());
    }
}
