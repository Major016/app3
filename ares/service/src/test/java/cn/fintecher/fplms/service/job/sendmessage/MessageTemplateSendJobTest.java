package cn.fintecher.fplms.service.job.sendmessage;

import cn.fintecher.fplms.service.repository.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class MessageTemplateSendJobTest {

    @Mock
    CaseResultInfoRepository caseResultInfoRepository;
    @Mock
    SmsTemplateRepository smsTemplateRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    PlcMsgRecordRepository plcMsgRecordRepository;
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    RestTemplate restTemplate;
    @InjectMocks
    MessageTemplateSendJob messageTemplateSendJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCreatedMsg() throws Exception {
        when(caseResultInfoRepository.findExistsSmsTemplate(anyString())).thenReturn(Arrays.asList("findExistsSmsTemplateResponse"));

        messageTemplateSendJob.createdMsg();
    }
}
