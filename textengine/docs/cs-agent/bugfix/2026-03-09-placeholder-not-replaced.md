# Bug修复：System Prompt 占位符未替换导致工具参数错误

## 问题描述

**现象**：数据库表 `cs_agent_tool_call` 中，`req_args` 参数记录为 `{"arg0": "{user_id}"}`，而不是实际的 uid 值。

**影响**：
- LLM 调用工具时传递的是占位符字符串 `{user_id}`，而不是实际的用户ID
- 导致工具执行时无法获取正确的用户信息
- 业务逻辑无法正常执行

## 根因分析

### 数据流追踪

```
l1_system.md (占位符定义)
  ↓
PromptLoader.loadPrompt() (加载原始文本，未替换)
  ↓
PromptBuilder.buildSystemPrompt() (拼接 Prompt，未替换)
  ↓
LLM 调用 (看到占位符 {user_id})
  ↓
LLM 输出工具调用 (参数为 "{user_id}")
  ↓
ToolExecutor.buildSuccessToolCall() (记录原始参数)
  ↓
数据库 cs_agent_tool_call.req_args = '{"arg0": "{user_id}"}'
```

### 根本原因

**占位符未被替换**：System Prompt 中的占位符 `{user_id}` 和 `{session_id}` 从未被替换成实际值。

#### 问题点 1：PromptBuilder 缺少占位符替换逻辑

**文件**：`textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/agent/prompt/PromptBuilder.java`

**当前代码**（第 55-69 行）：
```java
public String buildSystemPrompt(AgentContext context) {
    StringBuilder prompt = new StringBuilder();

    // 1. 加载基础 System Prompt（已包含所有内容）
    String basePrompt = promptLoader.getSystemPrompt(context.getLevel());
    prompt.append(basePrompt);  // ❌ 直接使用原始 Prompt，未替换占位符

    // 2. 注入 Skills Metadata（根据当前能力级别）
    appendSkillsMetadata(prompt, context);

    // 3. 如果有当前 SKILL，注入 SKILL 内容
    appendCurrentSkill(prompt, context);

    return prompt.toString();
}
```

**问题**：直接使用原始 Prompt，没有替换 `{user_id}` 和 `{session_id}` 占位符。

#### 问题点 2：AgentContext 缺少 userId 字段

**文件**：`textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/agent/context/AgentContext.java`

**当前字段**：
```java
@Data
public class AgentContext {
    private String sessionId;      // ✅ 有 sessionId
    private String messageId;
    private AgentLevel level;
    private String currentSkill;
    // ❌ 缺少 userId 字段
}
```

**问题**：`AgentContext` 中没有存储 `userId`，无法在构建 Prompt 时使用。

**数据来源**：
- `Context`（textengine-common）的 `extendData` 中存储了 userId
- Key 为 `ExtendDataParams.UID`

## 修复方案

### 方案 1：在 PromptBuilder 中替换占位符（推荐）

#### 步骤 1：在 AgentContext 中添加 userId 字段

**文件**：`textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/agent/context/AgentContext.java`

```java
@Data
public class AgentContext {
    /**
     * 会话 ID
     */
    private String sessionId;

    /**
     * 用户 ID
     */
    private String userId;  // ✅ 新增字段

    /**
     * 消息 ID
     */
    private String messageId;

    // ... 其他字段
}
```

#### 步骤 2：在初始化 AgentContext 时提取 userId

**文件**：`textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/service/CsAgentRobotExecutor.java`

**定位**：`initContext()` 方法

**修改前**：
```java
private AgentContext initContext(String messageId, String sessionId, AgentLevel level) {
    AgentContext context = new AgentContext();
    context.setSessionId(sessionId);
    context.setMessageId(messageId);
    context.setLevel(level);
    // ... 其他初始化
    return context;
}
```

**修改后**：
```java
private AgentContext initContext(
        String messageId,
        String sessionId,
        AgentLevel level,
        Context originalContext  // ✅ 新增参数
) {
    AgentContext context = new AgentContext();
    context.setSessionId(sessionId);
    context.setMessageId(messageId);
    context.setLevel(level);

    // ✅ 从 Context.extendData 中提取 userId
    String userId = originalContext.getExtendData(ExtendDataParams.UID, String.class);
    context.setUserId(userId);

    // ... 其他初始化
    return context;
}
```

**调用点修改**：
```java
// executeReActLoop() 方法签名修改
private LoopResult executeReActLoop(
        String messageId,
        String sessionId,
        String userMessage,
        AgentLevel level,
        Context originalContext  // ✅ 新增参数
) {
    // 初始化上下文
    AgentContext agentContext = initContext(messageId, sessionId, level, originalContext);
    // ...
}

// 调用点修改
LoopResult loopResult = executeReActLoop(
        context.getMessageId(),
        sessionId,
        userMessage,
        currentLevel,
        context  // ✅ 传递原始 Context
);
```

#### 步骤 3：在 PromptBuilder 中替换占位符

**文件**：`textengine-agent-cs/src/main/java/cn/caijiajia/textengine/agent/cs/agent/prompt/PromptBuilder.java`

