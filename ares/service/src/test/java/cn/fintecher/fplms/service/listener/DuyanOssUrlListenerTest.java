package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DuyanOssUrlListenerTest {

    @Mock
    private CallRecordService callRecordService;
    @Mock
    private PlcCallRecordReposittory callRecordReposittory;


    @InjectMocks
    private DuyanOssUrlListener duyanOssUrlListener;

    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("serialId","123");
        body.put("callUuid","12312312312");

        body.put("ShOssUrl","URL/3333");





        String str = JSON.toJSONString(body);

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);

        PlcCallRecord plcCallRecord = new PlcCallRecord();

        when(callRecordReposittory.findByCallUuid(anyString())).thenReturn(plcCallRecord);

        when(callRecordReposittory.save(any())).thenReturn(null);

        doNothing().when(callRecordService).sendMqByRecordFileUrlCallBack(any(), anyString());


        duyanOssUrlListener.onMessage(message);

    }
}
