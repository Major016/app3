package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.service.model.OutSourceAllotModel;
import cn.fintecher.fplms.service.model.request.OutSourceAllotRequest;
import cn.fintecher.fplms.service.model.response.OutSourceAllotCaseInfoResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;
import java.util.concurrent.CountDownLatch;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class OutSourceAllotServiceTest {
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    LoanInfoRepository loanInfoRepository;
    @Mock
    OutSourceBatchRecordTempRepository outSourceBatchRecordTempRepository;
    @Mock
    OutSourceBatchRecordRepository outSourceBatchRecordRepository;
    @Mock
    OutSourceCustomerTempService outSourceCustomerTempService;
    @Mock
    CaseApplyRecordService caseApplyRecordService;
    @Mock
    OutsourceSyncService outsourceSyncService;
    @Mock
    ThreadPoolTaskExecutor outSourceTaskExecutor;
    @Mock
    StringRedisTemplate stringRedisTemplate;
    @Mock
    OutSourceTurnRecordService outSourceTurnRecordService;
    @Mock
    OutSourceCaseInfoService sourceCaseInfoService;
    @Mock
    OutSourceCasInfoRecordService outSourceCasInfoRecordService;
    @Mock
    OutSourceCustomerService outSourceCustomerService;
    @Mock
    OutSourceCompanyService outSourceCompanyService;
    @Mock
    CaseInfoJdbcRepository caseInfoJdbcRepository;
    @Mock
    AllotCaseService allotCaseService;
    @Mock
    DepartmentRepository departmentRepository;
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @InjectMocks
    OutSourceAllotService outSourceAllotService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = Exception.class)
    public void testAllotToCompanyTrail() throws Exception {
        outSourceAllotService.allotToCompanyTrail(new OutSourceAllotRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testToBeAllocatedCaseInfo() throws Exception {
        List<OutSourceAllotCaseInfoResponse> result = outSourceAllotService.toBeAllocatedCaseInfo(new OutSourceAllotRequest());
        Assert.assertEquals(Arrays.<OutSourceAllotCaseInfoResponse>asList(new OutSourceAllotCaseInfoResponse()), result);
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllotForProportion() throws Exception {
        outSourceAllotService.outSourceAllotForProportion(new OutSourceAllotRequest(), Arrays.<OutSourceAllotCaseInfoResponse>asList(new OutSourceAllotCaseInfoResponse()));
    }

    @Test(expected = Exception.class)
    public void testAllocationProcess() throws Exception {
        outSourceAllotService.allocationProcess(Arrays.<OutSourceAllotModel>asList(new OutSourceAllotModel()), new LinkedList<OutSourceAllotCaseInfoResponse>(Arrays.asList(new OutSourceAllotCaseInfoResponse())), Boolean.TRUE);
    }

    @Test(expected = Exception.class)
    public void testDealWithSurplus() throws Exception {
        outSourceAllotService.dealWithSurplus(Arrays.<OutSourceAllotModel>asList(new OutSourceAllotModel()), new LinkedList<OutSourceAllotCaseInfoResponse>(Arrays.asList(new OutSourceAllotCaseInfoResponse())));
    }

    @Test(expected = Exception.class)
    public void testCalculateRealityProportion() throws Exception {
        List<OutSourceAllotModel> result = outSourceAllotService.calculateRealityProportion(Arrays.<OutSourceAllotModel>asList(new OutSourceAllotModel()), Integer.valueOf(0));
        Assert.assertEquals(Arrays.<OutSourceAllotModel>asList(new OutSourceAllotModel()), result);
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllotForQuantity() throws Exception {
        outSourceAllotService.outSourceAllotForQuantity(new OutSourceAllotRequest(), Arrays.<OutSourceAllotCaseInfoResponse>asList(new OutSourceAllotCaseInfoResponse()));
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllotConfirm() throws Exception {
        String result = outSourceAllotService.outSourceAllotConfirm(new OutSourceAllotRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), true);
    }

    @Test
    public void testInitAndSaveData() throws Exception {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(new CaseInfo());
        when(caseInfoRepository.findIdByCaseNumbers(any(List.class))).thenReturn(Arrays.asList(Long.valueOf(1)));
        outSourceAllotService.initAndSaveData(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), new OutSourceAllotModel(), new CountDownLatch(0), new OutSourceAllotRequest(), "applyNo");
    }

    @Test(expected = Exception.class)
    public void testSaveOutSourceBatchForJob() throws Exception {
        OutSourceBatchRecord result = outSourceAllotService.saveOutSourceBatchForJob(new OutSourceCompany(), new RuleCode(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), "jobBatchNo");
        Assert.assertEquals(new OutSourceBatchRecord(), result);
    }

    @Test(expected = Exception.class)
    public void testSaveOutSourceBatchForJobV2() throws Exception {
        OutSourceBatchRecord result = outSourceAllotService.saveOutSourceBatchForJobV2(new OutSourceCompany(), new RuleCode(), "handLevel", new OutSourceAllotOutputDTO(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new OutSourceBatchRecord(), result);
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllot() throws Exception {
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.loanCount(anyString())).thenReturn(Integer.valueOf(0));
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(outSourceBatchRecordTempRepository.findById(any())).thenReturn(null);
        when(outSourceBatchRecordRepository.findById(any())).thenReturn(null);
        when(outSourceCompanyService.viewCompanyDetail(anyLong())).thenReturn(new OutSourceCompany());
        when(departmentRepository.findById(any())).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);

        outSourceAllotService.outSourceAllot(new OutSourceBatchRecord(), new CaseInfo(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testInitBatchReCordTemp() throws Exception {
        OutSourceBatchRecordTemp result = outSourceAllotService.initBatchReCordTemp(new OutSourceAllotRequest(), new OutSourceAllotModel(), "batchNo", "applyNo", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testInitCustomerTemp() throws Exception {
        when(loanInfoRepository.loanCount(anyString())).thenReturn(Integer.valueOf(0));

        List<OutSourceCustomerTemp> result = outSourceAllotService.initCustomerTemp(new OutSourceAllotRequest(), new OutSourceAllotModel(), Arrays.<OutSourceAllotCaseInfoResponse>asList(new OutSourceAllotCaseInfoResponse()), "batchNo", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testCaseInfos() throws Exception {
        List<OutSourceAllotCaseInfoResponse> result = outSourceAllotService.caseInfos(new BooleanBuilder());
        Assert.assertEquals(Arrays.<OutSourceAllotCaseInfoResponse>asList(new OutSourceAllotCaseInfoResponse()), result);
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllotConfirmNew() throws Exception {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(new CaseInfo());
        String result = outSourceAllotService.outSourceAllotConfirmNew(new OutSourceAllotRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), true);
    }

    @Test
    public void testOutSourceAllotJudge() throws Exception {
        Map<String, Object> result = outSourceAllotService.outSourceAllotJudge(new OutSourceAllotRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme