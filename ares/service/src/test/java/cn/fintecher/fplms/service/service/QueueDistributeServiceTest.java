package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class QueueDistributeServiceTest {

    @Mock
    private CaseTaskLogRepository mockCaseTaskLogRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserResource mockManagementClient;
    @Mock
    private MonthAllocatedRecRepository mockMonthAllocatedRecRepository;
    @Mock
    private TelCaseTransferService mockTelCaseTransferService;
    @Mock
    private CaseTurnRecordRepository mockCaseTurnRecordRepository;
    @Mock
    private SyncOuterQueueDataService mockSyncOuterQueueDataService;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private CaseResultInfoRepository mockCaseResultInfoRepository;
    @Mock
    private CaseTurnRecordService mockCaseTurnRecordService;
    @Mock
    private QueueDistributeService mockInteriorQueueDistributeService;

    @InjectMocks
    private QueueDistributeService queueDistributeServiceUnderTest;

    @Test
    public void testGetBatchNumberSequence() {
        // Setup
        when(mockJacksonObjectRedisTemplate.hasKey("BATCH_NUMBER_SEQ")).thenReturn(false);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        final String result = queueDistributeServiceUnderTest.getBatchNumberSequence();


    }

    @Test
    public void testGetBatchNumberSequence_RedisTemplateHasKeyReturnsNull() {
        // Setup
        when(mockJacksonObjectRedisTemplate.hasKey("BATCH_NUMBER_SEQ")).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        final String result = queueDistributeServiceUnderTest.getBatchNumberSequence();


    }



    @Test
    public void testGetCaseSimpleModel_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        when(mockCaseInfoRepository.findByQueueCases("queueCode")).thenReturn(Collections.emptyList());

        // Run the test
        final List<CaseSimpleModel> result = queueDistributeServiceUnderTest.getCaseSimpleModel("queueCode");


    }

    @Test
    public void testGetDebtSimpleModel() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();

        List<Object[]> list = new ArrayList<>();
        Object[] object = new Object[]{"1", "2", "entityId", "1", "1", "1", "priorHandlerCode", "1"};
        list.add(object);


        when(mockCaseInfoRepository.findByAgentCodes(anyList())).thenReturn(list);

        // Run the test
        final Map<String, String> result = queueDistributeServiceUnderTest.getDebtSimpleModel(Arrays.asList("value"));


    }

    @Test
    public void testGetDebtSimpleModel_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        when(mockCaseInfoRepository.findByAgentCodes(anyList())).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, String> result = queueDistributeServiceUnderTest.getDebtSimpleModel(Arrays.asList("value"));


    }

    @Test
    public void testGetDebtSimpleModelExcludeCaseId() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        List<Object[]> list = new ArrayList<>();
        Object[] object = new Object[]{"1", "2", "entityId", "1", "1", "1", "priorHandlerCode", "1"};
        list.add(object);


        when(mockCaseInfoRepository.findByAgentCodesExcludeCaseId(anyList(),
                anyList())).thenReturn(list);

        // Run the test
        final Map<String, String> result = queueDistributeServiceUnderTest.getDebtSimpleModelExcludeCaseId(
                Arrays.asList("value"), Arrays.asList(0L));


    }

    @Test
    public void testGetDebtSimpleModelExcludeCaseId_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        when(mockCaseInfoRepository.findByAgentCodesExcludeCaseId(Arrays.asList("value"),
                Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, String> result = queueDistributeServiceUnderTest.getDebtSimpleModelExcludeCaseId(
                Arrays.asList("value"), Arrays.asList(0L));

    }

    @Test
    public void testDealDistributeResult() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        when(mockJacksonObjectRedisTemplate.hasKey("BATCH_NUMBER_SEQ")).thenReturn(false);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        queueDistributeServiceUnderTest.dealDistributeResult(distributedMode, taskLog, ruleCode, queueAllocatedRecMap);


    }

    @Test
    public void testDealDistributeResult_RedisTemplateHasKeyReturnsNull() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> distributedMode = Arrays.asList(allotRunningModel);
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        when(mockJacksonObjectRedisTemplate.hasKey("BATCH_NUMBER_SEQ")).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        queueDistributeServiceUnderTest.dealDistributeResult(distributedMode, taskLog, ruleCode, queueAllocatedRecMap);


    }

    @Test
    public void testAddQueueLog1() {
        // Setup
        // Run the test
        queueDistributeServiceUnderTest.addQueueLog(0L);


    }

    @Test
    public void testAddQueueLog2() {
        // Setup
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        // Run the test
        queueDistributeServiceUnderTest.addQueueLog(taskLog);


    }

    @Test
    public void testDealWithDistributeData() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> hasDistributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        // Configure UserResource.getAllUser(...).
        final List<UserModel> userModels = Arrays.asList(UserModel.builder()
                .realName("realName")
                .userId(0L)
                .handCode("handCode")
                .build());
        when(mockManagementClient.getAllUser()).thenReturn(userModels);

        // Configure UserResource.getAllOrgOut(...).
        final OrgOutModel orgOutModel = new OrgOutModel();
        orgOutModel.setId(0L);
        orgOutModel.setDivisionStatus(0);
        orgOutModel.setOutOrgName("realName");
        orgOutModel.setDivisionCode("divisionCode");
        orgOutModel.setStatus(0);
        final List<OrgOutModel> orgOutModels = Arrays.asList(orgOutModel);
        when(mockManagementClient.getAllOrgOut()).thenReturn(orgOutModels);

        // Configure CaseInfoRepository.findAllById(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAllById(Arrays.asList(0L))).thenReturn(caseInfoList);

        // Configure TelCaseTransferService.initCaseTurnRecord(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("realName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("realName");
        caseTurnRecord1.setCurrentCollectorName("realName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setBatchNumber("batchNumber");
        caseInfo1.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setBatchNumber("batchNumber");
        caseInfo2.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo2);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
