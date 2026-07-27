# LLM Node PRD Alignment Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Align chat-graph LLM configuration, LLM protocol parsing, history messages, Reply/FILL_SLOT/CALL_API behavior, and USER_SAY routing with `docs/cs-flow/prd/需求_多轮对话引擎.md`.

**Architecture:** Keep the existing executor/engine structure and make focused corrections in the LLM adapter and node executors. LLM request construction becomes centralized in small helper methods so each node passes recent conversation history consistently, while `LlmServiceImpl` owns model, temperature, history size, URL, and API key from `Configs.llmConfig`. `CALL_API` collect parameters follow the PRD strictly: extracted values are written to `slot` and API results are stored as `svc.<service>.input` and `svc.<service>.output`.

**Tech Stack:** Java 17, Spring Boot, JUnit 4, Mockito, FastJSON 1.2.83, Aviator, SnakeYAML, `HttpClientTemplate`, `confplus-starter` Configs.

---

## Scope And Assumptions

- This plan assumes `CALL_API` `mode=COLLECT` follows the PRD and writes extracted values into `slot` variables. If product decides to preserve the earlier “snapshot only” behavior, Task 5 and Task 6 must be revised before implementation.
- This plan does not introduce a separate prompt-template YAML loader. It uses the existing node `prompt` / `collectPrompt` fields and passes `replyMode` through request messages, because the current codebase already stores node prompt templates there.
- This plan does not redesign `FlowExecutionEngine`; it keeps waiting/resume semantics where a waiting node is executed again after user input.
- No commit should be created unless the human explicitly asks for it. Commit steps are included because the execution skill template requires them, but implementers must pause before running them if commits are not approved.

## File Structure

- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java`: remove sensitive defaults and add `model`, `temperature`, `historySize`.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java`: remove caller-provided `model`, `temperature`, `historySize`.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java`: change default max stay count to `3`; keep LLM role/default constants centralized.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`: use `LlmConfig` for model/temperature/history, parse PRD response JSON, retry invalid LLM responses once.
- Create `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmMessageBuilder.java`: convert `ConversationHistory` + current input into OpenAI-style messages.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`: template-render replies/prompts, generate LLM replies with history, classify USER_SAY on resume, and handle stay-count overflow.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`: return both collected snapshot and LLM reply; build extraction requests with history and `replyMode`.
- Create `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectResult.java`: immutable holder for `CollectedParamsSnapshot`, LLM reply text, and LLM success flag.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutor.java`: use LLM follow-up/final replies and persist collected params.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java`: restore/persist collect snapshot, write COLLECT values to slot, retry API once, default to transfer-to-human, render exception reply, and store `{input, output}` under `svc`.
- Modify `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/router/EdgeRouter.java`: route USER_SAY by `NodeExecuteResult.edgeLabel == edge.target`, not edge label.
- Modify tests under `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/`: update existing tests and add focused tests for new helper classes.

---

### Task 1: Secure LLM Config And Request Contract

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] **Step 1: Update the failing config/request tests**

Replace the `setUp()` config builder in `LlmServiceImplTest` with explicit LLM runtime parameters and add assertions that request JSON uses config values instead of `LlmRequest` values.

```java
@Before
public void setUp() {
    llmService = new LlmServiceImpl();
    httpClientTemplate = mock(HttpClientTemplate.class);
    configs = new Configs();
    ReflectionTestUtils.setField(configs, "llmConfig", LlmConfig.builder()
            .baseUrl(TEST_BASE_URL)
            .apiKey(TEST_API_KEY)
            .model("tenant-model")
            .temperature(0.2D)
            .historySize(4)
            .build());

    ReflectionTestUtils.setField(llmService, "httpClientTemplate", httpClientTemplate);
    ReflectionTestUtils.setField(llmService, "configs", configs);
}

@Test
public void testCallLlm_shouldUseModelAndTemperatureFromConfigs() {
    String llmResponse = buildChatCompletionResponse("ok");
    when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
            .thenReturn(llmResponse);

    LlmRequest request = LlmRequest.builder()
            .purpose(LlmPurpose.REPLY_GENERATION)
            .systemPrompt("test")
            .build();

    LlmResponse response = llmService.generateReply(request);

    assertTrue(response.isSuccess());
}
```

After this task is implemented, inspect the captured request JSON with an `ArgumentCaptor<String>` and assert:

```java
assertEquals("tenant-model", requestJson.getString("model"));
assertEquals(Double.valueOf(0.2D), requestJson.getDouble("temperature"));
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest
```

Expected: FAIL because `LlmConfig` has no `model`, `temperature`, or `historySize`, and `LlmServiceImpl` still reads model/temperature from `LlmRequest`.

- [ ] **Step 3: Implement LlmConfig and LlmRequest contract**

Update `LlmConfig.java` to this shape, preserving existing package/imports/Javadoc style:

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LlmConfig {

    /** LLM 服务基础地址（含协议和端口，如 https://api.openai.com） */
    @Builder.Default
    private String baseUrl = "";

    /** LLM 服务 API Key（用于 Authorization: Bearer {apiKey}） */
    @Builder.Default
    private String apiKey = "";

    /** LLM 模型标识，由租户配置中心下发 */
    @Builder.Default
    private String model = Constants.LLM_DEFAULT_MODEL;

    /** LLM 温度参数，由租户配置中心下发 */
    @Builder.Default
    private Double temperature = Constants.LLM_DEFAULT_TEMPERATURE;

    /** LLM 历史消息截取条数，由租户配置中心下发 */
    @Builder.Default
    private Integer historySize = Constants.LLM_DEFAULT_HISTORY_SIZE;
}
```

Add the import:

```java
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
```

Update `LlmRequest.java` by removing these fields and their Javadocs:

```java
private String model;
private Double temperature;
private Integer historySize;
```

Update `Constants.java`:

```java
/** 多轮采集节点默认最大停留次数 */
public static final int DEFAULT_MAX_STAY_COUNT = 3;
```

- [ ] **Step 4: Run test to verify config/request compile behavior**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest
```

