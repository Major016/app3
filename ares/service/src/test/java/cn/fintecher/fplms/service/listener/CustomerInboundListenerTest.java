package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.data.redis.core.RedisTemplate;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomerInboundListenerTest {
    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private MsgNoticeService msgNoticeService;

    @Mock
    private RedisTemplate<String,String> jsonRedisTemplate;

    @InjectMocks
    private CustomerInboundListener customerInboundListener;


    @Test
    public void testonMessage(){
        Map<String,Object> body = new HashMap<>();
        body.put("serialId","123");
        body.put("uid","12312312312");
        body.put("releasedTime",new Date());

        String str = JSON.toJSONString(body);


        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("12312312312312");
        caseInfo.setCustomerName("tasfsd");
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setAssistCollectorId(2l);
        caseInfoRecord.setCurrentCollectorId(2l);
        caseInfoRecords.add(caseInfoRecord);
        caseInfo.setCaseInfoRecords(caseInfoRecords);
        when(caseInfoRepository.findByUid(anyString())).thenReturn(caseInfo);

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);



        customerInboundListener.onMessage(message);
    }
}
