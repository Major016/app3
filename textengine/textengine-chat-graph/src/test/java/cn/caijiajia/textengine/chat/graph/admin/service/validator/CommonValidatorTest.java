package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * CommonValidator 单元测试。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@RunWith(MockitoJUnitRunner.class)
public class CommonValidatorTest {

    @InjectMocks
    private CommonValidator commonValidator;

    /**
     * 测试前初始化。
     */
    @Before
    public void setUp() {
        // 清理线程本地变量
        ParameterThreadLocal.clear();
    }

    /**
     * 测试后清理。
     */
    @After
    public void tearDown() {
        // 清理线程本地变量，避免影响其他测试
        ParameterThreadLocal.clear();
    }

    /**
     * 测试 requireTenantCode 方法 - 设置租户编码后成功返回。
     * <p>
     * 前置条件：线程本地变量中设置了有效的租户编码。
     * 预期结果：方法返回设置的租户编码。
     */
    @Test
    public void testRequireTenantCode_Success() {
        // Given
        String expectedTenantCode = "TENANT_001";
        ParameterThreadLocal.setTenantCode(expectedTenantCode);

        // When
        String actualTenantCode = commonValidator.requireTenantCode();

        // Then
        assertEquals(expectedTenantCode, actualTenantCode);
    }

    /**
     * 测试 requireTenantCode 方法 - 未设置租户编码时抛出异常。
     * <p>
     * 前置条件：线程本地变量中未设置租户编码。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 TENANT_CODE_MISSING。
     */
    @Test
    public void testRequireTenantCode_Missing() {
        // Given - 不设置租户编码

        // When & Then
        try {
            commonValidator.requireTenantCode();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.TENANT_CODE_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireTenantCode 方法 - 租户编码为空字符串时抛出异常。
     * <p>
     * 前置条件：线程本地变量中设置了空字符串租户编码。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 TENANT_CODE_MISSING。
     */
    @Test
    public void testRequireTenantCode_EmptyString() {
        // Given
        ParameterThreadLocal.setTenantCode("");

        // When & Then
        try {
            commonValidator.requireTenantCode();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.TENANT_CODE_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireTenantCode 方法 - 租户编码为空白字符串时抛出异常。
     * <p>
     * 前置条件：线程本地变量中设置了仅包含空格的租户编码。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 TENANT_CODE_MISSING。
     */
    @Test
    public void testRequireTenantCode_BlankString() {
        // Given
        ParameterThreadLocal.setTenantCode("   ");

        // When & Then
        try {
            commonValidator.requireTenantCode();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.TENANT_CODE_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireOperator 方法 - 设置用户后成功返回。
     * <p>
     * 前置条件：线程本地变量中设置了有效的操作用户名。
     * 预期结果：方法返回设置的用户名。
     */
    @Test
    public void testRequireOperator_Success() {
        // Given
        String expectedOperator = "张三";
        ParameterThreadLocal.setName(expectedOperator);

        // When
        String actualOperator = commonValidator.requireOperator();

        // Then
        assertEquals(expectedOperator, actualOperator);
    }

    /**
     * 测试 requireOperator 方法 - 未设置用户时抛出异常。
     * <p>
     * 前置条件：线程本地变量中未设置操作用户名。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 USER_INFO_MISSING。
     */
    @Test
    public void testRequireOperator_Missing() {
        // Given - 不设置操作用户

        // When & Then
        try {
            commonValidator.requireOperator();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.USER_INFO_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireOperator 方法 - 用户名为空字符串时抛出异常。
     * <p>
     * 前置条件：线程本地变量中设置了空字符串用户名。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 USER_INFO_MISSING。
     */
    @Test
    public void testRequireOperator_EmptyString() {
        // Given
        ParameterThreadLocal.setName("");

        // When & Then
        try {
            commonValidator.requireOperator();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.USER_INFO_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireOperator 方法 - 用户名为空白字符串时抛出异常。
     * <p>
     * 前置条件：线程本地变量中设置了仅包含空格的用户名。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 USER_INFO_MISSING。
     */
    @Test
    public void testRequireOperator_BlankString() {
        // Given
        ParameterThreadLocal.setName("   ");

        // When & Then
        try {
            commonValidator.requireOperator();
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.USER_INFO_MISSING.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireOperator 方法 - 用户名包含前后空格时返回去除空格后的值。
     * <p>
     * 前置条件：线程本地变量中设置了包含前后空格的用户名。
     * 预期结果：方法返回去除前后空格后的用户名。
     */
    @Test
    public void testRequireOperator_TrimSpaces() {
        // Given
        ParameterThreadLocal.setName("  张三  ");

        // When
        String actualOperator = commonValidator.requireOperator();

        // Then
        assertEquals("张三", actualOperator);
    }
}
