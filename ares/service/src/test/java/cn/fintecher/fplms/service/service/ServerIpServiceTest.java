package cn.fintecher.fplms.service.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.mockito.Mockito.when;

/**
 * @author
 */
public class ServerIpServiceTest {
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @InjectMocks
    ServerIpService serverIpService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIsExistsServerIp() throws Exception {
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        boolean result = serverIpService.isExistsServerIp("ip");
    }

    @Test
    public void testGetServerIpKey() throws Exception {
        String result = serverIpService.getServerIpKey("ip");
    }
}