Expected: tests still fail until Task 2 because `LlmServiceImpl` still references removed `LlmRequest.getModel()` and `getTemperature()`.

- [ ] **Step 5: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/config/configbean/LlmConfig.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmRequest.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java
git commit -m "fix(chat-graph): 配置化LLM运行参数"
```

---

### Task 2: Align LlmServiceImpl With PRD Protocol

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] **Step 1: Update failing protocol tests**

Change intent classification test content from `matchedIntent` to PRD `matchedTo` and assert `reply` is parsed.

```java
@Test
public void testClassifyIntent_success() {
    String llmResponse = buildChatCompletionResponse("{\"matchedTo\": \"confirmNode\", \"reply\": \"好的，请继续\"}");
    when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
            .thenReturn(llmResponse);

    LlmRequest request = LlmRequest.builder()
            .purpose(LlmPurpose.INTENT_CLASSIFICATION)
            .systemPrompt("请分类意图")
            .messages(Collections.singletonList(Collections.singletonMap("role", Constants.LLM_ROLE_USER)))
            .build();

    LlmResponse response = llmService.classifyIntent(request);

    assertTrue(response.isSuccess());
    assertEquals("confirmNode", response.getMatchedTo());
    assertEquals("好的，请继续", response.getReply());
}
```

Change parameter extraction test to PRD outer JSON format.

```java
@Test
public void testExtractParams_success() {
    String llmResponse = buildChatCompletionResponse(
            "{\"extracted\": {\"uid\": \"U001\", \"orderNo\": \"ORD123\"}, \"reply\": \"还需要手机号\"}");
    when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
            .thenReturn(llmResponse);

    LlmRequest request = LlmRequest.builder()
            .purpose(LlmPurpose.PARAM_EXTRACTION)
            .systemPrompt("请提取参数")
            .build();

    LlmResponse response = llmService.extractParams(request);

    assertTrue(response.isSuccess());
    assertEquals("U001", response.getExtracted().get("uid"));
    assertEquals("还需要手机号", response.getReply());
}
```

Add invalid JSON retry test.

```java
@Test
public void testClassifyIntent_invalidJsonShouldRetryOnce() {
    when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
            .thenReturn("invalid")
            .thenReturn(buildChatCompletionResponse("{\"matchedTo\": \"confirmNode\", \"reply\": \"已识别\"}"));

    LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
            .purpose(LlmPurpose.INTENT_CLASSIFICATION)
            .systemPrompt("请分类意图")
            .build());

    assertTrue(response.isSuccess());
    assertEquals("confirmNode", response.getMatchedTo());
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest
```

Expected: FAIL because current parser reads `matchedIntent`, extracts the whole JSON object, and does not retry invalid protocol responses.

- [ ] **Step 3: Implement config-driven request body**

Change `buildChatCompletionRequest` signature and calls:

```java
private Map<String, Object> buildChatCompletionRequest(String prompt, LlmRequest request, LlmConfig llmConfig) {
    Map<String, Object> requestBody = new HashMap<>();
    requestBody.put("model", getModel(llmConfig));
    requestBody.put("stream", Boolean.FALSE);
    requestBody.put("temperature", getTemperature(llmConfig));
    requestBody.put("messages", buildMessages(prompt, request));
    return requestBody;
}
```

Update `callLlm` line:

```java
String requestBody = JSON.toJSONString(buildChatCompletionRequest(prompt, request, llmConfig));
```

Replace `getModel(LlmRequest request)` and `getTemperature(LlmRequest request)` with:

```java
private String getModel(LlmConfig llmConfig) {
    if (llmConfig == null || StringUtils.isBlank(llmConfig.getModel())) {
        return Constants.LLM_DEFAULT_MODEL;
    }
    return llmConfig.getModel();
}

private Double getTemperature(LlmConfig llmConfig) {
    if (llmConfig == null || llmConfig.getTemperature() == null) {
        return Constants.LLM_DEFAULT_TEMPERATURE;
    }
    return llmConfig.getTemperature();
}
```

- [ ] **Step 4: Implement PRD response parsing and retry**

Add helper methods in `LlmServiceImpl`:

```java
private LlmResponse callLlmWithProtocolRetry(LlmRequest request, LlmResponseParser parser) {
    LlmResponse first = callLlm(getSystemPrompt(request), request);
    if (!first.isSuccess()) {
        return first;
    }
    if (parser.parse(first)) {
        return first;
    }
    LlmResponse second = callLlm(getSystemPrompt(request), request);
    if (!second.isSuccess()) {
        return second;
    }
    if (parser.parse(second)) {
        return second;
    }
    return LlmResponse.builder()
            .success(false)
            .errorType(CallErrorType.PARSE_ERROR)
            .errorMessage("LLM response protocol is invalid")
            .build();
}

private interface LlmResponseParser {
    boolean parse(LlmResponse response);
}
```

Update public methods:

```java
@Override
public LlmResponse classifyIntent(LlmRequest request) {
    return callLlmWithProtocolRetry(request, this::parseIntentProtocol);
}

