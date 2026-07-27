package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmConfig;
import cn.caijiajia.textengine.chat.graph.config.configbean.LlmPurposeConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.JSONPath;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LLM 服务实现，通过租户配置的 url + api_key 发起 OpenAI Chat Completions 协议调用。
 * <p>
 * model、temperature 等运行参数从 {@link LlmConfig} 读取，不再由调用方通过 {@link LlmRequest} 传入，
 * 保证配置级一致性和安全性。
 * <p>
 * <b>安全约束</b>：errorMessage 和日志不包含 URL、header、apiKey、request body 等敏感信息。
 *
 * @author AI
 * @since 2026-05-09
 */
@Service
public class LlmServiceImpl implements LlmService {

    /** JSON 请求体媒体类型 */
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json;charset=utf-8");

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(LlmServiceImpl.class);

    /** HTTP 客户端模板（直接 URL 调用模式） */
    @Autowired
    private HttpClientTemplate httpClientTemplate;

    /** 配置中心（含租户 LLM 配置） */
    @Autowired
    private FlowConfigs flowConfigs;

    // ==================== 公共接口 ====================

    /**
     * 调用 LLM 完成意图分类，按 PRD 协议解析 {@code matchedTo} 和 {@code reply}。
     * <p>
     * 如果 LLM 返回的 content 不符合 PRD 协议（非 JSON、解析为 null、缺字段），
     * 自动重试一次；第二次仍非法则返回失败。
     *
     * @param request LLM 请求
     * @return 意图分类响应
     */
    @Override
    public LlmResponse classifyIntent(LlmRequest request) {
        return callLlmWithProtocolRetry(request, this::parseIntentProtocol);
    }

    /**
     * 调用 LLM 完成参数提取，按 PRD 协议解析外层 {@code extracted} 和 {@code reply}。
     * <p>
     * 如果 LLM 返回的 content 不符合 PRD 协议（非 JSON、解析为 null、缺字段、类型非法），
     * 自动重试一次；第二次仍非法则返回失败。
     *
     * @param request LLM 请求
     * @return 参数提取响应
     */
    @Override
    public LlmResponse extractParams(LlmRequest request) {
        return callLlmWithProtocolRetry(request, this::parseExtractProtocol);
    }

    /**
     * 调用 LLM 生成回复，并直接使用模型响应文本作为回复内容。
     * <p>
     * 回复生成不要求 PRD JSON 结构，原始 content 即为话术文本。
     *
     * @param request LLM 请求
     * @return 回复生成响应
     */
    @Override
    public LlmResponse generateReply(LlmRequest request) {
        LlmResponse response = callLlm(request);
        if (!response.isSuccess()) {
            return response;
        }
        response.setReply(response.getContent());
        return response;
    }

    // ==================== PRD 协议重试骨架 ====================

    /**
     * LLM 业务响应解析器，对已成功调用 LLM 的 {@link LlmResponse} 进行业务层协议校验。
     * <p>
     * 返回 {@code true} 表示协议合法、解析成功；{@code false} 表示协议非法需要重试。
     */
    @FunctionalInterface
    private interface LlmResponseParser {
        /**
         * 解析 LLM 协议内容。
         *
         * @param response LLM 调用响应（已填充 content）
         * @return true 协议合法，false 需要重试
         */
        boolean parse(LlmResponse response);
    }

    /**
     * 带 PRD 协议重试的 LLM 调用骨架。
     * <p>
     * 首次调用成功但 content 不符合 PRD 协议时，自动重试一次；两次均非法则返回
     * {@link CallErrorType#PARSE_ERROR}。
     *
     * @param request LLM 请求
     * @param parser  业务协议解析器
     * @return LLM 响应
     */
    private LlmResponse callLlmWithProtocolRetry(LlmRequest request, LlmResponseParser parser) {
        LlmResponse first = callLlm(request);
        if (!first.isSuccess()) {
            return first;
        }
        if (parser.parse(first)) {
            return first;
        }
        LOGGER.warn("[LlmServiceImpl][callLlmWithProtocolRetry] 首次LLM协议非法，发起重试");
        LlmResponse second = callLlm(request);
        if (!second.isSuccess()) {
            return second;
        }
        if (parser.parse(second)) {
            return second;
        }
        LOGGER.warn("[LlmServiceImpl][callLlmWithProtocolRetry] 重试后LLM协议仍非法，返回失败");
        return LlmResponse.builder()
                .success(false)
                .errorType(CallErrorType.PARSE_ERROR)
                .errorMessage("LLM response protocol is invalid after retry")
                .build();
    }

