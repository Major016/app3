package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiMockCache;
import cn.caijiajia.textengine.chat.graph.engine.cache.ApiServiceCache;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * API 服务调用器测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class ApiServiceCallerTest {

    private ApiServiceCaller caller;
    private HttpClientServiceTemplate httpClientServiceTemplate;
    private ApiServiceCache apiServiceCache;
    private ApiMockCache apiMockCache;

    @Before
    public void setUp() {
        caller = new ApiServiceCaller();
        httpClientServiceTemplate = mock(HttpClientServiceTemplate.class);
        apiServiceCache = mock(ApiServiceCache.class);
        apiMockCache = mock(ApiMockCache.class);
        ReflectionTestUtils.setField(caller, "httpClientServiceTemplate", httpClientServiceTemplate);
        ReflectionTestUtils.setField(caller, "apiServiceCache", apiServiceCache);
        ReflectionTestUtils.setField(caller, "apiMockCache", apiMockCache);
        when(apiMockCache.getMocksByUid(any(), any())).thenReturn(null);
    }

    @Test
    public void testCall_post_success() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rUserQuery").appName("user-service")
                .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\nappName: user-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rUserQuery").method("POST")
                .url("/api/user/query").appName("user-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rUserQuery")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(eq("user-service"), eq("/api/user/query"),
                anyString(), any(), any())).thenReturn("{\"code\":0,\"data\":{\"userName\":\"张三\"}}");

        Map<String, Object> params = new HashMap<>();
        params.put("uid", "U001");
        ApiCallResponse response = caller.call("rUserQuery", params, "uid001", "flow001", "FI001");

        assertTrue(response.isSuccess());
        assertNotNull(response.getResponseBody());
        assertEquals(Integer.valueOf(200), response.getHttpStatus());
        assertTrue(response.getResponseBody() instanceof Map);
        assertEquals("张三", ((Map<?, ?>) response.getResponseBody()).get("userName"));
        assertFalse(((Map<?, ?>) response.getResponseBody()).containsKey("code"));
    }

    @Test
    public void testCall_get_success() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rOrderList").appName("order-service")
                .configContent("code: rOrderList\nmethod: GET\nurl: /api/order/list\nappName: order-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rOrderList").method("GET")
                .url("/api/order/list").appName("order-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rOrderList")).thenReturn(entry);
        when(httpClientServiceTemplate.doGet(eq("order-service"), eq("/api/order/list"),
                any(), any(), any())).thenReturn("{\"code\":0,\"data\":[]}");

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("rOrderList", params, null, null, null);

        assertTrue(response.isSuccess());
        assertTrue(response.getResponseBody() instanceof List);
    }

    @Test
    public void testCall_serviceNotFound() {
        when(apiServiceCache.getConfigEntry("notExist")).thenReturn(null);

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("notExist", params, null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    @Test
    public void testCall_emptyServiceCode() {
        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("", params, null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
    }

    @Test
    public void testCall_nullServiceCode() {
        ApiCallResponse response = caller.call(null, null, null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
    }

    @Test
    public void testCall_httpException() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rUserQuery").appName("user-service")
                .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rUserQuery").method("POST")
                .url("/api/user/query").appName("user-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rUserQuery")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenThrow(new RuntimeException("连接超时"));

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("rUserQuery", params, null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.NETWORK_ERROR, response.getErrorType());
    }

    @Test
    public void testCallWithMock_returnsMock() {
        Map<String, Object> mockBody = new HashMap<>();
        mockBody.put("userName", "张三");

        ApiCallResponse response = caller.callWithMock("rUserQuery", mockBody);

        assertTrue(response.isSuccess());
        assertEquals(mockBody, response.getResponseBody());
    }

    @Test
    public void testCallWithMock_nullMock() {
        ApiCallResponse response = caller.callWithMock("rUserQuery", null);

        assertTrue(response.isSuccess());
    }

    @Test
    public void testCall_post_arrayResponseBody() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rCmnUserTags").appName("tag-service")
                .configContent("code: rCmnUserTags\nmethod: POST\nurl: /api/user/tags\nappName: tag-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rCmnUserTags").method("POST")
                .url("/api/user/tags").appName("tag-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rCmnUserTags")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(eq("tag-service"), eq("/api/user/tags"),
                anyString(), any(), any())).thenReturn(
                "{\"code\":0,\"message\":\"\",\"data\":[{\"tagValue\":\"vip\"},{\"tagValue\":\"new\"}]}");

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("rCmnUserTags", params, null, null, null);

        assertTrue(response.isSuccess());
        assertNotNull(response.getResponseBody());
        assertTrue(response.getResponseBody() instanceof List);
    }

    @Test
    public void testCallWithMock_listMock() {
        java.util.List<Map<String, Object>> mockList = new java.util.ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("tagValue", "vip");
        mockList.add(item);

        ApiCallResponse response = caller.callWithMock("rCmnUserTags", mockList);

        assertTrue(response.isSuccess());
        assertTrue(response.getResponseBody() instanceof List);
    }

    /**
     * 验证 Mock 使用统一响应 envelope 时，成功响应只透出 data。
     */
    @Test
    public void testCallWithMock_envelopeSuccess_returnsData() {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", "U001");
        Map<String, Object> envelope = new HashMap<>();
        envelope.put("code", 0);
        envelope.put("message", "");
        envelope.put("data", data);

        ApiCallResponse response = caller.callWithMock("rUserQuery", envelope);

        assertTrue(response.isSuccess());
        assertEquals(data, response.getResponseBody());
    }

    @Test
    public void testCall_mockHit_returnsMockResponse() {
        Map<String, Object> mocks = new HashMap<>();
        mocks.put("queryUser", Collections.singletonMap("userId", "U001"));
        when(apiMockCache.getMocksByUid("test_uid", "refund_flow")).thenReturn(mocks);

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("queryUser", params, "test_uid", "refund_flow", "FI001");

        assertTrue(response.isSuccess());
        assertNotNull(response.getResponseBody());
    }

    @Test
    public void testCall_mockString_returnsFailure() {
        Map<String, Object> mocks = new HashMap<>();
        mocks.put("badService", "__MOCK_SERVICE_EXCEPTION__");
        when(apiMockCache.getMocksByUid("test_uid", "flow001")).thenReturn(mocks);

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("badService", params, "test_uid", "flow001", "FI001");

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.NETWORK_ERROR, response.getErrorType());
    }

    @Test
    public void testCall_mockNotHit_fallsBackToRealCall() {
        when(apiMockCache.getMocksByUid("test_uid", "flow001")).thenReturn(null);

        ApiService apiService = ApiService.builder()
                .serviceCode("rUserQuery").appName("user-service")
                .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\nappName: user-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rUserQuery").method("POST")
                .url("/api/user/query").appName("user-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rUserQuery")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(eq("user-service"), eq("/api/user/query"),
                anyString(), any(), any())).thenReturn("{\"code\":0,\"message\":\"\",\"data\":{}}");

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("rUserQuery", params, "test_uid", "flow001", "FI001");

        assertTrue(response.isSuccess());
    }

    /**
     * 验证真实 API 返回非 0 code 时判定为业务失败。
     */
    @Test
    public void testCall_nonZeroCode_returnsFailure() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rUserQuery").appName("user-service")
                .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\nappName: user-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rUserQuery").method("POST")
                .url("/api/user/query").appName("user-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rUserQuery")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(eq("user-service"), eq("/api/user/query"),
                anyString(), any(), any())).thenReturn("{\"code\":1001,\"message\":\"用户不存在\",\"data\":{}}");

        ApiCallResponse response = caller.call("rUserQuery", new HashMap<>(), null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.BUSINESS_ERROR, response.getErrorType());
        assertEquals("用户不存在", response.getErrorMessage());
    }

    /**
     * 验证真实 API 返回缺失 code 的响应时判定为解析失败。
     */
    @Test
    public void testCall_missingCode_returnsParseFailure() {
        ApiService apiService = ApiService.builder()
                .serviceCode("rUserQuery").appName("user-service")
                .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\nappName: user-service\n")
                .build();
        ApiServiceConfigDTO configDTO = ApiServiceConfigDTO.builder().code("rUserQuery").method("POST")
                .url("/api/user/query").appName("user-service").build();
        ApiServiceCache.ApiServiceConfigEntry entry = ApiServiceCache.ApiServiceConfigEntry.builder()
                .apiService(apiService).configDTO(configDTO).retry(0).timeoutMs(3000).build();
        when(apiServiceCache.getConfigEntry("rUserQuery")).thenReturn(entry);
        when(httpClientServiceTemplate.doPostJson(eq("user-service"), eq("/api/user/query"),
                anyString(), any(), any())).thenReturn("{\"message\":\"ok\",\"data\":{}}");

        ApiCallResponse response = caller.call("rUserQuery", new HashMap<>(), null, null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }
}
