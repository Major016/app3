package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.model.response.CaseTransferModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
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
public class LegalCaseTransferServiceTest {
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseTurnRecordRepository caseTurnRecordRepository;
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    QueueDistributeService queueDistributeService;
    @Mock
    MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    AllotCaseService allotCaseService;
    @Mock
    UserResource managementClient;
    @Mock
    SyncOuterQueueDataService syncOuterQueueDataService;
    @Mock
    CaseTurnRecordService caseTurnRecordService;
    @Mock
    LegalCaseTransferService interiorLegalCaseTransferService;
    @InjectMocks
    LegalCaseTransferService legalCaseTransferService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testDealDistributeResult() throws Exception {
        when(queueDistributeService.getBatchNumberSequence()).thenReturn("getBatchNumberSequenceResponse");
        when(queueDistributeService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
        when(interiorLegalCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());

        List<CaseTransferModel> result = legalCaseTransferService.dealDistributeResult(Arrays.<AllotRunningModel>asList(new AllotRunningModel()), new RuleCode(), new HashMap<String, MonthAllocatedRecord>() {{
            put("queueAllocatedRecMap", new MonthAllocatedRecord());
        }}, Boolean.TRUE);
    }

    @Test
    public void testDealWithDistributeData() throws Exception {
        when(queueDistributeService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
        when(interiorLegalCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());

        legalCaseTransferService.dealWithDistributeData(Arrays.<AllotRunningModel>asList(new AllotRunningModel()), new RuleCode(), "batchNumber", new HashMap<String, MonthAllocatedRecord>() {{
            put("queueAllocatedRecMap", new MonthAllocatedRecord());
        }});
    }

    @Test(expected = Exception.class)
    public void testGetCaseSimpleModel() throws Exception {
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findAll(any(Predicate.class))).thenReturn(null);

        List<CaseSimpleModel> result = legalCaseTransferService.getCaseSimpleModel(Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE);
        Assert.assertEquals(Arrays.<CaseSimpleModel>asList(new CaseSimpleModel()), result);
    }

    @Test(expected = Exception.class)
    public void testInitCaseTurnRecord() throws Exception {
        CaseTurnRecord result = legalCaseTransferService.initCaseTurnRecord(new CaseTurnRecord(), null, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), new CaseInfoRecord(), TurnType.MANUAL);
        Assert.assertEquals(new CaseTurnRecord(), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme