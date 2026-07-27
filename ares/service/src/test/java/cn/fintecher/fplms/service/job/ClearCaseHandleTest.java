package cn.fintecher.fplms.service.job;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.job.caseinit.JdbcTempleteInParam;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class ClearCaseHandleTest {

    @Mock
    CaseTurnRecordRepository turnRecordRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    JdbcTempleteInParam jdbcTempleteInParam;
    @Mock
    CaseInfoJdbcRepository caseInfoJdbcRepository;
    @Mock
    CaseTurnRecordService caseTurnRecordService;
    @InjectMocks
    ClearCaseHandle clearCaseHandle;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testUpdateCaseHandleByCaseId() throws Exception {
        when(caseInfoJdbcRepository.queryEntrustEndDateByCaseNumber(anyString())).thenReturn(new GregorianCalendar(2024, Calendar.DECEMBER, 26, 20, 48).getTime());

        clearCaseHandle.updateCaseHandleByCaseId(Arrays.<String>asList("ids"), TurnGoal.TEL_TO_TEL, TurnType.MANUAL);
    }

    @Test
    public void testGetCaseFlowRecord() throws Exception {
        when(caseInfoJdbcRepository.queryEntrustEndDateByCaseNumber(anyString())).thenReturn(new GregorianCalendar(2024, Calendar.DECEMBER, 26, 20, 48).getTime());

        CaseTurnRecord result = clearCaseHandle.getCaseFlowRecord(new CaseInfoRecordJdbc(), TurnGoal.TEL_TO_TEL, TurnType.MANUAL, TurnProperty.ASSIST);
    }
}