# Qwen LLM Prompt Refactor Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Refactor LLM request assembly so tenant-scoped system prompts come from configuration and Qwen-compatible structured JSON is used for intent classification and parameter extraction, while reply generation keeps multi-turn chat messages.

**Architecture:** The LLM layer will treat `system` content as tenant + scene policy, and runtime business text as `user` content. `classifyIntent` and `extractParams` will send one user message plus an optional system message and enable JSON object mode; `generateReply` will keep the OpenAI chat history shape with alternating `user` and `assistant` messages.

**Tech Stack:** Java 17, Spring Boot, FastJSON 1.2.x, JUnit 4, Mockito, OpenAI-compatible Chat Completions, Qwen `response_format: {"type":"json_object"}`.

---

### Task 1: Add tenant prompt configuration

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/FlowConfigs.java`
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmPromptConfig.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java`

- [ ] **Step 1: Write the failing test**

```java
@Test
public void testFlowConfigs_shouldExposeTenantPromptConfig() {
    FlowConfigs flowConfigs = new FlowConfigs();
    assertNotNull(flowConfigs.getLlmPromptConfig());
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowConfigsTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: FAIL because `getLlmPromptConfig()` does not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
@AppConf
@Getter
public class FlowConfigs {

    @ConfElement(name = "textengine_chat_graph_cache_config")
    private ChatGraphCacheConfig chatGraphCacheConfig = new ChatGraphCacheConfig();

    @ConfElement(name = "textengine_chat_graph_llm_config")
    private LlmConfig llmConfig = new LlmConfig();

    @ConfElement(name = "textengine_chat_graph_llm_prompt_config")
    private LlmPromptConfig llmPromptConfig = new LlmPromptConfig();
}
```

