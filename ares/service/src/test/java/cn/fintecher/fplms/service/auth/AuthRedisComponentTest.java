package cn.fintecher.fplms.service.auth;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class AuthRedisComponentTest {
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    ValueOperations<String, Object> mockValueOps;
    @InjectMocks
    AuthRedisComponent authRedisComponent;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSetDataToRedis() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        authRedisComponent.setDataToRedis("key", "value");
    }

    @Test
    public void testSetDataToRedis2() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        authRedisComponent.setDataToRedis("key", new HashMap<String, Object>() {{
            put("value", "value");
        }});
    }

    @Test
    public void testGetDataByRedis() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        String result = authRedisComponent.getDataByRedis("key");
    }

    @Test
    public void testGetDataLikeByRedis() throws Exception {
        Set<String> keys = new HashSet<>(Arrays.asList("replaceMeWithExpectedResult"));
        when(jacksonObjectRedisTemplate.keys(anyString())).thenReturn(keys);

        String result = authRedisComponent.getDataLikeByRedis("key");
    }

    @Test
    public void testGetDataTimeByRedis() throws Exception {
        when(jacksonObjectRedisTemplate.getExpire(anyString(), any(TimeUnit.class))).thenReturn(Long.valueOf(1));

        Long result = authRedisComponent.getDataTimeByRedis("key");
        Assert.assertEquals(Long.valueOf(1), result);
    }

    @Test
    public void testDeleteKey() throws Exception {
        when(jacksonObjectRedisTemplate.delete(anyString())).thenReturn(Boolean.TRUE);

        authRedisComponent.deleteKey("key");
    }

    @Test
    public void testHasKey() throws Exception {
        when(jacksonObjectRedisTemplate.hasKey(anyString())).thenReturn(Boolean.TRUE);

        Boolean result = authRedisComponent.hasKey("key");
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testGetValue() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        String result = authRedisComponent.getValue("key");
        Assert.assertEquals(null, result);
    }

    @Test
    public void testGetObjValue() throws Exception {
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        Object result = authRedisComponent.getObjValue("key");
        Assert.assertEquals(null, result);
    }
}