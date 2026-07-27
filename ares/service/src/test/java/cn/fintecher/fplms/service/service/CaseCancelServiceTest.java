package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.report.CaseDetailReport;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.repository.CaseDetailRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Optional;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseCancelServiceTest {

    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private CaseDetailRepository mockCaseDetailRepository;
    @Mock
    private CaseApplyRecordRepository mockCaseApplyRecordRepository;

    @InjectMocks
    private CaseCancelService caseCancelServiceUnderTest;

    @Test
    public void testCaseCancelMessageSync() {
        // Setup
        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo2);
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Configure CaseDetailRepository.findOne(...).
        final CaseDetailReport caseDetailReport1 = new CaseDetailReport();
        caseDetailReport1.setId(0L);
        caseDetailReport1.setDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseDetailReport1.setBatchNumber("batchNumber");
        caseDetailReport1.setCaseNumber("caseNumber");
        caseDetailReport1.setLockTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseDetailReport> caseDetailReport = Optional.of(caseDetailReport1);
        when(mockCaseDetailRepository.findOne(any(Predicate.class))).thenReturn(caseDetailReport);

        // Run the test
        final boolean result = caseCancelServiceUnderTest.caseCancelMessageSync("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testCaseCancelMessageSync_CaseInfoRepositoryFindOneReturnsAbsent() {
        // Setup
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo);
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Configure CaseDetailRepository.findOne(...).
        final CaseDetailReport caseDetailReport1 = new CaseDetailReport();
        caseDetailReport1.setId(0L);
        caseDetailReport1.setDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseDetailReport1.setBatchNumber("batchNumber");
        caseDetailReport1.setCaseNumber("caseNumber");
        caseDetailReport1.setLockTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseDetailReport> caseDetailReport = Optional.of(caseDetailReport1);
        when(mockCaseDetailRepository.findOne(any(Predicate.class))).thenReturn(caseDetailReport);

        // Run the test
        final boolean result = caseCancelServiceUnderTest.caseCancelMessageSync("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testCaseCancelMessageSync_CaseInfoRecordRepositoryFindOneReturnsAbsent() {
        // Setup
        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Configure CaseDetailRepository.findOne(...).
        final CaseDetailReport caseDetailReport1 = new CaseDetailReport();
        caseDetailReport1.setId(0L);
        caseDetailReport1.setDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseDetailReport1.setBatchNumber("batchNumber");
        caseDetailReport1.setCaseNumber("caseNumber");
        caseDetailReport1.setLockTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseDetailReport> caseDetailReport = Optional.of(caseDetailReport1);
        when(mockCaseDetailRepository.findOne(any(Predicate.class))).thenReturn(caseDetailReport);

        // Run the test
        final boolean result = caseCancelServiceUnderTest.caseCancelMessageSync("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testCaseCancelMessageSync_CaseDetailRepositoryFindOneReturnsAbsent() {
        // Setup
        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findOne(any(Predicate.class))).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo2);
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        when(mockCaseDetailRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        final boolean result = caseCancelServiceUnderTest.caseCancelMessageSync("caseNumber",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }
}
