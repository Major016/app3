package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.dto.AIAssistMqDTO;
import cn.fintecher.fplms.service.service.AiAssistService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class AiAssistNoticeListenerTest {

    @Mock
    private AiAssistService mockAiAssistService;

    @InjectMocks
    private AiAssistNoticeListener aiAssistNoticeListenerUnderTest;

    @Test
    public void testOnMessage() {
        // Setup
        final MessageProperties messageProperties = new MessageProperties();
        messageProperties.setTimestamp(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        messageProperties.setMessageId("messageId");
        messageProperties.setUserId("userId");
        messageProperties.setReceivedUserId("receivedUserId");
        messageProperties.setAppId("appId");
        final Message message = new Message("{}".getBytes(), messageProperties);

        // Run the test
        aiAssistNoticeListenerUnderTest.onMessage(message);

    }
}
