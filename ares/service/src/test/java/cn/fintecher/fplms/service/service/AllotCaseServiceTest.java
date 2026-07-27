package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.algorithm.AbstractAlgorithmStrategy;
import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.impl.NumberWaterRandomImpl;
import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserSchedulingRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AllotCaseServiceTest {

    @Mock
    private MonthAllocatedRecRepository mockMonthAllocatedRecRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private TelCaseTransferService mockTelCaseTransferService;
    @Mock
    private MonthAllotRecordService mockMonthAllotRecordService;
    @Mock
    private CaseTurnRecordService mockCaseTurnRecordService;
    @Mock
    private CaseInfoRecordService mockCaseInfoRecordService;
    @Mock
    private CaseInfoService mockCaseInfoService;
    @Mock
    private UserResource mockManagementClient;
    @Mock
    private AllotResultDetailService mockAllotResultDetailService;
    @Mock
    private CollectionDetailService mockCollectionDetailService;
    @Mock
    private ConstantConfigService mockConstantConfigService;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private UserSchedulingRepository mockUserSchedulingRepository;
    @Mock
    private Configs mockConfigs;
    @Mock
    private AllotCaseService mockInteriorAllotCaseService;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private CaseAuthComponent mockCaseAuthComponent;
    @Mock
    private RuleCodeService mockRuleCodeService;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private AlgorithmHandlerFactory mockAlgorithmHandlerFactory;

    @Mock
    private AlgorithmAbstractHandler algorithmAbstractHandler;
    @Mock
    private UserService userService;
    @Mock
    private NumberWaterRandomImpl numberWaterRandomImpl;
    @Mock
    private AlgorithmHandle algorithmHandle;
    @InjectMocks
    private AllotCaseService allotCaseServiceUnderTest;

    @Test
    public void testAllotByFixedNumber() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("1");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final LinkedList<AllotRunningModel> distributionModeList = new LinkedList<>(Arrays.asList(allotRunningModel));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setEntityId("entityId");
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        entityModel1.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        final List<EntityModel> entityModelList = Arrays.asList(entityModel1);
        final Handle handle = new Handle();
        handle.setId(0L);
        handle.setRuleId(0L);
        handle.setUserId(0L);
        handle.setCreatedId(0L);
        handle.setCreatedRealName("createdRealName");
        final List<Handle> handlerList = Arrays.asList(handle);
        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();

        // Run the test
        allotCaseServiceUnderTest.allotByFixedNumber(distributionModeList, entityModelList, handlerList,
                ChangeHandType.FORCE, queueAllocatedRecMap);

        // Verify the results
    }

    @Test
    public void testAllotByFixedAmount() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("1");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final LinkedList<AllotRunningModel> distributionMode = new LinkedList<>(Arrays.asList(allotRunningModel));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setEntityId("entityId");
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        entityModel1.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        final List<EntityModel> entityModelList = Arrays.asList(entityModel1);
        final Handle handle = new Handle();
        handle.setId(0L);
        handle.setRuleId(0L);
        handle.setUserId(0L);
        handle.setCreatedId(0L);
        handle.setCreatedRealName("createdRealName");
        final List<Handle> handlerList = Arrays.asList(handle);
        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();

        // Run the test
        allotCaseServiceUnderTest.allotByFixedAmount(distributionMode, entityModelList, handlerList,
                ChangeHandType.FORCE, queueAllocatedRecMap);

        // Verify the results
    }








    @Test
    public void testFindMonthAllocatedRecords() {
        // Setup
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();
        monthAllocatedRecord.setUserId(0L);
        monthAllocatedRecord.setHandleCode("agentCode");
        monthAllocatedRecord.setAllocatedYear(2020);
        monthAllocatedRecord.setAllocatedMonth(1);
        monthAllocatedRecord.setAllocatedNumber(0);
        monthAllocatedRecord.setAllocatedAmount(new BigDecimal("0.00"));
        final List<MonthAllocatedRecord> expectedResult = Arrays.asList(monthAllocatedRecord);

        // Configure MonthAllocatedRecRepository.findAll(...).
        final MonthAllocatedRecord monthAllocatedRecord1 = new MonthAllocatedRecord();
        monthAllocatedRecord1.setUserId(0L);
        monthAllocatedRecord1.setHandleCode("agentCode");
        monthAllocatedRecord1.setAllocatedYear(2020);
        monthAllocatedRecord1.setAllocatedMonth(1);
        monthAllocatedRecord1.setAllocatedNumber(0);
        monthAllocatedRecord1.setAllocatedAmount(new BigDecimal("0.00"));
        final Iterable<MonthAllocatedRecord> monthAllocatedRecords = Arrays.asList(monthAllocatedRecord1);
//        when(mockMonthAllocatedRecRepository.findAll(new BooleanBuilder(null))).thenReturn(monthAllocatedRecords);

        // Run the test
        final List<MonthAllocatedRecord> result = allotCaseServiceUnderTest.findMonthAllocatedRecords(ruleCode,
                Arrays.asList(0L));

        // Verify the results
    }

    @Test
    public void testFindMonthAllocatedRecords_MonthAllocatedRecRepositoryReturnsNoItems() {
        // Setup
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

//        when(mockMonthAllocatedRecRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<MonthAllocatedRecord> result = allotCaseServiceUnderTest.findMonthAllocatedRecords(ruleCode,
                Arrays.asList(0L));

        // Verify the results
    }

    @Test
    public void testInitDistributeModel() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final HandleResponse handleResponse = new HandleResponse();
        handleResponse.setId(0L);
        handleResponse.setUserId(0L);
        handleResponse.setRealName("realName");
        handleResponse.setEmployeeNumber("agentCode");
        handleResponse.setDeptName("deptName");
        handleResponse.setCaseSwitch(SwitchState.OPEN);
        handleResponse.setUserStatus(ProfessionalStatus.ONTHEJOB);
        handleResponse.setProportion(new BigDecimal("0.00"));
        final LinkedList<HandleResponse> handlerList = new LinkedList<>(Arrays.asList(handleResponse));
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final LinkedList<AllotRunningModel> expectedResult = new LinkedList<>(Arrays.asList(allotRunningModel));
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Arrays.asList("value"));

        // Run the test
        final LinkedList<AllotRunningModel> result = allotCaseServiceUnderTest.initDistributeModel(caseInfoList,
                handlerList, ruleCode, "type");

        // Verify the results
    }

    @Test
    public void testInitDistributeModel_CaseInfoRecordRepositoryFindByAssistCollectorCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final HandleResponse handleResponse = new HandleResponse();
        handleResponse.setId(0L);
        handleResponse.setUserId(0L);
        handleResponse.setRealName("realName");
        handleResponse.setEmployeeNumber("agentCode");
        handleResponse.setDeptName("deptName");
        handleResponse.setCaseSwitch(SwitchState.OPEN);
        handleResponse.setUserStatus(ProfessionalStatus.ONTHEJOB);
        handleResponse.setProportion(new BigDecimal("0.00"));
        final LinkedList<HandleResponse> handlerList = new LinkedList<>(Arrays.asList(handleResponse));
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Collections.emptyList());

        // Run the test
        final LinkedList<AllotRunningModel> result = allotCaseServiceUnderTest.initDistributeModel(caseInfoList,
                handlerList, ruleCode, "type");

        // Verify the results
    }

    @Test
    public void testInitDistributeModel_CaseInfoRecordRepositoryFindByHandCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final HandleResponse handleResponse = new HandleResponse();
        handleResponse.setId(0L);
        handleResponse.setUserId(0L);
        handleResponse.setRealName("realName");
        handleResponse.setEmployeeNumber("agentCode");
        handleResponse.setDeptName("deptName");
        handleResponse.setCaseSwitch(SwitchState.OPEN);
        handleResponse.setUserStatus(ProfessionalStatus.ONTHEJOB);
        handleResponse.setProportion(new BigDecimal("0.00"));
        final LinkedList<HandleResponse> handlerList = new LinkedList<>(Arrays.asList(handleResponse));
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Collections.emptyList());

        // Run the test
        final LinkedList<AllotRunningModel> result = allotCaseServiceUnderTest.initDistributeModel(caseInfoList,
                handlerList, ruleCode, "type");

        // Verify the results
    }


    @Test
    public void testAllotNumberAverageSlicingAlgorithm() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Arrays.asList("value"));

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithm(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);

        // Verify the results
        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithm_CaseInfoRecordRepositoryFindByAssistCollectorCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Collections.emptyList());

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithm(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);

        // Verify the results
        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithm_CaseInfoRecordRepositoryFindByHandCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Collections.emptyList());

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithm(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);

        // Verify the results
        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithmV2() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Arrays.asList("value"));

        // Configure RuleCodeService.queryAlgorithmByRuleCode(...).
        final RuleCodeAlgorithm ruleCodeAlgorithm = new RuleCodeAlgorithm();
        ruleCodeAlgorithm.setId(0L);
        ruleCodeAlgorithm.setRuleCode("ruleCode");
        ruleCodeAlgorithm.setAvoidType("avoidType");
        ruleCodeAlgorithm.setAmountType("amountType");
        ruleCodeAlgorithm.setResourceType("resourceType");
        when(mockRuleCodeService.queryAlgorithmByRuleCode("ruleCode")).thenReturn(ruleCodeAlgorithm);

        when(mockAlgorithmHandlerFactory.getHandlerMap(anyString())).thenReturn(algorithmAbstractHandler);

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithmV2(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);


    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithmV2_CaseInfoRecordRepositoryFindByAssistCollectorCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
//        when(mockCaseInfoRecordRepository.findByAssistCollectorCode(0L)).thenReturn(Collections.emptyList());

        // Configure RuleCodeService.queryAlgorithmByRuleCode(...).
        final RuleCodeAlgorithm ruleCodeAlgorithm = new RuleCodeAlgorithm();
        ruleCodeAlgorithm.setId(0L);
        ruleCodeAlgorithm.setRuleCode("ruleCode");
        ruleCodeAlgorithm.setAvoidType("avoidType");
        ruleCodeAlgorithm.setAmountType("amountType");
        ruleCodeAlgorithm.setResourceType("resourceType");
        when(mockRuleCodeService.queryAlgorithmByRuleCode("ruleCode")).thenReturn(ruleCodeAlgorithm);

        when(mockAlgorithmHandlerFactory.getHandlerMap(anyString())).thenReturn(algorithmAbstractHandler);

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithmV2(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);

    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithmV2_CaseInfoRecordRepositoryFindByHandCodeReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
//        when(mockCaseInfoRecordRepository.findAssistCountByHandCode(Arrays.asList(0L))).thenReturn(0);
        when(mockCaseInfoRecordRepository.findByHandCode(0L)).thenReturn(Collections.emptyList());

        // Configure RuleCodeService.queryAlgorithmByRuleCode(...).
        final RuleCodeAlgorithm ruleCodeAlgorithm = new RuleCodeAlgorithm();
        ruleCodeAlgorithm.setId(0L);
        ruleCodeAlgorithm.setRuleCode("ruleCode");
        ruleCodeAlgorithm.setAvoidType("avoidType");
        ruleCodeAlgorithm.setAmountType("amountType");
        ruleCodeAlgorithm.setResourceType("resourceType");
        when(mockRuleCodeService.queryAlgorithmByRuleCode("ruleCode")).thenReturn(ruleCodeAlgorithm);

        when(mockAlgorithmHandlerFactory.getHandlerMap(anyString())).thenReturn(algorithmAbstractHandler);

        // Run the test
        allotCaseServiceUnderTest.allotNumberAverageSlicingAlgorithmV2(caseInfoList, users, ruleCode, taskLog,
                allUserInfo);

        // Verify the results
        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }

    @Test
    public void testHandleResponses() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final HandleResponse handleResponse = new HandleResponse();
        handleResponse.setId(0L);
        handleResponse.setUserId(0L);
        handleResponse.setRealName("realName");
        handleResponse.setEmployeeNumber("agentCode");
        handleResponse.setDeptName("deptName");
        handleResponse.setCaseSwitch(SwitchState.OPEN);
        handleResponse.setUserStatus(ProfessionalStatus.ONTHEJOB);
        handleResponse.setProportion(new BigDecimal("0.00"));
        final List<HandleResponse> expectedResult = Arrays.asList(handleResponse);

        // Run the test
        final List<HandleResponse> result = allotCaseServiceUnderTest.handleResponses(users);

        // Verify the results
    }


    @Test
    public void testAddAllotMonthRecord() {
        // Setup
        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));

        // Run the test
        allotCaseServiceUnderTest.addAllotMonthRecord(queueAllocatedRecMap, entityModel, "agentCode");

        // Verify the results
    }


    @Test
    public void testAllotNumberWater() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
        when(mockCaseInfoRecordRepository.overdueMoney(0L)).thenReturn(new BigDecimal("0.00"));

        // Configure MonthAllocatedRecRepository.findAll(...).
        final MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();
        monthAllocatedRecord.setUserId(0L);
        monthAllocatedRecord.setHandleCode("agentCode");
        monthAllocatedRecord.setAllocatedYear(2020);
        monthAllocatedRecord.setAllocatedMonth(1);
        monthAllocatedRecord.setAllocatedNumber(0);
        monthAllocatedRecord.setAllocatedAmount(new BigDecimal("0.00"));
        final Iterable<MonthAllocatedRecord> monthAllocatedRecords = Arrays.asList(monthAllocatedRecord);
//        when(mockMonthAllocatedRecRepository.findAll(new BooleanBuilder(null))).thenReturn(monthAllocatedRecords);

        // Run the test
        allotCaseServiceUnderTest.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);

        // Verify the results
        // Confirm MonthAllotRecordService.allocatedRecData(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        final AllotRunningModel runDistributeModel = new AllotRunningModel();
        runDistributeModel.setFixedCount("fixedCount");
        runDistributeModel.setProportion(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedAmount(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedCount(0);
        runDistributeModel.setCollectorCode("agentCode");
        runDistributeModel.setHandleId(0L);
        runDistributeModel.setMonthAllocateCount(1);
        runDistributeModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        runDistributeModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo2.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setRuleCode("ruleCode");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo2.setRuleName("ruleName");
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setTenantCode("tenantCode");
        runDistributeModel.setCaseInfo(Arrays.asList(caseInfo2));
        runDistributeModel.setRuleCode("ruleCode");
        runDistributeModel.setThisCaseCount(0);
        runDistributeModel.setStockOverdueMoney(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedFlag(false);
        runDistributeModel.setAllocatedOverdueDays(0);
        runDistributeModel.setOverdueDayAverage(1);
        runDistributeModel.setAmountAverage(new BigDecimal("0.00"));
        runDistributeModel.setFlag(false);
        runDistributeModel.setAmountType("amountType");
        runDistributeModel.setRandomValue(0.0);
        mockMonthAllotRecordService.allocatedRecData(caseInfo1, runDistributeModel, new HashMap<>());

        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel1));
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo3.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo3.setOverdueDays(0);
        caseInfo3.setRuleCode("ruleCode");
        caseInfo3.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo3.setRuleName("ruleName");
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo3));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }

    @Test
    public void testAllotNumberWater_MonthAllocatedRecRepositoryReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> users = Arrays.asList(user);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user1);
        when(mockCaseInfoRecordRepository.overdueMoney(0L)).thenReturn(new BigDecimal("0.00"));
//        when(mockMonthAllocatedRecRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        allotCaseServiceUnderTest.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);

        // Verify the results
        // Confirm MonthAllotRecordService.allocatedRecData(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        final AllotRunningModel runDistributeModel = new AllotRunningModel();
        runDistributeModel.setFixedCount("fixedCount");
        runDistributeModel.setProportion(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedAmount(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedCount(0);
        runDistributeModel.setCollectorCode("agentCode");
        runDistributeModel.setHandleId(0L);
        runDistributeModel.setMonthAllocateCount(1);
        runDistributeModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        runDistributeModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo2.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setRuleCode("ruleCode");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo2.setRuleName("ruleName");
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setTenantCode("tenantCode");
        runDistributeModel.setCaseInfo(Arrays.asList(caseInfo2));
        runDistributeModel.setRuleCode("ruleCode");
        runDistributeModel.setThisCaseCount(0);
        runDistributeModel.setStockOverdueMoney(new BigDecimal("0.00"));
        runDistributeModel.setAllocatedFlag(false);
        runDistributeModel.setAllocatedOverdueDays(0);
        runDistributeModel.setOverdueDayAverage(1);
        runDistributeModel.setAmountAverage(new BigDecimal("0.00"));
        runDistributeModel.setFlag(false);
        runDistributeModel.setAmountType("amountType");
        runDistributeModel.setRandomValue(0.0);
        mockMonthAllotRecordService.allocatedRecData(caseInfo1, runDistributeModel, new HashMap<>());

        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel1));
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo3.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo3.setOverdueDays(0);
        caseInfo3.setRuleCode("ruleCode");
        caseInfo3.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo3.setRuleName("ruleName");
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo3));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user2 = new User();
        user2.setId(0L);
        user2.setRealName("realName");
        user2.setEmployeeNumber("agentCode");
        user2.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user2.setCaseSwitch(SwitchState.OPEN);
        final Department department2 = new Department();
        department2.setDeptName("deptName");
        user2.setDepartment(department2);
        user2.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user2);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }





    @Test
    public void testDealWithAllotResult() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user);

        // Run the test
        allotCaseServiceUnderTest.dealWithAllotResult(distributedMode, taskLog, ruleCode, queueAllocatedRecMap,
                allUserInfo, 0);

        // Verify the results
        // Confirm AllotCaseService.dealWithAllotData(...).
        final AllotRunningModel allotRunningModel1 = new AllotRunningModel();
        allotRunningModel1.setFixedCount("fixedCount");
        allotRunningModel1.setProportion(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedCount(0);
        allotRunningModel1.setCollectorCode("agentCode");
        allotRunningModel1.setHandleId(0L);
        allotRunningModel1.setMonthAllocateCount(1);
        allotRunningModel1.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel1.setEntityModelList(Arrays.asList(entityModel1));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel1.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel1.setRuleCode("ruleCode");
        allotRunningModel1.setThisCaseCount(0);
        allotRunningModel1.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedFlag(false);
        allotRunningModel1.setAllocatedOverdueDays(0);
        allotRunningModel1.setOverdueDayAverage(1);
        allotRunningModel1.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel1.setFlag(false);
        allotRunningModel1.setAmountType("amountType");
        allotRunningModel1.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode1 = Arrays.asList(allotRunningModel1);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");
        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo1 = Arrays.asList(user1);
        mockInteriorAllotCaseService.dealWithAllotData(distributedMode1, 0L, ruleCode1, new HashMap<>(),
                allUserInfo1, 0);
    }



    @Test
    public void testDealWithAllotData_UserResourceReturnsNoItems() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setFixedCount("fixedCount");
        allotRunningModel.setProportion(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedCount(0);
        allotRunningModel.setCollectorCode("agentCode");
        allotRunningModel.setHandleId(0L);
        allotRunningModel.setMonthAllocateCount(1);
        allotRunningModel.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel = new EntityModel();
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        allotRunningModel.setCaseInfo(Arrays.asList(caseInfo));
        allotRunningModel.setRuleCode("ruleCode");
        allotRunningModel.setThisCaseCount(0);
        allotRunningModel.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel.setAllocatedFlag(false);
        allotRunningModel.setAllocatedOverdueDays(0);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel.setFlag(false);
        allotRunningModel.setAmountType("amountType");
        allotRunningModel.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        final Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> allUserInfo = Arrays.asList(user);

        // Configure UserResource.getAllUserInfo(...).
        final AllotRunningModel allotRunningModel1 = new AllotRunningModel();
        allotRunningModel1.setFixedCount("fixedCount");
        allotRunningModel1.setProportion(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedAmount(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedCount(0);
        allotRunningModel1.setCollectorCode("agentCode");
        allotRunningModel1.setHandleId(0L);
        allotRunningModel1.setMonthAllocateCount(1);
        allotRunningModel1.setMonthAllocateAmount(new BigDecimal("0.00"));
        final EntityModel entityModel1 = new EntityModel();
        entityModel1.setCodes(new HashSet<>(Arrays.asList("value")));
        entityModel1.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel1.setEntityModelList(Arrays.asList(entityModel1));
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        allotRunningModel1.setCaseInfo(Arrays.asList(caseInfo1));
        allotRunningModel1.setRuleCode("ruleCode");
        allotRunningModel1.setThisCaseCount(0);
        allotRunningModel1.setStockOverdueMoney(new BigDecimal("0.00"));
        allotRunningModel1.setAllocatedFlag(false);
        allotRunningModel1.setAllocatedOverdueDays(0);
        allotRunningModel1.setOverdueDayAverage(1);
        allotRunningModel1.setAmountAverage(new BigDecimal("0.00"));
        allotRunningModel1.setFlag(false);
        allotRunningModel1.setAmountType("amountType");
        allotRunningModel1.setRandomValue(0.0);
        final List<AllotRunningModel> distributedMode1 = Arrays.asList(allotRunningModel1);
//        when(mockManagementClient.getAllUserInfo(distributedMode1)).thenReturn(Collections.emptyList());

        when(mockConfigs.getCaseDistributeDouDiRules()).thenReturn(Arrays.asList("value"));

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo2.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo2.setOverdueDays(0);
        caseInfo2.setRuleCode("ruleCode");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo2.setRuleName("ruleName");
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo2);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setCurrentCollectorCode("handCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("system");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setTenantCode("tenantCode");
        final Iterable<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfoRecords);

        // Configure TelCaseTransferService.initCaseTurnRecord(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("deptName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("system");
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setRuleCode("ruleCode");
        caseTurnRecord1.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("deptName");
        caseTurnRecord1.setCurrentCollectorName("realName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setOperatorId(0L);
        caseTurnRecord1.setOperatorRealName("system");
        final CaseInfo caseInfo3 = new CaseInfo();
        caseInfo3.setCaseNumber("caseNumber");
        caseInfo3.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo3.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo3.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo3.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo3.setOverdueDays(0);
        caseInfo3.setRuleCode("ruleCode");
        caseInfo3.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo3.setRuleName("ruleName");
        caseInfo3.setRuleCategory(RuleCategory.SELF);
        caseInfo3.setTenantCode("tenantCode");
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo4 = new CaseInfo();
        caseInfo4.setCaseNumber("caseNumber");
        caseInfo4.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo4.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo4.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo4.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo4.setOverdueDays(0);
        caseInfo4.setRuleCode("ruleCode");
        caseInfo4.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo4.setRuleName("ruleName");
        caseInfo4.setRuleCategory(RuleCategory.SELF);
        caseInfo4.setTenantCode("tenantCode");
        caseInfoRecord1.setCaseInfo(caseInfo4);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("realName");
        caseInfoRecord1.setCurrentCollectorCode("handCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setOperatorRealName("system");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setTenantCode("tenantCode");
//        when(mockTelCaseTransferService.initCaseTurnRecord(caseTurnRecord1, caseInfo3, UserModel.builder()
//                .realName("realName")
//                .userId(0L)
//                .deptId(0L)
//                .deptName("deptName")
//                .deptCode("deptCode")
//                .handCode("handCode")
//                .build(), caseInfoRecord1, TurnType.AUTOMATIC)).thenReturn(caseTurnRecord);

//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Run the test
        allotCaseServiceUnderTest.dealWithAllotData(distributedMode, 0L, ruleCode, queueAllocatedRecMap, allUserInfo,
                0);

        // Verify the results


        // Confirm MonthAllotRecordService.saveAllMonthAllotRecord(...).
        final MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();
        monthAllocatedRecord.setUserId(0L);
        monthAllocatedRecord.setHandleCode("agentCode");
        monthAllocatedRecord.setAllocatedYear(2020);
        monthAllocatedRecord.setAllocatedMonth(1);
        monthAllocatedRecord.setAllocatedNumber(0);
        monthAllocatedRecord.setAllocatedAmount(new BigDecimal("0.00"));
        final List<MonthAllocatedRecord> monthAllocatedRecordList = Arrays.asList(monthAllocatedRecord);
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setLockEndDate(LockEndDate.OFF);
        ruleCode1.setExpireMonth(1);
        ruleCode1.setExpireDay(1);
        ruleCode1.setCodeDistributeType("codeDistributeType");


        // Confirm CaseTurnRecordService.saveAllCaseTurnRecord(...).
        final CaseTurnRecord caseTurnRecord2 = new CaseTurnRecord();
        caseTurnRecord2.setCaseNumber("caseNumber");
        caseTurnRecord2.setTurnType(TurnType.MANUAL);
        caseTurnRecord2.setRuleCode("ruleCode");
        caseTurnRecord2.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord2.setDeptId(0L);
        caseTurnRecord2.setDeptName("deptName");
        caseTurnRecord2.setCurrentCollectorName("realName");
        caseTurnRecord2.setCurrentCollectorId(0L);
        caseTurnRecord2.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord2.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord2.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord2.setOperatorId(0L);
        caseTurnRecord2.setOperatorRealName("system");
        final List<CaseTurnRecord> caseTurnRecords = Arrays.asList(caseTurnRecord2);

        // Confirm CaseInfoService.saveAllCaseInfo(...).
        final CaseInfo caseInfo5 = new CaseInfo();
        caseInfo5.setCaseNumber("caseNumber");
        caseInfo5.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo5.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo5.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo5.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo5.setOverdueDays(0);
        caseInfo5.setRuleCode("ruleCode");
        caseInfo5.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo5.setRuleName("ruleName");
        caseInfo5.setRuleCategory(RuleCategory.SELF);
        caseInfo5.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo5);

        // Confirm CaseInfoRecordService.saveCaseInforRecords(...).
        final CaseInfoRecord caseInfoRecord2 = new CaseInfoRecord();
        final CaseInfo caseInfo6 = new CaseInfo();
        caseInfo6.setCaseNumber("caseNumber");
        caseInfo6.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo6.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo6.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo6.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo6.setOverdueDays(0);
        caseInfo6.setRuleCode("ruleCode");
        caseInfo6.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo6.setRuleName("ruleName");
        caseInfo6.setRuleCategory(RuleCategory.SELF);
        caseInfo6.setTenantCode("tenantCode");
        caseInfoRecord2.setCaseInfo(caseInfo6);
        caseInfoRecord2.setCurrentCollectorId(0L);
        caseInfoRecord2.setCurrentCollectorRealName("realName");
        caseInfoRecord2.setCurrentCollectorCode("handCode");
        caseInfoRecord2.setDeptId(0L);
        caseInfoRecord2.setDeptCode("deptCode");
        caseInfoRecord2.setDeptName("deptName");
        caseInfoRecord2.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord2.setRuleCode("ruleCode");
        caseInfoRecord2.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord2.setOperatorRealName("system");
        caseInfoRecord2.setOperatorId(0L);
        caseInfoRecord2.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords1 = Arrays.asList(caseInfoRecord2);

        // Confirm CaseInfoRecordService.updatedCaseInforRecords(...).
        final CaseInfoRecord caseInfoRecord3 = new CaseInfoRecord();
        final CaseInfo caseInfo7 = new CaseInfo();
        caseInfo7.setCaseNumber("caseNumber");
        caseInfo7.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo7.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo7.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo7.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo7.setOverdueDays(0);
        caseInfo7.setRuleCode("ruleCode");
        caseInfo7.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo7.setRuleName("ruleName");
        caseInfo7.setRuleCategory(RuleCategory.SELF);
        caseInfo7.setTenantCode("tenantCode");
        caseInfoRecord3.setCaseInfo(caseInfo7);
        caseInfoRecord3.setCurrentCollectorId(0L);
        caseInfoRecord3.setCurrentCollectorRealName("realName");
        caseInfoRecord3.setCurrentCollectorCode("handCode");
        caseInfoRecord3.setDeptId(0L);
        caseInfoRecord3.setDeptCode("deptCode");
        caseInfoRecord3.setDeptName("deptName");
        caseInfoRecord3.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord3.setRuleCode("ruleCode");
        caseInfoRecord3.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord3.setOperatorRealName("system");
        caseInfoRecord3.setOperatorId(0L);
        caseInfoRecord3.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords2 = Arrays.asList(caseInfoRecord3);

        // Confirm AllotResultDetailService.saveAllotResultDetails(...).
        final CaseInfoRecord caseInfoRecord4 = new CaseInfoRecord();
        final CaseInfo caseInfo8 = new CaseInfo();
        caseInfo8.setCaseNumber("caseNumber");
        caseInfo8.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo8.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo8.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo8.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo8.setOverdueDays(0);
        caseInfo8.setRuleCode("ruleCode");
        caseInfo8.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo8.setRuleName("ruleName");
        caseInfo8.setRuleCategory(RuleCategory.SELF);
        caseInfo8.setTenantCode("tenantCode");
        caseInfoRecord4.setCaseInfo(caseInfo8);
        caseInfoRecord4.setCurrentCollectorId(0L);
        caseInfoRecord4.setCurrentCollectorRealName("realName");
        caseInfoRecord4.setCurrentCollectorCode("handCode");
        caseInfoRecord4.setDeptId(0L);
        caseInfoRecord4.setDeptCode("deptCode");
        caseInfoRecord4.setDeptName("deptName");
        caseInfoRecord4.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord4.setRuleCode("ruleCode");
        caseInfoRecord4.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord4.setOperatorRealName("system");
        caseInfoRecord4.setOperatorId(0L);
        caseInfoRecord4.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecordList = Arrays.asList(caseInfoRecord4);

        // Confirm CollectionDetailService.saveCollectionDetail(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final List<User> userList = Arrays.asList(user1);
        final RuleCode ruleCode2 = new RuleCode();
        ruleCode2.setRuleCode("ruleCode");
        ruleCode2.setRuleName("ruleName");
        ruleCode2.setRuleCategory(RuleCategory.SELF);
        ruleCode2.setLockEndDate(LockEndDate.OFF);
        ruleCode2.setExpireMonth(1);
        ruleCode2.setExpireDay(1);
        ruleCode2.setCodeDistributeType("codeDistributeType");

        // Confirm CaseAuthComponent.initRecordAuthDetail(...).
        final CaseInfoRecord caseInfoRecord5 = new CaseInfoRecord();
        final CaseInfo caseInfo9 = new CaseInfo();
        caseInfo9.setCaseNumber("caseNumber");
        caseInfo9.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo9.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo9.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo9.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo9.setOverdueDays(0);
        caseInfo9.setRuleCode("ruleCode");
        caseInfo9.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo9.setRuleName("ruleName");
        caseInfo9.setRuleCategory(RuleCategory.SELF);
        caseInfo9.setTenantCode("tenantCode");
        caseInfoRecord5.setCaseInfo(caseInfo9);
        caseInfoRecord5.setCurrentCollectorId(0L);
        caseInfoRecord5.setCurrentCollectorRealName("realName");
        caseInfoRecord5.setCurrentCollectorCode("handCode");
        caseInfoRecord5.setDeptId(0L);
        caseInfoRecord5.setDeptCode("deptCode");
        caseInfoRecord5.setDeptName("deptName");
        caseInfoRecord5.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord5.setRuleCode("ruleCode");
        caseInfoRecord5.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord5.setOperatorRealName("system");
        caseInfoRecord5.setOperatorId(0L);
        caseInfoRecord5.setTenantCode("tenantCode");
        mockCaseAuthComponent.initRecordAuthDetail(caseInfoRecord5);
    }




    @Test
    public void testGetMonthAllocatedRedisForDouDiRule() {
        // Setup
        final MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();
        monthAllocatedRecord.setUserId(0L);
        monthAllocatedRecord.setHandleCode("agentCode");
        monthAllocatedRecord.setAllocatedYear(2020);
        monthAllocatedRecord.setAllocatedMonth(1);
        monthAllocatedRecord.setAllocatedNumber(0);
        monthAllocatedRecord.setAllocatedAmount(new BigDecimal("0.00"));
        final List<MonthAllocatedRecord> expectedResult = Arrays.asList(monthAllocatedRecord);
        ValueOperations valueOperations = mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        final List<MonthAllocatedRecord> result = allotCaseServiceUnderTest.getMonthAllocatedRedisForDouDiRule("key");

        // Verify the results
    }

    @Test
    public void testDeleteMonthAllocatedRedisForDouDiRule() {
        // Setup
        // Run the test
        allotCaseServiceUnderTest.deleteMonthAllocatedRedisForDouDiRule("key");

        // Verify the results
    }

    @Test
    public void testSetPublicResource() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");

        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setRuleCode("ruleCode");
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("deptName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setOperatorRealName("system");

        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo1.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setCurrentCollectorCode("handCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("system");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setTenantCode("tenantCode");

        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.N_DAY);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        // Run the test
        allotCaseServiceUnderTest.setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);

        // Verify the results
    }

    @Test
    public void testShiftOutCaseTurnRecord() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setTotalUnpaidAmount(new BigDecimal("0.00"));
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setRuleName("ruleName");
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setCurrentCollectorCode("handCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("system");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setTenantCode("tenantCode");

        final CaseTurnRecord expectedResult = new CaseTurnRecord();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setTurnType(TurnType.MANUAL);
        expectedResult.setRuleCode("ruleCode");
        expectedResult.setTurnProperty(TurnProperty.ASSIST);
        expectedResult.setDeptId(0L);
        expectedResult.setDeptName("deptName");
        expectedResult.setCurrentCollectorName("realName");
        expectedResult.setCurrentCollectorId(0L);
        expectedResult.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setLeaveDueDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setTurnGoal(TurnGoal.TEL_TO_TEL);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("system");

        // Run the test
        final CaseTurnRecord result = allotCaseServiceUnderTest.shiftOutCaseTurnRecord(caseInfoRecord);

        // Verify the results
    }

    @Test
    public void testCollectionFiltration() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> expectedResult = Arrays.asList(user);

        // Configure ConstantConfigService.findConstantConfig(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        when(mockConstantConfigService.findConstantConfig(null, "workforcePlans",
                "未找到对应的排班常量信息")).thenReturn(constantConfig);

        // Configure UserRepository.findAll(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setRealName("realName");
        user1.setEmployeeNumber("agentCode");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        user1.setDepartment(department1);
        user1.setProportion(new BigDecimal("0.00"));
        final Iterable<User> users = Arrays.asList(user1);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findAll(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setPartScheduling("partScheduling");
        userScheduling.setScheduling("scheduling");
        final Iterable<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findAll(new BooleanBuilder(null))).thenReturn(userSchedulings);

        // Run the test
        final List<User> result = allotCaseServiceUnderTest.collectionFiltration(Arrays.asList(0L));

        // Verify the results
    }

    @Test
    public void testCollectionFiltration_UserRepositoryReturnsNoItems() {
        // Setup
        // Configure ConstantConfigService.findConstantConfig(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        when(mockConstantConfigService.findConstantConfig(null, "workforcePlans",
                "未找到对应的排班常量信息")).thenReturn(constantConfig);

//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = allotCaseServiceUnderTest.collectionFiltration(Arrays.asList(0L));

        // Verify the results
    }

    @Test
    public void testCollectionFiltration_UserSchedulingRepositoryReturnsNoItems() {
        // Setup
        // Configure ConstantConfigService.findConstantConfig(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        when(mockConstantConfigService.findConstantConfig(null, "workforcePlans",
                "未找到对应的排班常量信息")).thenReturn(constantConfig);

//        when(mockUserSchedulingRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = allotCaseServiceUnderTest.collectionFiltration(Arrays.asList(0L));

        // Verify the results
    }

    @Test
    public void testCalculateExpireDate() {
        // Setup
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.N_DAY);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        // Run the test
        final Date result = allotCaseServiceUnderTest.calculateExpireDate(ruleCode, 1);

        // Verify the results
    }

    @Test
    public void testDayOfMonth() {
        // Setup
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setLockEndDate(LockEndDate.OFF);
        ruleCode.setExpireMonth(1);
        ruleCode.setExpireDay(1);
        ruleCode.setCodeDistributeType("codeDistributeType");

        // Run the test
        final Date result = allotCaseServiceUnderTest.dayOfMonth(ruleCode);

        // Verify the results
    }

    @Test
    public void testProportionAllNull() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setRealName("realName");
        user.setEmployeeNumber("agentCode");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setProportion(new BigDecimal("0.00"));
        final List<User> userList = Arrays.asList(user);

        // Run the test
        final Boolean result = allotCaseServiceUnderTest.proportionAllNull(userList);

        // Verify the results
    }

    @Test
    public void runNumberWaterAllotCase_ValidInputs_Success() {
        // Arrange
        RuleCode ruleCode = new RuleCode();
        ruleCode.setDistributionMode(DistributionMode.NUMBER_AVERAGE);
        ruleCode.setEmptyType(EmptyType.N_DAY);
        ruleCode.setMiddleMonthClear(Boolean.TRUE);
        ruleCode.setStatus(CommonState.ENABLED);
        ruleCode.setRuleCategory(RuleCategory.TEL);
        ruleCode.setId(1L);

        LinkedList<CaseInfoModel> caseInfoModels = new LinkedList<>();
        CaseInfoModel caseInfo = new CaseInfoModel();
        caseInfo.setCaseNumber("sh1001");
        caseInfoModels.add(caseInfo);

        List<CaseInfo> caseInfoList = new ArrayList<>();
        CaseInfo caseinfo = new CaseInfo();
        caseinfo.setId(1L);
        caseinfo.setCaseNumber("sh1001");
        caseInfoList.add(caseinfo);

        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        List<User> needAllotUsers = new ArrayList<>();
        User user = new User();
        user.setId(1L);
        needAllotUsers.add(user);

        List<UserInfoModel> userInfoModels = new ArrayList<>();
        UserInfoModel userInfoModel = new UserInfoModel();
        userInfoModel.setUserId(user.getId());
        userInfoModels.add(userInfoModel);

        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(caseInfoModels);
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setUserList(new ArrayList<>());

        when(algorithmHandle.getStrategyImpl(distributeContext)).thenReturn(numberWaterRandomImpl);
        when(mockCaseInfoRecordService.getUserInfoModels(needAllotUsers, ruleCode, caseNumbers)).thenReturn(userInfoModels);

        AllocatedThreadContext.set(distributeContext);
        // Act
        allotCaseServiceUnderTest.runNumberWaterAllotCase(ruleCode, caseInfoList, needAllotUsers);

        // Assert
    }

    @Test(expected = NullPointerException.class)
    public void runNumberWaterAllotCase_ExceptionThrown() {
        // Arrange
        RuleCode ruleCode = new RuleCode();
        ruleCode.setId(1L);
        ruleCode.setRuleCategory(RuleCategory.TEL);

        List<CaseInfo> caseInfoList = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(1L);
        caseInfo.setCaseNumber("sh1001");
        caseInfoList.add(caseInfo);

        List<User> needAllotUsers = new ArrayList<>();
        User user = new User();
        user.setId(1L);
        needAllotUsers.add(user);

        when(algorithmHandle.getStrategyImpl(any(DistributeContext.class))).thenThrow(new CjjClientException(200, "error"));

        // Act
        allotCaseServiceUnderTest.runNumberWaterAllotCase(ruleCode, caseInfoList, needAllotUsers);

        // Assert is handled by expected exception
    }

    // Additional edge case tests
    @Test
    public void runNumberWaterAllotCase_NoCaseInfos_Success() {
        // Arrange
        RuleCode ruleCode = new RuleCode();
        ruleCode.setId(1L);
        ruleCode.setRuleCategory(RuleCategory.TEL);

        LinkedList<CaseInfoModel> caseInfoModels = new LinkedList<>();
        CaseInfoModel caseInfo = new CaseInfoModel();
        caseInfo.setCaseNumber("sh1001");
        caseInfoModels.add(caseInfo);

        List<CaseInfo> caseInfoList = new ArrayList<>();
        CaseInfo caseinfo = new CaseInfo();
        caseinfo.setId(1L);
        caseinfo.setCaseNumber("sh1001");
        caseInfoList.add(caseinfo);

        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        List<User> needAllotUsers = new ArrayList<>();
        User user = new User();
        user.setId(1L);
        needAllotUsers.add(user);

        List<UserInfoModel> userInfoModels = new ArrayList<>();
        UserInfoModel userInfoModel = new UserInfoModel();
        userInfoModel.setUserId(user.getId());
        userInfoModels.add(userInfoModel);

        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(caseInfoModels);
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setUserList(new ArrayList<>());

        AbstractAlgorithmStrategy algorithmAbstractHandler = mock(NumberWaterRandomImpl.class);
        when(algorithmHandle.getStrategyImpl(distributeContext)).thenReturn(algorithmAbstractHandler);
        when(mockCaseInfoRecordService.getUserInfoModels(needAllotUsers, ruleCode, caseNumbers)).thenReturn(userInfoModels);

        AllocatedThreadContext.set(distributeContext);

        // Act
        allotCaseServiceUnderTest.runNumberWaterAllotCase(ruleCode, caseInfoList, needAllotUsers);

        // Assert

    }

    @Test
    public void runNumberWaterAllotCase_NoNeedAllotUsers_Success() {
        // Arrange
        RuleCode ruleCode = new RuleCode();
        ruleCode.setId(1L);
        ruleCode.setRuleCategory(RuleCategory.TEL);

        LinkedList<CaseInfoModel> caseInfoModels = new LinkedList<>();
        CaseInfoModel caseInfo = new CaseInfoModel();
        caseInfo.setCaseNumber("sh1001");
        caseInfoModels.add(caseInfo);

        LinkedList<CaseInfo> caseInfoList = new LinkedList<>();
        CaseInfo caseinfo = new CaseInfo();
        caseinfo.setCaseNumber("sh1001");
        caseInfoList.add(caseinfo);

        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        List<User> needAllotUsers = new ArrayList<>();

        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(caseInfoModels);
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setUserList(new ArrayList<>());

        when(algorithmHandle.getStrategyImpl(distributeContext)).thenReturn(numberWaterRandomImpl);
        when(mockCaseInfoRecordService.getUserInfoModels(needAllotUsers, ruleCode, caseNumbers)).thenReturn(new ArrayList<>());

        AllocatedThreadContext.set(distributeContext);
        // Act
        allotCaseServiceUnderTest.runNumberWaterAllotCase(ruleCode, caseInfoList, needAllotUsers);

        // Assert

    }
}
