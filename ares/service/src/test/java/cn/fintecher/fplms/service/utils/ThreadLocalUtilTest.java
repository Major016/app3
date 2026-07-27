package cn.fintecher.fplms.service.utils;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * ThreadLocalUtil 单元测试
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class ThreadLocalUtilTest {

    private static final String ORIGINAL_UID = "original-uid-123";
    private static final String NEW_UID = "new-uid-456";
    private static final Integer ORIGINAL_TIMEOUT = 5000;
    private static final Integer NEW_TIMEOUT = 2000;

    @Before
    public void setUp() {
        // 清理 ThreadLocal，避免测试间相互影响
        ParameterThreadLocal.setUid(null);
        HttpClientThreadLocal.setReadTimeout(null);
        HttpClientThreadLocal.setConnectTimeout(null);
    }

    @After
    public void tearDown() {
        // 清理 ThreadLocal，避免内存泄漏
        ParameterThreadLocal.setUid(null);
        HttpClientThreadLocal.setReadTimeout(null);
        HttpClientThreadLocal.setConnectTimeout(null);
    }

    /**
     * 测试场景：wrapperUserUid 正常执行
     * 预期结果：
     * 1. Callable 正确执行并返回结果
     * 2. 执行期间 userUid 被正确设置
     * 3. 执行完成后 userUid 恢复原值
     */
    @Test
    public void testWrapperUserUidWhenNormalExecutionThenRestoreOriginalValue() throws Exception {
        // 设置原始 uid
        ParameterThreadLocal.setUid(ORIGINAL_UID);

        // 记录执行期间的 uid
        AtomicReference<String> uidDuringExecution = new AtomicReference<>();

        // 执行 wrapper
        String result = ThreadLocalUtil.wrapperUserUid(() -> {
            uidDuringExecution.set(ParameterThreadLocal.getUid());
            return "success";
        }, NEW_UID);

        // 验证
        assertEquals("返回值应该正确", "success", result);
        assertEquals("执行期间 uid 应该是新值", NEW_UID, uidDuringExecution.get());
        assertEquals("执行完成后 uid 应该恢复原值", ORIGINAL_UID, ParameterThreadLocal.getUid());
    }

    /**
     * 测试场景：wrapperUserUid 执行时原 uid 为 null
     * 预期结果：执行完成后 uid 恢复为 null
     */
    @Test
    public void testWrapperUserUidWhenOriginalUidIsNullThenRestoreToNull() throws Exception {
        // 原始 uid 为 null
        ParameterThreadLocal.setUid(null);

        String result = ThreadLocalUtil.wrapperUserUid(() -> {
            assertNotNull("执行期间 uid 应该不为 null", ParameterThreadLocal.getUid());
            return "success";
        }, NEW_UID);

        assertEquals("返回值应该正确", "success", result);
        assertNull("执行完成后 uid 应该恢复为 null", ParameterThreadLocal.getUid());
    }

    /**
     * 测试场景：wrapperUserUid 执行时抛出异常
     * 预期结果：
     * 1. 异常向上传播
     * 2. uid 仍然恢复原值
     */
    @Test
    public void testWrapperUserUidWhenExceptionThrownThenRestoreOriginalValue() {
        ParameterThreadLocal.setUid(ORIGINAL_UID);

        try {
            ThreadLocalUtil.wrapperUserUid(() -> {
                assertEquals("执行期间 uid 应该是新值", NEW_UID, ParameterThreadLocal.getUid());
                throw new RuntimeException("Test exception");
            }, NEW_UID);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals("异常消息应该匹配", "Test exception", e.getMessage());
        }

        // 即使抛出异常，uid 也应该恢复
        assertEquals("抛出异常后 uid 应该恢复原值", ORIGINAL_UID, ParameterThreadLocal.getUid());
    }

    /**
     * 测试场景：wrapperUserUidAndTimeOut 正常执行
     * 预期结果：
     * 1. Callable 正确执行并返回结果
     * 2. 执行期间 userUid 和超时时间被正确设置
     * 3. 执行完成后所有值恢复原值
     */
    @Test
    public void testWrapperUserUidAndTimeOutWhenNormalExecutionThenRestoreAllValues() throws Exception {
        // 设置原始值
        ParameterThreadLocal.setUid(ORIGINAL_UID);
        HttpClientThreadLocal.setReadTimeout(ORIGINAL_TIMEOUT);
        HttpClientThreadLocal.setConnectTimeout(ORIGINAL_TIMEOUT);

        // 记录执行期间的值
        AtomicReference<String> uidDuringExecution = new AtomicReference<>();
        AtomicReference<Integer> readTimeoutDuringExecution = new AtomicReference<>();
        AtomicReference<Integer> connectTimeoutDuringExecution = new AtomicReference<>();

        // 执行 wrapper
        String result = ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> {
            uidDuringExecution.set(ParameterThreadLocal.getUid());
            readTimeoutDuringExecution.set(HttpClientThreadLocal.getReadTimeout());
            connectTimeoutDuringExecution.set(HttpClientThreadLocal.getConnectTimeout());
            return "success";
        }, NEW_UID, NEW_TIMEOUT);

        // 验证
        assertEquals("返回值应该正确", "success", result);
        assertEquals("执行期间 uid 应该是新值", NEW_UID, uidDuringExecution.get());
        assertEquals("执行期间 readTimeout 应该是新值", NEW_TIMEOUT, readTimeoutDuringExecution.get());
        assertEquals("执行期间 connectTimeout 应该是新值", NEW_TIMEOUT, connectTimeoutDuringExecution.get());

        assertEquals("执行完成后 uid 应该恢复原值", ORIGINAL_UID, ParameterThreadLocal.getUid());
        assertEquals("执行完成后 readTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
        assertEquals("执行完成后 connectTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：wrapperUserUidAndTimeOut 执行时原值为 null
     * 预期结果：执行完成后所有值恢复为 null
     */
    @Test
    public void testWrapperUserUidAndTimeOutWhenOriginalValuesAreNullThenRestoreToNull() throws Exception {
        // 原始值都为 null
        ParameterThreadLocal.setUid(null);
        HttpClientThreadLocal.setReadTimeout(null);
        HttpClientThreadLocal.setConnectTimeout(null);

        String result = ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> {
            assertEquals("执行期间 uid 应该是新值", NEW_UID, ParameterThreadLocal.getUid());
            assertEquals("执行期间 readTimeout 应该是新值", NEW_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
            assertEquals("执行期间 connectTimeout 应该是新值", NEW_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
            return "success";
        }, NEW_UID, NEW_TIMEOUT);

        assertEquals("返回值应该正确", "success", result);
        assertNull("执行完成后 uid 应该恢复为 null", ParameterThreadLocal.getUid());
        assertNull("执行完成后 readTimeout 应该恢复为 null", HttpClientThreadLocal.getReadTimeout());
        assertNull("执行完成后 connectTimeout 应该恢复为 null", HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：wrapperUserUidAndTimeOut 执行时抛出异常
     * 预期结果：
     * 1. 异常向上传播
     * 2. 所有值仍然恢复原值
     */
    @Test
    public void testWrapperUserUidAndTimeOutWhenExceptionThrownThenRestoreAllValues() {
        ParameterThreadLocal.setUid(ORIGINAL_UID);
        HttpClientThreadLocal.setReadTimeout(ORIGINAL_TIMEOUT);
        HttpClientThreadLocal.setConnectTimeout(ORIGINAL_TIMEOUT);

        try {
            ThreadLocalUtil.wrapperUserUidAndTimeOut(() -> {
                assertEquals("执行期间 uid 应该是新值", NEW_UID, ParameterThreadLocal.getUid());
                throw new RuntimeException("Test exception");
            }, NEW_UID, NEW_TIMEOUT);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals("异常消息应该匹配", "Test exception", e.getMessage());
        }

        // 即使抛出异常，所有值也应该恢复
        assertEquals("抛出异常后 uid 应该恢复原值", ORIGINAL_UID, ParameterThreadLocal.getUid());
        assertEquals("抛出异常后 readTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
        assertEquals("抛出异常后 connectTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：wrapperTimeOut 正常执行
     * 预期结果：
     * 1. Callable 正确执行并返回结果
     * 2. 执行期间超时时间被正确设置
     * 3. 执行完成后超时时间恢复原值
     */
    @Test
    public void testWrapperTimeOutWhenNormalExecutionThenRestoreTimeoutValues() throws Exception {
        // 设置原始超时时间
        HttpClientThreadLocal.setReadTimeout(ORIGINAL_TIMEOUT);
        HttpClientThreadLocal.setConnectTimeout(ORIGINAL_TIMEOUT);

        // 记录执行期间的值
        AtomicReference<Integer> readTimeoutDuringExecution = new AtomicReference<>();
        AtomicReference<Integer> connectTimeoutDuringExecution = new AtomicReference<>();

        // 执行 wrapper
        Integer result = ThreadLocalUtil.wrapperTimeOut(() -> {
            readTimeoutDuringExecution.set(HttpClientThreadLocal.getReadTimeout());
            connectTimeoutDuringExecution.set(HttpClientThreadLocal.getConnectTimeout());
            return 42;
        }, NEW_TIMEOUT);

        // 验证
        assertEquals("返回值应该正确", Integer.valueOf(42), result);
        assertEquals("执行期间 readTimeout 应该是新值", NEW_TIMEOUT, readTimeoutDuringExecution.get());
        assertEquals("执行期间 connectTimeout 应该是新值", NEW_TIMEOUT, connectTimeoutDuringExecution.get());

        assertEquals("执行完成后 readTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
        assertEquals("执行完成后 connectTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：wrapperTimeOut 执行时原超时时间为 null
     * 预期结果：执行完成后超时时间恢复为 null
     */
    @Test
    public void testWrapperTimeOutWhenOriginalTimeoutIsNullThenRestoreToNull() throws Exception {
        // 原始超时时间为 null
        HttpClientThreadLocal.setReadTimeout(null);
        HttpClientThreadLocal.setConnectTimeout(null);

        Boolean result = ThreadLocalUtil.wrapperTimeOut(() -> {
            assertNotNull("执行期间 readTimeout 应该不为 null", HttpClientThreadLocal.getReadTimeout());
            assertNotNull("执行期间 connectTimeout 应该不为 null", HttpClientThreadLocal.getConnectTimeout());
            return true;
        }, NEW_TIMEOUT);

        assertTrue("返回值应该为 true", result);
        assertNull("执行完成后 readTimeout 应该恢复为 null", HttpClientThreadLocal.getReadTimeout());
        assertNull("执行完成后 connectTimeout 应该恢复为 null", HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：wrapperTimeOut 执行时抛出异常
     * 预期结果：
     * 1. 异常向上传播
     * 2. 超时时间仍然恢复原值
     */
    @Test
    public void testWrapperTimeOutWhenExceptionThrownThenRestoreTimeoutValues() {
        HttpClientThreadLocal.setReadTimeout(ORIGINAL_TIMEOUT);
        HttpClientThreadLocal.setConnectTimeout(ORIGINAL_TIMEOUT);

        try {
            ThreadLocalUtil.wrapperTimeOut(() -> {
                assertEquals("执行期间 readTimeout 应该是新值", NEW_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
                throw new RuntimeException("Test exception");
            }, NEW_TIMEOUT);
            fail("应该抛出异常");
        } catch (Exception e) {
            assertEquals("异常消息应该匹配", "Test exception", e.getMessage());
        }

        // 即使抛出异常，超时时间也应该恢复
        assertEquals("抛出异常后 readTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
        assertEquals("抛出异常后 connectTimeout 应该恢复原值", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
    }

    /**
     * 测试场景：嵌套调用 wrapperUserUid
     * 预期结果：每层都正确恢复值
     */
    @Test
    public void testNestedWrapperUserUidThenEachLevelRestoresCorrectly() throws Exception {
        ParameterThreadLocal.setUid("level-0");

        String result = ThreadLocalUtil.wrapperUserUid(() -> {
            assertEquals("第一层 uid", "level-1", ParameterThreadLocal.getUid());

            String innerResult = ThreadLocalUtil.wrapperUserUid(() -> {
                assertEquals("第二层 uid", "level-2", ParameterThreadLocal.getUid());
                return "inner-success";
            }, "level-2");

            // 内层执行完，应该恢复到第一层
            assertEquals("返回第一层后 uid", "level-1", ParameterThreadLocal.getUid());
            return innerResult;
        }, "level-1");

        assertEquals("返回值应该正确", "inner-success", result);
        assertEquals("返回最外层后 uid", "level-0", ParameterThreadLocal.getUid());
    }

    /**
     * 测试场景：测试返回不同类型的值
     * 预期结果：所有类型都能正确返回
     */
    @Test
    public void testWrapperUserUidWithDifferentReturnTypesThenAllTypesWorkCorrectly() throws Exception {
        // Integer
        Integer intResult = ThreadLocalUtil.wrapperUserUid(() -> 123, NEW_UID);
        assertEquals(Integer.valueOf(123), intResult);

        // String
        String strResult = ThreadLocalUtil.wrapperUserUid(() -> "test", NEW_UID);
        assertEquals("test", strResult);

        // Boolean
        Boolean boolResult = ThreadLocalUtil.wrapperUserUid(() -> true, NEW_UID);
        assertTrue(boolResult);

        // null
        Object nullResult = ThreadLocalUtil.wrapperUserUid(() -> null, NEW_UID);
        assertNull(nullResult);
    }

    /**
     * 测试场景：测试超时时间为 0 的情况
     * 预期结果：能够正确设置和恢复
     */
    @Test
    public void testWrapperTimeOutWithZeroTimeoutThenWorkCorrectly() throws Exception {
        HttpClientThreadLocal.setReadTimeout(ORIGINAL_TIMEOUT);
        HttpClientThreadLocal.setConnectTimeout(ORIGINAL_TIMEOUT);

        String result = ThreadLocalUtil.wrapperTimeOut(() -> {
            assertEquals("执行期间 readTimeout 应该是 0", Integer.valueOf(0), HttpClientThreadLocal.getReadTimeout());
            assertEquals("执行期间 connectTimeout 应该是 0", Integer.valueOf(0), HttpClientThreadLocal.getConnectTimeout());
            return "success";
        }, 0);

        assertEquals("返回值应该正确", "success", result);
        assertEquals("执行完成后 readTimeout 应该恢复", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getReadTimeout());
        assertEquals("执行完成后 connectTimeout 应该恢复", ORIGINAL_TIMEOUT, HttpClientThreadLocal.getConnectTimeout());
    }
}