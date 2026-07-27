package cn.fintecher.fplms.service.listener;


import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LightAssetListenerTest {
    @Mock
    private MsgNoticeRepository msgNoticeRepository;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private MsgNoticeService msgNoticeService;


    @InjectMocks
    private LightAssetListener lightAssetListener;


    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("assetType","LIGHT_ASSET");
        body.put("taskType","LEND_SUCCESS");
        body.put("uid","123456");


        String str = JSON.toJSONString(body);
        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(2l);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("1111");
        caseInfoRecord.setCaseInfo(caseInfo);
        when(caseInfoRecordRepository.findCaseInfoRecordByUid(anyString())).thenReturn(caseInfoRecord);


        lightAssetListener.onMessage(message);
    }
}
