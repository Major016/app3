package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecordJdbc;
import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCasePtpCheckRecordRepository;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.DayJobLogService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class JdbcTempleteInParamTest {


    @Mock
    private CaseInfoJdbcRepository caseInfoJdbcRepository;;
    @InjectMocks
    private JdbcTempleteInParam jdbcTempleteInParam;

    @Test
    public void testgetCaseInfoRecordJdbcs(){
        jdbcTempleteInParam.getCaseInfoRecordJdbcs(null);

    }


    @Test
    public void testgetCaseFlowRecord(){
        CaseInfoRecordJdbc caseInfoRecord = new CaseInfoRecordJdbc();
        caseInfoRecord.setCaseNumber("123");
        caseInfoRecord.setCaseExpireDate(new Date());
        jdbcTempleteInParam.getCaseFlowRecord(caseInfoRecord, TurnGoal.DISTRIBUTE, TurnType.ASSIST_EXPIRES, TurnProperty.ASSIST);

    }
}
