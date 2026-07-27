package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.SupplementSource;
import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkPhoneSmsListenerTest {
    @Mock
    private SmsRecordRepository smsRecordRepository;

    @InjectMocks
    private WorkPhoneSmsListener workPhoneSmsListener;

    @Test
    public void testonMessage(){
        Map<String,Object> body = new HashMap<>();
        body.put("msgId","123");
        body.put("scene", SupplementSource.COLLECTION.name());
        body.put("uid","1111");
        body.put("isSend",1);


        String str = JSON.toJSONString(body);

        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setMessageId("123");
        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),messageProperties);
        SmsRecord smsRecord = new SmsRecord();
        smsRecord.setSmsStatus(2);
        Iterable<SmsRecord> iterable = Arrays.asList(smsRecord);
        when(smsRecordRepository.findAll(QSmsRecord.smsRecord.bizNo.eq("123"))).thenReturn(iterable);
        workPhoneSmsListener.onMessage(message);


    }
}
