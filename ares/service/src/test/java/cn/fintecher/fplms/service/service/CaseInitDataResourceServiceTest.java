package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.repository.PushRecordRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseInitDataResourceServiceTest {

    @Mock
    private PersonalSyncService mockPersonalSyncService;
    @Mock
    private PersonalContactSyncService mockContactSyncService;
    @Mock
    private LoanSyncService mockLoanSyncService;
    @Mock
    private CaseSyncService mockCaseSyncService;

    @Mock
    private DecisionEngineService mockDecisionEngineService;
    @Mock
    private PushRecordRepository mockPushRecordRepository;

    @InjectMocks
    private CaseInitDataResourceService caseInitDataResourceServiceUnderTest;

    @Test
    public void testDoOverdueCaseUpdate() {
        // Setup
        when(mockContactSyncService.initPersonalContact()).thenReturn(new HashMap<>());
        when(mockPersonalSyncService.initPersonalInfo(new HashMap<>())).thenReturn(new HashMap<>());

        // Run the test
        caseInitDataResourceServiceUnderTest.doOverdueCaseUpdate();

    }

    @Test
    public void testRepeatHandle() {
        // Setup
        // Run the test
        caseInitDataResourceServiceUnderTest.repeatHandle();

    }
}