@Override
public LlmResponse extractParams(LlmRequest request) {
    return callLlmWithProtocolRetry(request, this::parseExtractProtocol);
}
```

Add protocol parsers:

```java
private boolean parseIntentProtocol(LlmResponse response) {
    try {
        JSONObject jsonObject = JSON.parseObject(response.getContent());
        response.setMatchedTo(jsonObject.getString("matchedTo"));
        response.setReply(jsonObject.getString("reply"));
        return true;
    } catch (JSONException jsonException) {
        LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] invalid intent protocol", jsonException);
        return false;
    }
}

private boolean parseExtractProtocol(LlmResponse response) {
    try {
        JSONObject jsonObject = JSON.parseObject(response.getContent());
        JSONObject extracted = jsonObject.getJSONObject("extracted");
        response.setExtracted(extracted == null ? new HashMap<>()
                : JSON.parseObject(extracted.toJSONString(), new TypeReference<Map<String, Object>>() {
                }));
        response.setReply(jsonObject.getString("reply"));
        return true;
    } catch (JSONException jsonException) {
        LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] invalid extract protocol", jsonException);
        return false;
    }
}
```

Remove old `parseMatchedIntent` and `parseExtractedParams` methods.

- [ ] **Step 5: Run LlmServiceImpl tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest
```

Expected: PASS.

- [ ] **Step 6: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java
git commit -m "fix(chat-graph): 对齐LLM响应协议"
```

---

### Task 3: Add Conversation History Message Builder

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmMessageBuilder.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmMessageBuilderTest.java`

- [ ] **Step 1: Write failing tests for history slicing and current input**

Create `LlmMessageBuilderTest.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationHistory;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * LLM 消息构造器测试。
 *
 * @author AI
 * @since 2026-05-11
 */
public class LlmMessageBuilderTest {

    @Test
    public void buildRecentMessagesShouldKeepLatestHistoryAndAppendUserInput() {
        ConversationHistory history = ConversationHistory.builder().build();
        history.addMessage(message(Constants.LLM_ROLE_USER, "一"));
        history.addMessage(message(Constants.LLM_ROLE_ASSISTANT, "二"));
        history.addMessage(message(Constants.LLM_ROLE_USER, "三"));
        FlowExecutionContext context = FlowExecutionContext.builder()
                .conversationHistory(history)
                .userInput("四")
                .build();

        List<Map<String, String>> messages = new LlmMessageBuilder().buildRecentMessages(context, 2);

        assertEquals(3, messages.size());
        assertEquals("二", messages.get(0).get("content"));
        assertEquals("三", messages.get(1).get("content"));
        assertEquals("四", messages.get(2).get("content"));
        assertEquals(Constants.LLM_ROLE_USER, messages.get(2).get("role"));
    }

    @Test
    public void buildRecentMessagesShouldSkipBlankContent() {
        ConversationHistory history = ConversationHistory.builder().build();
        history.addMessage(message(Constants.LLM_ROLE_USER, ""));
        FlowExecutionContext context = FlowExecutionContext.builder()
                .conversationHistory(history)
                .userInput(null)
                .build();

        List<Map<String, String>> messages = new LlmMessageBuilder().buildRecentMessages(context, 5);

        assertEquals(0, messages.size());
    }

    private ConversationMessage message(String role, String content) {
        return ConversationMessage.builder().role(role).content(content).build();
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmMessageBuilderTest
```

Expected: FAIL because `LlmMessageBuilder` does not exist.

- [ ] **Step 3: Implement LlmMessageBuilder**

Create `LlmMessageBuilder.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.trace.ConversationMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LLM 消息构造器，负责从流程上下文提取最近历史消息和当前用户输入。
 *
 * @author AI
 * @since 2026-05-11
 */
@Component
public class LlmMessageBuilder {

    /**
     * 构造最近 N 条历史消息，并追加当前用户输入。
     *
     * @param context     流程执行上下文
     * @param historySize 历史消息截取条数
     * @return OpenAI Chat Completions messages
     */
    public List<Map<String, String>> buildRecentMessages(FlowExecutionContext context, Integer historySize) {
        List<Map<String, String>> messages = new ArrayList<>();
        if (context != null && context.getConversationHistory() != null
                && context.getConversationHistory().getMessages() != null) {
            List<ConversationMessage> historyMessages = context.getConversationHistory().getMessages();
            int size = historySize == null ? Constants.LLM_DEFAULT_HISTORY_SIZE : historySize;
            int fromIndex = Math.max(0, historyMessages.size() - Math.max(size, 0));
            for (ConversationMessage message : historyMessages.subList(fromIndex, historyMessages.size())) {
                addMessage(messages, message == null ? null : message.getRole(),
                        message == null ? null : message.getContent());
            }
        }
        if (context != null) {
            addMessage(messages, Constants.LLM_ROLE_USER, context.getUserInput());
        }
        return messages;
    }

    /**
     * 增加单条消息。
     *
     * @param messages 消息列表
     * @param role     消息角色
     * @param content  消息内容
     */
    private void addMessage(List<Map<String, String>> messages, String role, String content) {
        if (StringUtils.isBlank(content)) {
            return;
        }
        Map<String, String> message = new HashMap<>();
        message.put("role", StringUtils.isBlank(role) ? Constants.LLM_ROLE_USER : role);
        message.put("content", content);
        messages.add(message);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmMessageBuilderTest
```

Expected: PASS.

- [ ] **Step 5: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmMessageBuilder.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmMessageBuilderTest.java
git commit -m "feat(chat-graph): 新增LLM历史消息构造器"
```

---

### Task 4: Reply Node USER_SAY And LLM Behavior

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`
- Test: create `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java`

- [ ] **Step 1: Write failing ReplyNodeExecutor tests**

