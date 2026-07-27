package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.SupplementSource;
import cn.fintecher.fplms.service.repository.PlcMobileOperationLogRepository;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
public class WorkPhoneShutDownOrRestartResultListenerTest {
    @Mock
    private PlcMobileOperationLogRepository plcMobileOperationLogRepository;

    @InjectMocks
    private WorkPhoneShutDownOrRestartResultListener workPhoneShutDownOrRestartResultListener;
    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("bizSerial","1222");
        body.put("scene", SupplementSource.COLLECTION.name());
        body.put("uid","1111");


        String str = JSON.toJSONString(body);

        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setMessageId("123");
        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),messageProperties);
        workPhoneShutDownOrRestartResultListener.onMessage(message);

    }
}
