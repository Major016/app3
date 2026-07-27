package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;

public class BaseServiceTest {

    private BaseService baseServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        baseServiceUnderTest = new BaseService();
    }

    @Test
    public void testCreateDataModel() {
        // Setup
        final SyncBaseDataModel expectedResult = new SyncBaseDataModel();
        final Personal personal = new Personal();
        expectedResult.setPersonalSet(new HashSet<>(Arrays.asList(personal)));
        final EnterpriseInfo enterpriseInfo = new EnterpriseInfo();
        expectedResult.setEnterpriseInfoSet(new HashSet<>(Arrays.asList(enterpriseInfo)));
        final PersonalContact personalContact = new PersonalContact();
        expectedResult.setContactSet(new HashSet<>(Arrays.asList(personalContact)));
        final PersonalAddress personalAddress = new PersonalAddress();
        expectedResult.setAddressSet(new HashSet<>(Arrays.asList(personalAddress)));
        final LoanInfo loanInfo = new LoanInfo();
        expectedResult.setLoanInfoSet(new HashSet<>(Arrays.asList(loanInfo)));
        final CaseInfo caseInfo = new CaseInfo();
        expectedResult.setCaseInfoSet(new HashSet<>(Arrays.asList(caseInfo)));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        expectedResult.setCaseInfoRecordSet(new HashSet<>(Arrays.asList(caseInfoRecord)));
        final DecisionEnginePushRecord decisionEnginePushRecord = new DecisionEnginePushRecord();
        expectedResult.setEnginePushRecordSet(new HashSet<>(Arrays.asList(decisionEnginePushRecord)));
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        expectedResult.setCaseTurnRecordSet(new HashSet<>(Arrays.asList(caseTurnRecord)));
        expectedResult.setStrMap(new HashMap<>());
        expectedResult.setAllPersonalMap(new HashMap<>());

        // Run the test
        final SyncBaseDataModel result = baseServiceUnderTest.createDataModel();

        // Verify the results
    }
}
