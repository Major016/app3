package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.common.model.WebSocketMessage;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class MessagePushServiceTest {
    @Mock
    WssPushStrategy wssPushStrategy;
    @InjectMocks
    MessagePushService messagePushService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testPushMsg() throws Exception {
        messagePushService.pushMsg(Long.valueOf(1), new WebSocketMessage());
        verify(wssPushStrategy).push(anyLong(), any(WebSocketMessage.class));
    }
}