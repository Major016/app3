package cn.fintecher.fplms.service.config;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.service.service.auth.CaseAuthService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * BlackCaseInterceptor 单元测试
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class BlackCaseInterceptorTest {

    @Mock
    private CaseAuthService caseAuthService;

    @InjectMocks
    private BlackCaseInterceptor blackCaseInterceptor;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private Object handler;

    @Before
    public void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        handler = new Object();
    }

    /**
     * 测试场景: caseAuthService 为 null
     * 预期结果: 返回 true，放行请求
     */
    @Test
    public void testPreHandle_WhenCaseAuthServiceIsNull() throws Exception {
        // Arrange
        BlackCaseInterceptor interceptor = new BlackCaseInterceptor();
        request.setParameter("caseNumber", "CASE001");

        // Act
        boolean result = interceptor.preHandle(request, response, handler);

        // Assert
        assertTrue("当 caseAuthService 为 null 时应该返回 true", result);
    }

    /**
     * 测试场景: 案件不在黑名单中
     * 预期结果: 返回 true，放行请求
     */
    @Test
    public void testPreHandle_WhenCaseIsNotInBlacklist() throws Exception {
        // Arrange
        String caseNumber = "CASE001";
        request.setParameter("caseNumber", caseNumber);
        when(caseAuthService.checkBlackCase(caseNumber)).thenReturn(false);

        // Act
        boolean result = blackCaseInterceptor.preHandle(request, response, handler);

        // Assert
        assertTrue("当案件不在黑名单中时应该返回 true", result);
        verify(caseAuthService, times(1)).checkBlackCase(caseNumber);
    }

    /**
     * 测试场景: 案件在黑名单中
     * 预期结果: 返回 false，拦截请求，并返回 JSON 错误响应
     */
    @Test
    public void testPreHandle_WhenCaseIsInBlacklist() throws Exception {
        // Arrange
        String caseNumber = "CASE_BLACK_001";
        request.setParameter("caseNumber", caseNumber);
        when(caseAuthService.checkBlackCase(caseNumber)).thenReturn(true);

        // Act
        boolean result = blackCaseInterceptor.preHandle(request, response, handler);

        // Assert
        assertFalse("当案件在黑名单中时应该返回 false", result);
        verify(caseAuthService, times(1)).checkBlackCase(caseNumber);

        // 验证响应状态码和内容类型
        assertEquals("响应状态码应该为 200", 200, response.getStatus());
        assertEquals("响应内容类型应该为 application/json", "application/json", response.getContentType());
        assertEquals("响应字符编码应该为 UTF-8", "UTF-8", response.getCharacterEncoding());

        // 验证响应内容
        String responseContent = response.getContentAsString();
        assertNotNull("响应内容不应该为 null", responseContent);
        assertFalse("响应内容不应该为空", responseContent.isEmpty());

        // 解析响应 JSON
        CommonResult<?> commonResult = JSONObject.parseObject(responseContent, CommonResult.class);
        assertNotNull("解析后的 CommonResult 不应该为 null", commonResult);
        assertEquals("错误码应该匹配", ErrorResponseConstant.BLACK_CASE_ERROR_CODE, commonResult.getCode());
        assertEquals("错误信息应该匹配", ErrorResponseConstant.BLACK_CASE_ERROR_MSG, commonResult.getMsg());
    }

    /**
     * 测试场景: 案件在黑名单中 - 验证完整的 JSON 响应格式
     * 预期结果: 返回正确的 JSON 格式错误响应
     */
    @Test
    public void testPreHandle_WhenCaseIsInBlacklist_ValidateJsonFormat() throws Exception {
        // Arrange
        String caseNumber = "CASE_BLACK_002";
        request.setParameter("caseNumber", caseNumber);
        when(caseAuthService.checkBlackCase(caseNumber)).thenReturn(true);

        // Act
        boolean result = blackCaseInterceptor.preHandle(request, response, handler);

        // Assert
        assertFalse("当案件在黑名单中时应该返回 false", result);

        // 验证响应内容包含必要的字段
        String responseContent = response.getContentAsString();
        assertTrue("响应应该包含 code 字段", responseContent.contains("\"code\""));
    }

    /**
     * 测试场景: 多个不同的案件号
     * 预期结果: 每个案件号都被正确检查
     */
    @Test
    public void testPreHandle_WithMultipleCaseNumbers() throws Exception {
        // Arrange & Act & Assert - 正常案件
        String normalCase1 = "CASE_NORMAL_001";
        request.setParameter("caseNumber", normalCase1);
        when(caseAuthService.checkBlackCase(normalCase1)).thenReturn(false);
        assertTrue(blackCaseInterceptor.preHandle(request, response, handler));

        // Arrange & Act & Assert - 黑名单案件
        MockHttpServletResponse response2 = new MockHttpServletResponse();
        String blackCase1 = "CASE_BLACK_001";
        request.setParameter("caseNumber", blackCase1);
        when(caseAuthService.checkBlackCase(blackCase1)).thenReturn(true);
        assertFalse(blackCaseInterceptor.preHandle(request, response2, handler));

        // Arrange & Act & Assert - 另一个正常案件
        MockHttpServletResponse response3 = new MockHttpServletResponse();
        String normalCase2 = "CASE_NORMAL_002";
        request.setParameter("caseNumber", normalCase2);
        when(caseAuthService.checkBlackCase(normalCase2)).thenReturn(false);
        assertTrue(blackCaseInterceptor.preHandle(request, response3, handler));

        // Verify
        verify(caseAuthService, times(1)).checkBlackCase(normalCase1);
        verify(caseAuthService, times(1)).checkBlackCase(blackCase1);
        verify(caseAuthService, times(1)).checkBlackCase(normalCase2);
    }

    /**
     * 测试场景: caseNumber 包含特殊字符
     * 预期结果: 正常处理特殊字符的案件号
     */
    @Test
    public void testPreHandle_WithSpecialCharactersInCaseNumber() throws Exception {
        // Arrange
        String caseNumberWithSpecialChars = "CASE-2024/001_TEST";
        request.setParameter("caseNumber", caseNumberWithSpecialChars);
        when(caseAuthService.checkBlackCase(caseNumberWithSpecialChars)).thenReturn(false);

        // Act
        boolean result = blackCaseInterceptor.preHandle(request, response, handler);

        // Assert
        assertTrue("应该能正确处理包含特殊字符的案件号", result);
        verify(caseAuthService, times(1)).checkBlackCase(caseNumberWithSpecialChars);
    }
}