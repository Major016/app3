package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.FirstDownloadELawyerLetterDto;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.*;

public class FirstDownloadELawyerLetterServiceTest {
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    MsgNoticeService msgNoticeService;
    @InjectMocks
    FirstDownloadELawyerLetterService firstDownloadELawyerLetterService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testMqSendNotice() throws Exception {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfo.setUid("uid");
        caseInfo.setCaseNumber("caseNumber");
        caseInfoRecord.setCurrentCollectorId(1L);
        when(caseInfoRecordRepository.queryByCaseNumber(anyString())).thenReturn(caseInfoRecord);
        when(caseInfoRepository.findByUid(anyString())).thenReturn(caseInfo);

        firstDownloadELawyerLetterService.mqSendNotice(new FirstDownloadELawyerLetterDto("uid", "serial", new GregorianCalendar(2024, Calendar.SEPTEMBER, 5, 19, 34).getTime(), new GregorianCalendar(2024, Calendar.SEPTEMBER, 5, 19, 34).getTime()));

        firstDownloadELawyerLetterService.mqSendNotice(new FirstDownloadELawyerLetterDto("uid", "serial", new GregorianCalendar(2024, Calendar.SEPTEMBER, 5, 19, 34).getTime(), new GregorianCalendar(2024, Calendar.SEPTEMBER, 5, 19, 34).getTime()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme