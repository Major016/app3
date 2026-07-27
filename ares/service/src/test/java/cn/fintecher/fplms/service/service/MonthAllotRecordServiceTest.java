package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.Mockito.when;

/**
 * @author
 */
public class MonthAllotRecordServiceTest {
    @Mock
    MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    SwitchConfigs switchConfigs;
    @InjectMocks
    MonthAllotRecordService monthAllotRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testAllocatedRecData() throws Exception {
        when(switchConfigs.getAresTelNewAlgorithmSwitch()).thenReturn(Integer.valueOf(0));

        monthAllotRecordService.allocatedRecData(new CaseInfo(), new AllotRunningModel(), new HashMap<Long, MonthAllocatedRecord>() {{
            put(Long.valueOf(1), new MonthAllocatedRecord());
        }});
    }

    @Test
    public void testGetAmountByRuleCode() throws Exception {
        when(switchConfigs.getAresTelNewAlgorithmSwitch()).thenReturn(Integer.valueOf(0));

        BigDecimal result = monthAllotRecordService.getAmountByRuleCode("amountType", new CaseInfo());
    }

    @Test
    public void testGetAmountByRuleCodeClose() throws Exception {
        when(switchConfigs.getAresTelNewAlgorithmSwitch()).thenReturn(Integer.valueOf(1));

        BigDecimal result = monthAllotRecordService.getAmountByRuleCode("amountType", new CaseInfo());
    }

    @Test
    public void testSaveAllMonthAllotRecord() throws Exception {
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));

        monthAllotRecordService.saveAllMonthAllotRecord(Arrays.<MonthAllocatedRecord>asList(new MonthAllocatedRecord()), new RuleCode(), TurnProperty.ASSIST);
    }
}
