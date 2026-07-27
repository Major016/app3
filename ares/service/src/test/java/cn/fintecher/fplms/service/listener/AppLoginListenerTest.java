package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AppLoginListenerTest {
    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private RedisTemplate<String,String> jsonRedisTemplate;

    @InjectMocks
    private AppLoginListener appLoginListener;


    @Test
    public void testonMessage(){
        Map<String,Object> body = new HashMap<>();
        body.put("serialId","123");
        Map<String,Object> result = new HashMap<>();
        result.put("uid","123");
        result.put("currentTime",new Date());
        body.put("result",result);

        String str = JSON.toJSONString(body);


        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);

//        when(jsonRedisTemplate.hasKey(any())).thenReturn(false);
        CaseInfo caseInfo = new CaseInfo();
        List<MsgNotice> msgNoticeList = Lists.newArrayList();
        MsgNotice msgNotice = new MsgNotice();
        msgNoticeList.add(msgNotice);
        caseInfo.setCaseNumber("12312312312312");
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setAssistCollectorId(2l);
        caseInfoRecord.setCurrentCollectorId(2l);
        caseInfoRecords.add(caseInfoRecord);
        caseInfo.setCaseInfoRecords(caseInfoRecords);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
//        when(caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq("123"))).thenReturn(Optional.of(caseInfo));
        when(jsonRedisTemplate.opsForValue()).thenReturn(valueOperations);
        //doNothing().when(valueOperations).set(anyString(),anyString(),anyLong(),TimeUnit.SECONDS);
        appLoginListener.onMessage(message);
    }




    @Test
    public void testMsgNoticeWapper() {


    }


}
