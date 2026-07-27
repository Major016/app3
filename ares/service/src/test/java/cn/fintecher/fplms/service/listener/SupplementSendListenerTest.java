package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.SupplementSource;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcUserSupplement;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserSupplementRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SupplementSendListenerTest {

    @Mock
    private UserSupplementRepository userSupplementRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private MsgNoticeService msgNoticeService;



    @InjectMocks
    private SupplementSendListener supplementSendListener;


    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("bizSerial","1222");
        body.put("scene", SupplementSource.COLLECTION.name());
        body.put("uid","1111");


        String str = JSON.toJSONString(body);

        PlcUserSupplement supplement = new PlcUserSupplement();

        when(userSupplementRepository.findByBizSerial(anyString())).thenReturn(supplement);
        CaseInfo caseInfo = new CaseInfo();
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setAssistCollectorId(2l);
        caseInfoRecord.setCurrentCollectorId(2l);
        List<CaseInfoRecord> list = new ArrayList();
        list.add(caseInfoRecord);
        caseInfo.setCaseInfoRecords(list);
        when(caseInfoRepository.findByUid(anyString())).thenReturn(caseInfo);
        doNothing().when(msgNoticeService).saveMsgNotice(any());

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);


        supplementSendListener.onMessage(message);
    }
}
