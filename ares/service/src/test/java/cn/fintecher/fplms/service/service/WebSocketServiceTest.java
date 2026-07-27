package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.utils.Constants;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;


/**
 * websocket
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class WebSocketServiceTest {
    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;
    @Mock
    private HashOperations<String, Object, Object> mockValueOps;
    @Mock
    private WebSocketSession webSocketSession;
    @Mock
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    private ServerIpService serverIpService;

    @InjectMocks
    private WebSocketService webSocketService;

    private WebSocketMessage<String> message;

    @Before
    public void setUp() {
        message = new WebSocketMessage<>();
        message.setData("report.export");
        message.setMessageType(MessageType.TASK_BOX);
        message.setMsgId(1L);
    }

    @Test
    public void testSendMessageLocal() {
        // Arrange
        Long userId = 1L;
        Map<String, String> map = new HashMap<>();
        map.put("ip", "127.0.0.1");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        when(mockValueOps.hasKey("userId:webSocketSession:", userId.toString())).thenReturn(true);
        when(mockValueOps.get("userId:webSocketSession:", userId.toString())).thenReturn(webSocketSession);
        when(mockValueOps.get(Constants.USER_NOTICE_REDIS, userId.toString())).thenReturn(map);
        // Act
        webSocketService.sendMessage(userId, message);

        // Assert
    }

    @Test
    public void testSendMessageLocalRemote() {
        // Arrange
        Long userId = 1L;
        Map<String, String> map = new HashMap<>();
        map.put("ip", "192.168.1.1");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        when(mockValueOps.hasKey("userId:webSocketSession:", userId.toString())).thenReturn(true);
        when(mockValueOps.get("userId:webSocketSession:", userId.toString())).thenReturn(webSocketSession);
        when(mockValueOps.get(Constants.USER_NOTICE_REDIS, userId.toString())).thenReturn(map);
        when(serverIpService.isExistsServerIp("192.168.1.1")).thenReturn(true);
        // Act
        webSocketService.sendMessage(userId, message);

        // Assert
    }

    @Test
    public void testSendMessageScheduledLocal() {
        // Arrange
        Long userId = 1L;
        Map<String, String> map = new HashMap<>();
        map.put("ip", "127.0.0.1");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        when(mockValueOps.hasKey("userId:webSocketSession:", userId.toString())).thenReturn(true);
        when(mockValueOps.get("userId:webSocketSession:", userId.toString())).thenReturn(webSocketSession);
        when(mockValueOps.get(Constants.USER_NOTICE_REDIS, userId.toString())).thenReturn(map);
        // Act
        webSocketService.sendMessageScheduled(userId, message);

        // Assert
    }

    @Test
    public void testSendMessageScheduledRemote() {
        // Arrange
        Long userId = 1L;
        Map<String, String> map = new HashMap<>();
        map.put("ip", "192.168.1.1");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        when(mockValueOps.hasKey("userId:webSocketSession:", userId.toString())).thenReturn(true);
        when(mockValueOps.get("userId:webSocketSession:", userId.toString())).thenReturn(webSocketSession);
        when(mockValueOps.get(Constants.USER_NOTICE_REDIS, userId.toString())).thenReturn(map);
        when(serverIpService.isExistsServerIp("192.168.1.1")).thenReturn(true);
        // Act
        webSocketService.sendMessageScheduled(userId, message);

        // Assert
    }

    @Test
    public void testSendMessageToAll() {
        // Arrange
        Map<Object, Object> webSocketSession = new HashMap<>();
        webSocketSession.put("1L", "test");
        // when
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(mockValueOps);
        when(mockValueOps.entries("userId:webSocketSession:")).thenReturn(webSocketSession);
        // Act
        webSocketService.sendMessageToAll(message);

        // Assert
    }
}
