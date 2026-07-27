package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.CaseSimpleModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.OrgOutModel;
import cn.fintecher.fplms.service.model.request.TransferCaseRequest;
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

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class TelCaseTransferServiceTest {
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
    TelCaseTransferService interiorTelCaseTransferService;
    @InjectMocks
    TelCaseTransferService telCaseTransferService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = CjjClientException.class)
    public void testDistribute() throws Exception {
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(caseTurnRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseTurnRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseTurnRecordRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(ruleCodeRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(ruleCodeRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
        RuleCode ruleCode = new RuleCode();
        when(ruleCodeRepository.findById(null)).thenReturn(Optional.of(ruleCode));
//        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(caseInfoRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(queueDistributeService.getBatchNumberSequence()).thenReturn("getBatchNumberSequenceResponse");
//        when(queueDistributeService.getDebtSimpleModelExcludeCaseId(any(List<String>.class), any(List<Long>.class))).thenReturn(new HashMap<String, String>() {{
//            put("getDebtSimpleModelExcludeCaseIdResponse", "getDebtSimpleModelExcludeCaseIdResponse");
//        }});
//        when(queueDistributeService.mapToEntity(any(Map<String, List<CaseSimpleModel>>.class), any(BalanceDimension.class))).thenReturn(Arrays.<EntityModel>asList(new EntityModel()));
//        when(monthAllocatedRecRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(monthAllocatedRecRepository.findById(any(ID.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
//        when(interiorTelCaseTransferService.dealDistributeResult(any(List<AllotRunningModel>.class), any(RuleCode.class), any(Map<String, MonthAllocatedRecord>.class), anyBoolean(), any(UserModel.class))).thenReturn(Arrays.<CaseTransferModel>asList(new CaseTransferModel()));
//        when(interiorTelCaseTransferService.getCaseSimpleModel(any(List<Long>.class), anyBoolean())).thenReturn(Arrays.<CaseSimpleModel>asList(new CaseSimpleModel()));
        when(interiorTelCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(interiorTelCaseTransferService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());

        TransferCaseRequest transferCaseRequest = new TransferCaseRequest();
        transferCaseRequest.setCaseIds(Arrays.asList(1L));
        List<CaseTransferModel> result = telCaseTransferService.distribute(transferCaseRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Boolean.TRUE, Boolean.FALSE);
    }

    @Test
    public void testDealDistributeResult() throws Exception {
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseTurnRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseTurnRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(ruleCodeRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(ruleCodeRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(queueDistributeService.getBatchNumberSequence()).thenReturn("getBatchNumberSequenceResponse");
//        when(monthAllocatedRecRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
        when(interiorTelCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(interiorTelCaseTransferService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());

        CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        EntityModel entityModel = new EntityModel();
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setEntityModelList(Collections.singletonList(entityModel));
        allotRunningModel.setCollectorCode("123");
        List<CaseTransferModel> result = telCaseTransferService.dealDistributeResult(Collections.singletonList(allotRunningModel), new RuleCode(), new HashMap<String, MonthAllocatedRecord>() {{
            put("queueAllocatedRecMap", new MonthAllocatedRecord());
        }}, Boolean.TRUE, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testDealWithDistributeData() throws Exception {
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseTurnRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseTurnRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(ruleCodeRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(ruleCodeRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(monthAllocatedRecRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
        when(interiorTelCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(interiorTelCaseTransferService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());


        CaseSimpleModel caseSimpleModel = new CaseSimpleModel();
        EntityModel entityModel = new EntityModel();
        entityModel.setCaseInfoList(Arrays.asList(caseSimpleModel));
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setEntityModelList(Collections.singletonList(entityModel));
        allotRunningModel.setCollectorCode("123");
        telCaseTransferService.dealWithDistributeData(Collections.singletonList(allotRunningModel), new RuleCode(), "batchNumber", new HashMap<String, MonthAllocatedRecord>() {{
            put("queueAllocatedRecMap", new MonthAllocatedRecord());
        }}, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testGetCaseSimpleModel() throws Exception {
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        Iterable<CaseInfo> caseInfos = Arrays.asList(new CaseInfo());
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);
        when(monthAllocatedRecRepository.findAll(any(Predicate.class))).thenReturn(null);

        List<CaseSimpleModel> result = telCaseTransferService.getCaseSimpleModel(Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE);
        Assert.assertEquals(Arrays.<CaseSimpleModel>asList(new CaseSimpleModel()), result);
    }

    @Test
    public void testInitCaseTurnRecord() throws Exception {
        CaseTurnRecord result = telCaseTransferService.initCaseTurnRecord(new CaseTurnRecord(), new CaseInfo(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), new CaseInfoRecord(), TurnType.MANUAL);
    }

    @Test
    public void testInitOuterCaseTurnRecord() throws Exception {
        CaseTurnRecord result = telCaseTransferService.initOuterCaseTurnRecord(new CaseTurnRecord(), new CaseInfo(), new OrgOutModel(), TurnType.MANUAL);
    }

    @Test(expected = CjjClientException.class)
    public void testAllotCase() throws Exception {
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRecordRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(caseTurnRecordRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseTurnRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseTurnRecordRepository.findById(any(ID.class))).thenReturn(null);
//        when(caseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(ruleCodeRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(ruleCodeRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
        RuleCode ruleCode = new RuleCode();
        when(ruleCodeRepository.findById(null)).thenReturn(Optional.of(ruleCode));
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
//        when(caseInfoRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(caseInfoRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(caseInfoRepository.findById(any(ID.class))).thenReturn(null);
        Iterable<CaseInfo> caseInfos = Arrays.asList(new CaseInfo());
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);
        when(queueDistributeService.getBatchNumberSequence()).thenReturn("getBatchNumberSequenceResponse");
//        when(queueDistributeService.getDebtSimpleModelExcludeCaseId(any(List<String>.class), any(List<Long>.class))).thenReturn(new HashMap<String, String>() {{
//            put("getDebtSimpleModelExcludeCaseIdResponse", "getDebtSimpleModelExcludeCaseIdResponse");
//        }});
//        when(queueDistributeService.mapToEntity(any(Map<String, List<CaseSimpleModel>>.class), any(BalanceDimension.class))).thenReturn(Arrays.<EntityModel>asList(new EntityModel()));
//        when(monthAllocatedRecRepository.findAllById(any(Iterable<ID>.class))).thenReturn(Arrays.<T>asList(new T()));
//        when(monthAllocatedRecRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));
//        when(monthAllocatedRecRepository.findById(any(ID.class))).thenReturn(null);
        when(monthAllocatedRecRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(managementClient.getAllUser()).thenReturn(Arrays.<UserModel>asList(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }})))));
        when(managementClient.getAllOrgOut()).thenReturn(Arrays.<OrgOutModel>asList(new OrgOutModel()));
//        when(interiorTelCaseTransferService.dealDistributeResult(any(List<AllotRunningModel>.class), any(RuleCode.class), any(Map<String, MonthAllocatedRecord>.class), anyBoolean(), any(UserModel.class))).thenReturn(Arrays.<CaseTransferModel>asList(new CaseTransferModel()));
//        when(interiorTelCaseTransferService.getCaseSimpleModel(any(List<Long>.class), anyBoolean())).thenReturn(Arrays.<CaseSimpleModel>asList(new CaseSimpleModel()));
        when(interiorTelCaseTransferService.initCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(UserModel.class), any(CaseInfoRecord.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());
        when(interiorTelCaseTransferService.initOuterCaseTurnRecord(any(CaseTurnRecord.class), any(CaseInfo.class), any(OrgOutModel.class), any(TurnType.class))).thenReturn(new CaseTurnRecord());

        TransferCaseRequest transferCaseRequest = new TransferCaseRequest();
        transferCaseRequest.setCaseIds(Arrays.asList(1L));
        List<CaseTransferModel> result = telCaseTransferService.allotCase(transferCaseRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Boolean.TRUE, Boolean.TRUE);
    }
}