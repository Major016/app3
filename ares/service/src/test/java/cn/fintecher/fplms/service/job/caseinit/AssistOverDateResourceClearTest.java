package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AssistOverDateResourceClearTest {
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private JdbcTempleteInParam jdbcTempleteInParam;

    @InjectMocks
    private AssistOverDateResourceClear assistOverDateResourceClear;


    @Test
    public void testinitCaseInfoByRuleCode(){

        when( caseInfoRecordRepository.findAssistExpireDateIsOver()).thenReturn(Arrays.asList("2023-09-30"));
        List< CaseInfoRecordJdbc > all= new ArrayList<>();
        CaseInfoRecordJdbc caseInfoRecordJdbc = new CaseInfoRecordJdbc();
        all.add(caseInfoRecordJdbc);
        when( jdbcTempleteInParam.getCaseInfoRecordJdbcs(any())).thenReturn(all);
        assistOverDateResourceClear.initCaseInfoByRuleCode();

    }

}
