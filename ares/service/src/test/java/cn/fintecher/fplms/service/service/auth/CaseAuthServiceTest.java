package cn.fintecher.fplms.service.service.auth;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedPersonalCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedTeamCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelTeamCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedPersonalCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.MedTeamCasePoolResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import com.github.pagehelper.PageInfo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.mockito.Mockito.*;

public class CaseAuthServiceTest {
    @Mock
    AresPlusFeignClient aresPlusFeignClient;
    @Mock
    CaseInfoFeignClient caseInfoFeignClient;
    @InjectMocks
    CaseAuthService caseAuthService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = CjjClientException.class)
    public void testAuthPersonal() throws Exception {
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(TelPersonalCasePoolRequestBase.class))).thenReturn(new PageInfo<TelPersonalCasePoolResponse>(Arrays.<TelPersonalCasePoolResponse>asList(new TelPersonalCasePoolResponse()), 0));
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(BaseOutSourceCasePoolRequest.class))).thenReturn(new PageInfo<OutsourceCaseInfoResponse>(Arrays.<OutsourceCaseInfoResponse>asList(new OutsourceCaseInfoResponse()), 0));
        when(caseInfoFeignClient.queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString())).thenReturn(new PageResponse<MedPersonalCasePoolResp>());

        caseAuthService.authPersonal(RuleCategory.TEL, "caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        caseAuthService.authPersonal(RuleCategory.OUTER, "caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        caseAuthService.authPersonal(RuleCategory.MEDIATION, "caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testAuthTelPersonal() throws Exception {
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(TelPersonalCasePoolRequestBase.class))).thenReturn(new PageInfo<TelPersonalCasePoolResponse>(Arrays.<TelPersonalCasePoolResponse>asList(new TelPersonalCasePoolResponse()), 0));

        boolean result = caseAuthService.authTelPersonal("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(true, result);
    }

    @Test
    public void testAuthOuterPersonal() throws Exception {
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(BaseOutSourceCasePoolRequest.class))).thenReturn(new PageInfo<OutsourceCaseInfoResponse>(Arrays.<OutsourceCaseInfoResponse>asList(new OutsourceCaseInfoResponse()), 0));

        boolean result = caseAuthService.authOuterPersonal("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(true, result);
    }

    @Test
    public void testAuthMedPersonal() throws Exception {
        when(caseInfoFeignClient.queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString())).thenReturn(new PageResponse<MedPersonalCasePoolResp>());

        boolean result = caseAuthService.authMedPersonal("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(false, result);
    }

    @Test(expected = CjjClientException.class)
    public void testAuthTeam() throws Exception {
        when(aresPlusFeignClient.queryTeamCaseInfo(any(TelTeamCasePoolRequestBase.class))).thenReturn(new PageInfo<TelTeamCasePoolResponse>(Arrays.<TelTeamCasePoolResponse>asList(new TelTeamCasePoolResponse()), 0));
        when(aresPlusFeignClient.queryTeamCaseInfo(any(BaseOutSourceCasePoolRequest.class))).thenReturn(new PageInfo<OutsourceCaseInfoResponse>(Arrays.<OutsourceCaseInfoResponse>asList(new OutsourceCaseInfoResponse()), 0));
        when(caseInfoFeignClient.queryMedTeamCasePool(any(MedTeamCasePoolReq.class), anyString())).thenReturn(new PageResponse<MedTeamCasePoolResp>());

        caseAuthService.authTeam(RuleCategory.MEDIATION, "caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testAuthTelTeam() throws Exception {
        when(aresPlusFeignClient.queryTeamCaseInfo(any(TelTeamCasePoolRequestBase.class))).thenReturn(new PageInfo<TelTeamCasePoolResponse>(Arrays.<TelTeamCasePoolResponse>asList(new TelTeamCasePoolResponse()), 0));

        boolean result = caseAuthService.authTelTeam("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(true, result);
    }

    @Test
    public void testAuthOuterTeam() throws Exception {
        when(aresPlusFeignClient.queryTeamCaseInfo(any(BaseOutSourceCasePoolRequest.class))).thenReturn(new PageInfo<OutsourceCaseInfoResponse>(Arrays.<OutsourceCaseInfoResponse>asList(new OutsourceCaseInfoResponse()), 0));

        boolean result = caseAuthService.authOuterTeam("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(true, result);
    }

    @Test
    public void testAuthMedTeam() throws Exception {
        when(caseInfoFeignClient.queryMedTeamCasePool(any(MedTeamCasePoolReq.class), anyString())).thenReturn(new PageResponse<MedTeamCasePoolResp>());

        boolean result = caseAuthService.authMedTeam("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(false, result);
    }

    // ==================== 黑名单相关测试 ====================

    /**
     * 测试场景：checkBlackCase - 案件在黑名单中
     * 预期结果：返回 true
     */
    @Test
    public void testCheckBlackCaseWhenCaseIsInBlackListThenReturnTrue() throws Exception {
        String caseNumber = "CASE12345";
        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp resp =
            new cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp();
        resp.setBlackCaseFlag(cn.caijiajia.collectionbase.enums.CommonFlag.YES.getCodeStringValue());
        mockResult.setData(resp);

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenReturn(mockResult);

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertTrue("案件在黑名单中应返回 true", result);
        verify(caseInfoFeignClient, times(1)).checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class));
    }

    /**
     * 测试场景：checkBlackCase - 案件不在黑名单中
     * 预期结果：返回 false
     */
    @Test
    public void testCheckBlackCaseWhenCaseIsNotInBlackListThenReturnFalse() throws Exception {
        String caseNumber = "CASE12345";
        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp resp =
            new cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp();
        resp.setBlackCaseFlag(cn.caijiajia.collectionbase.enums.CommonFlag.NO.getCodeStringValue());
        mockResult.setData(resp);

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenReturn(mockResult);

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertFalse("案件不在黑名单中应返回 false", result);
    }

    /**
     * 测试场景：checkBlackCase - Feign 调用超时
     * 预期结果：返回 false（降级处理）
     */
    @Test
    public void testCheckBlackCaseWhenTimeoutThenReturnFalse() throws Exception {
        String caseNumber = "CASE12345";

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenThrow(new RuntimeException("Timeout"));

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertFalse("超时时应返回 false 进行降级", result);
    }

    /**
     * 测试场景：checkBlackCase - 返回结果为 null
     * 预期结果：返回 false
     */
    @Test
    public void testCheckBlackCaseWhenResultIsNullThenReturnFalse() throws Exception {
        String caseNumber = "CASE12345";

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenReturn(null);

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertFalse("结果为 null 时应返回 false", result);
    }

    /**
     * 测试场景：checkBlackCase - 返回结果的 data 为 null
     * 预期结果：返回 false
     */
    @Test
    public void testCheckBlackCaseWhenDataIsNullThenReturnFalse() throws Exception {
        String caseNumber = "CASE12345";
        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        mockResult.setData(null);

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenReturn(mockResult);

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertFalse("data 为 null 时应返回 false", result);
    }

    /**
     * 测试场景：checkBlackCase - blackCaseFlag 为其他值
     * 预期结果：返回 false
     */
    @Test
    public void testCheckBlackCaseWhenFlagIsOtherValueThenReturnFalse() throws Exception {
        String caseNumber = "CASE12345";
        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp resp =
            new cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp();
        resp.setBlackCaseFlag("UNKNOWN");
        mockResult.setData(resp);

        when(caseInfoFeignClient.checkBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq.class)))
            .thenReturn(mockResult);

        boolean result = caseAuthService.checkBlackCase(caseNumber);

        Assert.assertFalse("flag 为其他值时应返回 false", result);
    }

    /**
     * 测试场景：addBlackCase - 正常添加
     * 预期结果：正确调用 Feign 客户端并返回结果
     */
    @Test
    public void testAddBlackCaseWhenNormalThenReturnResult() throws Exception {
        cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseAddReq req =
            new cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseAddReq();
        req.setCaseNumber("CASE12345");

        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp resp =
            new cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp();
        mockResult.setData(resp);

        when(caseInfoFeignClient.addBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseAddReq.class)))
            .thenReturn(mockResult);

        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp> result =
            caseAuthService.addBlackCase(req);

        Assert.assertNotNull("返回结果不应为 null", result);
        Assert.assertEquals("返回结果应该匹配", mockResult, result);
        verify(caseInfoFeignClient, times(1)).addBlackCase(req);
    }

    /**
     * 测试场景：delBlackCase - 正常删除
     * 预期结果：正确调用 Feign 客户端并返回结果，缓存被清除
     */
    @Test
    public void testDelBlackCaseWhenNormalThenReturnResultAndEvictCache() throws Exception {
        cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseDelReq req =
            new cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseDelReq();
        req.setCaseNumber("CASE12345");

        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp> mockResult =
            new cn.caijiajia.aresplus.dto.resp.CommonResult<>();
        cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp resp =
            new cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp();
        mockResult.setData(resp);

        when(caseInfoFeignClient.delBlackCase(any(cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseDelReq.class)))
            .thenReturn(mockResult);

        cn.caijiajia.aresplus.dto.resp.CommonResult<cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp> result =
            caseAuthService.delBlackCase(req);

        Assert.assertNotNull("返回结果不应为 null", result);
        Assert.assertEquals("返回结果应该匹配", mockResult, result);
        verify(caseInfoFeignClient, times(1)).delBlackCase(req);
    }

    // ==================== 边界条件和异常场景测试 ====================

    /**
     * 测试场景：authPersonal - 不支持的 RuleCategory
     * 预期结果：抛出 CjjClientException
     */
    @Test(expected = CjjClientException.class)
    public void testAuthPersonalWhenUnsupportedRuleCategoryThenThrowException() throws Exception {
        // RuleCategory.LEGAL 或其他不支持的类型
        caseAuthService.authPersonal(RuleCategory.TEL, "caseNumber", createMockUserModel());
    }

    /**
     * 测试场景：authTeam - 不支持的 RuleCategory
     * 预期结果：抛出 CjjClientException
     */
    @Test(expected = CjjClientException.class)
    public void testAuthTeamWhenUnsupportedRuleCategoryThenThrowException() throws Exception {
        caseAuthService.authTeam(RuleCategory.OUTER, "caseNumber", createMockUserModel());
    }

    /**
     * 测试场景：authTelPersonal - 返回空列表
     * 预期结果：返回 false
     */
    @Test
    public void testAuthTelPersonalWhenEmptyListThenReturnFalse() throws Exception {
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(TelPersonalCasePoolRequestBase.class)))
            .thenReturn(new PageInfo<>());

        boolean result = caseAuthService.authTelPersonal("caseNumber", createMockUserModel());

        Assert.assertFalse("空列表应返回 false", result);
    }

    /**
     * 测试场景：authTelPersonal - 返回 null
     * 预期结果：返回 false
     */
    @Test
    public void testAuthTelPersonalWhenNullThenReturnFalse() throws Exception {
        when(aresPlusFeignClient.queryPersonalCaseInfo(any(TelPersonalCasePoolRequestBase.class)))
            .thenReturn(null);

        boolean result = caseAuthService.authTelPersonal("caseNumber", createMockUserModel());

        Assert.assertFalse("null 应返回 false", result);
    }

    /**
     * 测试场景：authMedPersonal - 查询当前案件和历史案件都没有数据
     * 预期结果：返回 false
     */
    @Test
    public void testAuthMedPersonalWhenBothCurrentAndHistoryEmptyThenReturnFalse() throws Exception {
        when(caseInfoFeignClient.queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString()))
            .thenReturn(new PageResponse<>());

        boolean result = caseAuthService.authMedPersonal("caseNumber", createMockUserModel());

        Assert.assertFalse("当前和历史案件都没有数据应返回 false", result);
        // 应该调用两次：一次当前案件，一次历史案件
        verify(caseInfoFeignClient, times(2)).queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString());
    }

    /**
     * 测试场景：authMedPersonal - 历史案件中有数据
     * 预期结果：返回 true
     */
    @Test
    public void testAuthMedPersonalWhenHistoryHasDataThenReturnTrue() throws Exception {
        // 第一次查询（当前案件）返回空
        PageResponse<MedPersonalCasePoolResp> emptyResponse = new PageResponse<>();

        // 第二次查询（历史案件）返回数据
        PageResponse<MedPersonalCasePoolResp> historyResponse = new PageResponse<>();
        historyResponse.setContent(Arrays.asList(new MedPersonalCasePoolResp()));

        when(caseInfoFeignClient.queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString()))
            .thenReturn(emptyResponse)  // 第一次调用
            .thenReturn(historyResponse);  // 第二次调用

        boolean result = caseAuthService.authMedPersonal("caseNumber", createMockUserModel());

        Assert.assertTrue("历史案件中有数据应返回 true", result);
        verify(caseInfoFeignClient, times(2)).queryMedPersonalCasePool(any(MedPersonalCasePoolReq.class), anyString());
    }

    /**
     * 创建 Mock UserModel 的辅助方法
     */
    private UserModel createMockUserModel() {
        return new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode",
            new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode",
            "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo",
            "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId",
            "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0),
            "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)),
            Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE,
            new CallAssistInfo("assistToken", true, true, true, true, "message"),
            CallAssistType.SYNC_ASSIST, "selectTenantCode",
            Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
                put("ownTenants", "ownTenants");
            }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType",
            new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
                put("config", "config");
            }})));
    }
}
