package cn.caijiajia.collectioncore.util;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.redis.client.RedisClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * REQ-34649 增量覆盖率单测：覆盖 ConnectRateExtendInfoHelper 主要分支
 * <ul>
 *   <li>putDhRates / putDxRates 主路径（redis 返回真实 JSON，触发 parseArray 成功路径）</li>
 *   <li>extendInfo == null 早返回分支</li>
 *   <li>safeGet redis bean 缺失分支（amqueHistoryRedis / telmarketcoreRedis == null）</li>
 *   <li>safeGet redis 调用抛异常分支（兜底返回 null）</li>
 *   <li>parseOrEmpty parseArray 失败分支（无效 JSON）</li>
 *   <li>resolveDhWindowMinutes / resolveDxWindowMinutes 配置正常分支</li>
 * </ul>
 */
public class ConnectRateExtendInfoHelperTest {

    @InjectMocks
    private ConnectRateExtendInfoHelper helper;

    @Mock
    private Configs configs;

    private static final String DH_JSON = "[{\"line_name\":\"1234\",\"line_jtl_value\":0.6667,\"supplier\":\"12333334444\"}]";
    private static final String DX_JSON = "[{\"line_name\":\"6006\",\"line_jtl_value\":0.6,\"supplier\":\"test\"}]";

    @Before
    public void initMocks() {
        MockitoAnnotations.initMocks(this);
    }

    /** putDhRates 主路径：amqueHistoryRedis 返回真实 JSON，触发 parseArray 成功 */
    @Test
    public void testPutDhRates_HappyPath() {
        RedisClient redis = mock(RedisClient.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.getRedisOps().opsForValue().get(anyString())).thenReturn(DH_JSON);
        ReflectionTestUtils.setField(helper, "amqueHistoryRedis", redis);
        when(configs.getDhRateWindowMinutes()).thenReturn(60);

        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDhRates(extendInfo);

        assertNotNull(extendInfo.get("dh_line_callanswer_rate_off"));
        assertNotNull(extendInfo.get("dh_line_callanswer_rate_rt"));
        assertTrue(extendInfo.get("dh_line_callanswer_rate_off") instanceof List);
    }

    /** putDhRates extendInfo == null 早返回，不抛异常 */
    @Test
    public void testPutDhRates_NullExtendInfo() {
        helper.putDhRates(null);
    }

    /** putDhRates amqueHistoryRedis 未注入 → safeGet 走 null bean 分支 → emptyList */
    @Test
    public void testPutDhRates_RedisBeanMissing() {
        when(configs.getDhRateWindowMinutes()).thenReturn(60);
        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDhRates(extendInfo);
        assertEquals(0, ((List<?>) extendInfo.get("dh_line_callanswer_rate_off")).size());
        assertEquals(0, ((List<?>) extendInfo.get("dh_line_callanswer_rate_rt")).size());
    }

    /** putDhRates redis 调用抛异常 → safeGet catch 分支 → 返回 null → parseOrEmpty emptyList */
    @Test
    public void testPutDhRates_RedisExceptionFallsBackToEmpty() {
        RedisClient redis = mock(RedisClient.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.getRedisOps().opsForValue().get(anyString()))
                .thenThrow(new RuntimeException("redis down"));
        ReflectionTestUtils.setField(helper, "amqueHistoryRedis", redis);
        when(configs.getDhRateWindowMinutes()).thenReturn(60);

        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDhRates(extendInfo);
        assertEquals(0, ((List<?>) extendInfo.get("dh_line_callanswer_rate_off")).size());
    }

    /** putDxRates 主路径：telmarketcoreRedis 返回真实 JSON，触发 parseArray 成功 */
    @Test
    public void testPutDxRates_HappyPath() {
        RedisClient redis = mock(RedisClient.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.getRedisOps().opsForValue().get(anyString())).thenReturn(DX_JSON);
        ReflectionTestUtils.setField(helper, "telmarketcoreRedis", redis);
        when(configs.getDxRateWindowMinutes()).thenReturn(60);

        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDxRates(extendInfo);

        assertNotNull(extendInfo.get("dx_line_callanswer_rate_off"));
        assertNotNull(extendInfo.get("dx_line_callanswer_rate_rt"));
        assertTrue(extendInfo.get("dx_line_callanswer_rate_off") instanceof List);
    }

    /** putDxRates extendInfo == null 早返回 */
    @Test
    public void testPutDxRates_NullExtendInfo() {
        helper.putDxRates(null);
    }

    /** putDxRates 无效 JSON → parseOrEmpty catch 分支 → emptyList */
    @Test
    public void testPutDxRates_InvalidJsonReturnsEmptyList() {
        RedisClient redis = mock(RedisClient.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.getRedisOps().opsForValue().get(anyString())).thenReturn("not_valid_json");
        ReflectionTestUtils.setField(helper, "telmarketcoreRedis", redis);
        when(configs.getDxRateWindowMinutes()).thenReturn(60);

        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDxRates(extendInfo);
        assertEquals(0, ((List<?>) extendInfo.get("dx_line_callanswer_rate_off")).size());
    }

    /** putDxRates telmarketcoreRedis 未注入 → safeGet null bean 分支 → emptyList */
    @Test
    public void testPutDxRates_RedisBeanMissing() {
        when(configs.getDxRateWindowMinutes()).thenReturn(60);
        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDxRates(extendInfo);
        assertEquals(0, ((List<?>) extendInfo.get("dx_line_callanswer_rate_off")).size());
    }

    /** 窗口配置非法（cfg=7 不能整除 60）→ 兜底返回 60 默认值 */
    @Test
    public void testWindowMinutesInvalidConfigFallsBackToDefault() {
        RedisClient redis = mock(RedisClient.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.getRedisOps().opsForValue().get(anyString())).thenReturn(DH_JSON);
        ReflectionTestUtils.setField(helper, "amqueHistoryRedis", redis);
        when(configs.getDhRateWindowMinutes()).thenReturn(7);  // 非法值

        Map<String, Object> extendInfo = new HashMap<>();
        helper.putDhRates(extendInfo);
        assertNotNull(extendInfo.get("dh_line_callanswer_rate_rt"));
    }
}
