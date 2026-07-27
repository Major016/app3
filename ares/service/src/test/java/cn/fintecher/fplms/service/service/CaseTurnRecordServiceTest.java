package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseTurnRecordServiceTest {

    @Mock
    private JdbcTemplate mockJdbcTemplate;
    @Mock
    private CaseTurnRecordRepository mockCaseTurnRecordRepository;

    @InjectMocks
    private CaseTurnRecordService caseTurnRecordServiceUnderTest;

    @Test
    public void testSaveAllCaseTurnRecord() {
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
        caseTurnRecordServiceUnderTest.saveAllCaseTurnRecord(caseTurnRecords);


    }


    @Test
    public void testSetCaseTurnInTime() {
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

        // Configure CaseTurnRecordRepository.queryLatestCreatedTimeByCollector(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockCaseTurnRecordRepository.queryLatestCreatedTimeByCollector("caseNumber", "ruleCode", 0L,
//                "name")).thenReturn(date);

        // Configure CaseTurnRecordRepository.findTurnInCompanyRecord(...).
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("deptName");
        caseTurnRecord1.setCurrentCollectorName("currentCollectorName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("operatorRealName");
        caseTurnRecord1.setCaseTurnInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCaseTurnRecordRepository.findTurnInCompanyRecord("caseNumber", "ruleCode", "name"))
//                .thenReturn(caseTurnRecord1);

        // Run the test
        caseTurnRecordServiceUnderTest.setCaseTurnInTime(caseTurnRecord);

    }
}
