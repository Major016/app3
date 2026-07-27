package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordRequestBase;
import cn.fintecher.fplms.service.model.request.DealApplyRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyRecordResponse;
import cn.fintecher.fplms.service.repository.CaseApplyRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseApplyRecordServiceTest2 {
    @Mock
    ModelMapper modelMapper;
    @Mock
    CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Mock
    AresPlusFeignClient aresPlusFeignClient;
    @Mock
    DistributedLock distributedLock;
    @InjectMocks
    CaseApplyRecordService caseApplyRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAccountApplyDetails() throws Exception {
        when(caseApplyRecordRepository.findById(any())).thenReturn(Optional.empty());
        when(caseApplyRecordHistoryRepository.findById(any())).thenReturn(Optional.empty());

        CaseApplyRecordResponse result = caseApplyRecordService.getAccountApplyDetails(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testCreateApproval() throws Exception {
        ApplyResponse result = caseApplyRecordService.createApproval(new CaseApplyRecordCommonRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testTryAutoApprove() throws Exception {
        caseApplyRecordService.tryAutoApprove("applyNo", ApplyCategory.CASE_STOP, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testTryApprove() throws Exception {
        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CASE_STOP);
        when(distributedLock.tryLock(anyString())).thenReturn(true);

        caseApplyRecordService.tryApprove(new DealApplyRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testGetApplyDetail() throws Exception {
        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CASE_STOP);

        ApplyDetailResponse result = caseApplyRecordService.getApplyDetail("applyNo", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testGetApprovalSensitiveData() {
        // arrange
        ApprovalSensitiveDetailReq req = new ApprovalSensitiveDetailReq();
        req.setApplyNo("applyNo");
        req.setIp("Ip");
        // when
        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CONTACT_ADD);
        // act
        ApprovalSensitiveDetailResp resp = caseApplyRecordService.getApprovalSensitiveData(req, UserModel.builder().build());
    }

    @Test(expected = Exception.class)
    public void testGetApprovalFile() {
        // arrange
        ApprovalFileReq req = new ApprovalFileReq();
        req.setApplyNo("applyNo");
        req.setFileIdEn("fileIdEn");
        req.setIp("Ip");
        // when
        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CONTACT_ADD);
        // act
        ApprovalFileResp resp = caseApplyRecordService.getApprovalFile(req, UserModel.builder().build());
    }

    @Test(expected = Exception.class)
    public void testRevertVisitAssist() throws Exception {
        caseApplyRecordService.revertVisitAssist(Long.valueOf(1));
    }

    @Test
    public void testRecordHistory() throws Exception {
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());
        when(caseApplyRecordRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(null);
        when(caseApplyRecordHistoryRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(null);

        List<CaseApplyHistoryResponse> result = caseApplyRecordService.recordHistory(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), ApplyCategory.CASE_STOP);
    }

    @Test
    public void testAutoReject() throws Exception {
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());
        when(caseApplyRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseApplyRecordHistoryRepository.findAll(any(Predicate.class))).thenReturn(null);

        caseApplyRecordService.autoReject(Arrays.<String>asList("caseNumberList"), "type");
    }

    @Test(expected = Exception.class)
    public void testQueryAllApplyRecord() throws Exception {
        when(caseApplyRecordRepository.queryAllApplyRecord(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), any(Date.class), any(Date.class), any(Pageable.class))).thenReturn(Page.empty());

        Page<CaseApplyRecordResponse> result = caseApplyRecordService.queryAllApplyRecord(new CaseApplyRecordRequestBase(), null);
        Assert.assertEquals(null, result);
    }

    @Test
    public void testQueryMyApplyRecord() throws Exception {
        when(aresPlusFeignClient.getMyApprovalRecord(any(ApprovalMyRecordReq.class))).thenReturn(new PageResponse<ApprovalMyRecordResp>());

        PageResponse<ApprovalMyRecordResp> result = caseApplyRecordService.queryMyApplyRecord(new ApprovalMyRecordReq(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new PageResponse<ApprovalMyRecordResp>(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryApprovalPendingRecord() throws Exception {
        when(caseApplyRecordRepository.queryApprovalPendingRecord(anyString(), any(List.class), any(List.class), any(List.class), anyString(), anyString(), anyString(), anyString(), anyString(), any(Date.class), any(Date.class), any(Pageable.class))).thenReturn(null);

        Page<CaseApplyRecordResponse> result = caseApplyRecordService.queryApprovalPendingRecord(new CaseApplyRecordRequestBase(), null, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryApprovalHistory() throws Exception {
        when(caseApplyRecordRepository.queryApprovalHistory(anyString(), anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(), any(Date.class), any(Date.class), any(Pageable.class))).thenReturn(null);

        Page<CaseApplyRecordResponse> result = caseApplyRecordService.queryApprovalHistory(new CaseApplyRecordRequestBase(), null, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme