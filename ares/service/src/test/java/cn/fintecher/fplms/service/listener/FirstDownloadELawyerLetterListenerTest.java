package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.dto.FirstDownloadELawyerLetterDto;
import cn.fintecher.fplms.service.service.FirstDownloadELawyerLetterService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.*;

public class FirstDownloadELawyerLetterListenerTest {
    @Mock
    FirstDownloadELawyerLetterService firstDownloadELawyerLetterService;
    @InjectMocks
    FirstDownloadELawyerLetterListener firstDownloadELawyerLetterListener;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testOnMessage() throws Exception {
        final MessageProperties messageProperties = new MessageProperties();
        messageProperties.setTimestamp(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        messageProperties.setMessageId("messageId");
        messageProperties.setUserId("userId");
        messageProperties.setReceivedUserId("receivedUserId");
        messageProperties.setAppId("appId");
        FirstDownloadELawyerLetterDto bo = FirstDownloadELawyerLetterDto.builder()
                .serial("20211122001_108030173")
                .uid("0acae93b-bbad-42f3-b23d-8d7b799f7421")
                .downloadTime(new Date())
                .sendTime(new Date()).build();
        String jsonString = JSONObject.toJSONString(bo);

        final Message message = new Message(jsonString.getBytes(), messageProperties);
        firstDownloadELawyerLetterListener.onMessage(message);
        verify(firstDownloadELawyerLetterService).mqSendNotice(any(FirstDownloadELawyerLetterDto.class));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme