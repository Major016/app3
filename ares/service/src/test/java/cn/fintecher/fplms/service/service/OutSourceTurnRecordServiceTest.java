package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OutSourceTurnRecordServiceTest {

    @Mock
    private JdbcTemplate mockJdbcTemplate;

    @InjectMocks
    private OutSourceTurnRecordService outSourceTurnRecordServiceUnderTest;

    @Test
    public void testSaveOutCaseTurnRecord() {
        // Setup
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("deptName");
        caseTurnRecord.setCurrentCollectorName("currentCollectorName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("operatorRealName");
        caseTurnRecord.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord);

        // Run the test
        outSourceTurnRecordServiceUnderTest.saveOutCaseTurnRecord(caseTurnRecords);

    }


}
