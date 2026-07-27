package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiMockCache;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API 服务调用器，统一收口 mock 路由与真实 HTTP 调用。
 * <p>
 * 调用优先级：
 * <ol>
 *   <li>mock 路由 — 根据 uid + flowCode 从 {@link ApiMockCache} 白名单查找场景 mock 数据</li>
 *   <li>真实 HTTP 调用 — 查询 {@link ApiServiceCache} 获取服务配置后发起请求</li>
 * </ol>
 * <p>
 * mock 数据格式规则：
 * <ul>
 *   <li>统一响应 envelope：按 code 判定成功，并将 data 写入 responseBody</li>
 *   <li>Map 类型：非 envelope 时作为对象数据直接写入 responseBody</li>
 *   <li>List 类型（非 sequence 包装）：作为数组数据直接写入 responseBody</li>
 *   <li>String 类型：模拟服务调用异常，返回失败的 ApiCallResponse</li>
 *   <li>包含 sequence 键的 Map：按调用次数顺序取值，超过长度后使用最后一项</li>
 * </ul>
 *
 * @author AI
 * @since 2026-05-09
 */
@Component
public class ApiServiceCaller {

    /** JSON 请求体媒体类型 */
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json;charset=utf-8");

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiServiceCaller.class);

    /** HTTP 客户端模板 */
    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /** API 服务配置缓存 */
    @Autowired
    private ApiServiceCache apiServiceCache;

    /** API Mock 数据缓存 */
    @Autowired
    private ApiMockCache apiMockCache;

    /**
     * 调用外部 API 服务（含 mock 路由）。
     * <p>
     * 优先通过 uid + flowCode 查找白名单 mock 数据，命中则返回 mock 响应；
     * 未命中则查询缓存中的服务配置，按 GET 或 POST 方法发起真实 HTTP 调用。
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @param uid         用户ID（mock 路由用，可为 null）
     * @param flowCode    流程编码（mock 路由用，可为 null）
     * @param instanceId  流程实例ID（sequence mock 计数用，可为 null）
     * @return API 调用响应
     */
    public ApiCallResponse call(String serviceCode, Map<String, Object> params,
                                 String uid, String flowCode, String instanceId) {
        long startTime = System.currentTimeMillis();
        if (StringUtils.isBlank(serviceCode)) {
            return buildError(CallErrorType.UNKNOWN, "serviceCode is empty", startTime);
        }

        // mock 路由：优先从白名单查找
        Object mockData = resolveMockData(serviceCode, uid, flowCode);
        if (mockData != null) {
            LOGGER.info("[ApiServiceCaller] mock 命中, serviceCode={}, uid={}, flowCode={}", serviceCode, uid, flowCode);
            return consumeMock(serviceCode, mockData, instanceId);
        }

        // 真实调用
        return doRealCall(serviceCode, params, startTime);
    }

    /**
     * 仅执行真实 HTTP 调用（不含 mock 路由）。
     * <p>
     * 根据服务编码查询缓存中的配置，并按配置声明的 GET 或 POST 方法发起 HTTP 调用。
     * 响应体必须符合统一 envelope 结构，返回的 responseBody 为 envelope.data。
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @return API 调用响应
     */
    public ApiCallResponse callReal(String serviceCode, Map<String, Object> params) {
        long startTime = System.currentTimeMillis();
        if (StringUtils.isBlank(serviceCode)) {
            return buildError(CallErrorType.UNKNOWN, "serviceCode is empty", startTime);
        }
        return doRealCall(serviceCode, params, startTime);
    }

    /**
     * 使用 Mock 响应调用外部 API 服务。
     * <p>
     * mockResponse 支持统一响应 envelope、Map（对象数据）或 List（数组数据），null 时返回空对象。
     *
     * @param serviceCode  服务编码
     * @param mockResponse Mock 响应体（Map 或 List）
     * @return API 调用响应
     */
    @SuppressWarnings("unchecked")
    public ApiCallResponse callWithMock(String serviceCode, Object mockResponse) {
        if (mockResponse instanceof Map) {
            Map<String, Object> responseMap = (Map<String, Object>) mockResponse;
            if (isResponseEnvelope(responseMap)) {
                return buildEnvelopeResponse(responseMap, 0L);
            }
        }
        return ApiCallResponse.builder()
                .success(true)
                .responseBody(defaultResponseData(mockResponse))
                .httpStatus(Constants.HTTP_STATUS_OK)
                .durationMs(0L)
                .build();
    }

    /**
     * 从 ApiMockCache 白名单中查找指定服务的 mock 数据。
     *
     * @param serviceCode 服务编码
     * @param uid         用户ID
     * @param flowCode    流程编码
     * @return mock 数据，无匹配返回 null
     */
    private Object resolveMockData(String serviceCode, String uid, String flowCode) {
        if (uid == null || flowCode == null) {
            return null;
        }
        Map<String, Object> mocks = apiMockCache.getMocksByUid(uid, flowCode);
        if (mocks == null || !mocks.containsKey(serviceCode)) {
            return null;
        }
        return mocks.get(serviceCode);
    }

    /**
     * 消费 mock 数据并构造 API 调用响应。
     * <p>
     * mock 数据格式规则：
     * <ul>
     *   <li>Map 类型：若含 sequence 键则按序列消费，否则按正常服务返回</li>
     *   <li>List 类型：作为顶层 array 响应体</li>
     *   <li>String 类型：模拟服务调用异常</li>
     * </ul>
     *
     * @param serviceCode 服务编码
     * @param mockData    mock 数据
     * @param instanceId  流程实例ID（sequence mock 计数用）
     * @return API 调用响应
     */
    @SuppressWarnings("unchecked")
    private ApiCallResponse consumeMock(String serviceCode, Object mockData, String instanceId) {
        if (mockData instanceof Map) {
            Map<String, Object> mockMap = (Map<String, Object>) mockData;
            if (mockMap.containsKey(Constants.API_MOCK_SEQUENCE_KEY)) {
                Object sequenceObj = mockMap.get(Constants.API_MOCK_SEQUENCE_KEY);
                if (sequenceObj instanceof List) {
                    List<Object> sequenceList = (List<Object>) sequenceObj;
                    return consumeSequenceMock(serviceCode, sequenceList, instanceId);
                }
            }
            return callWithMock(serviceCode, mockMap);
        }
        if (mockData instanceof List) {
            return callWithMock(serviceCode, mockData);
        }
        if (mockData instanceof String) {
            String mockStr = (String) mockData;
            return ApiCallResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.NETWORK_ERROR)
                    .errorMessage("mock service exception: " + mockStr)
                    .durationMs(0L)
                    .build();
        }
        return callWithMock(serviceCode, mockData);
    }

    /**
     * 消费 sequence 包装的调用序列 mock。
     * <p>
     * 按调用次数顺序取值，超过数组长度后继续使用最后一项。
     *
     * @param serviceCode  服务编码
     * @param sequenceList 调用序列
     * @param instanceId   流程实例ID
     * @return API 调用响应
     */
    private ApiCallResponse consumeSequenceMock(String serviceCode,
                                                 List<Object> sequenceList,
                                                 String instanceId) {
        if (sequenceList.isEmpty()) {
            return callWithMock(serviceCode, new HashMap<>());
        }
        int callIndex = instanceId != null
                ? apiMockCache.getAndIncrementSequenceIndex(instanceId, serviceCode)
                : 0;
        int effectiveIndex = Math.min(callIndex, sequenceList.size() - 1);
        Object item = sequenceList.get(effectiveIndex);
        return callWithMock(serviceCode, item);
    }

    /**
     * 执行真实 HTTP 调用。
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @param startTime   调用开始时间
     * @return API 调用响应
     */
    private ApiCallResponse doRealCall(String serviceCode, Map<String, Object> params, long startTime) {
        try {
            ApiServiceCache.ApiServiceConfigEntry entry = apiServiceCache.getConfigEntry(serviceCode);
            if (entry == null) {
                return buildError(CallErrorType.PARSE_ERROR, "API service not found", startTime);
            }
            ApiServiceConfigDTO config = entry.getConfigDTO();
            if (config == null) {
                return buildError(CallErrorType.PARSE_ERROR, "API service config not found", startTime);
            }

            String responseBody = executeHttpCall(serviceCode, params, config);
            return parseResponseEnvelope(responseBody, startTime);
        } catch (IllegalArgumentException | JSONException parseException) {
            LOGGER.warn("[ApiServiceCaller][call] API service config parse failed, serviceCode={}", serviceCode,
                    parseException);
            return buildError(CallErrorType.PARSE_ERROR, parseException.getMessage(), startTime);
        } catch (RuntimeException runtimeException) {
            LOGGER.warn("[ApiServiceCaller][call] API service call failed, serviceCode={}", serviceCode,
                    runtimeException);
            return buildError(CallErrorType.NETWORK_ERROR, runtimeException.getMessage(), startTime);
        }
    }

    /**
     * 根据 API 配置执行 HTTP 调用。
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @param config      API 服务配置
     * @return HTTP 响应 JSON 字符串
     */
    private String executeHttpCall(String serviceCode, Map<String, Object> params, ApiServiceConfigDTO config) {
        String serviceId = StringUtils.isNotBlank(config.getAppName()) ? config.getAppName() : serviceCode;
        String method = config.getMethod();
        String path = config.getUrl();
        if (Constants.HTTP_METHOD_GET.equalsIgnoreCase(method)) {
            return httpClientServiceTemplate.doGet(serviceId, path, convertQueryParams(params), null, null);
        }
        if (Constants.HTTP_METHOD_POST.equalsIgnoreCase(method)) {
            return httpClientServiceTemplate.doPostJson(serviceId, path, JSON.toJSONString(defaultParams(params)), null,
                    JSON_MEDIA_TYPE);
        }
        throw new IllegalArgumentException("Unsupported HTTP method: " + method);
    }

    /**
     * 解析 API 统一响应 envelope。
     * <p>
     * 外部 API 固定返回 {code, message, data}，成功时仅将 data 透出给后续 svc 输出。
     *
     * @param responseBody HTTP 响应体 JSON 字符串
     * @param startTime    调用开始时间
     * @return API 调用响应
     */
    private ApiCallResponse parseResponseEnvelope(String responseBody, long startTime) {
        JSONObject responseEnvelope = JSON.parseObject(responseBody);
        if (responseEnvelope == null) {
            return buildError(CallErrorType.PARSE_ERROR, "API response body is empty", startTime);
        }
        return buildEnvelopeResponse(responseEnvelope, System.currentTimeMillis() - startTime);
    }

    /**
     * 根据统一响应 envelope 构造 API 调用响应。
     *
     * @param responseEnvelope API 统一响应 envelope
     * @param durationMs       调用耗时
     * @return API 调用响应
     */
    private ApiCallResponse buildEnvelopeResponse(Map<String, Object> responseEnvelope, Long durationMs) {
        Object responseData = defaultResponseData(responseEnvelope.get(Constants.API_RESPONSE_KEY_DATA));
        Integer code = readResponseCode(responseEnvelope.get(Constants.API_RESPONSE_KEY_CODE));
        if (code == null) {
            return ApiCallResponse.builder()
                    .success(false)
                    .responseBody(responseData)
                    .httpStatus(Constants.HTTP_STATUS_OK)
                    .errorType(CallErrorType.PARSE_ERROR)
                    .errorMessage("API response code is missing or invalid")
                    .durationMs(durationMs)
                    .build();
        }
        if (Constants.API_RESPONSE_SUCCESS_CODE == code) {
            return ApiCallResponse.builder()
                    .success(true)
                    .responseBody(responseData)
                    .httpStatus(Constants.HTTP_STATUS_OK)
                    .durationMs(durationMs)
                    .build();
        }
        return ApiCallResponse.builder()
                .success(false)
                .responseBody(responseData)
                .httpStatus(Constants.HTTP_STATUS_OK)
                .errorType(CallErrorType.BUSINESS_ERROR)
                .errorMessage(resolveResponseMessage(responseEnvelope, code))
                .durationMs(durationMs)
                .build();
    }

    /**
     * 判断响应 Map 是否为统一 envelope。
     *
     * @param responseMap 响应 Map
     * @return 是统一响应 envelope 时返回 true
     */
    private boolean isResponseEnvelope(Map<String, Object> responseMap) {
        return responseMap.containsKey(Constants.API_RESPONSE_KEY_CODE)
                && responseMap.containsKey(Constants.API_RESPONSE_KEY_DATA);
    }

    /**
     * 读取统一响应业务码。
     *
     * @param codeValue 原始业务码值
     * @return 业务码，无法解析时返回 null
     */
    private Integer readResponseCode(Object codeValue) {
        if (codeValue == null) {
            return null;
        }
        if (codeValue instanceof Number) {
            return ((Number) codeValue).intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(codeValue).trim());
        } catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    /**
     * 解析非成功业务码对应的错误消息。
     *
     * @param responseEnvelope API 统一响应 envelope
     * @param code             业务码
     * @return 错误消息
     */
    private String resolveResponseMessage(Map<String, Object> responseEnvelope, Integer code) {
        Object message = responseEnvelope.get(Constants.API_RESPONSE_KEY_MESSAGE);
        if (message != null && StringUtils.isNotBlank(String.valueOf(message))) {
            return String.valueOf(message);
        }
        return "API response code is not success: " + code;
    }

    /**
     * 获取非空响应数据。
     *
     * @param responseData 原始响应数据
     * @return 非空响应数据
     */
    private Object defaultResponseData(Object responseData) {
        return responseData != null ? responseData : new HashMap<>();
    }

    /**
     * 将通用参数转换为 GET 查询参数。
     *
     * @param params 通用调用参数
     * @return 查询参数
     */
    private Map<String, String> convertQueryParams(Map<String, Object> params) {
        Map<String, String> queryParams = new HashMap<>();
        defaultParams(params).forEach((key, value) -> queryParams.put(key, value == null ? null : String.valueOf(value)));
        return queryParams;
    }

    /**
     * 获取非空调用参数。
     *
     * @param params 原始调用参数
     * @return 非空调用参数
     */
    private Map<String, Object> defaultParams(Map<String, Object> params) {
        return params != null ? params : new HashMap<>();
    }

    /**
     * 构造错误响应。
     *
     * @param errorType    错误类型
     * @param errorMessage 错误信息
     * @param startTime    调用开始时间
     * @return API 调用错误响应
     */
    private ApiCallResponse buildError(CallErrorType errorType, String errorMessage, long startTime) {
        return ApiCallResponse.builder()
                .success(false)
                .errorType(errorType)
                .errorMessage(errorMessage)
                .durationMs(System.currentTimeMillis() - startTime)
                .build();
    }
}
