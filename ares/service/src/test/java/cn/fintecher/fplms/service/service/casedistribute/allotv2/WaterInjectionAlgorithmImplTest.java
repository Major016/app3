package cn.fintecher.fplms.service.service.casedistribute.allotv2;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.InjectionType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WaterInjectionAlgorithmImplTest {

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @InjectMocks
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    private RuleCode ruleCode;
    private List<CaseInfo> caseInfoList;
    private List<User> needAllotUsers;

    @Before
    public void setUp() {
        ruleCode = new RuleCode();
        ruleCode.setRuleCode("S1001");

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("013162481459");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setBatchNumber("202309001");
        caseInfo1.setId(1L);
        caseInfo1.setRuleCode(ruleCode.getRuleCode());
        caseInfo1.setOverdueDays(1);
        caseInfo1.setTotalOverdueAmount(BigDecimal.ONE);

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("013162481456");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setBatchNumber("202309001");
        caseInfo2.setId(1L);
        caseInfo2.setRuleCode(ruleCode.getRuleCode());
        caseInfo2.setOverdueDays(2);
        caseInfo2.setTotalOverdueAmount(BigDecimal.TEN);

        caseInfoList = Arrays.asList(caseInfo1, caseInfo2);

        needAllotUsers = Arrays.asList(new User(), new User());
    }

    @Test
    public void testExecuteWithValidInputs() {
        ruleCode.setInjectionType(InjectionType.TOTAL_OVERDUE_AMOUNT);
        needAllotUsers.get(0).setProportion(BigDecimal.ZERO);
        needAllotUsers.get(0).setId(2L);
        needAllotUsers.get(1).setProportion(BigDecimal.ONE);
        needAllotUsers.get(1).setId(1L);
        // Arrange
        when(caseInfoRecordRepository.stockCase(anyLong(), anyString())).thenReturn(new ArrayList<>());

        // Act
        LinkedList<AllotRunningModel> result = waterInjectionAlgorithm.execute(ruleCode, caseInfoList, needAllotUsers);

        // Assert
        assertNotNull(result);
        verify(caseInfoRecordRepository, times(1)).stockCase(1L, ruleCode.getRuleCode());
    }

    @Test
    public void testExecuteWithEmptyCaseInfoList() {
        // Arrange
        ruleCode.setInjectionType(InjectionType.TOTAL_UNPAID_AMOUNT);
        needAllotUsers.get(0).setProportion(new BigDecimal(0.5));
        needAllotUsers.get(0).setId(2L);
        needAllotUsers.get(1).setProportion(BigDecimal.ONE);
        needAllotUsers.get(1).setId(1L);
        caseInfoList.get(0).setTotalUnpaidAmount(BigDecimal.ONE);
        caseInfoList.get(1).setTotalUnpaidAmount(BigDecimal.ONE);

        // Act
        LinkedList<AllotRunningModel> result = waterInjectionAlgorithm.execute(ruleCode, caseInfoList, needAllotUsers);

        // Assert
        assertNotNull(result);
        verify(caseInfoRecordRepository, times(needAllotUsers.size())).stockCase(anyLong(), anyString());
    }

    @Test
    public void testExecuteWithAllUserAllot() {
        // Arrange
        ruleCode.setInjectionType(InjectionType.TOTAL_UNPAID_AMOUNT);
        needAllotUsers.get(0).setProportion(new BigDecimal(0.5));
        needAllotUsers.get(0).setId(2L);
        needAllotUsers.get(1).setProportion(new BigDecimal(0.1));
        needAllotUsers.get(1).setId(1L);
        caseInfoList.get(0).setTotalUnpaidAmount(BigDecimal.ONE);
        caseInfoList.get(1).setTotalUnpaidAmount(BigDecimal.ONE);

        List<Map<String, Object>> stockCaseList = new ArrayList<>();
        Map<String, Object> stockCase = new HashMap<>();
        stockCase.put("case_number", caseInfoList.get(0).getCaseNumber());
        stockCase.put(InjectionType.TOTAL_UNPAID_AMOUNT.name().toLowerCase(), BigDecimal.ONE);
        stockCaseList.add(stockCase);

        when(caseInfoRecordRepository.stockCase(needAllotUsers.get(0).getId(), ruleCode.getRuleCode())).thenReturn(stockCaseList);

        // Act
        LinkedList<AllotRunningModel> result = waterInjectionAlgorithm.execute(ruleCode, caseInfoList, needAllotUsers);

        // Assert
        assertNotNull(result);
        verify(caseInfoRecordRepository, times(1)).stockCase(needAllotUsers.get(0).getId(), ruleCode.getRuleCode());
        verify(caseInfoRecordRepository, times(1)).stockCase(needAllotUsers.get(1).getId(), ruleCode.getRuleCode());
    }
}