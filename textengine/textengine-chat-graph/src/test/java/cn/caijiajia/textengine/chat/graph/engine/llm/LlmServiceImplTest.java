package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPromptConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPurposeConfig;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * LLM 服务实现测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class LlmServiceImplTest {

    /** LLM 服务实现 */
    private LlmServiceImpl llmService;

    /** HTTP 客户端模板 */
    private HttpClientTemplate httpClientTemplate;

    /** 配置中心 */
    private FlowConfigs flowConfigs;

    /** 测试用 LLM 基础地址 */
    private static final String TEST_BASE_URL = "https://api.example.com";

    /** 测试用 LLM API Key */
    private static final String TEST_API_KEY = "sk-test-key-123";

    /** 测试用 LLM 模型 */
    private static final String TEST_MODEL = "tenant-model";

    /** 测试用 LLM 温度 */
    private static final double TEST_TEMPERATURE = 0.2;

    /** 测试用 LLM 历史消息截取条数 */
    private static final int TEST_HISTORY_SIZE = 4;

    /**
     * 初始化测试依赖，构造含显式 model/temperature/historySize 的 LlmConfig。
     */
    @Before
    public void setUp() {
        llmService = new LlmServiceImpl();
        httpClientTemplate = mock(HttpClientTemplate.class);
        flowConfigs = new FlowConfigs();
        ReflectionTestUtils.setField(flowConfigs, "llmConfig", LlmConfig.builder()
                .baseUrl(TEST_BASE_URL)
                .apiKey(TEST_API_KEY)
                .model(TEST_MODEL)
                .temperature(TEST_TEMPERATURE)
                .historySize(TEST_HISTORY_SIZE)
                .build());
        ReflectionTestUtils.setField(flowConfigs, "llmPromptConfig", buildPromptConfig());

        ReflectionTestUtils.setField(llmService, "httpClientTemplate", httpClientTemplate);
        ReflectionTestUtils.setField(llmService, "flowConfigs", flowConfigs);
    }

    // ==================== 意图分类 PRD 协议 ====================

    /**
     * 验证意图分类成功时按 PRD 协议解析 matchedTo 和 reply 字段。
     */
    @Test
    public void testClassifyIntent_success() {
        String llmResponse = buildChatCompletionResponse(
                "{\"matchedTo\": \"confirmNode\", \"reply\": \"好的，请继续\"}");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertTrue(response.isSuccess());
        assertEquals("confirmNode", response.getMatchedTo());
        assertEquals("好的，请继续", response.getReply());
    }

    /**
     * 验证意图分类请求使用租户级 system prompt，并启用 Qwen json_object response_format。
     */
    @Test
    public void testClassifyIntent_shouldUseTenantSystemPromptAndJsonObjectResponseFormat() {
        String llmResponse = buildChatCompletionResponse(
                "{\"matchedTo\": \"confirmNode\", \"reply\": \"好的，请继续\"}");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("intent-task-with-input")
                .messages(buildConversationMessages())
                .build();

        llmService.classifyIntent(request);

        JSONObject requestJson = captureRequestJson();
        JSONArray messages = requestJson.getJSONArray(Constants.LLM_REQUEST_KEY_MESSAGES);
        assertEquals(4, messages.size());
        assertRoleContent(messages.getJSONObject(0), Constants.LLM_ROLE_SYSTEM, "tenant-a intent system");
        assertRoleContent(messages.getJSONObject(1), Constants.LLM_ROLE_USER, "history-user-1");
        assertRoleContent(messages.getJSONObject(2), Constants.LLM_ROLE_ASSISTANT, "history-assistant-1");
        assertRoleContent(messages.getJSONObject(3), Constants.LLM_ROLE_USER, "intent-task-with-input");
        assertJsonObjectResponseFormat(requestJson);
    }

    /**
     * 验证意图分类未命中时 matchedTo 为 null（key 存在但值为 null，协议合法）。
     */
    @Test
    public void testClassifyIntent_noMatch() {
        String llmResponse = buildChatCompletionResponse("{\"matchedTo\": null, \"reply\": \"无法识别\"}");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertTrue(response.isSuccess());
        assertNull(response.getMatchedTo());
        assertEquals("无法识别", response.getReply());
    }

    /**
     * 验证意图分类非法 JSON 协议重试一次后成功。
     */
    @Test
    public void testClassifyIntent_invalidJsonShouldRetryOnce() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("this is not json"))
                .thenReturn(buildChatCompletionResponse(
                        "{\"matchedTo\": \"confirmNode\", \"reply\": \"已识别\"}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertTrue(response.isSuccess());
        assertEquals("confirmNode", response.getMatchedTo());
        assertEquals("已识别", response.getReply());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类两次非法 JSON 协议后返回 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_invalidJsonTwiceShouldReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("not-json"))
                .thenReturn(buildChatCompletionResponse("also-not-json"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类 content 为 null 字面量时 JSON 解析结果为 null，触发重试最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_nullLiteralContentShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("null"))
                .thenReturn(buildChatCompletionResponse("null"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类空 JSON 对象（缺 matchedTo/reply）视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_emptyObjectShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{}"))
                .thenReturn(buildChatCompletionResponse("{}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类缺少 matchedTo 字段视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_missingMatchedToShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"reply\": \"话术\"}"))
                .thenReturn(buildChatCompletionResponse("{\"reply\": \"话术\"}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类缺少 reply 字段视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_missingReplyShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": \"node\"}"))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": \"node\"}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类 matchedTo 值类型为数字（非 String）时视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_matchedToNotStringShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": 123, \"reply\": \"话术\"}"))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": 123, \"reply\": \"话术\"}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证意图分类 reply 值类型为数字（非 String）时视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testClassifyIntent_replyNotStringShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": \"node\", \"reply\": 456}"))
                .thenReturn(buildChatCompletionResponse("{\"matchedTo\": \"node\", \"reply\": 456}"));

        LlmResponse response = llmService.classifyIntent(LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    // ==================== 参数提取 PRD 协议 ====================

    /**
     * 验证参数提取成功时按 PRD 协议解析外层 extracted（JSON object）和 reply 字段。
     */
    @Test
    public void testExtractParams_success() {
        String llmResponse = buildChatCompletionResponse(
                "{\"extracted\": {\"uid\": \"U001\", \"orderNo\": \"ORD123\"}, \"reply\": \"还需要手机号\"}");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build();

        LlmResponse response = llmService.extractParams(request);

        assertTrue(response.isSuccess());
        assertNotNull(response.getExtracted());
        assertEquals("U001", response.getExtracted().get("uid"));
        assertEquals("ORD123", response.getExtracted().get("orderNo"));
        assertEquals("还需要手机号", response.getReply());
    }

    /**
     * 验证参数提取请求使用租户级 system prompt，并启用 Qwen json_object response_format。
     */
    @Test
    public void testExtractParams_shouldUseTenantSystemPromptAndJsonObjectResponseFormat() {
        String llmResponse = buildChatCompletionResponse(
                "{\"extracted\": {\"uid\": \"U001\"}, \"reply\": \"已提取\"}");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("extract-task-with-input")
                .messages(buildConversationMessages())
                .build();

        llmService.extractParams(request);

        JSONObject requestJson = captureRequestJson();
        JSONArray messages = requestJson.getJSONArray(Constants.LLM_REQUEST_KEY_MESSAGES);
        assertEquals(4, messages.size());
        assertRoleContent(messages.getJSONObject(0), Constants.LLM_ROLE_SYSTEM, "tenant-a extract system");
        assertRoleContent(messages.getJSONObject(1), Constants.LLM_ROLE_USER, "history-user-1");
        assertRoleContent(messages.getJSONObject(2), Constants.LLM_ROLE_ASSISTANT, "history-assistant-1");
        assertRoleContent(messages.getJSONObject(3), Constants.LLM_ROLE_USER, "extract-task-with-input");
        assertJsonObjectResponseFormat(requestJson);
    }

    /**
     * 验证参数提取非法 JSON 协议重试一次后成功。
     */
    @Test
    public void testExtractParams_invalidJsonShouldRetryOnce() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("}"))
                .thenReturn(buildChatCompletionResponse(
                        "{\"extracted\": {\"uid\": \"U001\"}, \"reply\": \"已提取\"}"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertTrue(response.isSuccess());
        assertEquals("U001", response.getExtracted().get("uid"));
        assertEquals("已提取", response.getReply());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证参数提取两次非法 JSON 协议后返回 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_invalidJsonTwiceShouldReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("garbage"))
                .thenReturn(buildChatCompletionResponse("more-garbage"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    /**
     * 验证参数提取 content 为 null 字面量时 JSON 解析结果为 null，触发重试最终 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_nullLiteralContentShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("null"))
                .thenReturn(buildChatCompletionResponse("null"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证参数提取缺少 extracted 字段视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_missingExtractedShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"reply\": \"话术\"}"))
                .thenReturn(buildChatCompletionResponse("{\"reply\": \"话术\"}"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证参数提取 extracted 非 JSON object（如 string）视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_extractedNotObjectShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"extracted\": \"string\", \"reply\": \"话术\"}"))
                .thenReturn(buildChatCompletionResponse("{\"extracted\": \"string\", \"reply\": \"话术\"}"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证参数提取缺少 reply 字段视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_missingReplyShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse("{\"extracted\": {\"uid\": \"U001\"}}"))
                .thenReturn(buildChatCompletionResponse("{\"extracted\": {\"uid\": \"U001\"}}"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证参数提取 reply 值类型为数字（非 String）时视为协议非法并重试，最终 PARSE_ERROR。
     */
    @Test
    public void testExtractParams_replyNotStringShouldRetryAndReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(buildChatCompletionResponse(
                        "{\"extracted\": {\"uid\": \"U001\"}, \"reply\": 789}"))
                .thenReturn(buildChatCompletionResponse(
                        "{\"extracted\": {\"uid\": \"U001\"}, \"reply\": 789}"));

        LlmResponse response = llmService.extractParams(LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build());

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
        verify(httpClientTemplate, times(2)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    // ==================== 回复生成 ====================

    /**
     * 验证回复生成成功时直接返回模型内容。
     */
    @Test
    public void testGenerateReply_success() {
        String llmResponse = buildChatCompletionResponse("您好，请问有什么可以帮助您的？");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("请生成回复")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertTrue(response.isSuccess());
        assertEquals("您好，请问有什么可以帮助您的？", response.getReply());
    }

    /**
     * 验证回复生成请求使用租户级 system prompt，且不启用 json_object response_format。
     */
    @Test
    public void testGenerateReply_shouldUseTenantSystemPromptWithoutJsonObjectResponseFormat() {
        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("reply-task-with-input")
                .messages(buildConversationMessages())
                .build();

        llmService.generateReply(request);

        JSONObject requestJson = captureRequestJson();
        JSONArray messages = requestJson.getJSONArray(Constants.LLM_REQUEST_KEY_MESSAGES);
        assertEquals(4, messages.size());
        assertRoleContent(messages.getJSONObject(0), Constants.LLM_ROLE_SYSTEM, "tenant-a reply system");
        assertRoleContent(messages.getJSONObject(1), Constants.LLM_ROLE_USER, "history-user-1");
        assertRoleContent(messages.getJSONObject(2), Constants.LLM_ROLE_ASSISTANT, "history-assistant-1");
        assertRoleContent(messages.getJSONObject(3), Constants.LLM_ROLE_USER, "reply-task-with-input");
        assertFalse(requestJson.containsKey(Constants.LLM_REQUEST_KEY_RESPONSE_FORMAT));
    }

    /**
     * 验证 userTemplate 通过 JSONPath 从运行时变量根对象中解析变量。
     */
    @Test
    public void testGenerateReply_shouldRenderRuntimeVariablesByJsonPathInUserTemplate() {
        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);
        LlmPromptConfig promptConfig = buildPromptConfig();
        promptConfig.getPurposeConfigs().get("tenant_a").put(LlmPurpose.REPLY_GENERATION.getCode(),
                LlmPurposeConfig.builder()
                        .systemTemplate("tenant-a reply system")
                        .userTemplate("slot={{slot.city}}\nvendor={{vendorParam.uid}}\n"
                                + "svc={{svc.orderService.output.status}}\n"
                                + "item={{svc.orderService.output.items[0].name}}")
                        .build());
        ReflectionTestUtils.setField(flowConfigs, "llmPromptConfig", promptConfig);
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put(Constants.EXPR_VAR_SLOT, Collections.singletonMap("city", "杭州"));
        templateVariables.put(Constants.EXPR_VAR_VENDOR_PARAM, Collections.singletonMap("uid", "U001"));
        Map<String, Object> output = new HashMap<>();
        output.put("status", "PAID");
        output.put("items", Collections.singletonList(Collections.singletonMap("name", "会员")));
        templateVariables.put(Constants.EXPR_VAR_SVC, Collections.singletonMap("orderService",
                Collections.singletonMap("output", output)));

        llmService.generateReply(LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("fallback")
                .templateVariables(templateVariables)
                .build());

        JSONObject requestJson = captureRequestJson();
        JSONArray messages = requestJson.getJSONArray(Constants.LLM_REQUEST_KEY_MESSAGES);
        String userContent = messages.getJSONObject(messages.size() - 1)
                .getString(Constants.LLM_MESSAGE_KEY_CONTENT);
        assertTrue(userContent.contains("slot=杭州"));
        assertTrue(userContent.contains("vendor=U001"));
        assertTrue(userContent.contains("svc=PAID"));
        assertTrue(userContent.contains("item=会员"));
        assertFalse(userContent.contains("{{slot.city}}"));
    }

    // ==================== 配置化 model / temperature ====================

    /**
     * 验证请求体中的 model 来自 LlmConfig 而非 LlmRequest。
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCallLlm_shouldUseModelAndTemperatureFromConfigs() {
        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        llmService.generateReply(request);

        ArgumentCaptor<String> requestBodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(httpClientTemplate).doPostJson(anyString(), requestBodyCaptor.capture(),
                ArgumentMatchers.anyMap(), any());
        JSONObject requestJson = JSONObject.parseObject(requestBodyCaptor.getValue());
        assertEquals(TEST_MODEL, requestJson.getString("model"));
        assertEquals(Double.valueOf(TEST_TEMPERATURE), Double.valueOf(requestJson.getDoubleValue("temperature")));
    }

    /**
     * 验证传入 3 条历史 messages，配置 historySize=2，请求 JSON 只含 system + 最后 2 条历史 + 最终任务消息。
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCallLlm_shouldTruncateMessagesByHistorySize() {
        // 覆盖 config 使用 historySize=2
        ReflectionTestUtils.setField(flowConfigs, "llmConfig", LlmConfig.builder()
                .baseUrl(TEST_BASE_URL)
                .apiKey(TEST_API_KEY)
                .model(TEST_MODEL)
                .temperature(TEST_TEMPERATURE)
                .historySize(2)
                .build());

        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        // 构造 3 条历史消息
        java.util.List<Map<String, String>> historyMessages = new java.util.ArrayList<>();
        historyMessages.add(buildUserMessage("msg-1"));
        historyMessages.add(buildUserMessage("msg-2"));
        historyMessages.add(buildUserMessage("msg-3"));

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("reply-user-prompt")
                .messages(historyMessages)
                .build();

        llmService.generateReply(request);

        ArgumentCaptor<String> requestBodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(httpClientTemplate).doPostJson(anyString(), requestBodyCaptor.capture(),
                ArgumentMatchers.anyMap(), any());
        JSONObject requestJson = JSONObject.parseObject(requestBodyCaptor.getValue());
        JSONArray messages = requestJson.getJSONArray("messages");
        assertNotNull(messages);
        // system prompt + 2 条历史（historySize=2，截取最后 2 条）+ 最终任务消息
        assertEquals(4, messages.size());
        JSONObject msg0 = messages.getJSONObject(0);
        assertEquals(Constants.LLM_ROLE_SYSTEM, msg0.getString("role"));
        assertEquals("tenant-a reply system", msg0.getString("content"));
        // 最后 2 条历史：msg-2、msg-3
        JSONObject msg1 = messages.getJSONObject(1);
        assertEquals("msg-2", msg1.getString("content"));
        JSONObject msg2 = messages.getJSONObject(2);
        assertEquals("msg-3", msg2.getString("content"));
        JSONObject userPromptMessage = messages.getJSONObject(3);
        assertEquals(Constants.LLM_ROLE_USER, userPromptMessage.getString("role"));
        assertEquals("reply-user-prompt", userPromptMessage.getString("content"));
    }

    // ==================== URL / 请求头 ====================

    /**
     * 验证调用 URL 包含正确的路径拼接。
     */
    @Test
    public void testCallLlm_urlConstruction() {
        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(eq(TEST_BASE_URL + "/chat/completions"),
                anyString(), anyMap(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertTrue(response.isSuccess());
    }

    /**
     * 验证请求头包含 Bearer 认证信息，且不泄露真实 API Key。
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCallLlm_authHeader() {
        String llmResponse = buildChatCompletionResponse("ok");
        when(httpClientTemplate.doPostJson(anyString(), anyString(),
                any(Map.class), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        llmService.generateReply(request);

        ArgumentCaptor<Map<String, String>> headersCaptor = ArgumentCaptor.forClass(Map.class);
        verify(httpClientTemplate).doPostJson(anyString(), anyString(), headersCaptor.capture(), any());
        Map<String, String> capturedHeaders = headersCaptor.getValue();
        assertNotNull(capturedHeaders);
        assertTrue(capturedHeaders.containsKey(Constants.HEADER_AUTHORIZATION));
        String authValue = capturedHeaders.get(Constants.HEADER_AUTHORIZATION);
        assertTrue(authValue.startsWith(Constants.AUTH_BEARER_PREFIX));
        assertEquals(Constants.AUTH_BEARER_PREFIX + TEST_API_KEY, authValue);
    }

    // ==================== 异常场景 ====================

    /**
     * 验证 HTTP 客户端 RuntimeException 返回 NETWORK_ERROR，errorMessage 不包含原始异常文本。
     */
    @Test
    public void testClassifyIntent_httpException() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenThrow(new RuntimeException("连接超时: https://api.example.com/chat/completions"));

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.INTENT_CLASSIFICATION)
                .tenantCode("tenant_a")
                .userPrompt("请分类意图")
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.NETWORK_ERROR, response.getErrorType());
        assertNotNull(response.getErrorMessage());
        // 错误消息不应包含原始异常文本或 URL
        assertFalse(response.getErrorMessage().contains("连接超时"));
        assertFalse(response.getErrorMessage().contains("https://"));
    }

    /**
     * 验证 Chat Completions 外层响应缺失 choices 字段时抛 JSONException → PARSE_ERROR。
     */
    @Test
    public void testCallLlm_invalidChatCompletionsResponseShouldReturnParseError() {
        // 返回一个残缺的、不是合法 OpenAI 响应的 JSON 字符串（choices 字段缺失）
        String invalidResponse = "{\"not_choices\": \"garbage\"}";
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(invalidResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    /**
     * 验证 Chat Completions 响应为非法 JSON 字符串时通过 JSONException 返回 PARSE_ERROR。
     */
    @Test
    public void testCallLlm_malformedJsonResponseShouldReturnParseError() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn("{not valid json");

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    /**
     * 验证空响应体时返回失败响应。
     */
    @Test
    public void testExtractParams_emptyResponse() {
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn("");

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.PARAM_EXTRACTION)
                .tenantCode("tenant_a")
                .userPrompt("请提取参数")
                .build();

        LlmResponse response = llmService.extractParams(request);

        assertFalse(response.isSuccess());
    }

    /**
     * 验证 baseUrl 为空时返回 UNKNOWN 错误（配置问题，非网络错误）。
     */
    @Test
    public void testCallLlm_baseUrlNotConfigured() {
        ReflectionTestUtils.setField(flowConfigs, "llmConfig", LlmConfig.builder().baseUrl("").apiKey("key").build());

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
    }

    /**
     * 验证 baseUrl 为非合法 URL（如 "not-a-url"）时不调用 httpClientTemplate，直接返回 UNKNOWN。
     */
    @Test
    public void testCallLlm_invalidBaseUrlShouldReturnUnknown() {
        ReflectionTestUtils.setField(flowConfigs, "llmConfig",
                LlmConfig.builder().baseUrl("not-a-url").apiKey("key").build());

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
        // 验证从未调用 httpClientTemplate
        verify(httpClientTemplate, times(0)).doPostJson(anyString(), anyString(), anyMap(), any());
    }

    /**
     * 验证 Chat Completions 响应 choices 为非 array（如 object）时抛 JSONException → PARSE_ERROR。
     */
    @Test
    public void testCallLlm_choicesNotArrayShouldReturnParseError() {
        String invalidResponse = "{\"choices\": {}}";
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(invalidResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    /**
     * 验证 Chat Completions 响应 message 为非 object（如 number）时抛 JSONException → PARSE_ERROR。
     */
    @Test
    public void testCallLlm_messageNotObjectShouldReturnParseError() {
        String invalidResponse = "{\"choices\": [{\"message\": 1}]}";
        when(httpClientTemplate.doPostJson(anyString(), anyString(), anyMap(), any()))
                .thenReturn(invalidResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(LlmPurpose.REPLY_GENERATION)
                .tenantCode("tenant_a")
                .userPrompt("test")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    // ==================== 安全：敏感默认值测试 ====================

    /**
     * 验证 LlmConfig 默认构造时 baseUrl 和 apiKey 均为空字符串。
     */
    @Test
    public void testLlmConfig_defaultSensitiveValuesAreEmpty() {
        LlmConfig defaultConfig = new LlmConfig();
        assertEquals("", defaultConfig.getBaseUrl());
        assertEquals("", defaultConfig.getApiKey());
    }

    /**
     * 验证 LlmConfig 默认构造时 model 和 temperature 使用 Constants 默认值。
     */
    @Test
    public void testLlmConfig_defaultModelAndTemperatureFromConstants() {
        LlmConfig defaultConfig = new LlmConfig();
        assertEquals(Constants.LLM_DEFAULT_MODEL, defaultConfig.getModel());
        assertEquals(Double.valueOf(Constants.LLM_DEFAULT_TEMPERATURE), defaultConfig.getTemperature());
        assertEquals(Integer.valueOf(Constants.LLM_DEFAULT_HISTORY_SIZE), defaultConfig.getHistorySize());
    }

    // ==================== 结构验证 ====================

    /**
     * 验证 Constants.DEFAULT_MAX_STAY_COUNT 值为 3。
     */
    @Test
    public void testConstants_defaultMaxStayCountShouldBe3() {
        assertEquals(3, Constants.DEFAULT_MAX_STAY_COUNT);
    }

    /**
     * 通过反射断言 LlmRequest 不存在 model、temperature、historySize 字段。
     */
    @Test
    public void testLlmRequest_shouldNotHaveModelTemperatureHistorySizeFields() {
        // 通过 getDeclaredField 断言字段不存在
        assertFieldNotExists(LlmRequest.class, "model");
        assertFieldNotExists(LlmRequest.class, "temperature");
        assertFieldNotExists(LlmRequest.class, "historySize");
    }

    /**
     * 通过反射断言 LlmPromptConfig 不再保留冗余 systemPrompts 字段。
     */
    @Test
    public void testLlmPromptConfig_shouldNotHaveSystemPromptsField() {
        assertFieldNotExists(LlmPromptConfig.class, "systemPrompts");
    }

    /**
     * 验证 LlmPurpose 编码与设计文档保持一致，配置 JSON key 使用设计值。
     */
    @Test
    public void testLlmPurposeCodeShouldUseDesignValues() {
        assertEquals("INTENT_CLASSIFY", LlmPurpose.INTENT_CLASSIFICATION.getCode());
        assertEquals("PARAM_EXTRACT", LlmPurpose.PARAM_EXTRACTION.getCode());
        assertEquals("REPLY_GENERATE", LlmPurpose.REPLY_GENERATION.getCode());
        assertEquals(LlmPurpose.INTENT_CLASSIFICATION, LlmPurpose.fromCode("INTENT_CLASSIFY"));
    }

    /**
     * 断言指定类不存在指定名称的字段。
     *
     * @param clazz     目标类
     * @param fieldName 字段名称
     */
    private void assertFieldNotExists(Class<?> clazz, String fieldName) {
        try {
            clazz.getDeclaredField(fieldName);
            fail(clazz.getSimpleName() + " should not have field '" + fieldName + "'");
        } catch (NoSuchFieldException e) {
            // expected — 字段不存在
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 构造测试用租户 system prompt 配置。
     *
     * @return LLM 提示词配置
     */
    private LlmPromptConfig buildPromptConfig() {
        LlmPromptConfig promptConfig = new LlmPromptConfig();
        Map<String, Map<String, LlmPurposeConfig>> purposeConfigs = new HashMap<>();
        Map<String, LlmPurposeConfig> tenantPrompts = new HashMap<>();
        tenantPrompts.put(LlmPurpose.INTENT_CLASSIFICATION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("tenant-a intent system").build());
        tenantPrompts.put(LlmPurpose.PARAM_EXTRACTION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("tenant-a extract system").build());
        tenantPrompts.put(LlmPurpose.REPLY_GENERATION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("tenant-a reply system").build());
        purposeConfigs.put("tenant_a", tenantPrompts);
        Map<String, LlmPurposeConfig> defaultPrompts = new HashMap<>();
        defaultPrompts.put(LlmPurpose.INTENT_CLASSIFICATION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("default intent system").build());
        defaultPrompts.put(LlmPurpose.PARAM_EXTRACTION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("default extract system").build());
        defaultPrompts.put(LlmPurpose.REPLY_GENERATION.getCode(), LlmPurposeConfig.builder()
                .systemTemplate("default reply system").build());
        purposeConfigs.put(Constants.LLM_PROMPT_DEFAULT_TENANT_CODE, defaultPrompts);
        promptConfig.setPurposeConfigs(purposeConfigs);
        return promptConfig;
    }

    /**
     * 捕获并解析最近一次发送给 LLM 的请求体。
     *
     * @return 请求体 JSON 对象
     */
    private JSONObject captureRequestJson() {
        ArgumentCaptor<String> requestBodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(httpClientTemplate).doPostJson(anyString(), requestBodyCaptor.capture(), ArgumentMatchers.anyMap(), any());
        return JSONObject.parseObject(requestBodyCaptor.getValue());
    }

    /**
     * 断言消息角色和内容符合预期。
     *
     * @param message         消息 JSON 对象
     * @param expectedRole    预期角色
     * @param expectedContent 预期内容
     */
    private void assertRoleContent(JSONObject message, String expectedRole, String expectedContent) {
        assertEquals(expectedRole, message.getString(Constants.LLM_MESSAGE_KEY_ROLE));
        assertEquals(expectedContent, message.getString(Constants.LLM_MESSAGE_KEY_CONTENT));
    }

    /**
     * 断言请求体启用了 Qwen json_object response_format。
     *
     * @param requestJson 请求体 JSON 对象
     */
    private void assertJsonObjectResponseFormat(JSONObject requestJson) {
        JSONObject responseFormat = requestJson.getJSONObject(Constants.LLM_REQUEST_KEY_RESPONSE_FORMAT);
        assertNotNull(responseFormat);
        assertEquals(Constants.LLM_RESPONSE_FORMAT_JSON_OBJECT, responseFormat.getString(Constants.LLM_REQUEST_KEY_TYPE));
    }

    /**
     * 构造一条 user 角色消息。
     *
     * @param content 消息内容
     * @return 消息 Map
     */
    private Map<String, String> buildUserMessage(String content) {
        Map<String, String> msg = new java.util.HashMap<>();
        msg.put("role", Constants.LLM_ROLE_USER);
        msg.put("content", content);
        return msg;
    }

    /**
     * 构造一条 assistant 角色消息。
     *
     * @param content 消息内容
     * @return 消息 Map
     */
    private Map<String, String> buildAssistantMessage(String content) {
        Map<String, String> msg = new java.util.HashMap<>();
        msg.put("role", Constants.LLM_ROLE_ASSISTANT);
        msg.put("content", content);
        return msg;
    }

    /**
     * 构造测试用多轮历史消息。
     *
     * @return 多轮历史消息列表
     */
    private java.util.List<Map<String, String>> buildConversationMessages() {
        java.util.List<Map<String, String>> messages = new java.util.ArrayList<>();
        messages.add(buildUserMessage("history-user-1"));
        messages.add(buildAssistantMessage("history-assistant-1"));
        return messages;
    }

    /**
     * 构造 Chat Completions 响应体。
     *
     * @param content 模型响应内容
     * @return 响应体 JSON 字符串
     */
    private String buildChatCompletionResponse(String content) {
        JSONObject message = new JSONObject();
        message.put("role", Constants.LLM_ROLE_ASSISTANT);
        message.put("content", content);

        JSONObject choice = new JSONObject();
        choice.put("message", message);
        choice.put("finish_reason", "stop");

        JSONArray choices = new JSONArray();
        choices.add(choice);

        JSONObject response = new JSONObject();
        response.put("choices", choices);
        return response.toJSONString();
    }
}