```java
@Data
@NoArgsConstructor
public class LlmPromptConfig {

    private Map<String, Map<String, String>> systemPrompts = new HashMap<>();
}
```

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LlmConfig {

    @Builder.Default
    private Boolean jsonObjectResponseFormatEnabled = Boolean.TRUE;
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowConfigsTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/FlowConfigs.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmPromptConfig.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java
git commit -m "feat(llm): add tenant prompt config"
```

### Task 2: Extend LlmRequest for tenant-scoped user input

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] **Step 1: Write the failing test**

```java
@Test
public void testLlmRequest_shouldCarryTenantAndUserPrompt() {
    LlmRequest request = LlmRequest.builder()
            .tenantCode("tenant_a")
            .userPrompt("hello")
            .purpose(LlmPurpose.REPLY_GENERATION)
            .build();
    assertEquals("tenant_a", request.getTenantCode());
    assertEquals("hello", request.getUserPrompt());
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest#testLlmRequest_shouldCarryTenantAndUserPrompt -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: FAIL because `tenantCode` and `userPrompt` do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmRequest {

    private LlmPurpose purpose;

    private String tenantCode;

    private String userPrompt;

    private List<Map<String, String>> messages;
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest#testLlmRequest_shouldCarryTenantAndUserPrompt -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java
git commit -m "feat(llm): extend request with tenant prompt data"
```

### Task 3: Build tenant-scoped prompt lookup and Qwen JSON mode in LlmServiceImpl

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java:1-554`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] **Step 1: Write the failing test**

```java
@Test
public void testClassifyIntent_shouldUseTenantSystemPromptAndJsonObjectMode() {
    // arrange tenant prompt config and mock HTTP response
    // assert request messages start with system prompt from config
    // assert request body includes response_format.type=json_object
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: FAIL because `LlmServiceImpl` still reads `request.systemPrompt` and does not attach Qwen JSON mode.

- [ ] **Step 3: Write minimal implementation**

```java
private String resolveSystemPrompt(LlmRequest request) {
    if (flowConfigs == null || flowConfigs.getLlmPromptConfig() == null || request == null) {
        return null;
    }
    String tenantCode = request.getTenantCode();
    String purposeCode = request.getPurpose() == null ? null : request.getPurpose().getCode();
    Map<String, Map<String, String>> systemPrompts = flowConfigs.getLlmPromptConfig().getSystemPrompts();
    if (systemPrompts == null || purposeCode == null) {
        return null;
    }
    Map<String, String> tenantPrompts = systemPrompts.get(tenantCode);
    if (tenantPrompts == null) {
        tenantPrompts = systemPrompts.get("default");
    }
    return tenantPrompts == null ? null : tenantPrompts.get(purposeCode);
}
```

```java
private JSONArray buildMessages(LlmRequest request, LlmConfig llmConfig) {
    JSONArray messages = new JSONArray();
    String systemPrompt = resolveSystemPrompt(request);
    if (StringUtils.isNotBlank(systemPrompt)) {
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", Constants.LLM_ROLE_SYSTEM);
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);
    }
    if (request == null) {
        return messages;
    }
    if (LlmPurpose.REPLY_GENERATION.equals(request.getPurpose())) {
        appendConversationMessages(messages, request.getMessages());
        return messages;
    }
    appendSingleUserMessage(messages, request.getUserPrompt());
    return messages;
}
```

```java
private Map<String, Object> buildChatCompletionRequest(LlmRequest request, LlmConfig llmConfig) {
    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("model", getModel(llmConfig));
    requestBody.put("stream", Boolean.FALSE);
    requestBody.put("temperature", getTemperature(llmConfig));
    requestBody.put("messages", buildMessages(request, llmConfig));
    if (isJsonObjectResponseFormatEnabled(llmConfig, request)) {
        Map<String, Object> responseFormat = new HashMap<>();
        responseFormat.put("type", "json_object");
        requestBody.put("response_format", responseFormat);
    }
    return requestBody;
}
```

```java
private boolean isJsonObjectResponseFormatEnabled(LlmConfig llmConfig, LlmRequest request) {
    if (llmConfig == null || !Boolean.TRUE.equals(llmConfig.getJsonObjectResponseFormatEnabled())) {
        return false;
    }
    return request != null
            && (LlmPurpose.INTENT_CLASSIFICATION.equals(request.getPurpose())
            || LlmPurpose.PARAM_EXTRACTION.equals(request.getPurpose()));
}
```

```java
private void appendSingleUserMessage(JSONArray messages, String userPrompt) {
    if (StringUtils.isBlank(userPrompt)) {
        return;
    }
    JSONObject userMessage = new JSONObject();
    userMessage.put("role", Constants.LLM_ROLE_USER);
    userMessage.put("content", userPrompt);
    messages.add(userMessage);
}
```

```java
private void appendConversationMessages(JSONArray messages, List<Map<String, String>> sourceMessages) {
    if (sourceMessages == null || sourceMessages.isEmpty()) {
        return;
    }
    for (Map<String, String> message : sourceMessages) {
        if (message != null) {
            JSONObject chatMessage = new JSONObject();
            chatMessage.putAll(message);
            messages.add(chatMessage);
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java
git commit -m "feat(llm): route prompts by tenant and scene"
```

### Task 4: Refactor reply and extraction callers to pass tenant and user prompts correctly

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java`
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java`

- [ ] **Step 1: Write the failing test**

```java
@Test
public void testGenerateLlmReply_shouldSendTenantAndMultiTurnMessages() {
    // assert LlmRequest.tenantCode comes from context.getTenantCode()
    // assert request.messages preserves user/assistant alternation
}
```

```java
@Test
public void testExtractAndUpdate_shouldSendTenantAndSingleUserPrompt() {
    // assert LlmRequest.tenantCode comes from context.getTenantCode()
    // assert request.userPrompt contains collect prompt and replyMode summary
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ReplyNodeExecutorTest,ParamCollectHelperTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: FAIL because callers still populate `systemPrompt` and do not pass `tenantCode` / `userPrompt`.

- [ ] **Step 3: Write minimal implementation**

```java
LlmRequest request = LlmRequest.builder()
        .purpose(LlmPurpose.REPLY_GENERATION)
        .tenantCode(context.getTenantCode())
        .messages(messages)
        .build();
```

```java
LlmRequest request = LlmRequest.builder()
        .purpose(LlmPurpose.INTENT_CLASSIFICATION)
        .tenantCode(context.getTenantCode())
        .userPrompt(buildIntentUserPrompt(config, context))
        .build();
```

```java
LlmRequest request = LlmRequest.builder()
        .purpose(LlmPurpose.PARAM_EXTRACTION)
        .tenantCode(context.getTenantCode())
        .userPrompt(buildExtractUserPrompt(collectPrompt, replyMode, snapshot, variableContext, context))
        .build();
```

```java
private String buildIntentUserPrompt(ReplyNodeConfig config, FlowExecutionContext context) {
    String prompt = renderConfigPrompt(config, context);
    return prompt + "\n\n请根据当前用户输入和候选意图完成分类。";
}
```

```java
private String buildExtractUserPrompt(String collectPrompt, String replyMode, CollectedParamsSnapshot snapshot,
                                      VariableContext variableContext, FlowExecutionContext context) {
    return collectPrompt + "\n\n当前回复模式: " + replyMode + "\n当前已收集参数: "
            + JSON.toJSONString(snapshot) + "\n请抽取本轮用户明确表达的参数。";
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ReplyNodeExecutorTest,ParamCollectHelperTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java
git commit -m "feat(llm): pass tenant prompts from callers"
```

### Task 5: Verify end-to-end behavior and document the new request format

**Files:**
- Modify: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`
- Modify: `docs/superpowers/plans/2026-05-12-qwen-llm-prompt-plan.md` if the plan needs a small correction after test discovery

- [ ] **Step 1: Write the failing test**

```java
@Test
public void testQwenRequestShape_shouldMatchSceneRules() {
    // classifyIntent and extractParams must send system + one user message
    // generateReply must send system + conversation history
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: FAIL until all request-shape assertions are added.

- [ ] **Step 3: Write minimal implementation**

```java
// no new production code expected in this task; this task only tightens assertions
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest -pl textengine-chat-graph -Dcheckstyle.skip=true`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java docs/superpowers/plans/2026-05-12-qwen-llm-prompt-plan.md
git commit -m "test(llm): verify qwen request shapes"
```

### Self-Review

**Spec coverage:**
- Tenant-scoped system prompts are covered by Task 1 and Task 3.
- Qwen JSON mode for classification and extraction is covered by Task 3 and Task 5.
- Multi-turn reply generation is covered by Task 3 and Task 4.
- Caller refactors for reply and extraction are covered by Task 4.
- Test coverage for request shape and config lookup is covered by Tasks 1, 2, 3, 4, and 5.

**Placeholder scan:**
- No `TBD`, `TODO`, or vague validation steps remain in the plan body.
- Each implementation step contains concrete code or a concrete assertion target.

**Type consistency:**
- `tenantCode`, `userPrompt`, `purpose`, and `messages` are used consistently across `LlmRequest`, `LlmServiceImpl`, and the caller tasks.
- `jsonObjectResponseFormatEnabled` is used consistently as the switch for Qwen JSON mode.

Plan complete and saved to `docs/superpowers/plans/2026-05-12-qwen-llm-prompt-plan.md`. Two execution options:

1. Subagent-Driven (recommended) - I dispatch a fresh subagent per task, review between tasks, fast iteration
2. Inline Execution - Execute tasks in this session using executing-plans, batch execution with checkpoints

Which approach?
