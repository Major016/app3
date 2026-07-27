package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.repository.OutCompanyDistributeConfigRepository;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OutBalanceFactorAvgHandlerTest {

    @InjectMocks
    private OutBalanceFactorAvgHandler outBalanceFactorAvgHandler;

    @Mock
    private RuleCodeService ruleCodeService;
    @Mock
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;


    private RuleCodeAlgorithm ruleCodeAlgorithm;
    private AllotInputDTO allotInputDTO;
    private List<CaseInfo> caseInfoList;

    @Before
    public void setUp() {
        ruleCodeAlgorithm = new RuleCodeAlgorithm();
        allotInputDTO = new AllotInputDTO();
        caseInfoList = new ArrayList<>();

        allotInputDTO.setCaseInfoList(caseInfoList);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNull() {
        when(outBalanceFactorAvgHandler.getAlgorithm(any())).thenReturn(null);

        allotInputDTO.setRuleCode("");
        List<OutSourceAllotOutputDTO> result = outBalanceFactorAvgHandler.dealAllot(allotInputDTO);
        assertNull(result);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNotNull() {
        List<OutSourceAllotOutputDTO> expected = Collections.emptyList();
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        when(outBalanceFactorAvgHandler.getAlgorithm(any())).thenReturn(ruleCodeAlgorithm);

        List<OutSourceAllotOutputDTO> result = outBalanceFactorAvgHandler.dealAllot(allotInputDTO);
        assertSame(expected, result);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNotNullThenReturnsNull() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(1L);
        caseInfo1.setCaseNumber("123");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo1.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfoList.add(caseInfo1);

        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        OutSourceAllotOutputDTO companyDto = new OutSourceAllotOutputDTO();
        companyDto.setCompanyId(1L);

        companyDto.setAllotResult(caseInfoList);
        outputDTOList.add(companyDto);

        when(outBalanceFactorAvgHandler.getAlgorithm(any())).thenReturn(ruleCodeAlgorithm);

        List<OutCompanyDistributeConfig> companyDistributeConfigs = new ArrayList<>();
        OutCompanyDistributeConfig distributeConfig = new OutCompanyDistributeConfig();
        distributeConfig.setCompanyId(1L);
        distributeConfig.setDeptId(1L);
        distributeConfig.setDistributeScore(1);
        distributeConfig.setRuleCode("S1023");
        distributeConfig.setSort(1);
        companyDistributeConfigs.add(distributeConfig);


        when(outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn("S1023", null)).thenReturn(companyDistributeConfigs);

        // Act
        List<OutSourceAllotOutputDTO> result = outBalanceFactorAvgHandler.dealAllot(allotInputDTO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNotNullThenReturnsList() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(1L);
        caseInfo1.setCaseNumber("123");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo1.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfoList.add(caseInfo1);

        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        OutSourceAllotOutputDTO companyDto = new OutSourceAllotOutputDTO();
        companyDto.setCompanyId(1L);

        companyDto.setAllotResult(caseInfoList);
        outputDTOList.add(companyDto);

        when(outBalanceFactorAvgHandler.getAlgorithm(any())).thenReturn(ruleCodeAlgorithm);

        List<OutCompanyDistributeConfig> companyDistributeConfigs = new ArrayList<>();
        OutCompanyDistributeConfig distributeConfig = new OutCompanyDistributeConfig();
        distributeConfig.setCompanyId(1L);
        distributeConfig.setDeptId(1L);
        distributeConfig.setDistributeScore(1);
        distributeConfig.setRuleCode("S1023");
        distributeConfig.setSort(1);
        companyDistributeConfigs.add(distributeConfig);


        when(outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn("S1023", null)).thenReturn(companyDistributeConfigs);

        // Act
        List<OutSourceAllotOutputDTO> result = outBalanceFactorAvgHandler.dealAllot(allotInputDTO);

        // Assert
        assertSame(companyDistributeConfigs.size(), result.size());
    }
}