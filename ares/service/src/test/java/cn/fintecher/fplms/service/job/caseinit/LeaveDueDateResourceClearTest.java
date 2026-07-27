package cn.fintecher.fplms.service.job.caseinit;


import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.TurnRecordRepository;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;



import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LeaveDueDateResourceClearTest {


    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private JdbcTempleteInParam jdbcTempleteInParam;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;

    @Mock
    private TurnRecordRepository turnRecordRepository;

    @InjectMocks
    private LeaveDueDateResourceClear leaveDueDateResourceClear;

    @Test
    public void testinitCaseInfoByRuleCode(){
        List<String> list = new ArrayList<>();
        list.add("123");
        when(caseInfoRecordRepository.findExpireDateIsOver()).thenReturn(list);

        List<CaseInfoRecordJdbc> all = new ArrayList<>();
        CaseInfoRecordJdbc caseInfoRecordJdbc = new CaseInfoRecordJdbc();

        all.add(caseInfoRecordJdbc);
        when(jdbcTempleteInParam.getCaseInfoRecordJdbcs(any())).thenReturn(all);

        doNothing().when(caseInfoRepository).updateCaseInfoByCase(any());
        doNothing().when(caseInfoRecordRepository).clearRecordByCase(any());



        leaveDueDateResourceClear.initCaseInfoByRuleCode();
    }



}
