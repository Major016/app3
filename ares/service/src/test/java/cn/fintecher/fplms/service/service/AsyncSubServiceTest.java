package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.Education;
import cn.fintecher.fplms.common.enums.Marital;
import cn.fintecher.fplms.common.enums.PersonalType;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@RunWith(MockitoJUnitRunner.class)
public class AsyncSubServiceTest {

    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private PersonalAddressRepository mockPersonalAddressRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private PersonalRepository mockPersonalRepository;

    @InjectMocks
    private AsyncSubService asyncSubServiceUnderTest;

    @Test
    public void testCallLoanTask() {
        // Setup
        final PlcLoanTemp plcLoanTemp = new PlcLoanTemp();
        plcLoanTemp.setId(0L);
        plcLoanTemp.setAccountNo("accountNo");
        plcLoanTemp.setReasonCode("reasonCode");
        plcLoanTemp.setBatchNo("batchNo");
        plcLoanTemp.setLoanNo("loanNo");
        final List<PlcLoanTemp> loanTempList = Arrays.asList(plcLoanTemp);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        personal.setId(0L);
        personal.setPersonalType(PersonalType.PERSONAL);
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        enterpriseInfo.setId(0L);
        enterpriseInfo.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setEnterpriseInfo(enterpriseInfo);
        personal.setEducation(Education.HIGHVOCATIONAL);
        personal.setMarital(Marital.UNMARRIED);
        personal.setWechatNoFlag(CommonFlag.YES);
        personal.setEmailFlag(CommonFlag.YES);
        personal.setPersonalNo("personalNo");
        personal.setMobileNo("mobileNo");
        personal.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo1 = new EnterpriseInfo();
        enterpriseInfo1.setId(0L);
        enterpriseInfo1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo1)));
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("accountNo");
        caseInfo.setBatchNumber("batchNo");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
        dataModel.setOldPersonalMap(new HashMap<>());
        dataModel.setOldCaseInfoMap(new HashMap<>());
        dataModel.setOldLoanInfoMap(new HashMap<>());
        dataModel.setOldCaseInfoRecordMap(new HashMap<>());

        // Run the test
        final CompletableFuture<List<String>> result = asyncSubServiceUnderTest.callLoanTask(loanTempList, dataModel);

        // Verify the results
    }

    @Test
    public void testCallContactTask() {
        // Setup
        final PlcPersonalContactTemp plcPersonalContactTemp = new PlcPersonalContactTemp();
        plcPersonalContactTemp.setId(0L);
        plcPersonalContactTemp.setBatchNo("batchNo");
        plcPersonalContactTemp.setPersonalNo("personalNo");
        plcPersonalContactTemp.setContType("contType");
        plcPersonalContactTemp.setContName("contName");
        final List<PlcPersonalContactTemp> personalContactTempList = Arrays.asList(plcPersonalContactTemp);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        personal.setId(0L);
        personal.setPersonalType(PersonalType.PERSONAL);
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        enterpriseInfo.setId(0L);
        enterpriseInfo.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setEnterpriseInfo(enterpriseInfo);
        personal.setEducation(Education.HIGHVOCATIONAL);
        personal.setMarital(Marital.UNMARRIED);
        personal.setWechatNoFlag(CommonFlag.YES);
        personal.setEmailFlag(CommonFlag.YES);
        personal.setPersonalNo("personalNo");
        personal.setMobileNo("mobileNo");
        personal.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo1 = new EnterpriseInfo();
        enterpriseInfo1.setId(0L);
        enterpriseInfo1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo1)));
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("accountNo");
        caseInfo.setBatchNumber("batchNo");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
        dataModel.setOldPersonalMap(new HashMap<>());
        dataModel.setOldCaseInfoMap(new HashMap<>());
        dataModel.setOldLoanInfoMap(new HashMap<>());
        dataModel.setOldCaseInfoRecordMap(new HashMap<>());

        // Run the test
        final CompletableFuture<List<String>> result = asyncSubServiceUnderTest.callContactTask(personalContactTempList,
                dataModel);

        // Verify the results
    }

    @Test
    public void testCallPersonalTask() {
        // Setup
        final PlcPersonalTemp plcPersonalTemp = new PlcPersonalTemp();
        plcPersonalTemp.setPersonalType("personalType");
        plcPersonalTemp.setPersonalNo("personalNo");
        plcPersonalTemp.setEducation("education");
        plcPersonalTemp.setMarital("marital");
        plcPersonalTemp.setEmail("email");
        plcPersonalTemp.setWechat("wechat");
        final List<PlcPersonalTemp> personalTemps = Arrays.asList(plcPersonalTemp);
        final SyncBaseDataModel model = new SyncBaseDataModel();
        final Personal personal = new Personal();
        personal.setId(0L);
        personal.setPersonalType(PersonalType.PERSONAL);
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        enterpriseInfo.setId(0L);
        enterpriseInfo.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setEnterpriseInfo(enterpriseInfo);
        personal.setEducation(Education.HIGHVOCATIONAL);
        personal.setMarital(Marital.UNMARRIED);
        personal.setWechatNoFlag(CommonFlag.YES);
        personal.setEmailFlag(CommonFlag.YES);
        personal.setPersonalNo("personalNo");
        personal.setMobileNo("mobileNo");
        personal.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        model.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo1 = new EnterpriseInfo();
        enterpriseInfo1.setId(0L);
        enterpriseInfo1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        model.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo1)));
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        model.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("accountNo");
        caseInfo.setBatchNumber("batchNo");
        model.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        model.setStrMap(new HashMap<>());
        model.setAllPersonalMap(new HashMap<>());
        model.setOldPersonalMap(new HashMap<>());
        model.setOldCaseInfoMap(new HashMap<>());
        model.setOldLoanInfoMap(new HashMap<>());
        model.setOldCaseInfoRecordMap(new HashMap<>());

        // Run the test
        final CompletableFuture<List<String>> result = asyncSubServiceUnderTest.callPersonalTask(personalTemps, model);

        // Verify the results
    }

    @Test
    public void testCallCaseTask() {
        // Setup
        final PlcAccountTemp plcAccountTemp = new PlcAccountTemp();
        plcAccountTemp.setId(0L);
        plcAccountTemp.setUserId("userId");
        plcAccountTemp.setBatchNo("batchNo");
        plcAccountTemp.setPersonalNo("personalNo");
        plcAccountTemp.setAccountNo("accountNo");
        final List<PlcAccountTemp> tempList = Arrays.asList(plcAccountTemp);
        final SyncBaseDataModel dataModel = new SyncBaseDataModel();
        final Personal personal = new Personal();
        personal.setId(0L);
        personal.setPersonalType(PersonalType.PERSONAL);
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        enterpriseInfo.setId(0L);
        enterpriseInfo.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setEnterpriseInfo(enterpriseInfo);
        personal.setEducation(Education.HIGHVOCATIONAL);
        personal.setMarital(Marital.UNMARRIED);
        personal.setWechatNoFlag(CommonFlag.YES);
        personal.setEmailFlag(CommonFlag.YES);
        personal.setPersonalNo("personalNo");
        personal.setMobileNo("mobileNo");
        personal.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        personal.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo1 = new EnterpriseInfo();
        enterpriseInfo1.setId(0L);
        enterpriseInfo1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        enterpriseInfo1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dataModel.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo1)));
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        dataModel.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("accountNo");
        caseInfo.setBatchNumber("batchNo");
        dataModel.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        dataModel.setStrMap(new HashMap<>());
        dataModel.setAllPersonalMap(new HashMap<>());
        dataModel.setOldPersonalMap(new HashMap<>());
        dataModel.setOldCaseInfoMap(new HashMap<>());
        dataModel.setOldLoanInfoMap(new HashMap<>());
        dataModel.setOldCaseInfoRecordMap(new HashMap<>());

        // Run the test
        final CompletableFuture<List<String>> result = asyncSubServiceUnderTest.callCaseTask(tempList, dataModel);

        // Verify the results
    }
}
