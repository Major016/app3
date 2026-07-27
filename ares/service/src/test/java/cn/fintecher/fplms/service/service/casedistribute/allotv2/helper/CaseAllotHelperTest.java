package cn.fintecher.fplms.service.service.casedistribute.allotv2.helper;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class CaseAllotHelperTest {

    @InjectMocks
    private CaseAllotHelper caseAllotHelper;

    private RuleCodeAlgorithm ruleCodeAlgorithm;

    private CaseInfo caseInfo;

    @Before
    public void setUp() {
        caseInfo = new CaseInfo();
        caseInfo.setTotalOverdueAmount(new BigDecimal(1000));
        ruleCodeAlgorithm = new RuleCodeAlgorithm();
    }

    @Test
    public void testGetAllotAmountByAlgorithmWhenRuleCodeAlgorithmIsNullThenReturnTotalOverdueAmount() {
        BigDecimal result = caseAllotHelper.getAllotAmountByAlgorithm(null, caseInfo);
        assertEquals(BigDecimal.valueOf(1000), result);
    }

    @Test
    public void testGetAllotAmountByAlgorithmWhenRuleCodeAlgorithmIsNotNullThenReturnCalculatedAmount() {
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        caseInfo.setTotalUnpaidAmount(new BigDecimal(2000));

        BigDecimal result = caseAllotHelper.getAllotAmountByAlgorithm(ruleCodeAlgorithm, caseInfo);
        assertEquals(BigDecimal.valueOf(2000), result);
    }
}