**修改**：
```java
public String buildSystemPrompt(AgentContext context) {
    StringBuilder prompt = new StringBuilder();

    // 1. 加载基础 System Prompt
    String basePrompt = promptLoader.getSystemPrompt(context.getLevel());

    // ✅ 替换占位符
    basePrompt = replacePlaceholders(basePrompt, context);

    prompt.append(basePrompt);

    // 2. 注入 Skills Metadata
    appendSkillsMetadata(prompt, context);

    // 3. 注入当前 SKILL 内容
    appendCurrentSkill(prompt, context);

    return prompt.toString();
}

/**
 * 替换 Prompt 中的占位符
 *
 * @param prompt  原始 Prompt
 * @param context Agent 上下文
 * @return 替换后的 Prompt
 */
private String replacePlaceholders(String prompt, AgentContext context) {
    String result = prompt;

    // 替换 {user_id}
    if (context.getUserId() != null) {
        result = result.replace("{user_id}", context.getUserId());
    } else {
        log.warn("userId 为空，无法替换占位符 {user_id}");
        result = result.replace("{user_id}", "UNKNOWN");
    }

    // 替换 {session_id}
    if (context.getSessionId() != null) {
        result = result.replace("{session_id}", context.getSessionId());
    } else {
        log.warn("sessionId 为空，无法替换占位符 {session_id}");
        result = result.replace("{session_id}", "UNKNOWN");
    }

    return result;
}
```

### 方案 2：在工具执行时替换参数（不推荐）

**原因**：
- 这是在症状层面修复，不是根因修复
- LLM 仍然看到占位符，可能影响推理质量
- 需要在每个工具方法中都进行参数替换，维护成本高

## 验证方案

### 1. 单元测试

**文件**：`textengine-agent-cs/src/test/java/cn/caijiajia/textengine/agent/cs/agent/prompt/PromptBuilderTest.java`

```java
@Test
public void testPlaceholderReplacement() {
    // Given
    AgentContext context = new AgentContext();
    context.setUserId("12345");
    context.setSessionId("session-abc");
    context.setLevel(AgentLevel.L1);

    // When
    String systemPrompt = promptBuilder.buildSystemPrompt(context);

    // Then
    assertThat(systemPrompt).contains("用户ID**: 12345");
    assertThat(systemPrompt).contains("会话ID**: session-abc");
    assertThat(systemPrompt).doesNotContain("{user_id}");
    assertThat(systemPrompt).doesNotContain("{session_id}");
}
```

### 2. 集成测试

**验证点**：
1. 调用 CS Agent 接口，传入 userId
2. 查看 LLM 调用日志，确认 System Prompt 中占位符已被替换
3. 触发工具调用（如 `r_query_order_list`）
4. 查询数据库 `cs_agent_tool_call` 表，确认 `req_args` 中包含实际的 userId

**SQL 验证**：
```sql
SELECT
    tool_name,
    req_args,
    created_at
FROM cs_agent_tool_call
WHERE session_id = 'test-session-id'
ORDER BY created_at DESC
LIMIT 1;

-- 期望结果：
-- req_args = '{"arg0": "12345"}'  (实际的 userId)
-- 而不是：'{"arg0": "{user_id}"}'  (占位符)
```

### 3. 日志验证

**添加日志**（在 `PromptBuilder.replacePlaceholders()` 中）：
```java
log.info("替换占位符: userId={}, sessionId={}",
    context.getUserId(), context.getSessionId());
log.debug("替换前 Prompt 片段: {}",
    prompt.substring(prompt.indexOf("当前会话信息"),
                     Math.min(prompt.length(), prompt.indexOf("当前会话信息") + 200)));
log.debug("替换后 Prompt 片段: {}",
    result.substring(result.indexOf("当前会话信息"),
                     Math.min(result.length(), result.indexOf("当前会话信息") + 200)));
```

## 影响范围

### 修改文件

1. `AgentContext.java` - 新增 `userId` 字段
2. `CsAgentRobotExecutor.java` - 修改 `initContext()` 和 `executeReActLoop()` 方法签名
3. `PromptBuilder.java` - 新增 `replacePlaceholders()` 方法

### 影响功能

- **正面影响**：
  - 修复工具调用参数错误问题
  - LLM 能够看到实际的用户ID和会话ID，提升推理质量
  - 工具执行时能够获取正确的用户信息

- **风险**：
  - 方法签名变更可能影响测试代码
  - 需要确保所有调用 `executeReActLoop()` 的地方都传递 `Context` 参数

## 实施计划

### Phase 1：代码修改（1小时）
1. 修改 `AgentContext.java`
2. 修改 `CsAgentRobotExecutor.java`
3. 修改 `PromptBuilder.java`

### Phase 2：单元测试（30分钟）
1. 编写 `PromptBuilderTest.testPlaceholderReplacement()`
2. 运行所有相关测试，确保无回归

### Phase 3：集成测试（30分钟）
1. 本地启动服务
2. 调用 CS Agent 接口
3. 验证数据库记录
4. 验证日志输出

### Phase 4：代码审查和合并（30分钟）
1. 提交 PR
2. Code Review
3. 合并到主分支

## 总结

**根本原因**：System Prompt 中的占位符 `{user_id}` 和 `{session_id}` 从未被替换成实际值。

**修复方案**：
1. 在 `AgentContext` 中添加 `userId` 字段
2. 在初始化 `AgentContext` 时从 `Context.extendData` 中提取 userId
3. 在 `PromptBuilder.buildSystemPrompt()` 中替换占位符

**预期效果**：
- LLM 能够看到实际的用户ID和会话ID
- 工具调用时传递正确的参数
- 数据库 `cs_agent_tool_call.req_args` 记录实际的 userId
