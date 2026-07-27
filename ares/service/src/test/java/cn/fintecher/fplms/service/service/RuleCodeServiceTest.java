package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.DateStrategy;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.RuleCodeModifyLog;
import cn.fintecher.fplms.service.model.request.RuleCodeBatchUpdateRequest;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.RuleCodeResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class RuleCodeServiceTest {

    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    ModelMapper modelMapper;
    @Mock
    HandleRepository handleRepository;
    @Mock
    CaseApplyRecordService caseApplyRecordService;
    @Mock
    DateStrategyRepository dateStrategyRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    QueueSignHistoryRepository queueSignHistoryRepository;
    @Mock
    QueueModifyLogRepository queueModifyLogRepository;
    @Mock
    TelCaseTransferService telCaseTransferService;
    @Mock
    HandleRemarkRepository handleRemarkRepository;
    @Mock
    LightChannelRepository lightChannelRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    HandleHistoryRepository handleHistoryRepository;
    @Mock
    PlcRoleTenantRepository plcRoleDataAuthRepository;
    @Mock
    RuleCodeAlgorithmRepository ruleCodeAlgorithmRepository;
    @Mock
    OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;
    @Mock
    DepartmentService departmentService;
    @Mock
    UserService userService;
    @Mock
    OutSourceCompanyService outSourceCompanyService;
    @InjectMocks
    RuleCodeService ruleCodeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAllRuleCodes() throws Exception {
        List<RuleCodeResponse> result = ruleCodeService.getAllRuleCodes("tenantCode");
    }

    @Test
    public void testBatchUpdateRuleCode() throws Exception {
        ruleCodeService.batchUpdateRuleCode(new RuleCodeBatchUpdateRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testQueryAllDateStrategy1() throws Exception {
        List<DateStrategy> result = ruleCodeService.queryAllDateStrategy1();
    }

    @Test
    public void testGetAllQueueModifyLogs() throws Exception {
        List<RuleCodeModifyLog> result = ruleCodeService.getAllQueueModifyLogs(Long.valueOf(1));
    }

    @Test
    public void testApplyRecord() throws Exception {
        when(caseApplyRecordService.recordHistory(anyLong(), any(UserModel.class), any(ApplyCategory.class))).thenReturn(Arrays.<CaseApplyHistoryResponse>asList(new CaseApplyHistoryResponse()));

        List<CaseApplyHistoryResponse> result = ruleCodeService.applyRecord(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), ApplyCategory.CASE_STOP);
        Assert.assertEquals(Arrays.<CaseApplyHistoryResponse>asList(new CaseApplyHistoryResponse()), result);
    }

    @Test
    public void testQueryByCode() throws Exception {
        when(ruleCodeRepository.findFirstByRuleCode(anyString())).thenReturn(new RuleCode());

        RuleCode result = ruleCodeService.queryByCode("code");
        Assert.assertEquals(new RuleCode(), result);
    }

}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme