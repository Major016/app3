# 智能客服多轮对话 Agent - ReAct 循环实现

**项目**: textengine-agent-cs
**日期**: 2026-03-04

## 1. ReAct 模式概述

### 1.1 什么是 ReAct

ReAct (Reasoning and Acting) 是一种让 LLM 交替进行推理和行动的模式：

- **Reasoning (推理)**：LLM 分析问题，决定下一步行动
- **Acting (行动)**：执行工具调用，获取信息或执行操作
- **Observation (观察)**：将工具执行结果反馈给 LLM
- **循环**：重复上述过程，直到得出最终答案

### 1.2 为什么手动实现

Langchain4j 的 AiServices 虽然简化了开发，但存在以下限制：

1. **无法动态加载工具**：工具列表在创建 AiServices 时固定
2. **无法动态修改 System Prompt**：无法根据 SKILL 注入内容
3. **无法精确控制循环**：无法在最后一次循环时强制输出答案
4. **无法处理控制流**：无法在工具调用中实现升级、转人工等控制流

因此，我们使用 Langchain4j 底层 API 手动实现 ReAct 循环。

## 2. 核心实现逻辑

### 2.1 主循环结构

```java
public AgentResponse executeReActLoop(
    String sessionId,
    String userMessage,
    AgentLevel level
) {
    // 1. 初始化上下文
    AgentContext context = initContext(sessionId, level);

    // 2. 构建初始消息列表
    List<ChatMessage> messages = buildInitialMessages(
        context,
        userMessage
    );

    // 3. 执行循环
    int loopCount = 0;
    int maxLoops = level.getMaxLoops();

    while (loopCount < maxLoops) {
        loopCount++;

        // 3.1 判断是否为最后一次循环
        boolean isLastLoop = (loopCount == maxLoops);

        // 3.2 如果是最后一次循环，修改 System Prompt
        if (isLastLoop) {
            messages = forceAnswerInSystemPrompt(messages);
        }

        // 3.3 调用 LLM
        Response<AiMessage> response = callLlm(messages, context);
        AiMessage aiMessage = response.content();

        // 3.4 处理 LLM 响应
        LoopResult result = handleLlmResponse(aiMessage, context);

        // 3.5 判断是否结束循环
        if (result.shouldExit()) {
            return buildResponse(result, context);
        }

        // 3.6 执行工具调用
        List<ToolExecutionResultMessage> toolResults = executeTools(
            aiMessage.toolExecutionRequests(),
            context
        );

        // 3.7 将工具结果添加到消息列表
        messages.add(aiMessage);
        messages.addAll(toolResults);

        // 3.8 检查 SKILL 清除信号
        checkAndClearSkill(aiMessage, context);
    }

    // 4. 达到最大循环次数，返回最后的 AI 消息
    return buildResponse(context.getLastAiMessage(), context);
}
```

### 2.2 初始化上下文

```java
private AgentContext initContext(String sessionId, AgentLevel level) {
    AgentContext context = new AgentContext();
    context.setSessionId(sessionId);
    context.setLevel(level);

    // 从 Redis 加载会话状态
    context.setCurrentSkill(
        sessionStateManager.getCurrentSkill(sessionId)
    );

    // 加载 ChatMemory
    context.setChatMemory(
        chatMemoryStore.getMessages(sessionId, 20)
    );

    // 初始化工具列表
    context.setAvailableTools(
        toolRegistry.getAllToolSpecs()
    );

    return context;
}
```

### 2.3 构建初始消息列表

```java
private List<ChatMessage> buildInitialMessages(
    AgentContext context,
    String userMessage
) {
    List<ChatMessage> messages = new ArrayList<>();

    // 1. 添加 System Prompt
    String systemPrompt = buildSystemPrompt(
        context.getLevel(),
        context.getCurrentSkill()
    );
    messages.add(SystemMessage.from(systemPrompt));

    // 2. 添加历史消息（从 ChatMemory）
    messages.addAll(context.getChatMemory());

    // 3. 添加当前用户消息
    messages.add(UserMessage.from(userMessage));

    return messages;
}
```

### 2.4 构建 System Prompt

```java
private String buildSystemPrompt(
    AgentLevel level,
    String currentSkill
) {
    StringBuilder prompt = new StringBuilder();

    // 1. 加载基础 System Prompt
    String basePrompt = promptLoader.load(level.getPromptFile());
    prompt.append(basePrompt);

    // 2. 如果有当前 SKILL，注入 SKILL 内容
    if (currentSkill != null) {
        SkillDetailResponse skill = agentSkillService.getSkillDetail(currentSkill);
        prompt.append("\n\n## 当前专业领域知识 (SKILL)\n\n");
        prompt.append(skill.getContent());

        // 3. 更新可用工具列表（过滤）
        List<String> skillTools = skill.getTools();
        // 注意：这里不直接修改 prompt，而是在调用 LLM 时过滤工具列表
    }

    // 4. 添加通用规则
    String rules = promptLoader.load("rules.md");
    prompt.append("\n\n## 通用业务规则\n\n");
    prompt.append(rules);

    return prompt.toString();
}
```

### 2.5 调用 LLM

```java
@Retryable(
    value = {LlmException.class},
    maxAttempts = 2,
    backoff = @Backoff(delay = 1000)
)
private Response<AiMessage> callLlm(
    List<ChatMessage> messages,
    AgentContext context
) {
    // 1. 过滤工具列表（如果有 SKILL）
    List<ToolSpecification> tools = filterTools(context);

    // 2. 调用 LLM
    try {
        Response<AiMessage> response = chatModel.generate(
            messages,
            tools
        );

        // 3. 记录日志
        logLlmCall(messages, response, context);

        return response;

    } catch (Exception e) {
        log.error("LLM 调用失败: sessionId={}, error={}",
            context.getSessionId(), e.getMessage(), e);
        throw new LlmException("LLM 调用失败", e);
    }
}

private List<ToolSpecification> filterTools(AgentContext context) {
    String currentSkill = context.getCurrentSkill();

    if (currentSkill == null) {
        // 无 SKILL，返回所有工具
        return context.getAvailableTools();
    }

    // 有 SKILL，过滤工具
    SkillDetailResponse skill = agentSkillService.getSkillDetail(currentSkill);
    List<String> skillTools = skill.getTools();

    // 控制流工具始终可用
    List<String> alwaysAvailable = Arrays.asList(
        "upgrade_to_l2", "to_human", "out_of_scope", "i_set_skill_tool"
    );

    return context.getAvailableTools().stream()
        .filter(spec ->
            alwaysAvailable.contains(spec.name()) ||
            skillTools.contains(spec.name())
        )
        .collect(Collectors.toList());
}
```

### 2.6 处理 LLM 响应

```java
private LoopResult handleLlmResponse(
    AiMessage aiMessage,
    AgentContext context
) {
    // 1. 检查是否有工具调用
    if (!aiMessage.hasToolExecutionRequests()) {
        // 无工具调用，说明是 final answer
        return LoopResult.finalAnswer(aiMessage.text());
    }

    // 2. 检查是否有控制流工具
    List<ToolExecutionRequest> toolRequests =
        aiMessage.toolExecutionRequests();

    for (ToolExecutionRequest request : toolRequests) {
        if (toolRegistry.isControlFlowTool(request.name())) {
            // 控制流工具，需要特殊处理
            return handleControlFlowTool(request, context);
        }
    }

    // 3. 普通工具调用，继续循环
    return LoopResult.continueLoop();
}

private LoopResult handleControlFlowTool(
    ToolExecutionRequest request,
    AgentContext context
) {
    String toolName = request.name();

    switch (toolName) {
        case "upgrade_to_l2":
            // 升级到 L2
            sessionStateManager.setLevel(
                context.getSessionId(),
                AgentLevel.L2
            );
            return LoopResult.upgrade(
                request.argument("reason"),
                request.argument("summary")
            );

        case "to_human":
            // 转人工
            return LoopResult.toHuman(
                request.argument("reason")
            );

        case "out_of_scope":
            // 超出范围
            return LoopResult.outOfScope(
                request.argument("reason")
            );

        default:
            // 不应该到这里
            log.warn("未知的控制流工具: {}", toolName);
            return LoopResult.continueLoop();
    }
}
```

### 2.7 执行工具调用

```java
private List<ToolExecutionResultMessage> executeTools(
    List<ToolExecutionRequest> toolRequests,
    AgentContext context
) {
    List<ToolExecutionResultMessage> results = new ArrayList<>();

    for (ToolExecutionRequest request : toolRequests) {
        try {
            // 1. 执行工具
            String result = toolRegistry.executeTool(request);

            // 2. 构建结果消息
            ToolExecutionResultMessage resultMessage =
                ToolExecutionResultMessage.from(request, result);
            results.add(resultMessage);

            // 3. 记录工具执行日志
            logToolExecution(request, result, context);

            // 4. 发布工具执行事件（异步持久化）
            publishToolExecutionEvent(request, result, context);

        } catch (Exception e) {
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
        }
    }

    return results;
}
```

### 2.8 检查 SKILL 清除信号

```java
private void checkAndClearSkill(
    AiMessage aiMessage,
    AgentContext context
) {
    String content = aiMessage.text();

    // 检查是否包含清除标记
    if (content != null && content.contains("###SKILL_COMPLETE###")) {
        String currentSkill = context.getCurrentSkill();
        if (currentSkill != null) {
            log.info("检测到 SKILL 清除信号: sessionId={}, skill={}",
                context.getSessionId(), currentSkill);

            // 清除 SKILL
            sessionStateManager.clearCurrentSkill(context.getSessionId());
            context.setCurrentSkill(null);
        }
    }
}
```

### 2.9 强制输出答案

```java
private List<ChatMessage> forceAnswerInSystemPrompt(
    List<ChatMessage> messages
) {
    // 找到 System Message
    SystemMessage originalSystem = (SystemMessage) messages.get(0);

    // 添加强制输出指令
    String forcedPrompt = originalSystem.text() +
        "\n\n## 重要提示\n\n" +
        "这是你的最后一次机会回答用户问题。" +
        "你必须在本次响应中给出明确的答案，不能再调用工具。" +
        "如果信息不足，请基于现有信息给出最佳建议。";

    // 替换 System Message
    List<ChatMessage> newMessages = new ArrayList<>(messages);
    newMessages.set(0, SystemMessage.from(forcedPrompt));

    return newMessages;
}
```

## 3. 关键数据结构

### 3.1 AgentContext

```java
@Data
public class AgentContext {
    // 会话信息
    private String sessionId;
    private AgentLevel level;
    private String currentSkill;

    // 消息历史
    private List<ChatMessage> chatMemory;

    // 工具信息
    private List<ToolSpecification> availableTools;

    // 执行状态
    private AiMessage lastAiMessage;
    private List<ToolExecutionLog> toolExecutionLogs;

    // 时间戳
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
```

### 3.2 LoopResult

```java
@Data
public class LoopResult {
    // 是否应该退出循环
    private boolean shouldExit;

    // 退出类型
    private ExitType exitType;

    // 退出原因
    private String reason;

    // 最终答案
    private String answer;

    // 摘要信息
    private String summary;

    public enum ExitType {
        FINAL_ANSWER,   // 正常结束，给出答案
        UPGRADE,        // 升级到 L2
        TO_HUMAN,       // 转人工
        OUT_OF_SCOPE,   // 超出范围
        CONTINUE        // 继续循环
    }

    public static LoopResult finalAnswer(String answer) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.FINAL_ANSWER);
        result.setAnswer(answer);
        return result;
    }

    public static LoopResult upgrade(String reason, String summary) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.UPGRADE);
        result.setReason(reason);
        result.setSummary(summary);
        return result;
    }

    public static LoopResult toHuman(String reason) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.TO_HUMAN);
        result.setReason(reason);
        return result;
    }

    public static LoopResult outOfScope(String reason) {
        LoopResult result = new LoopResult();
        result.setShouldExit(true);
        result.setExitType(ExitType.OUT_OF_SCOPE);
        result.setReason(reason);
        return result;
    }

    public static LoopResult continueLoop() {
        LoopResult result = new LoopResult();
        result.setShouldExit(false);
        result.setExitType(ExitType.CONTINUE);
        return result;
    }
}
```

### 3.3 ToolExecutionLog

```java
@Data
public class ToolExecutionLog {
    private String toolName;
    private String arguments;
    private String result;
    private boolean success;
    private String errorMessage;
    private long executionTimeMs;
    private LocalDateTime timestamp;
}
```

## 4. 完整流程示例

### 4.1 场景：用户咨询退款

```
用户: "我想退款"

--- 循环 1 ---
LLM 输入:
  System: [L1 System Prompt]
  User: "我想退款"

LLM 输出:
  Tool Call: i_set_skill_tool(skillName="退款流程")

工具执行:
  - 调用知识库 API
  - 返回: "已加载退款流程 SKILL"
  - 更新 Redis: current_skill = "退款流程"

--- 循环 2 ---
LLM 输入:
  System: [L1 System Prompt + 退款流程 SKILL 内容]
  User: "我想退款"
  Tool Result: "已加载退款流程 SKILL"

LLM 输出:
  Tool Call: queryUser(userId="从上下文获取")

工具执行:
  - 调用 Feign Client
  - 返回: {订单信息}

--- 循环 3 ---
LLM 输入:
  System: [L1 System Prompt + 退款流程 SKILL 内容]
  User: "我想退款"
  Tool Result 1: "已加载退款流程 SKILL"
  Tool Result 2: {订单信息}

LLM 输出:
  Content: "您好，我看到您有一笔订单可以退款。请问您要退款的原因是什么？"
  (无 tool_calls)

结束循环，返回答案
```

### 4.2 场景：L1 升级到 L2

```
用户: "我的账户被冻结了，涉及多个系统，需要详细排查"

--- 循环 1 (L1) ---
LLM 输入:
  System: [L1 System Prompt]
  User: "我的账户被冻结了，涉及多个系统，需要详细排查"

LLM 输出:
  Tool Call: upgrade_to_l2(
    reason="问题涉及多系统排查，超出L1能力",
    summary="用户账户被冻结，需要跨系统排查"
  )

控制流处理:
  - 识别为控制流工具
  - 更新 Redis: level = "L2"
  - 返回 LoopResult.upgrade()

结束循环，返回升级响应

--- 下一次用户消息 (L2) ---
用户: "请帮我查一下"

LLM 输入:
  System: [L2 System Prompt]
  User: "请帮我查一下"
  (继续以 L2 能力处理)
```

### 4.3 场景：达到最大循环次数

```
用户: "复杂问题，需要多次工具调用"

--- 循环 1-4 ---
(多次工具调用)

--- 循环 5 (最后一次) ---
LLM 输入:
  System: [L1 System Prompt + 强制输出指令]
  User: "复杂问题，需要多次工具调用"
  (之前的工具结果)

LLM 输出:
  Content: "基于目前的信息，我的建议是..."
  (强制输出答案，不再调用工具)

结束循环，返回答案
```

## 5. 性能优化

### 5.1 减少 LLM 调用次数

- 在 System Prompt 中明确指导 LLM 一次调用多个工具
- 避免不必要的工具调用（如重复查询）

### 5.2 并行工具调用

```java
private List<ToolExecutionResultMessage> executeToolsInParallel(
    List<ToolExecutionRequest> toolRequests,
    AgentContext context
) {
    // 使用 CompletableFuture 并行执行
    List<CompletableFuture<ToolExecutionResultMessage>> futures =
        toolRequests.stream()
            .map(request -> CompletableFuture.supplyAsync(
                () -> executeToolSync(request, context),
                toolExecutor
            ))
            .collect(Collectors.toList());

    // 等待所有工具执行完成
    return futures.stream()
        .map(CompletableFuture::join)
        .collect(Collectors.toList());
}
```

### 5.3 缓存优化

- System Prompt 缓存（PromptLoader）
- SKILL 内容缓存（AgentSkillService）
- ToolSpecification 缓存（ToolRegistry）

## 6. 测试策略

### 6.1 单元测试

```java
@Test
public void testReActLoop_normalFlow() {
    // 模拟正常对话流程
    // 验证循环次数、工具调用、最终答案
}

@Test
public void testReActLoop_upgrade() {
    // 模拟 L1 升级到 L2
    // 验证状态变更、循环终止
}

@Test
public void testReActLoop_maxLoops() {
    // 模拟达到最大循环次数
    // 验证强制输出答案
}

@Test
public void testReActLoop_skillLoading() {
    // 模拟 SKILL 加载
    // 验证 System Prompt 注入、工具过滤
}
```

### 6.2 集成测试

```java
@Test
public void testEndToEnd_refundFlow() {
    // 完整的退款流程测试
    // 验证 SKILL 加载、工具调用、最终答案
}
```

## 7. 监控指标

- 平均循环次数
- 工具调用次数分布
- 达到最大循环次数的比例
- SKILL 加载成功率
- 控制流工具调用比例（升级、转人工、超出范围）
