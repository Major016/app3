package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.entity.domain.OutSourceCustomer;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.CustomerOptRequest;
import cn.fintecher.fplms.service.model.request.OutSourceCustomerRequest;
import cn.fintecher.fplms.service.model.response.OutSourceOperationPreResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerRepository;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class OutSourceCustomerServiceTest {

    @Mock
    JdbcTemplate jdbcTemplate;
    @Mock
    OutSourceCustomerRepository outSourceCustomerRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    OutSourceTurnRecordService outSourceTurnRecordService;
    @Mock
    OutSourceCaseService outSourceCaseService;
    @Mock
    MsgNoticeService msgNoticeService;
    @Mock
    OutSourceRecoveredCaseService outSourceRecoveredCaseService;
    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    OutSourceCustomerService interiorOutSourceCustomerService;
    @Mock
    Configs configs;
    @InjectMocks
    OutSourceCustomerService outSourceCustomerService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInsertOutSourceCustomer() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        outSourceCustomerService.insertOutSourceCustomer(Arrays.<OutSourceCustomer>asList(new OutSourceCustomer()));
    }

    @Test(expected = Exception.class)
    public void testOutCustomerOperation() throws Exception {
        when(outSourceCustomerRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(outSourceCustomerRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(outSourceCaseService.initCaseTurnRecords(any(CaseInfoRecord.class), any(UserModel.class), any(TurnType.class), any(TurnGoal.class), any(TurnProperty.class))).thenReturn(new CaseTurnRecord());
        when(interiorOutSourceCustomerService.caseTurnRecords(any(List.class), any(UserModel.class))).thenReturn(Arrays.<CaseTurnRecord>asList(new CaseTurnRecord()));
        when(interiorOutSourceCustomerService.initCaseInfoForRecovered(anyString())).thenReturn(new CaseInfo());

        outSourceCustomerService.outCustomerOperation(new OutSourceCustomerRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        verify(outSourceCustomerRepository).updatedCustomerForLeave(anyString(), anyLong(), anyString(), any(Date.class), anyString(), anyString());
        verify(outSourceCustomerRepository).updatedCustomerForWithDrawCase(anyString(), anyLong(), anyString(), anyString(), anyString());
        verify(caseInfoRecordRepository).clearRecordByCase(any(List.class));
        verify(caseInfoRepository).updatedEntrustEndDate(any(Date.class), any(List.class));
        verify(msgNoticeService).sendMessageForCaseTurn(any(CaseInfoRecord.class), anyBoolean());
    }

    @Test(expected = Exception.class)
    public void testOutSourceAllOperationPre() throws Exception {
        when(outSourceCustomerRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);

        OutSourceOperationPreResponse result = outSourceCustomerService.outSourceAllOperationPre(new OutSourceCustomerRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new OutSourceOperationPreResponse(), result);
    }

    @Test
    public void testOutSourceAllOperation() throws Exception {
        when(outSourceCustomerRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(configs.getOutSourceCustomerThreadCount()).thenReturn(Integer.valueOf(0));

        outSourceCustomerService.outSourceAllOperation(new OutSourceCustomerRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testCustomerLeaveCase() throws Exception {
        outSourceCustomerService.customerLeaveCase(Arrays.<CustomerOptRequest>asList(new CustomerOptRequest()), new OutSourceCustomerRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testCustomerRecycle() throws Exception {
        when(outSourceCustomerRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(outSourceCustomerRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(outSourceCaseService.initCaseTurnRecords(any(CaseInfoRecord.class), any(UserModel.class), any(TurnType.class), any(TurnGoal.class), any(TurnProperty.class))).thenReturn(new CaseTurnRecord());
        when(interiorOutSourceCustomerService.caseTurnRecords(any(List.class), any(UserModel.class))).thenReturn(Arrays.<CaseTurnRecord>asList(new CaseTurnRecord()));
        when(interiorOutSourceCustomerService.initCaseInfoForRecovered(anyString())).thenReturn(new CaseInfo());

        outSourceCustomerService.customerRecycle(Arrays.<CustomerOptRequest>asList(new CustomerOptRequest()), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testCaseTurnRecords() throws Exception {
        when(outSourceCustomerRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(outSourceCaseService.initCaseTurnRecords(any(CaseInfoRecord.class), any(UserModel.class), any(TurnType.class), any(TurnGoal.class), any(TurnProperty.class))).thenReturn(new CaseTurnRecord());

        List<CaseTurnRecord> result = outSourceCustomerService.caseTurnRecords(Arrays.asList("caseNumbers"), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testInitCaseInfoForRecovered() throws Exception {
        when(outSourceCustomerRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);

        CaseInfo result = outSourceCustomerService.initCaseInfoForRecovered("caseNumber");
        Assert.assertEquals(new CaseInfo(), result);
    }

    @Test(expected = Exception.class)
    public void testEntrustEndDateData() throws Exception {
        List<OutSourceCustomer> result = outSourceCustomerService.entrustEndDateData();
        Assert.assertEquals(Arrays.<OutSourceCustomer>asList(new OutSourceCustomer()), result);
    }

    @Test(expected = Exception.class)
    public void testOutsourcingIsDue() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});
        when(interiorOutSourceCustomerService.entrustEndDateData()).thenReturn(Arrays.<OutSourceCustomer>asList(new OutSourceCustomer()));

        outSourceCustomerService.outsourcingIsDue();
    }

    @Test
    public void testInsertRealityRecycleDate() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        outSourceCustomerService.insertRealityRecycleDate(Arrays.<OutSourceCustomer>asList(new OutSourceCustomer()));
    }

    @Test
    public void testCustomerRecycleForRuleCodeChange() throws Exception {
        outSourceCustomerService.customerRecycleForRuleCodeChange(Arrays.asList("caseNumbers"));
    }

    @Test
    public void testInitCaseInfo() throws Exception {
        CaseInfo result = outSourceCustomerService.initCaseInfo(new CaseInfo());
    }

    @Test(expected = Exception.class)
    public void testCaseInfosForOuter() throws Exception {
        List<CaseInfo> result = outSourceCustomerService.caseInfosForOuter(Arrays.asList("caseNumbers"));
        Assert.assertEquals(Arrays.<CaseInfo>asList(new CaseInfo()), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme