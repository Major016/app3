package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.LoginTypeConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class CustomerLoginListenerTest {
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private RepayResultListener repayResultListener;

    @Mock
    private MsgNoticeRepository msgNoticeRepository;

    @Mock
    private SwitchConfigs switchConfigs;

    @Mock
    private Configs configs;

    @Mock
    private MsgNoticeService msgNoticeService;

    @InjectMocks
    private CustomerLoginListener customerLoginListener;


    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        body.put("serialId","123");
        body.put("uid","12312312312");
        body.put("releasedTime",new Date());
        body.put("requestChannel","ZFB_MINI_LOGIN");
        String str = JSON.toJSONString(body);

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);

        when(switchConfigs.getAresSendMessageSwitch()).thenReturn(1);

        List<LoginTypeConfig> loginTypes= new ArrayList<>();
        LoginTypeConfig loginType = new LoginTypeConfig();
        loginType.setRequestChannel("ZFB_MINI_LOGIN");
        loginType.setChannelName("支付宝小程序");
        loginType.setMsgCode("ZFB_MINI_LOGIN");
        loginTypes.add(loginType);
        when(configs.getAresMiniProgramLoginType()).thenReturn(loginTypes);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("12312312312312");
        caseInfo.setCustomerName("tasfsd");
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setAssistCollectorId(2l);
        caseInfoRecord.setCurrentCollectorId(2l);

        caseInfoRecord.setCaseInfo(caseInfo);



        when(caseInfoRecordRepository.findCaseInfoRecordByUid(anyString())).thenReturn(caseInfoRecord);
        customerLoginListener.onMessage(message);

    }
}
