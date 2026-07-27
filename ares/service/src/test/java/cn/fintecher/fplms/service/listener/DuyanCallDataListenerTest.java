package cn.fintecher.fplms.service.listener;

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
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DuyanCallDataListenerTest {
    @Mock
    private CaseFollowupRecordHistoryRepository caseFollowupRecordHistoryRepository;
    @Mock
    private CallRecordService callRecordService;

    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Mock
    private PersonalContactRepository personalContactRepository;
    @Mock
    private PlcUserAgentInfoRepository plcUserAgentInfoRepository;

    @Mock
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DuyanCallDataListener duyanCallDataListener;

    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("serialId","123");
        body.put("uid","12312312312");
        body.put("releasedTime",new Date());
        body.put("requestChannel","ZFB_MINI_LOGIN");
        body.put("outCome","FAIL");
        body.put("call_time", DateUtil.current()+"");
        body.put("answered_time", DateUtil.current()+"");
        body.put("hangup_time", DateUtil.current()+"");



        Map<String,String> vars = new HashMap<>();
        vars.put("U_TAG","{\"callId\":\"1111\",\"contId\":111}");
        body.put("vars",vars);
        String str = JSON.toJSONString(body);

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);

        PlcCallRecord plcCallRecord = new PlcCallRecord();
        when(plcCallRecordReposittory.findByCallId(anyString())).thenReturn(null);
        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("13761036955");
        personalContact.setCaseNumber("123232");
        when(personalContactRepository.findById(anyLong())).thenReturn(Optional.of(personalContact));
        PlcUserAgentInfo plcUserAgentInfo = new PlcUserAgentInfo();
        User user = new User();

        when(plcCallRecordReposittory.save(any())).thenReturn(null);
        BooleanBuilder builder = new BooleanBuilder();


        duyanCallDataListener.onMessage(message);

    }
}
