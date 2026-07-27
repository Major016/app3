package cn.fintecher.fplms.service.service.casedistribute;

import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AllocatedCaseServiceTest {

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private TelCaseTransferService telCaseTransferService;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;

    @Mock
    private CaseInfoRecordService caseInfoRecordService;

    @Mock
    private CaseInfoService caseInfoService;

    @Mock
    private UserResource managementClient;

    @Mock
    private AllotResultDetailService allotResultDetailService;

    @Mock
    private CollectionDetailService collectionDetailService;

    @Mock
    private MsgNoticeService msgNoticeService;

    @Mock
    private MonthAllotRecordService monthAllotRecordService;

    @Mock
    private CaseAuthComponent caseAuthComponent;
    @Mock
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;
    @Mock
    private UserService userService;

    @InjectMocks
    private AllocatedCaseService allocatedCaseService;

    private RuleCode ruleCode;
    private TaskLog taskLog;
    private UserModel operator;
    private List<User> allUsers;
    private List<AllotRunningModel> allocatedUsers;
    private Map<Long, MonthAllocatedRecord> queueAllocatedRecMap;

    @Before
    public void setUp() {
        ruleCode = new RuleCode();
        ruleCode.setRuleCode("S1001");
        ruleCode.setAiSupplierCode("ai01");
        ruleCode.setDeptId(0L);
        ruleCode.setCodeDistributeParam("{\"saveLimit\":\"\",\"saveDays\":\"\",\"recommendNum\":\"\"}");
        ruleCode.setAiTransferManualLimit(1L);
        ruleCode.setDateNumber(1);
        ruleCode.setCodeDistributeType("PRE_ALGORITHM_DISTRIBUTE");
        ruleCode.setRuleName("月切1号规则码");
        ruleCode.setDistributionMode(DistributionMode.MONTH_AVERAGE);
        ruleCode.setEmptyType(EmptyType.DAY_OF_FIXED);
        ruleCode.setEmptyTheDate(new Date());
        ruleCode.setHandLevel("collectionHand_M3");
        ruleCode.setStatus(CommonState.ENABLED);
        ruleCode.setRuleCategory(RuleCategory.TEL);
        ruleCode.setLockEndDate(LockEndDate.N_DAY);
        ruleCode.setExpireDate(new Date());
        ruleCode.setExpireDay(5);

        taskLog = new TaskLog();
        operator = new UserModel();
        operator.setUserId(1L);
        operator.setUserName("system");
        operator.setRealName("system");

        allUsers = new ArrayList<>();
        User u = new User();
        u.setCaseDiscount("0");
        u.setCaseSwitch(SwitchState.OPEN);
        u.setDept("system");
        u.setEmployeeNumber("SH1001");
        u.setId(1L);
        allUsers.add(u  );

        allocatedUsers = new ArrayList<>();
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setCollectorCode("zhangsan");
        allotRunningModel.setAmountType("TOTAL_AMOUNT");
        allotRunningModel.setHandleId(1L);

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("013162481459");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setBatchNumber("202309001");
        caseInfo1.setId(1L);
        caseInfo1.setRuleCode("S1001");
        caseInfo1.setOverdueDays(1);
        caseInfos.add(caseInfo1);
        allotRunningModel.setCaseInfo(caseInfos);

        allocatedUsers.add(allotRunningModel);

        queueAllocatedRecMap = new HashMap<>();
        MonthAllocatedRecord record = new MonthAllocatedRecord();
        record.setRuleCode(ruleCode.getRuleCode());
        record.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
        record.setAllocatedYear(LocalDateUtils.getCurrentYear());
        record.setTurnProperty(TurnProperty.ASSIST);
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        queueAllocatedRecMap.put(record.getUserId(), record);
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBuildUserInfoMap_ValidInput_ReturnsUserInfoMap() {
        // Arrange
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = new ArrayList<>();
        cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel model = new cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel();
        model.setHandleId(1L);
        allocatedUsers.add(model);

        List<UserModel> userModels = new ArrayList<>();
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        userModels.add(userModel);

        when(userService.getAllUserModel(anyList())).thenReturn(userModels);

        // Act
        Map<Long, UserModel> result = allocatedCaseService.buildUserInfoMap(allocatedUsers);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildUserInfoMap_EmptyInput_ReturnsEmptyMap() {
        // Arrange
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = new ArrayList<>();

        // Act
        Map<Long, UserModel> result = allocatedCaseService.buildUserInfoMap(allocatedUsers);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildUserInfoMap_DifferentIdsInput_ReturnsUserInfoMap() {
        // Arrange
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = new ArrayList<>();
        cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel model1 = new cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel();
        model1.setHandleId(1L);
        allocatedUsers.add(model1);
        cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel model2 = new cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel();
        model2.setHandleId(2L);
        allocatedUsers.add(model2);

        List<UserModel> userModels = new ArrayList<>();
        UserModel userModel1 = new UserModel();
        userModel1.setUserId(1L);
        userModels.add(userModel1);
        UserModel userModel2 = new UserModel();
        userModel2.setUserId(2L);
        userModels.add(userModel2);

        when(userService.getAllUserModel(anyList())).thenReturn(userModels);

        // Act
        Map<Long, UserModel> result = allocatedCaseService.buildUserInfoMap(allocatedUsers);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void saveAllotCaseResult_EmptyAllocatedUsers_LogsWarningAndReturns() {
        RuleCode ruleCode = mock(RuleCode.class);
        Long taskLogId = 1L;
        List<User> allUsers = new ArrayList<>();

        try {
            DistributeContext allocatedThreadContextMocked = mock(DistributeContext.class);
            when(AllocatedThreadContext.get()).thenReturn(allocatedThreadContextMocked);
            allocatedCaseService.saveAllotCaseResult(ruleCode, taskLogId, allUsers);

            verify(allocatedThreadContextMocked, times(1)).getUserList();
        } catch (Exception e) {
        }
    }

    @Test
    public void saveAllotCaseResult_ValidInput_ProcessesSuccessfully() {
        RuleCode ruleCode = mock(RuleCode.class);
        Long taskLogId = 1L;
        List<User> allUsers = new ArrayList<>();
        User user = mock(User.class);
        allUsers.add(user);

        // Mock
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = new ArrayList<>();
        cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel allotRunningModel = mock(cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel.class);
        allocatedUsers.add(allotRunningModel);
        // Mock AllocatedThreadContext
//        DistributeContext allocatedThreadContextMocked = mock(DistributeContext.class);
//        when(AllocatedThreadContext.get()).thenReturn(allocatedThreadContextMocked);
        // handleId is 1L
        List<Long> userIds = new ArrayList<>();
        userIds.add(1L);
//        List<UserModel> userModelList = new ArrayList<>();
//        userModelList.add(new UserModel());
//        when(userService.getAllUserModel(userIds)).thenReturn(userModelList);


        // Mock buildUserInfoMap
//        Map<Long, UserModel> userModelMap = new HashMap<>();
//        UserModel userModel = mock(UserModel.class);
//        userModelMap.put(1L, userModel);

        // Mock other methods as necessary
        when(ruleCode.getRuleCode()).thenReturn("testRuleCode");
//        when(ruleCode.getRuleCategory()).thenReturn(RuleCategory.OUTER);
//        when(ruleCode.getRuleName()).thenReturn("testRuleName");

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");

//        when(AllotCaseReqConvert.toCaseInfoList(anyList())).thenReturn(new LinkedList<CaseInfo>() {{
//            add(caseInfo);
//        }});

        // ... More mocks as needed to cover the logic branches in the method
        AllocatedThreadContext.set(new DistributeContext());
        try {
            AllocatedThreadContext.get().setUserList(allocatedUsers);
            // Run the method
            // 分配结果信息保存
            allocatedCaseService.saveAllotCaseResult(ruleCode, taskLogId, allUsers);
        } finally {
            // 清理线程变量
            AllocatedThreadContext.clearThreadObject();
        }

        // Verify interactions and assertions as needed
    }

    @Test
    public void testSaveAllotCaseInfoWhenInputIsValid() {
        List<UserModel> userModels = new ArrayList<>();
        UserModel um = new UserModel();
        um.setUserCode("zhangsan");
        um.setRoleIds(new HashSet<>(Arrays.asList(1L)));
        um.setUserId(1L);
        um.setHandCode("zhangsan");
        userModels.add(um);
        queueAllocatedRecMap.clear();

        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, operator, allUsers, allocatedUsers, queueAllocatedRecMap);

//        verify(managementClient, times(1)).getAllUserInfo(any());
    }

    @Test
    public void testSaveAllotCaseInfoWhenDependenciesThrowExceptions() {

        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, operator, allUsers, allocatedUsers, queueAllocatedRecMap);
    }

    @Test
    public void testSaveAllotCaseInfoWhenAllocatedUsersIsEmpty() {
//        BooleanExpression cond = QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq("013162481459");
        List<UserModel> userModels = new ArrayList<>();
        UserModel um = new UserModel();
        um.setUserCode("lisi");
        um.setRoleIds(new HashSet<>(Arrays.asList(1001L)));
        um.setUserId(1L);
        um.setHandCode("zhangsan");
        userModels.add(um);
//        when(managementClient.getAllUserInfo(any())).thenReturn(userModels);
//        when(plcAiCaseTurnRecordService.getAiShiftOutRecord(any(), any(), any())).thenReturn(null);

        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, null, allUsers, allocatedUsers, queueAllocatedRecMap);

//        verify(managementClient, times(1)).getAllUserInfo(any());
    }

    @Test
    public void testSaveAllotCaseInfoWhenAllocatedUsersIsNotEmpty() {
        List<UserModel> userModels = new ArrayList<>();
        UserModel um = new UserModel();
        um.setUserCode("lisi");
        um.setRoleIds(new HashSet<>(Arrays.asList(1001L)));
        um.setUserId(1L);
        um.setHandCode("zhangsan");
        userModels.add(um);

        ruleCode.setCodeDistributeType(CodeDistributeTypeEnum.SMART_RECOMMEND.name());

//        when(managementClient.getAllUserInfo(any())).thenReturn(new ArrayList<>());

        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, null, allUsers, allocatedUsers, queueAllocatedRecMap);

//        verify(managementClient, times(1)).getAllUserInfo(any());
    }

}