package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCasePtpCheckRecordRepository;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.DayJobLogService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CasePtpStatusCheckTest {

    @Mock
    private DayJobLogService dayJobLogService;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseStopService caseStopService;
    @Mock
    private PlcCasePtpCheckRecordRepository casePtpCheckRecordRepository;
    @InjectMocks
    private CasePtpStatusCheck casePtpStatusCheck;

    @Test
    public void testbpStatusCheck(){
        DayJobLog dayJobLog = new DayJobLog();
        String caseNumber="123456";
        when(dayJobLogService.saveJobLog(dayJobLog)).thenReturn(dayJobLog);
        List<CasePtpCheckRecord> byBpStatusIsNull = new ArrayList<>();
        CasePtpCheckRecord casePtpCheckRecord = new CasePtpCheckRecord();
        casePtpCheckRecord.setCaseNumber(caseNumber);
        casePtpCheckRecord.setCheckAt( new Date());
        byBpStatusIsNull.add(casePtpCheckRecord);
        when(casePtpCheckRecordRepository.findByBpStatusIsNull()).thenReturn(byBpStatusIsNull);
        CaseInfo byCaseNumber = new CaseInfo();
        byCaseNumber.setCaseNumber(caseNumber);
        byCaseNumber.setTodayMoney(BigDecimal.valueOf(1000l));
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(byCaseNumber);
        List<String> caseNumberList = new ArrayList<>();

        casePtpStatusCheck.bpStatusCheck();

    }
}