//        when(mockTelCaseTransferService.initCaseTurnRecord(caseTurnRecord1, caseInfo1, UserModel.builder()
//                .realName("realName")
//                .userId(0L)
//                .handCode("handCode")
//                .build(), caseInfoRecord, TurnType.AUTOMATIC)).thenReturn(caseTurnRecord);

        // Run the test
        queueDistributeServiceUnderTest.dealWithDistributeData(hasDistributedMode, ruleCode, "batchNumber",
                queueAllocatedRecMap, taskLog);


    }

    @Test
    public void testDealWithDistributeData_UserResourceGetAllUserReturnsNoItems() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> hasDistributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        when(mockManagementClient.getAllUser()).thenReturn(Collections.emptyList());

        // Configure UserResource.getAllOrgOut(...).
        final OrgOutModel orgOutModel = new OrgOutModel();
        orgOutModel.setId(0L);
        orgOutModel.setDivisionStatus(0);
        orgOutModel.setOutOrgName("realName");
        orgOutModel.setDivisionCode("divisionCode");
        orgOutModel.setStatus(0);
        final List<OrgOutModel> orgOutModels = Arrays.asList(orgOutModel);
        when(mockManagementClient.getAllOrgOut()).thenReturn(orgOutModels);

        // Configure CaseInfoRepository.findAllById(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAllById(Arrays.asList(0L))).thenReturn(caseInfoList);

        // Configure TelCaseTransferService.initCaseTurnRecord(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("realName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("realName");
        caseTurnRecord1.setCurrentCollectorName("realName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setBatchNumber("batchNumber");
        caseInfo1.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setBatchNumber("batchNumber");
        caseInfo2.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo2);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
//        when(mockTelCaseTransferService.initCaseTurnRecord(caseTurnRecord1, caseInfo1, UserModel.builder()
//                .realName("realName")
//                .userId(0L)
//                .handCode("handCode")
//                .build(), caseInfoRecord, TurnType.AUTOMATIC)).thenReturn(caseTurnRecord);

        // Run the test
        queueDistributeServiceUnderTest.dealWithDistributeData(hasDistributedMode, ruleCode, "batchNumber",
                queueAllocatedRecMap, taskLog);


    }

    @Test
    public void testDealWithDistributeData_UserResourceGetAllOrgOutReturnsNoItems() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> hasDistributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        // Configure UserResource.getAllUser(...).
        final List<UserModel> userModels = Arrays.asList(UserModel.builder()
                .realName("realName")
                .userId(0L)
                .handCode("handCode")
                .build());
        when(mockManagementClient.getAllUser()).thenReturn(userModels);

        when(mockManagementClient.getAllOrgOut()).thenReturn(Collections.emptyList());

        // Configure CaseInfoRepository.findAllById(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAllById(Arrays.asList(0L))).thenReturn(caseInfoList);

        // Configure TelCaseTransferService.initCaseTurnRecord(...).
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("realName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseTurnRecord caseTurnRecord1 = new CaseTurnRecord();
        caseTurnRecord1.setCaseNumber("caseNumber");
        caseTurnRecord1.setTurnType(TurnType.MANUAL);
        caseTurnRecord1.setDeptId(0L);
        caseTurnRecord1.setDeptName("realName");
        caseTurnRecord1.setCurrentCollectorName("realName");
        caseTurnRecord1.setCurrentCollectorId(0L);
        caseTurnRecord1.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord1.setTurnGoal(TurnGoal.TEL_TO_TEL);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setBatchNumber("batchNumber");
        caseInfo1.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setBatchNumber("batchNumber");
        caseInfo2.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo2);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
//        when(mockTelCaseTransferService.initCaseTurnRecord(caseTurnRecord1, caseInfo1, UserModel.builder()
//                .realName("realName")
//                .userId(0L)
//                .handCode("handCode")
//                .build(), caseInfoRecord, TurnType.AUTOMATIC)).thenReturn(caseTurnRecord);

        // Run the test
        queueDistributeServiceUnderTest.dealWithDistributeData(hasDistributedMode, ruleCode, "batchNumber",
                queueAllocatedRecMap, taskLog);


    }

    @Test
    public void testDealWithDistributeData_CaseInfoRepositoryFindAllByIdReturnsNoItems() {
        // Setup
        final AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("collectorCode");
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        allotRunningModel.setEntityModelList(Arrays.asList(entityModel));
        final List<AllotRunningModel> hasDistributedMode = Arrays.asList(allotRunningModel);
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);

        final Map<String, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        final TaskLog taskLog = new TaskLog();
        taskLog.setId(0L);
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(TaskType.CASE_IMPORT);
        taskLog.setTaskStatus(TaskStatus.RUNNING);

        // Configure UserResource.getAllUser(...).
        final List<UserModel> userModels = Arrays.asList(UserModel.builder()
                .realName("realName")
                .userId(0L)
                .handCode("handCode")
                .build());
        when(mockManagementClient.getAllUser()).thenReturn(userModels);

        // Configure UserResource.getAllOrgOut(...).
        final OrgOutModel orgOutModel = new OrgOutModel();
        orgOutModel.setId(0L);
        orgOutModel.setDivisionStatus(0);
        orgOutModel.setOutOrgName("realName");
        orgOutModel.setDivisionCode("divisionCode");
        orgOutModel.setStatus(0);
        final List<OrgOutModel> orgOutModels = Arrays.asList(orgOutModel);
        when(mockManagementClient.getAllOrgOut()).thenReturn(orgOutModels);

//        when(mockCaseInfoRepository.findAllById(anyList())).thenReturn(Collections.emptyList());

        // Run the test
        queueDistributeServiceUnderTest.dealWithDistributeData(hasDistributedMode, ruleCode, "batchNumber",
                queueAllocatedRecMap, taskLog);


    }

    @Test
    public void testInitOuterCaseTurnRecord() {
        // Setup
        final CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber("caseNumber");
        caseTurnRecord.setTurnType(TurnType.MANUAL);
        caseTurnRecord.setDeptId(0L);
        caseTurnRecord.setDeptName("realName");
        caseTurnRecord.setCurrentCollectorName("realName");
        caseTurnRecord.setCurrentCollectorId(0L);
        caseTurnRecord.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseTurnRecord.setTurnGoal(TurnGoal.TEL_TO_TEL);

        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final OrgOutModel orgOutModel = new OrgOutModel();
        orgOutModel.setId(0L);
        orgOutModel.setDivisionStatus(0);
        orgOutModel.setOutOrgName("realName");
        orgOutModel.setDivisionCode("divisionCode");
        orgOutModel.setStatus(0);

        final CaseTurnRecord expectedResult = new CaseTurnRecord();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setTurnType(TurnType.MANUAL);
        expectedResult.setDeptId(0L);
        expectedResult.setDeptName("realName");
        expectedResult.setCurrentCollectorName("realName");
        expectedResult.setCurrentCollectorId(0L);
        expectedResult.setCaseTurnTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setTurnGoal(TurnGoal.TEL_TO_TEL);

        // Run the test
        final CaseTurnRecord result = queueDistributeServiceUnderTest.initOuterCaseTurnRecord(caseTurnRecord, caseInfo,
                orgOutModel, TurnType.MANUAL);


    }

    @Test
    public void testMapToEntity() {
        // Setup
        final Map<String, List<CaseSimpleModel>> entityMap = new HashMap<>();
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        final List<EntityModel> expectedResult = Arrays.asList(entityModel);

        // Run the test
        final List<EntityModel> result = queueDistributeServiceUnderTest.mapToEntity(entityMap,
                BalanceDimension.CURRENT);


    }

    @Test
    public void testDealBalanceDimension() {
        // Setup
        final EntityModel entityModel = new EntityModel();
        entityModel.setEntityId("entityId");
        entityModel.setCodes(new HashSet<>(Arrays.asList("value")));
        final CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        caseSimpleModel.setId(0L);
        caseSimpleModel.setCaseNumber("caseNumber");
        caseSimpleModel.setEntityId("entityId");
        caseSimpleModel.setOverdueAmount(new BigDecimal("0.00"));
        caseSimpleModel.setCaseMoney(new BigDecimal("0.00"));
        caseSimpleModel.setReasonCode(ReasonCode.CUSTOM);
        caseSimpleModel.setPriorHandlerCode("priorHandlerCode");
        caseSimpleModel.setRecombinationState(RecombinationState.F);
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        entityModel.setEntityOverdueAmount(new BigDecimal("0.00"));
        final List<EntityModel> entityModels = Arrays.asList(entityModel);

        // Run the test
        queueDistributeServiceUnderTest.dealBalanceDimension(entityModels, BalanceDimension.CURRENT);

    }

    @Test
    public void testDealWithLeaveCaseAmount() {
        // Setup
        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("realName");
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        final Iterable<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(caseInfoRecords);

        // Run the test
        queueDistributeServiceUnderTest.dealWithLeaveCaseAmount();


    }

    @Test
    public void testDealWithLeaveCaseAmount_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        queueDistributeServiceUnderTest.dealWithLeaveCaseAmount();

    }

    @Test
    public void testCaseResultInfoByRuleCode() {
        // Setup
        final CaseResultInfo caseResultInfo = new CaseResultInfo();
        caseResultInfo.setId(0L);
        caseResultInfo.setUid("uid");
        caseResultInfo.setCaseId("caseId");
        caseResultInfo.setCustomerNo("customerNo");
        caseResultInfo.setBatchNo("batchNo");
        final List<CaseResultInfo> expectedResult = Arrays.asList(caseResultInfo);

        // Configure CaseResultInfoRepository.findAll(...).
        final CaseResultInfo caseResultInfo1 = new CaseResultInfo();
        caseResultInfo1.setId(0L);
        caseResultInfo1.setUid("uid");
        caseResultInfo1.setCaseId("caseId");
        caseResultInfo1.setCustomerNo("customerNo");
        caseResultInfo1.setBatchNo("batchNo");
        final Iterable<CaseResultInfo> caseResultInfos = Arrays.asList(caseResultInfo1);
        when(mockCaseResultInfoRepository.findAll(any(Predicate.class))).thenReturn(caseResultInfos);

        // Run the test
        final List<CaseResultInfo> result = queueDistributeServiceUnderTest.caseResultInfoByRuleCode("ruleCode");

    }

    @Test
    public void testCaseResultInfoByRuleCode_CaseResultInfoRepositoryReturnsNoItems() {
        // Setup
        when(mockCaseResultInfoRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<CaseResultInfo> result = queueDistributeServiceUnderTest.caseResultInfoByRuleCode("ruleCode");


    }

    @Test
    public void testCaseInfos() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setBatchNumber("batchNumber");
        caseInfo.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> expectedResult = Arrays.asList(caseInfo);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setBatchNumber("batchNumber");
        caseInfo1.setEntrustDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo1);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Run the test
        final List<CaseInfo> result = queueDistributeServiceUnderTest.caseInfos(Arrays.asList("value"));


    }

    @Test
    public void testCaseInfos_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<CaseInfo> result = queueDistributeServiceUnderTest.caseInfos(Arrays.asList("value"));


    }
}
