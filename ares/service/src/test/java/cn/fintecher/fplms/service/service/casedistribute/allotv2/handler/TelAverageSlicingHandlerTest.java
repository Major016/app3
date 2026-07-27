package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmResourceTypeEnum;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class TelAverageSlicingHandlerTest {

    @InjectMocks
    private TelAverageSlicingHandler telAverageSlicingHandler;
    @Mock
    private RuleCodeService ruleCodeService;
    @Mock
    private AlgorithmAbstractHandler algorithmAbstractHandler;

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
    public void testDealAllotWhenAllotInputDTOIsNull() {
        allotInputDTO.setRuleCode("S1023");
        allotInputDTO.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        allotInputDTO.setDistributeModels(new LinkedList<>());
        List<AllotRunningModel> result = telAverageSlicingHandler.dealAllot(allotInputDTO);

        assertTrue(result.isEmpty());
        assertNotNull(algorithmAbstractHandler);
    }

    @Test
    public void testDealAllotWhenAllotInputDTOFieldsAreNull() {
        allotInputDTO.setRuleCode("S1023");
        allotInputDTO.setDistributeModels(new LinkedList<>());

        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());

        when(telAverageSlicingHandler.getAlgorithm("S1023")).thenReturn(ruleCodeAlgorithm);

        List<AllotRunningModel> result = telAverageSlicingHandler.dealAllot(allotInputDTO);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testDealAllotWhenAllotInputDTOFieldsAreNotNull() {
        allotInputDTO.setRuleCode("S1023");
        allotInputDTO.setDistributeModels(new LinkedList<>());

        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType());
        ruleCodeAlgorithm.setRuleCode("S1023");

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(1L);
        caseInfo1.setCaseNumber("123");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo1.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfo1.setOverdueDays(1);
        caseInfoList.add(caseInfo1);

        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        OutSourceAllotOutputDTO companyDto = new OutSourceAllotOutputDTO();
        companyDto.setCompanyId(1L);
        companyDto.setProportion(BigDecimal.ONE);

        companyDto.setAllotResult(caseInfoList);
        outputDTOList.add(companyDto);

        allotInputDTO.setRuleCode("S1023");

        List<OutCompanyDistributeConfig> companyDistributeConfigs = new ArrayList<>();
        OutCompanyDistributeConfig distributeConfig = new OutCompanyDistributeConfig();
        distributeConfig.setCompanyId(1L);
        distributeConfig.setDeptId(1L);
        distributeConfig.setDistributeScore(1);
        distributeConfig.setRuleCode("S1023");
        distributeConfig.setSort(1);
        companyDistributeConfigs.add(distributeConfig);

        when(ruleCodeService.queryAlgorithmByRuleCode("S1023")).thenReturn(ruleCodeAlgorithm);

        List<AllotRunningModel> result = telAverageSlicingHandler.dealAllot(allotInputDTO);

        assertEquals(0, result.size());
        verify(ruleCodeService, times(1)).queryAlgorithmByRuleCode("S1023");
    }

    @Test
    public void testDealAllotWhenAllotInputDTOFieldsAreNotNullOtherDistribute() {
        allotInputDTO.setRuleCode("S1023");

        LinkedList distributeModelList = new LinkedList<>();


        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType());
        ruleCodeAlgorithm.setRuleCode("S1023");

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(1L);
        caseInfo1.setCaseNumber("123");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo1.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfo1.setOverdueDays(1);
        caseInfoList.add(caseInfo1);

        AllotRunningModel runningModel = new AllotRunningModel();
        runningModel.setCaseInfo(caseInfoList);
        runningModel.setHandleId(1L);
        runningModel.setRuleCode("S1023");
        runningModel.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        runningModel.setAllocatedAmount(BigDecimal.ONE);
        runningModel.setAllocatedCount(1);
        runningModel.setProportion(BigDecimal.ONE);
        runningModel.setStockAmount(BigDecimal.ZERO);
        runningModel.setThisCaseCount(1);
        distributeModelList.add(runningModel);
        allotInputDTO.setDistributeModels(distributeModelList);

        when(ruleCodeService.queryAlgorithmByRuleCode("S1023")).thenReturn(ruleCodeAlgorithm);

        List<AllotRunningModel> result = telAverageSlicingHandler.dealAllot(allotInputDTO);

        assertEquals(1, result.size());
        verify(ruleCodeService, times(1)).queryAlgorithmByRuleCode("S1023");
    }

    @Test
    public void testDealAllotWhenAllotInputDTOFieldsAreNotNullForSlicingAlgorithm() {
        allotInputDTO.setRuleCode("S1023");

        LinkedList distributeModelList = new LinkedList<>();


        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType());
        ruleCodeAlgorithm.setRuleCode("S1023");

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(1L);
        caseInfo1.setCaseNumber("123");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo1.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo1.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfo1.setOverdueDays(1);
        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(1L);
        caseInfo2.setCaseNumber("123");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo2.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo2.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo2.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfo2.setOverdueDays(1);
        caseInfoList.add(caseInfo2);
        CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setId(1L);
        caseInfo3.setCaseNumber("123");
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setTotalOverdueAmount(BigDecimal.TEN);
        caseInfo3.setTotalOverduePrincipal(BigDecimal.ONE);
        caseInfo3.setTotalUnpaidPrincipal(BigDecimal.ONE);
        caseInfo3.setTotalUnpaidAmount(BigDecimal.TEN);
        caseInfo3.setOverdueDays(1);
        caseInfoList.add(caseInfo3);

        AllotRunningModel runningModel = new AllotRunningModel();
        runningModel.setCaseInfo(caseInfoList);
        runningModel.setHandleId(1L);
        runningModel.setRuleCode("S1023");
        runningModel.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        runningModel.setAllocatedAmount(BigDecimal.ONE);
        runningModel.setAllocatedCount(1);
        runningModel.setProportion(BigDecimal.ONE);
        runningModel.setStockAmount(BigDecimal.ZERO);
        runningModel.setThisCaseCount(1);
        distributeModelList.add(runningModel);
        allotInputDTO.setDistributeModels(distributeModelList);

        when(ruleCodeService.queryAlgorithmByRuleCode("S1023")).thenReturn(ruleCodeAlgorithm);

        List<AllotRunningModel> result = telAverageSlicingHandler.dealAllot(allotInputDTO);

        assertEquals(1, result.size());
        verify(ruleCodeService, times(1)).queryAlgorithmByRuleCode("S1023");
    }
}