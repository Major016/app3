package cn.fintecher.fplms.service.listener;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import java.security.Principal;
@RunWith(MockitoJUnitRunner.class)
public class WebSocketListenerTest {
    @Mock
    private MsgNoticeService msgNoticeService;

    @InjectMocks
    private WebSocketListener webSocketListener;
    @Test
    public void testhandleSubscription(){

        Principal principal = new Principal() {
            @Override
            public String getName() {
                return null;
            }
        };
        Message<byte[]> message = new Message<byte[]>() {
            @Override
            public byte[] getPayload() {
                return new byte[0];
            }

            @Override
            public MessageHeaders getHeaders() {
                return null;
            }
        };
        SessionSubscribeEvent event = new SessionSubscribeEvent("111",message,principal);
        webSocketListener.handleSubscription(event);

    }

    @Test
    public void testhandleSubscriptionNoPrincipal(){

        Principal principal = new Principal() {
            @Override
            public String getName() {
                return "abc";
            }
        };
        Message<byte[]> message = new Message<byte[]>() {
            @Override
            public byte[] getPayload() {
                return new byte[0];
            }

            @Override
            public MessageHeaders getHeaders() {
                return null;
            }
        };
        SessionSubscribeEvent event = new SessionSubscribeEvent("111",message,principal);
        webSocketListener.handleSubscription(event);

    }


    @Test
    public void testhandleSubscriptionNoPrincipalUid(){

        Principal principal = new Principal() {
            @Override
            public String getName() {
                return "123";
            }
        };
        Message<byte[]> message = new Message<byte[]>() {
            @Override
            public byte[] getPayload() {
                return new byte[0];
            }

            @Override
            public MessageHeaders getHeaders() {
                return null;
            }
        };
        SessionSubscribeEvent event = new SessionSubscribeEvent("111",message,principal);
        webSocketListener.handleSubscription(event);

    }
}
