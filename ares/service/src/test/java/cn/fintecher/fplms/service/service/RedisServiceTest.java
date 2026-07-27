package cn.fintecher.fplms.service.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;

import static org.mockito.Mockito.when;

/**
 * @author
 */
public class RedisServiceTest {
    @Mock
    RedisTemplate<String, String> jsonRedisTemplate;
    @InjectMocks
    RedisService redisService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetObjectByKey() throws Exception {
        when(jsonRedisTemplate.opsForValue()).thenReturn(null);

        Object result = redisService.getObjectByKey("key");
    }
}