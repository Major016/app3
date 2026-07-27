package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.LegalStage;
import cn.fintecher.fplms.common.enums.TreatmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseLegalRecord;
import cn.fintecher.fplms.entity.domain.CaseLegalRecordFile;
import cn.fintecher.fplms.service.model.request.CaseLegalRecordAddRequest;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordFileResponse;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordListResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseLegalRecordFileRepository;
import cn.fintecher.fplms.service.repository.CaseLegalRecordRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseLegalRecordServiceTest {

    @Mock
    private CaseLegalRecordRepository mockCaseLegalRecordRepository;
    @Mock
    private CaseLegalRecordFileRepository mockCaseLegalRecordFileRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;

    @InjectMocks
    private CaseLegalRecordService caseLegalRecordServiceUnderTest;

    @Test
    public void testAddCaseLegalRecord() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure CaseInfoRepository.findById(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findById(0L)).thenReturn(caseInfo);

        // Configure CaseLegalRecordRepository.findById(...).
        final CaseLegalRecord caseLegalRecord1 = new CaseLegalRecord();
        caseLegalRecord1.setId(0L);
        caseLegalRecord1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setOperatorId(0L);
        caseLegalRecord1.setOperatorRealName("realName");
        caseLegalRecord1.setOperatorCode("userCode");
        caseLegalRecord1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseLegalRecord1.setCaseInfo(caseInfo2);
        caseLegalRecord1.setIsRegister(CommonFlag.YES);
        caseLegalRecord1.setIsOpen(CommonFlag.YES);
        caseLegalRecord1.setIsExecute(CommonFlag.YES);
        caseLegalRecord1.setIsClose(CommonFlag.YES);
        final Optional<CaseLegalRecord> caseLegalRecord = Optional.of(caseLegalRecord1);
//        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(caseLegalRecord);

        // Run the test
        final Long result = caseLegalRecordServiceUnderTest.addCaseLegalRecord(caseLegalRecordAddRequest, userModel);


    }

    @Test
    public void testAddCaseLegalRecord_CaseInfoRepositoryReturnsAbsent() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();
        when(mockCaseInfoRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure CaseLegalRecordRepository.findById(...).
        final CaseLegalRecord caseLegalRecord1 = new CaseLegalRecord();
        caseLegalRecord1.setId(0L);
        caseLegalRecord1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setOperatorId(0L);
        caseLegalRecord1.setOperatorRealName("realName");
        caseLegalRecord1.setOperatorCode("userCode");
        caseLegalRecord1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseLegalRecord1.setCaseInfo(caseInfo);
        caseLegalRecord1.setIsRegister(CommonFlag.YES);
        caseLegalRecord1.setIsOpen(CommonFlag.YES);
        caseLegalRecord1.setIsExecute(CommonFlag.YES);
        caseLegalRecord1.setIsClose(CommonFlag.YES);
        final Optional<CaseLegalRecord> caseLegalRecord = Optional.of(caseLegalRecord1);
//        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(caseLegalRecord);

        // Run the test
        final Long result = caseLegalRecordServiceUnderTest.addCaseLegalRecord(caseLegalRecordAddRequest, userModel);


    }

    @Test
    public void testAddCaseLegalRecord_CaseLegalRecordRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure CaseInfoRepository.findById(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
        when(mockCaseInfoRepository.findById(0L)).thenReturn(caseInfo);

//        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final Long result = caseLegalRecordServiceUnderTest.addCaseLegalRecord(caseLegalRecordAddRequest, userModel);


    }

    @Test
    public void testEditCaseLegalRecord() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure CaseLegalRecordRepository.findById(...).
        final CaseLegalRecord caseLegalRecord1 = new CaseLegalRecord();
        caseLegalRecord1.setId(0L);
        caseLegalRecord1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setOperatorId(0L);
        caseLegalRecord1.setOperatorRealName("realName");
        caseLegalRecord1.setOperatorCode("userCode");
        caseLegalRecord1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseLegalRecord1.setCaseInfo(caseInfo);
        caseLegalRecord1.setIsRegister(CommonFlag.YES);
        caseLegalRecord1.setIsOpen(CommonFlag.YES);
        caseLegalRecord1.setIsExecute(CommonFlag.YES);
        caseLegalRecord1.setIsClose(CommonFlag.YES);
        final Optional<CaseLegalRecord> caseLegalRecord = Optional.of(caseLegalRecord1);
        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(caseLegalRecord);

        // Configure CaseLegalRecordFileRepository.findById(...).
        final CaseLegalRecordFile caseLegalRecordFile1 = new CaseLegalRecordFile();
        caseLegalRecordFile1.setId(0L);
        caseLegalRecordFile1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFile1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFile1.setOperatorId(0L);
        caseLegalRecordFile1.setOperatorRealName("realName");
        caseLegalRecordFile1.setOperatorCode("userCode");
        caseLegalRecordFile1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseLegalRecord caseLegalRecord2 = new CaseLegalRecord();
        caseLegalRecord2.setId(0L);
        caseLegalRecord2.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord2.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord2.setOperatorId(0L);
        caseLegalRecord2.setOperatorRealName("realName");
        caseLegalRecord2.setOperatorCode("userCode");
        caseLegalRecord2.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseLegalRecord2.setCaseInfo(caseInfo1);
        caseLegalRecord2.setIsRegister(CommonFlag.YES);
        caseLegalRecord2.setIsOpen(CommonFlag.YES);
        caseLegalRecord2.setIsExecute(CommonFlag.YES);
        caseLegalRecord2.setIsClose(CommonFlag.YES);
        caseLegalRecordFile1.setCaseLegalRecord(caseLegalRecord2);
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseLegalRecordFile1.setCaseInfo(caseInfo2);
        final Optional<CaseLegalRecordFile> caseLegalRecordFile = Optional.of(caseLegalRecordFile1);
        when(mockCaseLegalRecordFileRepository.findById(0L)).thenReturn(caseLegalRecordFile);

        // Run the test
        caseLegalRecordServiceUnderTest.editCaseLegalRecord(caseLegalRecordAddRequest, userModel);


    }

    @Test
    public void testEditCaseLegalRecord_CaseLegalRecordRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();
        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        caseLegalRecordServiceUnderTest.editCaseLegalRecord(caseLegalRecordAddRequest, userModel);

    }

    @Test
    public void testEditCaseLegalRecord_CaseLegalRecordFileRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CaseLegalRecordAddRequest caseLegalRecordAddRequest = new CaseLegalRecordAddRequest();
        caseLegalRecordAddRequest.setCaseId(0L);
        caseLegalRecordAddRequest.setLegalStage(LegalStage.REGISTER);
        caseLegalRecordAddRequest.setTreatmentType(TreatmentType.LITIGATION);
        caseLegalRecordAddRequest.setPlaintiffInfo("plaintiffInfo");
        caseLegalRecordAddRequest.setCaseLegalRecordId(0L);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure CaseLegalRecordRepository.findById(...).
        final CaseLegalRecord caseLegalRecord1 = new CaseLegalRecord();
        caseLegalRecord1.setId(0L);
        caseLegalRecord1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setOperatorId(0L);
        caseLegalRecord1.setOperatorRealName("realName");
        caseLegalRecord1.setOperatorCode("userCode");
        caseLegalRecord1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseLegalRecord1.setCaseInfo(caseInfo);
        caseLegalRecord1.setIsRegister(CommonFlag.YES);
        caseLegalRecord1.setIsOpen(CommonFlag.YES);
        caseLegalRecord1.setIsExecute(CommonFlag.YES);
        caseLegalRecord1.setIsClose(CommonFlag.YES);
        final Optional<CaseLegalRecord> caseLegalRecord = Optional.of(caseLegalRecord1);
        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(caseLegalRecord);

        when(mockCaseLegalRecordFileRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        caseLegalRecordServiceUnderTest.editCaseLegalRecord(caseLegalRecordAddRequest, userModel);


    }

    @Test
    public void testGetCaseLegalRecordById() {
        // Setup
        final CaseLegalRecordListResponse expectedResult = new CaseLegalRecordListResponse();
        expectedResult.setId(0L);
        expectedResult.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setOperatorCode("userCode");
        expectedResult.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCaseId(0L);

        // Configure CaseLegalRecordRepository.findById(...).
        final CaseLegalRecord caseLegalRecord1 = new CaseLegalRecord();
        caseLegalRecord1.setId(0L);
        caseLegalRecord1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord1.setOperatorId(0L);
        caseLegalRecord1.setOperatorRealName("realName");
        caseLegalRecord1.setOperatorCode("userCode");
        caseLegalRecord1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseLegalRecord1.setCaseInfo(caseInfo);
        caseLegalRecord1.setIsRegister(CommonFlag.YES);
        caseLegalRecord1.setIsOpen(CommonFlag.YES);
        caseLegalRecord1.setIsExecute(CommonFlag.YES);
        caseLegalRecord1.setIsClose(CommonFlag.YES);
        final Optional<CaseLegalRecord> caseLegalRecord = Optional.of(caseLegalRecord1);
        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(caseLegalRecord);

        // Run the test
        final CaseLegalRecordListResponse result = caseLegalRecordServiceUnderTest.getCaseLegalRecordById(0L);

        // Verify the results
    }

    @Test
    public void testGetCaseLegalRecordById_CaseLegalRecordRepositoryReturnsAbsent() {
        // Setup
        when(mockCaseLegalRecordRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final CaseLegalRecordListResponse result = caseLegalRecordServiceUnderTest.getCaseLegalRecordById(0L);

        // Verify the results
    }

    @Test
    public void testGetCaseLegalRecordFileById() {
        // Setup
        final CaseLegalRecordFileResponse caseLegalRecordFileResponse = new CaseLegalRecordFileResponse();
        caseLegalRecordFileResponse.setId(0L);
        caseLegalRecordFileResponse.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFileResponse.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFileResponse.setOperatorId(0L);
        caseLegalRecordFileResponse.setOperatorRealName("realName");
        caseLegalRecordFileResponse.setOperatorCode("userCode");
        caseLegalRecordFileResponse.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFileResponse.setCaseLegalRecordId(0L);
        caseLegalRecordFileResponse.setCaseId(0L);
        final List<CaseLegalRecordFileResponse> expectedResult = Arrays.asList(caseLegalRecordFileResponse);

        // Configure CaseLegalRecordFileRepository.findAll(...).
        final CaseLegalRecordFile caseLegalRecordFile = new CaseLegalRecordFile();
        caseLegalRecordFile.setId(0L);
        caseLegalRecordFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFile.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecordFile.setOperatorId(0L);
        caseLegalRecordFile.setOperatorRealName("realName");
        caseLegalRecordFile.setOperatorCode("userCode");
        caseLegalRecordFile.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseLegalRecord caseLegalRecord = new CaseLegalRecord();
        caseLegalRecord.setId(0L);
        caseLegalRecord.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseLegalRecord.setOperatorId(0L);
        caseLegalRecord.setOperatorRealName("realName");
        caseLegalRecord.setOperatorCode("userCode");
        caseLegalRecord.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseLegalRecord.setCaseInfo(caseInfo);
        caseLegalRecord.setIsRegister(CommonFlag.YES);
        caseLegalRecord.setIsOpen(CommonFlag.YES);
        caseLegalRecord.setIsExecute(CommonFlag.YES);
        caseLegalRecord.setIsClose(CommonFlag.YES);
        caseLegalRecordFile.setCaseLegalRecord(caseLegalRecord);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseLegalRecordFile.setCaseInfo(caseInfo1);
        final Iterable<CaseLegalRecordFile> caseLegalRecordFiles = Arrays.asList(caseLegalRecordFile);
        when(mockCaseLegalRecordFileRepository.findAll(any(Predicate.class))).thenReturn(caseLegalRecordFiles);

        // Run the test
        final List<CaseLegalRecordFileResponse> result = caseLegalRecordServiceUnderTest.getCaseLegalRecordFileById(0L);

        // Verify the results
    }

    @Test
    public void testGetCaseLegalRecordFileById_CaseLegalRecordFileRepositoryReturnsNoItems() {
        // Setup
        when(mockCaseLegalRecordFileRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<CaseLegalRecordFileResponse> result = caseLegalRecordServiceUnderTest.getCaseLegalRecordFileById(0L);

        // Verify the results
    }
}
