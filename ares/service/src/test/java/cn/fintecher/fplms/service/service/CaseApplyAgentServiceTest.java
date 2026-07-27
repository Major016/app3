package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseApplyAgentRecordDto;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.CaseCancelQueryInfoRequest;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentQueryInfoResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentResponse;
import cn.fintecher.fplms.service.repository.CaseApplyAgentRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseApplyAgentServiceTest {
    @Mock
    CaseApplyAgentRecordRepository caseApplyAgentRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    CaseApplyAgentService caseApplyAgentService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAllUser() throws Exception {
        when(caseApplyAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new User()));

        CaseApplyAgentResponse result = caseApplyAgentService.getAllUser(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testCaseApplyAgentQueryInfoResponse() throws Exception {
        when(caseApplyAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new CaseApplyAgentRecordDto()));
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new CaseInfo()));
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);

        CaseCancelQueryInfoRequest caseCancelQueryInfoRequest = new CaseCancelQueryInfoRequest();
        caseCancelQueryInfoRequest.setCaseNumber("test");

        CaseApplyAgentQueryInfoResponse result = caseApplyAgentService.caseApplyAgentQueryInfoResponse(caseCancelQueryInfoRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}