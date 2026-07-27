package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MedCaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class MedCaseSearchListenerTest {
    @Mock
    MsgNoticeService msgNoticeService;
    @Mock
    MedCaseInfoRepository medCaseInfoRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @InjectMocks
    MedCaseSearchListener medCaseSearchListener;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testOnMessage() throws Exception {
        // arrange
        when(medCaseInfoRepository.selectCaseNumberByMedNo(anyString())).thenReturn("selectCaseNumberByMedNoResponse");
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(new CaseInfo());
        caseInfoRecord.setCurrentCollectorId(1L);
        caseInfoRecord.setAssistCollectorId(1L);
        when(caseInfoRecordRepository.queryByCaseNumber(anyString())).thenReturn(caseInfoRecord);

        // when
        Message message = new Message("{\"medNo\":\"test\"}".getBytes(StandardCharsets.UTF_8), null);
        medCaseSearchListener.onMessage(message);
    }
}