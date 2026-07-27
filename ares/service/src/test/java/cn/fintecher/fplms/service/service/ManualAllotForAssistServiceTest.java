package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.OutSourceAverageSlicingHandler;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class ManualAllotForAssistServiceTest {
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    UserService userService;
    @Mock
    MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    MonthAllotRecordService monthAllotRecordService;
    @Mock
    AllotCaseService allotCaseService;
    @Mock
    UserResource managementClient;
    @Mock
    CaseTurnRecordService caseTurnRecordService;
    @Mock
    CaseInfoRecordService caseInfoRecordService;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    MsgNoticeService msgNoticeService;
    @Mock
    HorizontalUltraViresAuth horizontalUltraViresAuth;
    @Mock
    ManualAllotForAssistService interiorManualAllotForAssistService;
    @Mock
    SwitchConfigs switchConfigs;
    @Mock
    AlgorithmHandlerFactory algorithmHandlerFactory;
    @Mock
    AresjobFeignClient aresjobFeignClient;
    @Mock
    CaseInfoFeignClient caseInfoFeignClient;
    @Mock
    Configs configs;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    ManualAllotForAssistService manualAllotForAssistService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = Exception.class)
    public void testManualAllotCaseForAssist() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());
        when(switchConfigs.getAresTelNewAlgorithmSwitch()).thenReturn(Integer.valueOf(0));
        when(algorithmHandlerFactory.getHandlerMap(anyString())).thenReturn(new OutSourceAverageSlicingHandler());
        when(configs.getAresAllocationConfig()).thenReturn("getAresAllocationConfigResponse");

        manualAllotForAssistService.manualAllotCaseForAssist(new ManualAllotCaseRequest(), Arrays.<CaseInfo>asList(new CaseInfo()), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), new RuleCode(), Arrays.<HandleResponse>asList(new HandleResponse()));
    }

    @Test(expected = Exception.class)
    public void testManualAllotNumberWaterForAssist() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());

        manualAllotForAssistService.manualAllotNumberWaterForAssist(Arrays.<CaseInfo>asList(new CaseInfo()), Arrays.<HandleResponse>asList(new HandleResponse()), new RuleCode(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Integer.valueOf(0));
    }

    @Test
    public void testAllotNumberAverageSlicingAlgorithmForAssist() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());

        manualAllotForAssistService.allotNumberAverageSlicingAlgorithmForAssist(Arrays.<CaseInfo>asList(new CaseInfo()), Arrays.<HandleResponse>asList(new HandleResponse()), new RuleCode(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Integer.valueOf(0), "amountType");
    }

    @Test(expected = Exception.class)
    public void testAllotNumberAverageSlicingAlgorithmForAssistV2() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());
        when(algorithmHandlerFactory.getHandlerMap(anyString())).thenReturn(new OutSourceAverageSlicingHandler());

        manualAllotForAssistService.allotNumberAverageSlicingAlgorithmForAssistV2(Arrays.<CaseInfo>asList(new CaseInfo()), Arrays.<HandleResponse>asList(new HandleResponse()), new RuleCode(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Integer.valueOf(0), "amountType");
    }

    @Test(expected = Exception.class)
    public void testNumberWaterProcess() throws Exception {
        manualAllotForAssistService.numberWaterProcess(new LinkedList<CaseInfo>(Arrays.asList(new CaseInfo())), new HashMap<Long, AllotRunningModel>() {{
            put(Long.valueOf(1), new AllotRunningModel());
        }}, new HashMap<Long, MonthAllocatedRecord>() {{
            put(Long.valueOf(1), new MonthAllocatedRecord());
        }}, new RuleCode());
    }

    @Test
    public void testDealWithAllotResult() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());

        manualAllotForAssistService.dealWithAllotResult(Arrays.<AllotRunningModel>asList(new AllotRunningModel()), new RuleCode(), new HashMap<Long, MonthAllocatedRecord>() {{
            put(Long.valueOf(1), new MonthAllocatedRecord());
        }}, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Integer.valueOf(0));
    }

    @Test
    public void testManualAllotDealWithAllotDataForAssist() throws Exception {
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(interiorManualAllotForAssistService.shiftOutCaseTurnRecordForAssist(any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class), any(TurnProperty.class), any(TurnGoal.class))).thenReturn(new CaseTurnRecord());
        when(interiorManualAllotForAssistService.assistCaseExpireDate(any(Date.class), anyInt())).thenReturn(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime());

        manualAllotForAssistService.manualAllotDealWithAllotDataForAssist(Arrays.<AllotRunningModel>asList(new AllotRunningModel()), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Integer.valueOf(0));
    }

    @Test(expected = Exception.class)
    public void testShiftOutCaseTurnRecordForAssist() throws Exception {
        CaseTurnRecord result = manualAllotForAssistService.shiftOutCaseTurnRecordForAssist(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), new CaseInfoRecord(), TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.TEL_TO_TEL);
        Assert.assertEquals(new CaseTurnRecord(), result);
    }

    @Test
    public void testAssistCaseExpireDate() throws Exception {
        Date result = manualAllotForAssistService.assistCaseExpireDate(new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 33).getTime(), Integer.valueOf(0));
    }

    @Test
    public void testManualCustomAllotCaseForAssist() throws Exception {
        List<ManualCaseNumberModel> allotCases = new ArrayList<>();
        ManualCaseNumberModel manualCaseNumberModel = new ManualCaseNumberModel();
        manualCaseNumberModel.setRowIndex(0);
        manualCaseNumberModel.setCaseNumber("1");
        manualCaseNumberModel.setUserName("user_name");
        allotCases.add(manualCaseNumberModel);
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.ASSIST);
        request.setCaseNumbers(allotCases.stream().map(ManualCaseNumberModel::getCaseNumber).collect(Collectors.toList()));
        request.setAllotCases(allotCases);
        request.setAssistDays(1);

        when(configs.getAresSqlBatchSize()).thenReturn(3);

        List<Object[]> userInfoList = new ArrayList<>();
        Object[] userInfo = new Object[]{"1", "user_name", "realName", "1", "dept_code", "dept_name", "1"};
        userInfoList.add(userInfo);
        when(userRepository.findAllotSimpleByUserName(anyList())).thenReturn(userInfoList);

        UserModel operationUser = new UserModel();
        operationUser.setDeptAllUserId(Arrays.asList(1L));
        manualAllotForAssistService.manualCustomAllotCaseForAssist(request, operationUser);
    }

}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme