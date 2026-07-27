package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class OuterDateResourceClearTest {

    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseTurnRecordRepository turnRecordRepository;
    @Mock
    JdbcTempleteInParam jdbcTempleteInParam;
    @Mock
    OutSourceCustomerRepository outSourceCustomerRepository;
    @Mock
    CaseTurnRecordService caseTurnRecordService;
    @InjectMocks
    OuterDateResourceClear outerDateResourceClear;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitOuterDateOver() throws Exception {
        when(caseInfoRecordRepository.findExpireDateIs()).thenReturn(Arrays.asList("findExpireDateIsResponse"));
        when(jdbcTempleteInParam.getCaseInfoRecordJdbcs(any(List.class))).thenReturn(Arrays.<CaseInfoRecordJdbc>asList(new CaseInfoRecordJdbc()));
        when(jdbcTempleteInParam.getCaseFlowRecord(any(CaseInfoRecordJdbc.class), any(TurnGoal.class), any(TurnType.class), any(TurnProperty.class))).thenReturn(new CaseTurnRecord());

        outerDateResourceClear.initOuterDateOver();
    }

    @Test
    public void testUpdateCaseHandleByCaseInfoRecord() throws Exception {
        when(jdbcTempleteInParam.getCaseInfoRecordJdbcs(any(List.class))).thenReturn(Arrays.<CaseInfoRecordJdbc>asList(new CaseInfoRecordJdbc()));
        when(jdbcTempleteInParam.getCaseFlowRecord(any(CaseInfoRecordJdbc.class), any(TurnGoal.class), any(TurnType.class), any(TurnProperty.class))).thenReturn(new CaseTurnRecord());
        when(outSourceCustomerRepository.saveAll(any(Iterable.class)));

        outerDateResourceClear.updateCaseHandleByCaseInfoRecord(Arrays.asList("caseids"));
    }
}
