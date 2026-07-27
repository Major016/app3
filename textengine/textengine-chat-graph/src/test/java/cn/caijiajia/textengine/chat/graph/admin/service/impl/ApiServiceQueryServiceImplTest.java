package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ApiServiceQueryServiceImpl 单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class ApiServiceQueryServiceImplTest {

    /**
     * 被测 API 服务查询实现。
     */
    private ApiServiceQueryServiceImpl service;

    /**
     * API 服务 Mapper mock，用于隔离数据库访问。
     */
    private ApiServiceMapper apiServiceMapper;

    /**
     * 初始化被测服务和依赖 mock。
     */
    @Before
    public void setUp() {
        service = new ApiServiceQueryServiceImpl();
        apiServiceMapper = mock(ApiServiceMapper.class);
        ReflectionTestUtils.setField(service, "apiServiceMapper", apiServiceMapper);
    }

    /**
     * 验证按服务编码查询命中时返回 Mapper 查询结果。
     */
    @Test
    public void testGetByServiceCodeFound() {
        ApiService apiService = ApiService.builder()
                .id(1L)
                .serviceCode("rUserQuery")
                .serviceName("查询用户")
                .build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiService result = service.getByServiceCode("rUserQuery");

        assertSame(apiService, result);
        assertEquals("rUserQuery", result.getServiceCode());
    }

    /**
     * 验证按服务编码查询未命中时返回 null。
     */
    @Test
    public void testGetByServiceCodeNotFound() {
        when(apiServiceMapper.selectByServiceCode("notExist")).thenReturn(null);

        ApiService result = service.getByServiceCode("notExist");

        assertNull(result);
    }

    /**
     * 验证按服务编码查询配置时解析 YAML 内容。
     */
    @Test
    public void testGetConfigByServiceCodeFound() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";
        ApiService apiService = ApiService.builder()
                .id(1L)
                .serviceCode("rUserQuery")
                .configContent(yamlContent)
                .build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("rUserQuery");

        assertNotNull(result);
        assertEquals("rUserQuery", result.getCode());
        assertEquals("POST", result.getMethod());
    }

    /**
     * 验证按服务编码查询配置未命中时返回 null。
     */
    @Test
    public void testGetConfigByServiceCodeNotFound() {
        when(apiServiceMapper.selectByServiceCode("notExist")).thenReturn(null);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("notExist");

        assertNull(result);
    }

    /**
     * 验证 API 服务未配置 YAML 内容时返回 null。
     */
    @Test
    public void testGetConfigByServiceCodeNoConfigContent() {
        ApiService apiService = ApiService.builder()
                .id(1L)
                .serviceCode("rUserQuery")
                .configContent(null)
                .build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("rUserQuery");

        assertNull(result);
    }

    /**
     * 验证全量查询委托 Mapper 返回所有记录。
     */
    @Test
    public void testListAll() {
        ApiService firstApiService = ApiService.builder().id(1L).serviceCode("s1").build();
        ApiService secondApiService = ApiService.builder().id(2L).serviceCode("s2").build();
        when(apiServiceMapper.findAll()).thenReturn(Arrays.asList(firstApiService, secondApiService));

        List<ApiService> result = service.listAll();

        assertEquals(2, result.size());
    }

    /**
     * 验证按业务域查询为空参数时返回空列表。
     */
    @Test
    public void testListByBizDomainBlank() {
        List<ApiService> result = service.listByBizDomain(" ");

        assertTrue(result.isEmpty());
    }

    /**
     * 验证按业务域查询使用 Condition 调用 Mapper。
     */
    @Test
    public void testListByBizDomain() {
        ApiService apiService = ApiService.builder().id(1L).serviceCode("rUserQuery").bizDomain("user").build();
        when(apiServiceMapper.findAllByCondition(any(Condition.class))).thenReturn(Arrays.asList(apiService));

        List<ApiService> result = service.listByBizDomain("user");

        assertEquals(1, result.size());
        assertEquals("user", result.get(0).getBizDomain());
        ArgumentCaptor<Condition> conditionCaptor = ArgumentCaptor.forClass(Condition.class);
        verify(apiServiceMapper).findAllByCondition(conditionCaptor.capture());
        assertFalse(conditionCaptor.getValue().getQueryConditions().isEmpty());
    }

    /**
     * 验证合法 YAML 配置可以解析为 DTO。
     */
    @Test
    public void testParseConfigValid() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";

        ApiServiceConfigDTO result = service.parseConfig(yamlContent);

        assertNotNull(result);
        assertEquals("rUserQuery", result.getCode());
    }

    /**
     * 验证非法 YAML 配置解析时抛出业务参数异常。
     *
     * @throws IllegalArgumentException YAML 格式不合法时抛出
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseConfigInvalid() {
        service.parseConfig("code: [broken");
    }

    /**
     * 验证合法 YAML 配置校验结果为空。
     */
    @Test
    public void testValidateConfigValid() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";

        List<String> errors = service.validateConfig(yamlContent);

        assertTrue(errors.isEmpty());
    }

    /**
     * 验证缺少 code 的 YAML 配置返回校验错误。
     */
    @Test
    public void testValidateConfigMissingCode() {
        String yamlContent = "method: POST\nurl: /api/user/query\n";

        List<String> errors = service.validateConfig(yamlContent);

        assertFalse(errors.isEmpty());
    }
}
