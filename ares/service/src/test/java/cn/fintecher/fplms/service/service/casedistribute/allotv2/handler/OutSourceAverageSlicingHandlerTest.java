package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.OutCompanyDistributeConfigRepository;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.UserService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmAvoidTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmResourceTypeEnum;
import org.apache.commons.collections.ArrayStack;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class OutSourceAverageSlicingHandlerTest {

    @InjectMocks
    private OutSourceAverageSlicingHandler outSourceAverageSlicingHandler;
    @Mock
    private RuleCodeService ruleCodeService;
    @Mock
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private UserService userService;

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
        // Arrange
        when(outSourceAverageSlicingHandler.getAlgorithm(anyString())).thenReturn(null);

        // Act
        allotInputDTO.setRuleCode("");
        List<OutSourceAllotOutputDTO> result = outSourceAverageSlicingHandler.dealAllot(allotInputDTO);

        // Assert
        assertNull(result);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNullThenReturnsNull() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());

        when(outSourceAverageSlicingHandler.getAlgorithm(anyString())).thenReturn(ruleCodeAlgorithm);

        // Act
        List<OutSourceAllotOutputDTO> result = outSourceAverageSlicingHandler.dealAllot(allotInputDTO);

        // Assert
        assertNull(result);
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNotNullThenAllotProcessIsCalled() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType());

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

        when(outSourceAverageSlicingHandler.getAlgorithm("S1023")).thenReturn(ruleCodeAlgorithm);

        when(outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn("S1023", null)).thenReturn(companyDistributeConfigs);

        // Act
        List<OutSourceAllotOutputDTO> result = outSourceAverageSlicingHandler.dealAllot(allotInputDTO);

        // Assert
        assertNotNull(result);
        assertSame(result.size(), outputDTOList.size());
    }

    @Test(expected = CjjClientException.class)
    public void testDealAllotWhenAlgorithmConfigIsNotNullThenOutCompanyProportionException() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.DEPARTMENT.getType());
        ruleCodeAlgorithm.setAvoidType(AlgorithmAvoidTypeEnum.AVOID_PRE.getType());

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
        companyDto.setDeptId(1L);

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

        when(outSourceAverageSlicingHandler.getAlgorithm("S1023")).thenReturn(ruleCodeAlgorithm);

        when(outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn("S1023", null)).thenReturn(companyDistributeConfigs);

        when(departmentService.queryById(distributeConfig.getDeptId())).thenReturn(Optional.empty());

        // Act
        List<OutSourceAllotOutputDTO> result = outSourceAverageSlicingHandler.dealAllot(allotInputDTO);

        // Assert
    }

    @Test
    public void testDealAllotWhenAlgorithmConfigIsNotNullThenOutCompanyProportionSendCase() {
        // Arrange
        ruleCodeAlgorithm.setRuleCode("S1023");
        ruleCodeAlgorithm.setBalanceFactor(BigDecimal.ONE);
        ruleCodeAlgorithm.setAmountType(AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
        ruleCodeAlgorithm.setResourceType(AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType());
        ruleCodeAlgorithm.setAvoidType(AlgorithmAvoidTypeEnum.NOT.name());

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
        companyDto.setDeptId(1L);
        companyDto.setAvoidPre(true);
        companyDto.setCurrentShardLimit(true);

        companyDto.setAllotResult(caseInfoList);

        OutSourceAllotOutputDTO companyDto1 = new OutSourceAllotOutputDTO();
        companyDto1.setCompanyId(2L);
        companyDto1.setProportion(BigDecimal.ONE);
        companyDto1.setDeptId(1L);
        companyDto1.setAvoidPre(true);
        companyDto1.setCurrentShardLimit(true);
        companyDto1.setAllotResult(new ArrayList<>());
        outputDTOList.add(companyDto1);

        allotInputDTO.setRuleCode("S1023");

        List<OutCompanyDistributeConfig> companyDistributeConfigs = new ArrayList<>();
        OutCompanyDistributeConfig distributeConfig = new OutCompanyDistributeConfig();
        distributeConfig.setCompanyId(1L);
        distributeConfig.setDeptId(1L);
        distributeConfig.setDistributeScore(1);
        distributeConfig.setRuleCode("S1023");
        distributeConfig.setSort(1);
        companyDistributeConfigs.add(distributeConfig);

        Department department = new Department();
        department.setId(1L);
        department.setDeptCode("00000");

        when(outSourceAverageSlicingHandler.getAlgorithm("S1023")).thenReturn(ruleCodeAlgorithm);

        when(outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn("S1023", null)).thenReturn(companyDistributeConfigs);

//        when(departmentService.queryById(1L)).thenReturn(Optional.of(department));

        List<User> userList = new ArrayStack();
        User user = new User();
        user.setId(1L);
        user.setDepartment(department);
        user.setDept("00000");
        user.setCaseSwitch(SwitchState.OPEN);
        user.setProportion(BigDecimal.ONE);
        userList.add(user);

        // Act
        List<OutSourceAllotOutputDTO> result = outSourceAverageSlicingHandler.dealAllot(allotInputDTO);

        // Assert
        assertNotNull(result);
        assertTrue(result.size() > 0);

        verify(outCompanyDistributeConfigRepository, times(1)).findByRuleCodeAndCompanyIdIn("S1023", null);

//        verify(departmentService, times(1)).queryById(1L);
    }
}