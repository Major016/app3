package cn.fintecher.fplms.service.config;

import cn.fintecher.fplms.common.utils.Constants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SocketManagerTest {
    @Mock
    private HashOperations<String, Object, Object> mockValueOps;
    @Mock
    private WebSocketSession webSocketSession;
    @Mock
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @InjectMocks
    private SocketManager socketManager;

    @Test
    public void add() {
        // Arrange
        Long userId = 1L;
        Map<String, String> map = new HashMap<>();
        map.put("ip", "127.0.0.1");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        // Act
        socketManager.add(userId.toString(), webSocketSession, jacksonObjectRedisTemplate, "8080");

        // when
        when(jacksonObjectRedisTemplate.hasKey(Constants.USER_NOTICE_REDIS)).thenReturn(false);
        // Act
        socketManager.add(userId.toString(), webSocketSession, jacksonObjectRedisTemplate, "8080");
    }

}