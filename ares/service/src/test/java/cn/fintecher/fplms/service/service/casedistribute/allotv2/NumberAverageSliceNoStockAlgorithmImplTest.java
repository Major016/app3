package cn.fintecher.fplms.service.service.casedistribute.allotv2;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class NumberAverageSliceNoStockAlgorithmImplTest {

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @InjectMocks
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    private List<CaseInfo> caseInfoList;
    private List<User> needAllotUsers;
    private RuleCode ruleCode;

    @Before
    public void setUp() {
        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("013162481459");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setBatchNumber("202309001");
        caseInfo1.setId(1L);
        caseInfo1.setRuleCode("S1001");
        caseInfo1.setOverdueDays(1);
        caseInfo1.setTotalOverdueAmount(BigDecimal.ONE);

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("013162481456");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setBatchNumber("202309001");
        caseInfo2.setId(1L);
        caseInfo2.setRuleCode("S1001");
        caseInfo2.setOverdueDays(2);
        caseInfo2.setTotalOverdueAmount(BigDecimal.TEN);

        caseInfoList = Arrays.asList(caseInfo1, caseInfo2);
        needAllotUsers = Arrays.asList(new User(), new User());
        ruleCode = new RuleCode();
    }

    @Test
    public void testExecuteWhenProportionZeroAndNoMainSponsorThenFilter() {
        needAllotUsers.get(0).setProportion(BigDecimal.ZERO);
        needAllotUsers.get(1).setProportion(BigDecimal.ONE);

        when(caseInfoRecordRepository.findCaseNumbers(Arrays.asList("013162481459", "013162481456")))
                .thenReturn(new ArrayList<>());

        LinkedList<AllotRunningModel> result = numberAverageSliceNoStockAlgorithm.execute(ruleCode, caseInfoList, needAllotUsers);

        assertEquals(1, result.size());
        assertEquals(needAllotUsers.get(1).getId(), result.get(0).getHandleId());
        verify(caseInfoRecordRepository, times(1)).findCaseNumbers(Arrays.asList(caseInfoList.get(0).getCaseNumber(), caseInfoList.get(1).getCaseNumber()));
    }

    @Test
    public void testExecuteWhenDifferentProportionsThenDistributeCases() {
        needAllotUsers.get(0).setProportion(BigDecimal.ONE);
        needAllotUsers.get(0).setCaseSwitch(SwitchState.CLOSE);
        needAllotUsers.get(1).setProportion(BigDecimal.TEN);

        when(caseInfoRecordRepository.findCaseNumbers(Arrays.asList(caseInfoList.get(0).getCaseNumber(), caseInfoList.get(1).getCaseNumber())))
                .thenReturn(Arrays.asList(caseInfoList.get(0).getCaseNumber()));

        LinkedList<AllotRunningModel> result = numberAverageSliceNoStockAlgorithm.execute(ruleCode, caseInfoList, needAllotUsers);

        assertEquals(2, result.size());
        assertEquals(needAllotUsers.get(1).getId(), result.get(0).getHandleId());
        assertEquals(needAllotUsers.get(0).getId(), result.get(1).getHandleId());
        verify(caseInfoRecordRepository, times(1)).findCaseNumbers(Arrays.asList("013162481459", "013162481456"));
    }

}