    // ==================== PRD 协议解析器 ====================

    /**
     * 解析意图分类 PRD 协议：{@code {"matchedTo":"目标节点","reply":"话术"}}。
     * <p>
     * 协议要求 content JSON 必须同时包含 {@code matchedTo} 和 {@code reply} 字段。
     * content 为空白、JSON 非法、解析为 null 均视为协议非法。
     *
     * @param response LLM 调用响应（已填充 content）
     * @return true 解析成功，false 协议非法
     */
    private boolean parseIntentProtocol(LlmResponse response) {
        String content = response.getContent();
        if (StringUtils.isBlank(content)) {
            return false;
        }
        JSONObject jsonObject = null;
        try {
            jsonObject = JSON.parseObject(content);
        } catch (JSONException jsonException) {
            LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] 非法意图协议JSON: JSONException");
            return false;
        }
        if (jsonObject == null) {
            LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] JSON解析结果为null");
            return false;
        }
        // PRD 协议：必须同时包含 matchedTo 和 reply 字段
        if (!jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_MATCHED_TO)
                || !jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_REPLY)) {
            LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] 缺少必需字段 matchedTo/reply, "
                    + "hasMatchedTo={}, hasReply={}",
                    jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_MATCHED_TO),
                    jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_REPLY));
            return false;
        }
        // 字段值类型必须为 String 或 null（JSON null）
        Object matchedToValue = jsonObject.get(Constants.LLM_PROTOCOL_KEY_MATCHED_TO);
        if (matchedToValue != null && !(matchedToValue instanceof String)) {
            LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] matchedTo 类型非法: {}",
                    matchedToValue.getClass().getSimpleName());
            return false;
        }
        Object replyValue = jsonObject.get(Constants.LLM_PROTOCOL_KEY_REPLY);
        if (replyValue != null && !(replyValue instanceof String)) {
            LOGGER.warn("[LlmServiceImpl][parseIntentProtocol] reply 类型非法: {}",
                    replyValue.getClass().getSimpleName());
            return false;
        }
        response.setMatchedTo((String) matchedToValue);
        response.setReply((String) replyValue);
        return true;
    }

    /**
     * 解析参数提取 PRD 协议：{@code {"extracted":{...},"reply":"话术"}}。
     * <p>
     * 协议要求 content JSON 必须同时包含 {@code extracted}（必须是 JSON object）
     * 和 {@code reply} 字段。content 为空白、JSON 非法、解析为 null 均视为协议非法。
     *
     * @param response LLM 调用响应（已填充 content）
     * @return true 解析成功，false 协议非法
     */
    private boolean parseExtractProtocol(LlmResponse response) {
        String content = response.getContent();
        if (StringUtils.isBlank(content)) {
            return false;
        }
        JSONObject jsonObject = null;
        try {
            jsonObject = JSON.parseObject(content);
        } catch (JSONException jsonException) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] 非法参数提取协议JSON: JSONException");
            return false;
        }
        if (jsonObject == null) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] JSON解析结果为null");
            return false;
        }
        // PRD 协议：必须同时包含 reply 字段
        if (!jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_REPLY)) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] 缺少必需字段 reply");
            return false;
        }
        // reply 字段类型必须为 String 或 null
        Object replyValue = jsonObject.get(Constants.LLM_PROTOCOL_KEY_REPLY);
        if (replyValue != null && !(replyValue instanceof String)) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] reply 类型非法: {}",
                    replyValue.getClass().getSimpleName());
            return false;
        }
        // PRD 协议：必须包含 extracted 字段且为 JSON object
        if (!jsonObject.containsKey(Constants.LLM_PROTOCOL_KEY_EXTRACTED)) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] 缺少必需字段 extracted");
            return false;
        }
        Object extractedValue = jsonObject.get(Constants.LLM_PROTOCOL_KEY_EXTRACTED);
        if (!(extractedValue instanceof JSONObject)) {
            LOGGER.warn("[LlmServiceImpl][parseExtractProtocol] extracted 字段类型非法，"
                    + "期望 JSONObject 实际 {}",
                    extractedValue == null ? "null" : extractedValue.getClass().getSimpleName());
            return false;
        }
        JSONObject extracted = (JSONObject) extractedValue;
        response.setExtracted(JSON.parseObject(extracted.toJSONString(),
                new TypeReference<Map<String, Object>>() {
                }));
        response.setReply((String) replyValue);
        return true;
    }

    // ==================== LLM HTTP 调用 ====================

    /**
     * 调用 LLM 并提取 Chat Completions 首选回复内容。
     * <p>
     * 从配置中心获取租户级 baseUrl 和 apiKey，使用 HttpClientTemplate 直接发起 HTTP 调用。
     * 异常按类型映射为对应的 {@link CallErrorType}，错误描述不包含敏感信息。
     *
     * @param request LLM 请求
     * @return LLM 原始内容响应
     */
    private LlmResponse callLlm(LlmRequest request) {
        long startTime = System.currentTimeMillis();
        try {
            LlmConfig llmConfig = getLlmConfig();
            String url = buildLlmUrl(llmConfig);
            Map<String, Object> requestBody = buildChatCompletionRequest(request, llmConfig);
            JSONArray requestMessages = (JSONArray) requestBody.get(Constants.LLM_REQUEST_KEY_MESSAGES);
            String requestBodyStr = JSON.toJSONString(requestBody);
            Map<String, String> headers = buildAuthHeaders(llmConfig);

            String responseBody = httpClientTemplate.doPostJson(url, requestBodyStr, headers, JSON_MEDIA_TYPE);
            String[] contentAndThinking = parseChatCompletionContent(responseBody);
            String content = contentAndThinking[0];
            String thinkingContent = contentAndThinking[1];

            String model = resolveModel(llmConfig, resolvePurposeConfig(request));
            if (StringUtils.isBlank(content)) {
                return LlmResponse.builder()
                        .success(false)
                        .errorType(CallErrorType.PARSE_ERROR)
                        .errorMessage("LLM response content is empty")
                        .durationMs(System.currentTimeMillis() - startTime)
                        .requestMessages(requestMessages)
                        .thinkingContent(thinkingContent)
                        .model(model)
                        .build();
            }
            return LlmResponse.builder()
                    .success(true)
                    .content(content)
                    .durationMs(System.currentTimeMillis() - startTime)
                    .requestMessages(requestMessages)
                    .thinkingContent(thinkingContent)
                    .model(model)
                    .build();
        } catch (IllegalStateException illegalStateException) {
            LOGGER.warn("[LlmServiceImpl][callLlm] LLM 配置无效");
            return buildError(request, CallErrorType.UNKNOWN, "LLM configuration is invalid", startTime);
        } catch (JSONException jsonException) {
            LOGGER.warn("[LlmServiceImpl][callLlm] LLM 响应JSON解析失败: JSONException");
            return buildError(request, CallErrorType.PARSE_ERROR, "LLM response is not valid JSON", startTime);
        } catch (RuntimeException runtimeException) {
            LOGGER.warn("[LlmServiceImpl][callLlm] LLM 网络调用失败: {}",
                    runtimeException.getClass().getSimpleName());
            return buildError(request, CallErrorType.NETWORK_ERROR, "LLM service call failed", startTime);
        }
    }

    /**
     * 获取 LLM 配置，配置缺失时返回默认空配置。
     *
     * @return LLM 配置
     */
    private LlmConfig getLlmConfig() {
        if (flowConfigs == null || flowConfigs.getLlmConfig() == null) {
            return new LlmConfig();
        }
        return flowConfigs.getLlmConfig();
    }

    /**
     * 构造 LLM 请求完整 URL（baseUrl + /chat/completions）。
     * <p>
     * 对 baseUrl 做 {@link URI} 合法性校验（必须有 http/https scheme 和 host），
     * 非法 baseUrl 抛 {@link IllegalStateException}，由 {@link #callLlm} 映射为
     * {@link CallErrorType#UNKNOWN}，不会进入 HTTP 调用层被伪装为网络错误。
     *
     * @param llmConfig LLM 配置
     * @return 完整 URL
     * @throws IllegalStateException baseUrl 为空或非法时抛出
     */
    private String buildLlmUrl(LlmConfig llmConfig) {
        String baseUrl = llmConfig.getBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            throw new IllegalStateException("LLM baseUrl is not configured in Configs");
        }
        if (!isValidHttpUrl(baseUrl)) {
            throw new IllegalStateException("LLM baseUrl is invalid: missing http(s) scheme or host");
        }
        return baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";
    }

    /**
     * 校验 URL 是否具有合法的 http/https scheme 和 host。
     *
     * @param url 待校验的 URL 字符串
     * @return true 合法，false 非法
     */
    private boolean isValidHttpUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.equals("http") || scheme.equals("https"))
                    && uri.getHost() != null;
        } catch (URISyntaxException uriSyntaxException) {
            return false;
        }
    }

    /**
     * 构造包含 Bearer 认证的 HTTP 请求头。
     *
     * @param llmConfig LLM 配置
     * @return 请求头 Map
     */
    private Map<String, String> buildAuthHeaders(LlmConfig llmConfig) {
        Map<String, String> headers = new HashMap<>();
        if (StringUtils.isNotBlank(llmConfig.getApiKey())) {
            headers.put(Constants.HEADER_AUTHORIZATION, Constants.AUTH_BEARER_PREFIX + llmConfig.getApiKey());
        }
        return headers;
    }

    /**
     * 构造 OpenAI Chat Completions 协议请求体。
     * <p>
     * model 和 temperature 优先从 per-purpose 配置读取，未配置时回退到全局 LlmConfig。
     *
     * @param request   LLM 请求
     * @param llmConfig 全局 LLM 配置
     * @return 请求体 Map
     */
    private Map<String, Object> buildChatCompletionRequest(LlmRequest request, LlmConfig llmConfig) {
        LlmPurposeConfig purposeConfig = resolvePurposeConfig(request);
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", resolveModel(llmConfig, purposeConfig));
        requestBody.put("stream", Boolean.FALSE);
        requestBody.put("temperature", resolveTemperature(llmConfig, purposeConfig));
        requestBody.put(Constants.LLM_REQUEST_KEY_MESSAGES, buildMessages(request, llmConfig, purposeConfig));
        if (isJsonObjectResponseFormatEnabled(llmConfig, request)) {
            Map<String, Object> responseFormat = new HashMap<>();
            responseFormat.put(Constants.LLM_REQUEST_KEY_TYPE, Constants.LLM_RESPONSE_FORMAT_JSON_OBJECT);
            requestBody.put(Constants.LLM_REQUEST_KEY_RESPONSE_FORMAT, responseFormat);
        }
        if (isThinkingEnabled(llmConfig, purposeConfig)) {
            Map<String, Object> thinkingParam = new HashMap<>();
            thinkingParam.put(Constants.LLM_REQUEST_KEY_TYPE, Constants.LLM_THINKING_TYPE_ENABLED);
            requestBody.put(Constants.LLM_REQUEST_KEY_THINKING, thinkingParam);
        }
        return requestBody;
    }

    /**
     * 构造包含系统提示词、历史对话和最终任务消息的消息列表。
     * <p>
     * system prompt 使用 per-purpose systemTemplate 渲染，未配置时不追加 system 消息；
     * user prompt 优先使用 per-purpose userTemplate 渲染，未配置时使用 request.userPrompt。
     * 历史消息按 per-purpose historySize 截取，未配置时回退到全局 llmConfig.historySize。
     *
     * @param request       LLM 请求
     * @param llmConfig     全局 LLM 配置
     * @param purposeConfig per-purpose 配置，可为 null
     * @return 消息数组
     */
    private JSONArray buildMessages(LlmRequest request, LlmConfig llmConfig, LlmPurposeConfig purposeConfig) {
        JSONArray messages = new JSONArray();

        // system message：使用 per-purpose systemTemplate，未配置则不追加
        String systemPrompt = resolveSystemPrompt(request, purposeConfig);
        if (StringUtils.isNotBlank(systemPrompt)) {
            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", Constants.LLM_ROLE_SYSTEM);
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);
        }

        if (request == null) {
            return messages;
        }

        // 历史消息
        appendConversationMessages(messages, request.getMessages(), llmConfig, purposeConfig);

        // 最后一条 user message：优先 per-purpose userTemplate 渲染，回退到 request.userPrompt
        String userContent = resolveUserPrompt(request, purposeConfig);
        appendSingleUserMessage(messages, userContent);

        // 协议校验：至少一条 user，最后一条必须是 user
        validateMessagesProtocol(messages, request.getPurpose());

        return messages;
    }

    /**
     * 按 purpose 解析 system prompt，仅使用 per-purpose systemTemplate 渲染。
     *
     * @param request       LLM 请求
     * @param purposeConfig per-purpose 配置，可为 null
     * @return system prompt，未配置时返回 null
     */
    private String resolveSystemPrompt(LlmRequest request, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && StringUtils.isNotBlank(purposeConfig.getSystemTemplate())) {
            return renderTemplate(purposeConfig.getSystemTemplate(), request.getTemplateVariables());
        }
        return null;
    }

    /**
     * 判断是否启用 Qwen json_object response_format。
     *
     * @param llmConfig LLM 配置
     * @param request   LLM 请求
     * @return true 表示启用，false 表示不启用
     */
    private boolean isJsonObjectResponseFormatEnabled(LlmConfig llmConfig, LlmRequest request) {
        if (llmConfig == null || !Boolean.TRUE.equals(llmConfig.getJsonObjectResponseFormatEnabled())) {
            return false;
        }
        return request != null
                && (LlmPurpose.INTENT_CLASSIFICATION.equals(request.getPurpose())
                || LlmPurpose.PARAM_EXTRACTION.equals(request.getPurpose()));
    }

    /**
     * 追加单条 user prompt。
     *
     * @param messages   消息数组
     * @param userPrompt 用户提示词
     */
    private void appendSingleUserMessage(JSONArray messages, String userPrompt) {
        if (StringUtils.isBlank(userPrompt)) {
            return;
        }
        JSONObject userMessage = new JSONObject();
        userMessage.put(Constants.LLM_MESSAGE_KEY_ROLE, Constants.LLM_ROLE_USER);
        userMessage.put(Constants.LLM_MESSAGE_KEY_CONTENT, userPrompt);
        messages.add(userMessage);
    }

    /**
     * 追加多轮对话消息，按 per-purpose 或全局 historySize 截取最近 N 条。
     *
     * @param messages       消息数组
     * @param sourceMessages 来源消息
     * @param llmConfig      全局 LLM 配置
     * @param purposeConfig  per-purpose 配置，可为 null
     */
    private void appendConversationMessages(JSONArray messages,
                                            List<Map<String, String>> sourceMessages,
                                            LlmConfig llmConfig,
                                            LlmPurposeConfig purposeConfig) {
        if (sourceMessages == null || sourceMessages.isEmpty()) {
            return;
        }
        int historySize = resolveHistorySize(llmConfig, purposeConfig);
        int fromIndex = Math.max(0, sourceMessages.size() - Math.max(historySize, 0));
        for (int i = fromIndex; i < sourceMessages.size(); i++) {
            Map<String, String> message = sourceMessages.get(i);
            if (message != null) {
                JSONObject chatMessage = new JSONObject();
                chatMessage.putAll(message);
                messages.add(chatMessage);
            }
        }
    }

    /**
     * 从 Chat Completions 响应中提取首个 choice 的消息内容。
     * <p>
     * 对响应结构做显式类型校验：root 必须为 object；choices 必须为 array；
     * 第一个 choice 必须为 object；message 必须为 object，content 必须存在。
     * 任何结构类型非法均抛出 {@link JSONException}，由 {@link #callLlm} 映射为
     * {@link CallErrorType#PARSE_ERROR}，不会伪装为网络错误。
     * <p>
     * 当 thinking 模式开启时，部分模型（如 DeepSeek R1）在 message 中返回
     * {@code reasoning_content} 字段，本方法一并提取。
     *
     * @param responseBody 响应体 JSON 字符串
     * @return 数组，[0] 为模型响应内容，[1] 为思考过程内容（无则 null）
     * @throws JSONException 响应 JSON 非法或结构类型不符合 OpenAI 协议时抛出
     */
    private String[] parseChatCompletionContent(String responseBody) {
        if (StringUtils.isBlank(responseBody)) {
            return new String[]{null, null};
        }
        JSONObject response;
        try {
            response = JSON.parseObject(responseBody);
        } catch (JSONException jsonException) {
            throw jsonException;
        }
        if (response == null) {
            throw new JSONException("Chat Completions response root is not a JSON object");
        }
        // choices 字段必须为 JSONArray
        Object choicesObj = response.get("choices");
        if (!(choicesObj instanceof JSONArray)) {
            throw new JSONException("choices field is not a JSON array, actual type: "
                    + (choicesObj == null ? "null" : choicesObj.getClass().getSimpleName()));
        }
        JSONArray choices = (JSONArray) choicesObj;
        if (choices.isEmpty()) {
            return new String[]{null, null};
        }
        // 第一个 choice 必须为 JSONObject
        Object choiceObj = choices.get(0);
        if (!(choiceObj instanceof JSONObject)) {
            throw new JSONException("choice[0] is not a JSON object, actual type: "
                    + (choiceObj == null ? "null" : choiceObj.getClass().getSimpleName()));
        }
        JSONObject choice = (JSONObject) choiceObj;
        // message 字段必须为 JSONObject
        Object messageObj = choice.get("message");
        if (!(messageObj instanceof JSONObject)) {
            throw new JSONException("message field is not a JSON object, actual type: "
                    + (messageObj == null ? "null" : messageObj.getClass().getSimpleName()));
        }
        JSONObject message = (JSONObject) messageObj;
        // content 字段必须存在
        String content = message.getString("content");
        if (content == null) {
            throw new JSONException("message.content is missing");
        }
        // 提取 reasoning_content（思考过程），模型未返回时为 null
        String reasoningContent = message.getString(Constants.LLM_RESPONSE_KEY_REASONING_CONTENT);
        return new String[]{content, reasoningContent};
    }

    /**
     * 获取模型标识，per-purpose 配置优先，未配置时回退到全局 LlmConfig。
     *
     * @param llmConfig     全局 LLM 配置
     * @param purposeConfig per-purpose 配置，可为 null
     * @return 模型标识
     */
    private String resolveModel(LlmConfig llmConfig, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && StringUtils.isNotBlank(purposeConfig.getModel())) {
            return purposeConfig.getModel();
        }
        if (llmConfig == null || StringUtils.isBlank(llmConfig.getModel())) {
            return Constants.LLM_DEFAULT_MODEL;
        }
        return llmConfig.getModel();
    }

    /**
     * 获取温度参数，per-purpose 配置优先，未配置时回退到全局 LlmConfig。
     *
     * @param llmConfig     全局 LLM 配置
     * @param purposeConfig per-purpose 配置，可为 null
     * @return 温度参数
     */
    private Double resolveTemperature(LlmConfig llmConfig, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && purposeConfig.getTemperature() != null) {
            return purposeConfig.getTemperature();
        }
        if (llmConfig == null || llmConfig.getTemperature() == null) {
            return Constants.LLM_DEFAULT_TEMPERATURE;
        }
        return llmConfig.getTemperature();
    }

    /**
     * 获取历史消息截取条数，per-purpose 配置优先，未配置时回退到全局 LlmConfig。
     *
     * @param llmConfig     全局 LLM 配置
     * @param purposeConfig per-purpose 配置，可为 null
     * @return 历史消息截取条数
     */
    private int resolveHistorySize(LlmConfig llmConfig, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && purposeConfig.getHistorySize() != null) {
            return Math.max(0, purposeConfig.getHistorySize());
        }
        if (llmConfig == null || llmConfig.getHistorySize() == null) {
            return Constants.LLM_DEFAULT_HISTORY_SIZE;
        }
        return Math.max(0, llmConfig.getHistorySize());
    }

    /**
     * 判断是否开启 thinking（深度推理）模式，per-purpose 配置优先，未配置时回退到全局 LlmConfig。
     *
     * @param llmConfig     全局 LLM 配置
     * @param purposeConfig per-purpose 配置，可为 null
     * @return true 表示开启 thinking，false 表示不开启
     */
    private boolean isThinkingEnabled(LlmConfig llmConfig, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && purposeConfig.getThinkingEnabled() != null) {
            return Boolean.TRUE.equals(purposeConfig.getThinkingEnabled());
        }
        return llmConfig != null && Boolean.TRUE.equals(llmConfig.getThinkingEnabled());
    }

    /**
     * 从配置中心解析 per-purpose 配置，租户未配置时回退到默认租户。
     *
     * @param request LLM 请求
     * @return per-purpose 配置，未配置时返回 null
     */
    private LlmPurposeConfig resolvePurposeConfig(LlmRequest request) {
        if (request == null || request.getPurpose() == null
                || flowConfigs == null || flowConfigs.getLlmPromptConfig() == null) {
            return null;
        }
        Map<String, Map<String, LlmPurposeConfig>> purposeConfigs =
                flowConfigs.getLlmPromptConfig().getPurposeConfigs();
        if (purposeConfigs == null || purposeConfigs.isEmpty()) {
            return null;
        }
        Map<String, LlmPurposeConfig> tenantConfigs = purposeConfigs.get(request.getTenantCode());
        if (tenantConfigs == null) {
            tenantConfigs = purposeConfigs.get(Constants.LLM_PROMPT_DEFAULT_TENANT_CODE);
        }
        if (tenantConfigs == null) {
            return null;
        }
        return tenantConfigs.get(request.getPurpose().getCode());
    }

    /**
     * 解析最终 user message 内容，优先使用 per-purpose userTemplate 渲染，
     * 未配置时回退到 request.userPrompt。
     *
     * @param request       LLM 请求
     * @param purposeConfig per-purpose 配置，可为 null
     * @return user message 内容
     */
    private String resolveUserPrompt(LlmRequest request, LlmPurposeConfig purposeConfig) {
        if (purposeConfig != null && StringUtils.isNotBlank(purposeConfig.getUserTemplate())) {
            return renderTemplate(purposeConfig.getUserTemplate(), request.getTemplateVariables());
        }
        return request.getUserPrompt();
    }

    /**
     * 渲染模板，将 {{key}} 占位符替换为 templateVariables 中对应值。
     * <p>
     * 支持占位符：{{userInput}}、{{replyMode}}、{{candidates}}、{{rules}}、
     * {{params}}、{{collectedParams}}、{{prompt}}、{{slot.orderNo}}、{{svc.order.output}} 等。
     * 未匹配的占位符保留原文。
     * </p>
     *
     * @param template          模板文本
     * @param templateVariables 模板变量映射，可为 null
     * @return 渲染后的文本
     */
    private String renderTemplate(String template, Map<String, Object> templateVariables) {
        if (StringUtils.isBlank(template) || templateVariables == null || templateVariables.isEmpty()) {
            return template;
        }
        Matcher matcher = Pattern.compile(Constants.LLM_TEMPLATE_PLACEHOLDER_REGEX).matcher(template);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String variablePath = matcher.group(1).trim();
            Object variableValue = resolveTemplateValue(variablePath, templateVariables);
            if (variableValue == null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
            } else {
                matcher.appendReplacement(result, Matcher.quoteReplacement(formatTemplateValue(variableValue)));
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 解析模板变量值。
     * <p>
     * 先按完整 key 查找业务变量，再按 JSONPath 解析运行时变量路径。
     * </p>
     *
     * @param variablePath      模板变量路径
     * @param templateVariables 模板变量映射
     * @return 变量值，未解析到时返回 null
     */
    private Object resolveTemplateValue(String variablePath, Map<String, Object> templateVariables) {
        if (templateVariables.containsKey(variablePath)) {
            return templateVariables.get(variablePath);
        }
        try {
            return JSONPath.eval(templateVariables, "$." + variablePath);
        } catch (RuntimeException runtimeException) {
            return null;
        }
    }

    /**
     * 将模板变量值转换为适合写入 prompt 的字符串。
     * <p>
     * Map 和 List 使用 JSON 格式，避免运行时变量上下文渲染成 Java Map 的等号形式。
     * 其他类型保持原有 String.valueOf 语义。
     * </p>
     *
     * @param value 模板变量值
     * @return 模板渲染字符串
     */
    private String formatTemplateValue(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Map || value instanceof List
                || value instanceof JSONObject || value instanceof JSONArray) {
            return JSON.toJSONString(value);
        }
        return String.valueOf(value);
    }

    /**
     * 校验 messages 协议：至少包含一条 user 消息，且最后一条必须是 user。
     * <p>
     * PRD 要求：每次 LLM 请求必须使用 messages 数组；至少一条 user；
     * 最后一条必须是 user 并承载本轮任务。
     * </p>
     *
     * @param messages 消息数组
     * @param purpose  调用用途
     */
    private void validateMessagesProtocol(JSONArray messages, LlmPurpose purpose) {
        if (messages == null || messages.isEmpty()) {
            throw new IllegalStateException("LLM messages 不能为空，至少需要一条 user 消息");
        }
        boolean hasUserMessage = false;
        for (int i = 0; i < messages.size(); i++) {
            JSONObject msg = messages.getJSONObject(i);
            if (msg != null && Constants.LLM_ROLE_USER.equals(msg.getString(Constants.LLM_MESSAGE_KEY_ROLE))) {
                hasUserMessage = true;
            }
        }
        if (!hasUserMessage) {
            throw new IllegalStateException("LLM messages 至少需要一条 user 消息, purpose=" + purpose);
        }
        JSONObject lastMsg = messages.getJSONObject(messages.size() - 1);
        if (lastMsg != null && !Constants.LLM_ROLE_USER.equals(lastMsg.getString(Constants.LLM_MESSAGE_KEY_ROLE))) {
            throw new IllegalStateException("LLM messages 最后一条必须是 user 消息, purpose=" + purpose);
        }
    }

    /**
     * 构造错误响应，错误描述不包含敏感信息。
     *
     * @param errorType    错误类型
     * @param errorMessage 错误信息（必须为不包含 URL/key 的安全描述）
     * @param startTime    调用开始时间
     * @return LLM 错误响应
     */
    private LlmResponse buildError(LlmRequest request, CallErrorType errorType, String errorMessage, long startTime) {
        LlmConfig llmConfig = getLlmConfig();
        return LlmResponse.builder()
                .success(false)
                .errorType(errorType)
                .errorMessage(errorMessage)
                .durationMs(System.currentTimeMillis() - startTime)
                .model(resolveModel(llmConfig, resolvePurposeConfig(request)))
                .build();
    }
}