Create `ReplyNodeExecutorTest.java` with the same injection style as existing executor tests:

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledEdge;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledFlowDefinition;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.context.NodeExecutionState;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import cn.caijiajia.textengine.chat.graph.engine.node.record.FlowNodeInstanceRecordService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ReplyNodeExecutor 单元测试。
 *
 * @author AI
 * @since 2026-05-11
 */
public class ReplyNodeExecutorTest {

    private FlowNodeInstanceRecordService nodeInstanceRecordService;
    private LlmService llmService;
    private TemplateRenderer templateRenderer;
    private LlmMessageBuilder llmMessageBuilder;

    @Before
    public void setUp() {
        nodeInstanceRecordService = mock(FlowNodeInstanceRecordService.class);
        llmService = mock(LlmService.class);
        templateRenderer = mock(TemplateRenderer.class);
        llmMessageBuilder = mock(LlmMessageBuilder.class);
        when(nodeInstanceRecordService.enterNode(eq("FI001"), any(CompiledNode.class))).thenReturn("NI001");
        when(templateRenderer.render(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(llmMessageBuilder.buildRecentMessages(any(), any())).thenReturn(Collections.emptyList());
    }

    @Test
    public void configReplyShouldRenderTemplate() {
        ReplyNodeExecutor executor = inject(new ReplyNodeExecutor());
        when(templateRenderer.render(eq("你好 {{slot.name}}"), any())).thenReturn("你好 张三");

        NodeExecuteResult result = executor.execute(context(false, 0), node(config(ReplyType.CONFIG, "你好 {{slot.name}}", null, 3)));

        assertEquals("你好 张三", result.getReplyText());
    }

    @Test
    public void firstUserSayReplyShouldWaitInputAfterReply() {
        ReplyNodeExecutor executor = inject(new ReplyNodeExecutor());

        NodeExecuteResult result = executor.execute(context(true, 0), node(config(ReplyType.CONFIG, "请选择", null, 3)));

        assertTrue(result.getWaitingInput());
        assertEquals("请选择", result.getReplyText());
    }

    @Test
    public void resumedUserSayReplyShouldClassifyIntentAndSetTarget() {
        when(llmService.classifyIntent(any())).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("targetNode").reply("已识别").build());
        ReplyNodeExecutor executor = inject(new ReplyNodeExecutor());

        NodeExecuteResult result = executor.execute(context(true, 1), node(config(ReplyType.CONFIG, "请选择", null, 3)));

        assertFalse(result.getWaitingInput());
        assertEquals("targetNode", result.getEdgeLabel());
        verify(llmService).classifyIntent(any());
    }

    @Test
    public void unmatchedUserSayShouldAskFollowUp() {
        when(llmService.classifyIntent(any())).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("").reply("请换个说法").build());
        ReplyNodeExecutor executor = inject(new ReplyNodeExecutor());

        NodeExecuteResult result = executor.execute(context(true, 1), node(config(ReplyType.CONFIG, "请选择", null, 3)));

        assertTrue(result.getWaitingInput());
        assertEquals("请换个说法", result.getReplyText());
    }

    @Test
    public void unmatchedUserSayShouldFinishWhenStayCountExceeded() {
        when(llmService.classifyIntent(any())).thenReturn(LlmResponse.builder()
                .success(true).matchedTo("").reply("先为您结束本次服务").build());
        ReplyNodeExecutor executor = inject(new ReplyNodeExecutor());

        NodeExecuteResult result = executor.execute(context(true, 3), node(config(ReplyType.CONFIG, "请选择", null, 3)));

        assertTrue(result.getFinished());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("先为您结束本次服务", result.getReplyText());
    }

    private ReplyNodeExecutor inject(ReplyNodeExecutor executor) {
        ReflectionTestUtils.setField(executor, "nodeInstanceRecordService", nodeInstanceRecordService);
        ReflectionTestUtils.setField(executor, "llmService", llmService);
        ReflectionTestUtils.setField(executor, "templateRenderer", templateRenderer);
        ReflectionTestUtils.setField(executor, "llmMessageBuilder", llmMessageBuilder);
        return executor;
    }

    private FlowExecutionContext context(boolean hasUserSay, int stayCount) {
        CompiledFlowDefinition definition = CompiledFlowDefinition.builder()
                .flowVersionId(100L)
                .outgoingEdgeIndex(hasUserSay ? Collections.singletonMap("reply1",
                        Collections.singletonList(CompiledEdge.builder()
                                .source("reply1").target("targetNode").type(FlowEdgeType.USER_SAY).build()))
                        : new HashMap<>())
                .build();
        FlowExecutionContext context = FlowExecutionContext.builder()
                .definition(definition)
                .instanceId("FI001")
                .sessionId("S001")
                .userInput("我要确认")
                .build();
        context.setCurrentNodeState(NodeExecutionState.builder().stayCount(stayCount).build());
        return context;
    }

    private CompiledNode node(ReplyNodeConfig config) {
        return CompiledNode.builder().id("reply1").type(FlowNodeType.REPLY).name("回复").config(config).build();
    }

