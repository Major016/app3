package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.AccountTempRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseSyncServiceTest {

    @Mock
    private AsyncSubService mockAsyncSubService;
    @Mock
    private AccountTempRepository mockAccountTempRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;

    @InjectMocks
    private CaseSyncService caseSyncServiceUnderTest;

    @Test
    public void testInitCaseInfo() {
        // Setup
        final Map<String, Personal> personalMap = new HashMap<>();

        // Configure AccountTempRepository.findAll(...).
        final PlcAccountTemp plcAccountTemp = new PlcAccountTemp();
        plcAccountTemp.setId(0L);
        plcAccountTemp.setUserId("userId");
        plcAccountTemp.setBatchNo("batchNo");
        plcAccountTemp.setPersonalNo("personalNo");
        plcAccountTemp.setAccountNo("accountNo");
        final List<PlcAccountTemp> plcAccountTemps = Arrays.asList(plcAccountTemp);
        when(mockAccountTempRepository.findAll()).thenReturn(plcAccountTemps);

        // Configure AsyncSubService.callCaseTask(...).
        final CompletableFuture<List<String>> listCompletableFuture = CompletableFuture.completedFuture(
                Arrays.asList("value"));
        final PlcAccountTemp plcAccountTemp1 = new PlcAccountTemp();
        plcAccountTemp1.setId(0L);
        plcAccountTemp1.setUserId("userId");
        plcAccountTemp1.setBatchNo("batchNo");
        plcAccountTemp1.setPersonalNo("personalNo");
        plcAccountTemp1.setAccountNo("accountNo");
        final List<PlcAccountTemp> tempList = Arrays.asList(plcAccountTemp1);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo)));
        final PersonalContact personalContact = new PersonalContact();
        dataModel.setContactSet(new HashSet<>(Arrays.asList(personalContact)));
        final PersonalAddress personalAddress = new PersonalAddress();
        dataModel.setAddressSet(new HashSet<>(Arrays.asList(personalAddress)));
        final LoanInfo loanInfo = new LoanInfo();
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfoRecord.setCaseInfo(caseInfo1);
        dataModel.setCaseInfoRecordSet(new HashSet<>(Arrays.asList(caseInfoRecord)));
        final DecisionEnginePushRecord decisionEnginePushRecord = new DecisionEnginePushRecord();
        dataModel.setEnginePushRecordSet(new HashSet<>(Arrays.asList(decisionEnginePushRecord)));
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        dataModel.setCaseTurnRecordSet(new HashSet<>(Arrays.asList(caseTurnRecord)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
//        when(mockAsyncSubService.callCaseTask(tempList, dataModel)).thenReturn(listCompletableFuture);

        // Run the test
        caseSyncServiceUnderTest.initCaseInfo(personalMap);


    }

    @Test
    public void testInitCaseInfo_AccountTempRepositoryReturnsNoItems() {
        // Setup
        final Map<String, Personal> personalMap = new HashMap<>();
        when(mockAccountTempRepository.findAll()).thenReturn(Collections.emptyList());

        // Run the test
        caseSyncServiceUnderTest.initCaseInfo(personalMap);


    }

    @Test
    public void testInitCaseInfo_AsyncSubServiceReturnsNoItems() {
        // Setup
        final Map<String, Personal> personalMap = new HashMap<>();

        // Configure AccountTempRepository.findAll(...).
        final PlcAccountTemp plcAccountTemp = new PlcAccountTemp();
        plcAccountTemp.setId(0L);
        plcAccountTemp.setUserId("userId");
        plcAccountTemp.setBatchNo("batchNo");
        plcAccountTemp.setPersonalNo("personalNo");
        plcAccountTemp.setAccountNo("accountNo");
        final List<PlcAccountTemp> plcAccountTemps = Arrays.asList(plcAccountTemp);
        when(mockAccountTempRepository.findAll()).thenReturn(plcAccountTemps);

        // Configure AsyncSubService.callCaseTask(...).
        final CompletableFuture<List<String>> listCompletableFuture = CompletableFuture.completedFuture(
                Collections.emptyList());
        final PlcAccountTemp plcAccountTemp1 = new PlcAccountTemp();
        plcAccountTemp1.setId(0L);
        plcAccountTemp1.setUserId("userId");
        plcAccountTemp1.setBatchNo("batchNo");
        plcAccountTemp1.setPersonalNo("personalNo");
        plcAccountTemp1.setAccountNo("accountNo");
        final List<PlcAccountTemp> tempList = Arrays.asList(plcAccountTemp1);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo)));
        final PersonalContact personalContact = new PersonalContact();
        dataModel.setContactSet(new HashSet<>(Arrays.asList(personalContact)));
        final PersonalAddress personalAddress = new PersonalAddress();
        dataModel.setAddressSet(new HashSet<>(Arrays.asList(personalAddress)));
        final LoanInfo loanInfo = new LoanInfo();
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfoRecord.setCaseInfo(caseInfo1);
        dataModel.setCaseInfoRecordSet(new HashSet<>(Arrays.asList(caseInfoRecord)));
        final DecisionEnginePushRecord decisionEnginePushRecord = new DecisionEnginePushRecord();
        dataModel.setEnginePushRecordSet(new HashSet<>(Arrays.asList(decisionEnginePushRecord)));
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        dataModel.setCaseTurnRecordSet(new HashSet<>(Arrays.asList(caseTurnRecord)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
//        when(mockAsyncSubService.callCaseTask(tempList, dataModel)).thenReturn(listCompletableFuture);

        // Run the test
        caseSyncServiceUnderTest.initCaseInfo(personalMap);


    }

    @Test
    public void testInitCaseInfo_AsyncSubServiceReturnsFailure() {
        // Setup
        final Map<String, Personal> personalMap = new HashMap<>();

        // Configure AccountTempRepository.findAll(...).
        final PlcAccountTemp plcAccountTemp = new PlcAccountTemp();
        plcAccountTemp.setId(0L);
        plcAccountTemp.setUserId("userId");
        plcAccountTemp.setBatchNo("batchNo");
        plcAccountTemp.setPersonalNo("personalNo");
        plcAccountTemp.setAccountNo("accountNo");
        final List<PlcAccountTemp> plcAccountTemps = Arrays.asList(plcAccountTemp);
        when(mockAccountTempRepository.findAll()).thenReturn(plcAccountTemps);

        // Configure AsyncSubService.callCaseTask(...).
        final CompletableFuture<List<String>> listCompletableFuture = new CompletableFuture<>();
        listCompletableFuture.completeExceptionally(new Exception("message"));
        final PlcAccountTemp plcAccountTemp1 = new PlcAccountTemp();
        plcAccountTemp1.setId(0L);
        plcAccountTemp1.setUserId("userId");
        plcAccountTemp1.setBatchNo("batchNo");
        plcAccountTemp1.setPersonalNo("personalNo");
        plcAccountTemp1.setAccountNo("accountNo");
        final List<PlcAccountTemp> tempList = Arrays.asList(plcAccountTemp1);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo)));
        final PersonalContact personalContact = new PersonalContact();
        dataModel.setContactSet(new HashSet<>(Arrays.asList(personalContact)));
        final PersonalAddress personalAddress = new PersonalAddress();
        dataModel.setAddressSet(new HashSet<>(Arrays.asList(personalAddress)));
        final LoanInfo loanInfo = new LoanInfo();
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfoRecord.setCaseInfo(caseInfo1);
        dataModel.setCaseInfoRecordSet(new HashSet<>(Arrays.asList(caseInfoRecord)));
        final DecisionEnginePushRecord decisionEnginePushRecord = new DecisionEnginePushRecord();
        dataModel.setEnginePushRecordSet(new HashSet<>(Arrays.asList(decisionEnginePushRecord)));
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        dataModel.setCaseTurnRecordSet(new HashSet<>(Arrays.asList(caseTurnRecord)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
//        when(mockAsyncSubService.callCaseTask(tempList, dataModel)).thenReturn(listCompletableFuture);

        // Run the test
        caseSyncServiceUnderTest.initCaseInfo(personalMap);


    }
}
