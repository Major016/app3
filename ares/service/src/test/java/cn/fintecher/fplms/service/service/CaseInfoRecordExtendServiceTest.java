package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcCaseInfoRecordExt;
import cn.fintecher.fplms.service.repository.CaseInfoRecordExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CaseInfoRecordExtendServiceTest {

    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private CaseInfoRecordExtRepository mockCaseInfoRecordExtRepository;

    @InjectMocks
    private CaseInfoRecordExtendService caseInfoRecordExtendServiceUnderTest;

    @Test
    public void testAddOrUpdateExtend() {
        // Setup
        final UserModel userModel = UserModel.builder().build();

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

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setId(0L);
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("ptpCode");
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        caseInfoRecordExtendServiceUnderTest.addOrUpdateExtend("caseNumber", "caseRemark", userModel);


    }

    @Test
    public void testAddOrUpdateExtend_CaseInfoRecordRepositoryReturnsAbsent() {
        // Setup
        final UserModel userModel = UserModel.builder().build();
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseInfoRecordExtendServiceUnderTest.addOrUpdateExtend("caseNumber", "caseRemark", userModel);

    }

    @Test
    public void testAddOrUpdateExtend_CaseInfoRecordExtRepositoryFindFirstByCaseNumberOrderByCreatedAtDescReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder().build();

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

        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber")).thenReturn(null);

        // Run the test
        caseInfoRecordExtendServiceUnderTest.addOrUpdateExtend("caseNumber", "caseRemark", userModel);

    }

    @Test
    public void testBatchDeleteByRecordIdsWithNonEmptyList() {
        // Given
        List<Long> recordIdList = Arrays.asList(1L, 2L, 3L);

        // When
        caseInfoRecordExtendServiceUnderTest.batchDeleteByRecordIds(recordIdList);

        // Then
        verify(mockCaseInfoRecordExtRepository, times(1)).deleteByRecordIdList(Arrays.asList(1L, 2L, 3L));
    }

    @Test
    public void testBatchDeleteByRecordIdsWithEmptyList() {
        // Given
        List<Long> recordIdList = Collections.emptyList();

        // When
        caseInfoRecordExtendServiceUnderTest.batchDeleteByRecordIds(recordIdList);

        // Then
        verify(mockCaseInfoRecordExtRepository, never()).deleteByRecordIdList(anyList());
    }

}