    private ReplyNodeConfig config(ReplyType type, String reply, String prompt, Integer maxStayCount) {
        ReplyNodeConfig config = new ReplyNodeConfig();
        config.setType(type);
        config.setReply(reply);
        config.setPrompt(prompt);
        config.setMaxStayCount(maxStayCount);
        return config;
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ReplyNodeExecutorTest
```

Expected: FAIL because `ReplyNodeExecutor` lacks `TemplateRenderer`, `LlmMessageBuilder`, USER_SAY classification, waiting behavior, and stay-count handling.

- [ ] **Step 3: Implement reply template rendering and LLM generation with history**

Add fields to `ReplyNodeExecutor`:

```java
/** 模板渲染器 */
@Autowired
private TemplateRenderer templateRenderer;

/** LLM 消息构造器 */
@Autowired
private LlmMessageBuilder llmMessageBuilder;
```

Update config reply branch:

```java
String reply = config.getReply() == null ? "" : config.getReply();
return templateRenderer.render(reply, context.getVariableContext());
```

Update LLM reply generation to render prompt and use recent history:

```java
String prompt = config.getPrompt() == null ? "" : templateRenderer.render(config.getPrompt(), context.getVariableContext());
LlmRequest request = LlmRequest.builder()
        .purpose(LlmPurpose.REPLY_GENERATION)
        .systemPrompt(prompt)
        .messages(llmMessageBuilder.buildRecentMessages(context, null))
        .build();
```

- [ ] **Step 4: Implement USER_SAY handling in doExecute**

Use this structure in `doExecute`:

```java
ReplyNodeConfig config = node.getConfig() == null ? null : node.getConfigAs(ReplyNodeConfig.class);
if (config == null) {
    return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), "");
}
if (hasUserSayEdges(context, node.getId())) {
    return executeUserSayReply(context, node, config);
}
String replyText = buildReplyText(config, context);
return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), replyText);
```

Add helpers:

```java
private boolean hasUserSayEdges(FlowExecutionContext context, String nodeId) {
    return context.getDefinition() != null
            && context.getDefinition().getOutgoingEdges(nodeId).stream()
            .anyMatch(edge -> FlowEdgeType.USER_SAY.equals(edge.getType()));
}

private NodeExecuteResult executeUserSayReply(FlowExecutionContext context, CompiledNode node,
                                              ReplyNodeConfig config) {
    NodeExecutionState state = ensureNodeState(context);
    if (state.getStayCount() == null || state.getStayCount() == 0) {
        state.setStayCount(1);
        return NodeExecuteResult.waitingInput(node.getId(), node.getType(), buildReplyText(config, context));
    }
    LlmResponse response = classifyUserSay(context, config);
    if (response.isSuccess() && isMatchedTarget(context, node.getId(), response.getMatchedTo())) {
        return NodeExecuteResult.builder()
                .nodeId(node.getId())
                .nodeType(node.getType())
                .nodeStatus(FlowNodeStatus.COMPLETED)
                .edgeLabel(response.getMatchedTo())
                .finished(false)
                .waitingInput(false)
                .build();
    }
    int stayCount = state.getStayCount() + 1;
    state.setStayCount(stayCount);
    String replyText = response.getReply() == null ? buildReplyText(config, context) : response.getReply();
    if (paramStayExceeded(stayCount, config.getMaxStayCount())) {
        return NodeExecuteResult.finished(node.getId(), node.getType(), FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
    }
    return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
}
```

Use `Constants.DEFAULT_MAX_STAY_COUNT` for `paramStayExceeded`.

- [ ] **Step 5: Run ReplyNodeExecutor tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ReplyNodeExecutorTest
```

Expected: PASS.

- [ ] **Step 6: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutorTest.java
git commit -m "fix(chat-graph): 对齐回复节点LLM与意图路由"
```

---

### Task 5: ParamCollectHelper Returns LLM Reply And Writes COLLECT Slots

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectResult.java`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java`

- [ ] **Step 1: Write failing ParamCollectHelper tests**

Create `ParamCollectHelperTest.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBinding;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ParamBindingMode;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmMessageBuilder;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.template.TemplateRenderer;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * ParamCollectHelper 单元测试。
 *
 * @author AI
 * @since 2026-05-11
 */
public class ParamCollectHelperTest {

    private ParamCollectHelper helper;
    private LlmService llmService;

    @Before
    public void setUp() {
        helper = new ParamCollectHelper();
        llmService = mock(LlmService.class);
        ReflectionTestUtils.setField(helper, "llmService", llmService);
        ReflectionTestUtils.setField(helper, "variablePathResolver", mock(VariablePathResolver.class));
        ReflectionTestUtils.setField(helper, "templateRenderer", mock(TemplateRenderer.class));
        ReflectionTestUtils.setField(helper, "llmMessageBuilder", mock(LlmMessageBuilder.class));
    }

    @Test
    public void initFromCollectBindingsShouldUseParamNameAsSlotKey() {
        CollectedParamsSnapshot snapshot = helper.initFromCollectBindings(Collections.singletonList(collect("orderNo")));

        assertEquals("orderNo", snapshot.getParams().get(0).getSlotKey());
    }

    @Test
    public void extractAndUpdateShouldReturnLlmReplyAndWriteSlot() {
        Map<String, Object> extracted = new HashMap<>();
        extracted.put("orderNo", "ORD001");
        when(llmService.extractParams(any())).thenReturn(LlmResponse.builder()
                .success(true).extracted(extracted).reply("请继续").build());

        VariableContext variableContext = variableContext();
        CollectedParamsSnapshot snapshot = helper.initFromCollectBindings(Collections.singletonList(collect("orderNo")));

        ParamCollectResult result = helper.extractAndUpdate(snapshot, variableContext, "提取", true, null, "followUp");

        assertTrue(result.getSnapshot().isAllFilled());
        assertEquals("请继续", result.getReplyText());
        assertEquals("ORD001", variableContext.getSlotVariable("orderNo"));
    }

    private ParamBinding collect(String name) {
        ParamBinding binding = new ParamBinding();
        binding.setName(name);
        binding.setMode(ParamBindingMode.COLLECT);
        return binding;
    }

    private VariableContext variableContext() {
        ArrayDeque<ExecutionFrame> frames = new ArrayDeque<>();
        frames.add(ExecutionFrame.builder().build());
        return new VariableContext(frames);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ParamCollectHelperTest
```

Expected: FAIL because `ParamCollectResult` and the new `extractAndUpdate` signature do not exist, and collect slot key is currently null.

- [ ] **Step 3: Create ParamCollectResult**

Create `ParamCollectResult.java`:

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.engine.context.node.CollectedParamsSnapshot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数采集结果，包含更新后的快照和 LLM 返回话术。
 *
 * @author AI
 * @since 2026-05-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParamCollectResult {

    /** 更新后的参数快照 */
    private CollectedParamsSnapshot snapshot;

    /** LLM 返回的追问或收口话术 */
    private String replyText;

    /** LLM 调用是否成功 */
    private boolean llmSuccess;
}
```

- [ ] **Step 4: Update ParamCollectHelper**

Inject `LlmMessageBuilder`:

```java
/** LLM 消息构造器 */
@Autowired
private LlmMessageBuilder llmMessageBuilder;
```

Change collect slot key from null to name:

```java
.slotKey(b.getName())
```

Add overload:

```java
public ParamCollectResult extractAndUpdate(CollectedParamsSnapshot snapshot,
                                           VariableContext variableContext,
                                           String collectPrompt,
                                           boolean writeToSlot,
                                           FlowExecutionContext context,
                                           String replyMode) {
    if (snapshot == null || snapshot.getParams() == null || snapshot.isAllFilled()) {
        return ParamCollectResult.builder().snapshot(snapshot).llmSuccess(true).build();
    }
    LlmRequest request = LlmRequest.builder()
            .purpose(LlmPurpose.PARAM_EXTRACTION)
            .systemPrompt(buildCollectPrompt(collectPrompt, replyMode))
            .messages(llmMessageBuilder == null ? Collections.emptyList()
                    : llmMessageBuilder.buildRecentMessages(context, null))
            .build();
    LlmResponse response = llmService.extractParams(request);
    if (response == null || !response.isSuccess() || response.getExtracted() == null) {
        return ParamCollectResult.builder().snapshot(snapshot).llmSuccess(false).build();
    }
    CollectedParamsSnapshot updated = updateSnapshot(snapshot, variableContext, response.getExtracted(), writeToSlot);
    return ParamCollectResult.builder()
            .snapshot(updated)
            .replyText(response.getReply())
            .llmSuccess(true)
            .build();
}
```

Refactor the existing loop in old `extractAndUpdate` into private `updateSnapshot(...)` and keep the old method delegating for backward compatibility inside this module:

```java
public CollectedParamsSnapshot extractAndUpdate(CollectedParamsSnapshot snapshot,
                                                VariableContext variableContext,
                                                String collectPrompt,
                                                boolean writeToSlot) {
    return extractAndUpdate(snapshot, variableContext, collectPrompt, writeToSlot, null, "followUp").getSnapshot();
}
```

Add prompt helper:

```java
private String buildCollectPrompt(String collectPrompt, String replyMode) {
    String prompt = collectPrompt == null ? "" : collectPrompt;
    return prompt + "\nreplyMode=" + (replyMode == null ? "followUp" : replyMode);
}
```

- [ ] **Step 5: Run ParamCollectHelper tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ParamCollectHelperTest
```

Expected: PASS.

- [ ] **Step 6: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectResult.java textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelper.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ParamCollectHelperTest.java
git commit -m "fix(chat-graph): 参数采集返回LLM话术"
```

---

### Task 6: FillSlot Uses LLM Follow-Up And Final Reply

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutorTest.java`

- [ ] **Step 1: Update failing FillSlot tests for LLM reply source**

Update setup default LLM response:

```java
when(llmService.extractParams(any())).thenReturn(
        LlmResponse.builder().success(true).extracted(new HashMap<>()).reply("请提供姓名").durationMs(0L).build());
```

Add test:

```java
@Test
public void fillSlotShouldUseLlmReplyWhenNotAllFilled() {
    FillSlotNodeExecutor executor = inject(new FillSlotNodeExecutor());
    FillSlotNodeConfig config = buildConfig("请提取", 3, variableDecl("name", "姓名", "string"));
    CompiledNode node = CompiledNode.builder()
            .id("fill1").type(FlowNodeType.FILL_SLOT).name("采集").config(config).build();

    NodeExecuteResult result = executor.execute(context(), node);

    assertTrue(result.getWaitingInput());
    assertEquals("请提供姓名", result.getReplyText());
}
```

Update stay-count exceeded test assertion:

```java
assertEquals("请提供姓名", result.getReplyText());
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FillSlotNodeExecutorTest
```

Expected: FAIL because current executor uses `renderCollectPrompt()` instead of LLM `reply`.

- [ ] **Step 3: Implement LLM reply usage**

Replace extraction block with:

```java
ParamCollectResult collectResult = paramCollectHelper.extractAndUpdate(
        snapshot, context.getVariableContext(), config.getCollectPrompt(), true, context, "followUp");
snapshot = collectResult.getSnapshot();
```

For exceeded final reply, call LLM with final mode before returning:

```java
ParamCollectResult finalResult = paramCollectHelper.extractAndUpdate(
        snapshot, context.getVariableContext(), config.getCollectPrompt(), true, context, "final");
String replyText = firstNotBlank(finalResult.getReplyText(), collectResult.getReplyText(),
        paramCollectHelper.renderCollectPrompt(config.getCollectPrompt(), context.getVariableContext()));
return NodeExecuteResult.finished(node.getId(), node.getType(), FlowEndReason.STAY_COUNT_EXCEEDED, replyText);
```

For normal waiting:

```java
String replyText = firstNotBlank(collectResult.getReplyText(),
        paramCollectHelper.renderCollectPrompt(config.getCollectPrompt(), context.getVariableContext()));
return NodeExecuteResult.waitingInput(node.getId(), node.getType(), replyText);
```

Add private helper:

```java
private String firstNotBlank(String first, String second, String third) {
    if (first != null && !first.isEmpty()) {
        return first;
    }
    if (second != null && !second.isEmpty()) {
        return second;
    }
    return third == null ? "" : third;
}
```

- [ ] **Step 4: Run FillSlot tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FillSlotNodeExecutorTest
```

Expected: PASS.

- [ ] **Step 5: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/FillSlotNodeExecutorTest.java
git commit -m "fix(chat-graph): 槽位采集使用LLM话术"
```

---

### Task 7: CallApi Collect, Retry, Svc Shape, And Default Transfer

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutorTest.java`

- [ ] **Step 1: Update failing CallApi tests**

Add default transfer test:

```java
@Test
public void callApiShouldDefaultToTransferToHumanOnFailure() {
    when(apiServiceCaller.call(eq("badService"), any())).thenReturn(
            ApiCallResponse.builder().success(false)
                    .errorType(cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType.HTTP_ERROR)
                    .errorMessage("timeout").durationMs(0L).build());

    CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
    CallApiNodeConfig config = buildConfig("badService", null, "转人工 {{slot.name}}", null);
    CompiledNode node = CompiledNode.builder()
            .id("api1").type(FlowNodeType.CALL_API).name("查询").config(config).build();

    NodeExecuteResult result = executor.execute(context(), node);

    assertTrue(result.getFinished());
    assertEquals(FlowEndReason.ERROR_TRANSFER_TO_HUMAN, result.getFinishReason());
}
```

Add retry test:

```java
@Test
public void callApiShouldRetryOnceBeforeFailureHandling() {
    when(apiServiceCaller.call(eq("queryUser"), any()))
            .thenReturn(ApiCallResponse.builder().success(false).build())
            .thenReturn(ApiCallResponse.builder().success(true)
                    .responseBody(Collections.singletonMap("userId", "U001")).build());

    CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
    CallApiNodeConfig config = buildConfig("queryUser", null, null, null);
    CompiledNode node = CompiledNode.builder()
            .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

    NodeExecuteResult result = executor.execute(context(), node);

    assertFalse(result.getFinished());
    assertEquals(FlowNodeStatus.COMPLETED, result.getNodeStatus());
}
```

Add collect writes slot and waits with LLM reply test:

```java
@Test
public void callApiCollectShouldUseLlmReplyAndWriteCollectedSlot() {
    Map<String, Object> extracted = new HashMap<>();
    extracted.put("orderNo", "ORD001");
    when(llmService.extractParams(any())).thenReturn(
            LlmResponse.builder().success(true).extracted(extracted).reply("还需要手机号").build());

    List<ParamBinding> params = new ArrayList<>();
    ParamBinding collectParam = new ParamBinding();
    collectParam.setName("orderNo");
    collectParam.setMode(ParamBindingMode.COLLECT);
    params.add(collectParam);
    ParamBinding collectMissing = new ParamBinding();
    collectMissing.setName("mobile");
    collectMissing.setMode(ParamBindingMode.COLLECT);
    params.add(collectMissing);

    CallApiNodeExecutor executor = inject(new CallApiNodeExecutor());
    CallApiNodeConfig config = buildConfig("queryUser", null, null, params);
    config.setCollectPrompt("请提取参数");
    config.setMaxStayCount(3);
    CompiledNode node = CompiledNode.builder()
            .id("api1").type(FlowNodeType.CALL_API).name("查询用户").config(config).build();

    FlowExecutionContext ctx = context();
    NodeExecuteResult result = executor.execute(ctx, node);

    assertTrue(result.getWaitingInput());
    assertEquals("还需要手机号", result.getReplyText());
    assertEquals("ORD001", ctx.getVariableContext().getSlotVariable("orderNo"));
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CallApiNodeExecutorTest
```

Expected: FAIL because current default is `EXIT_FLOW`, no retry, no LLM reply usage, and COLLECT does not write slot.

- [ ] **Step 3: Restore and persist collect snapshot**

Add `restoreOrInitSnapshot` like FillSlot:

```java
private CollectedParamsSnapshot restoreOrInitSnapshot(FlowExecutionContext context, CallApiNodeConfig config) {
    NodeExecutionState state = context.getCurrentNodeState();
    if (state != null && state.getCollectedParams() != null && !state.getCollectedParams().isEmpty()) {
        CollectedParamsSnapshot restored = paramCollectHelper.restoreFromJson(state.getCollectedParams());
        if (restored != null) {
            return restored;
        }
    }
    return paramCollectHelper.initFromCollectBindings(config.getParams());
}
```

Use it instead of always calling `initFromCollectBindings`.

- [ ] **Step 4: Use LLM reply and write COLLECT to slot**

Replace collect extraction block with:

```java
ParamCollectResult collectResult = paramCollectHelper.extractAndUpdate(
        snapshot, context.getVariableContext(), config.getCollectPrompt(), true, context, "followUp");
snapshot = collectResult.getSnapshot();
```

Persist after increment:

```java
state.setCollectedParams(JSON.toJSONString(snapshot));
```

Use `collectResult.getReplyText()` for waiting and final reply, falling back to rendered prompt.

- [ ] **Step 5: Implement API retry and svc input/output shape**

Replace API call:

```java
ApiCallResponse response = callWithRetry(config.getService(), callParams);
```

Add helper:

```java
private ApiCallResponse callWithRetry(String serviceCode, Map<String, Object> callParams) {
    ApiCallResponse first = apiServiceCaller.call(serviceCode, callParams);
    if (first != null && first.isSuccess()) {
        return first;
    }
    return apiServiceCaller.call(serviceCode, callParams);
}
```

On success, store input/output:

```java
Map<String, Object> svcValue = new HashMap<>();
svcValue.put("input", callParams);
svcValue.put("output", response.getResponseBody());
context.getVariableContext().setSvcVariable(config.getService(), svcValue);
```

- [ ] **Step 6: Fix default error strategy and render exceptionReply**

Inject `TemplateRenderer`:

```java
/** 模板渲染器 */
@Autowired
private TemplateRenderer templateRenderer;
```

Change default strategy:

```java
if (strategy == null) {
    strategy = ExceptionHandlingStrategy.TRANSFER_TO_HUMAN;
}
String replyText = config.getExceptionReply() != null
        ? templateRenderer.render(config.getExceptionReply(), context.getVariableContext()) : "";
```

Pass `context` into `handleApiError` so templates can render.

- [ ] **Step 7: Run CallApi tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=CallApiNodeExecutorTest
```

Expected: PASS.

- [ ] **Step 8: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutor.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/CallApiNodeExecutorTest.java
git commit -m "fix(chat-graph): 对齐API节点采集和异常策略"
```

---

### Task 8: EdgeRouter USER_SAY Target Routing

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/router/EdgeRouter.java`
- Test: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/router/EdgeRouterTest.java`

- [ ] **Step 1: Write failing USER_SAY target test**

Add to `EdgeRouterTest`:

```java
@Test
public void nextShouldRouteUserSayByTargetNodeId() {
    FlowExecutionContext context = contextAt("reply", FlowNodeType.REPLY);
    CompiledEdge userSay = edge("reply", "matched", FlowEdgeType.USER_SAY, "确认还款");
    NodeExecuteResult result = NodeExecuteResult.builder()
            .nodeId("reply")
            .nodeType(FlowNodeType.REPLY)
            .edgeLabel("matched")
            .finished(false)
            .waitingInput(false)
            .build();

    router.next(definitionWithEdges(userSay), context, result);

    Assert.assertEquals("matched", context.getCurrentNodeCode());
}
```

- [ ] **Step 2: Run test to verify it fails**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EdgeRouterTest
```

Expected: FAIL because USER_SAY currently compares `edge.label` with `edgeLabel`.

- [ ] **Step 3: Implement target-based USER_SAY routing**

Change `selectUserSayEdge`:

```java
private CompiledEdge selectUserSayEdge(List<CompiledEdge> edges, String edgeLabel) {
    if (edgeLabel == null || edgeLabel.isEmpty()) {
        return null;
    }
    for (CompiledEdge edge : edges) {
        if (FlowEdgeType.USER_SAY.equals(edge.getType()) && edgeLabel.equals(edge.getTarget())) {
            return edge;
        }
    }
    return null;
}
```

Keep `matchLabel` for DIRECT only.

- [ ] **Step 4: Run EdgeRouter tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=EdgeRouterTest
```

Expected: PASS.

- [ ] **Step 5: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/router/EdgeRouter.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/router/EdgeRouterTest.java
git commit -m "fix(chat-graph): USER_SAY按目标节点路由"
```

---

### Task 9: Integration Verification And Regression Sweep

**Files:**
- Verify only; no source files should change unless failures reveal a defect in the tasks above.

- [ ] **Step 1: Run focused changed-test suite**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest,LlmMessageBuilderTest,ReplyNodeExecutorTest,ParamCollectHelperTest,FillSlotNodeExecutorTest,CallApiNodeExecutorTest,EdgeRouterTest
```

Expected: PASS, no failures, no errors.

- [ ] **Step 2: Run module full tests**

Run:

```bash
cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe
```

Expected: PASS. Existing Maven warnings about expression versions, Cobertura plugin, or invalid transitive POMs may appear and are not failures.

- [ ] **Step 3: Search for forbidden LlmRequest fields and old protocol key**

Run:

```bash
rg "getModel\(|getTemperature\(|getHistorySize\(|matchedIntent|sk-Oxk03s4MGbhr|llmgateway.apps01" textengine-chat-graph/src/main/java textengine-chat-graph/src/test/java
```

Expected: no matches.

- [ ] **Step 4: Check git diff before handoff**

Run:

```bash
git status --short && git diff --stat
```

Expected: only files from this plan are modified or created.

- [ ] **Step 5: Commit if approved**

```bash
git add textengine-chat-graph/src/main/java textengine-chat-graph/src/test/java
git commit -m "test(chat-graph): 验证LLM节点PRD对齐"
```

---

## Self-Review

- Spec coverage: LLM sensitive defaults, config-owned model/temperature/historySize, PRD `{matchedTo, reply}` and `{extracted, reply}` response formats, recent history messages, Reply USER_SAY classification, FillSlot/CallApi LLM follow-up/final replies, CallApi default transfer-to-human, retry-once, `svc.input/output`, and USER_SAY target routing are covered.
- Placeholder scan: This plan contains no unresolved placeholder markers or deferred implementation notes. Each task has concrete test code, implementation snippets, commands, and expected outcomes.
- Type consistency: All referenced classes exist or are created by earlier tasks: `LlmMessageBuilder` is created in Task 3 before use in Task 4 and Task 5; `ParamCollectResult` is created in Task 5 before use in Task 6 and Task 7; `LlmConfig.model/temperature/historySize` are added in Task 1 before `LlmServiceImpl` uses them in Task 2.
