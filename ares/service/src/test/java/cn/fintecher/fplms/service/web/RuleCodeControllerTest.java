package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeGetReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeListReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.model.UserModel;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RuleCodeControllerTest {

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @InjectMocks
    private RuleCodeController ruleCodeController;

    private UserModel buildUserModel(String tenantCode, String token) {
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode(tenantCode);
        userModel.setToken(token);
        return userModel;
    }

    /**
     * Returns the feign client response directly when options are available.
     */
    @Test
    public void testGetRuleCategoryOptions_returnsOptionsFromFeignClient() {
        String tenantCode = "shuhe";
        String token = "test-token";
        UserModel userModel = buildUserModel(tenantCode, token);

        DictDTO option1 = new DictDTO();
        DictDTO option2 = new DictDTO();
        ResponseEntity<List<DictDTO>> feignResponse = ResponseEntity.ok(Arrays.asList(option1, option2));
        when(aresPlusFeignClient.getRuleCategoryOptions(tenantCode, token)).thenReturn(feignResponse);

        ResponseEntity<List<DictDTO>> result = ruleCodeController.getRuleCategoryOptions(userModel);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.getBody().size());
        verify(aresPlusFeignClient).getRuleCategoryOptions(tenantCode, token);
    }

    /**
     * Returns an empty list when the feign client responds with no options.
     */
    @Test
    public void testGetRuleCategoryOptions_returnsEmptyListWhenNoOptions() {
        String tenantCode = "mediation";
        String token = "another-token";
        UserModel userModel = buildUserModel(tenantCode, token);

        ResponseEntity<List<DictDTO>> feignResponse = ResponseEntity.ok(Collections.emptyList());
        when(aresPlusFeignClient.getRuleCategoryOptions(tenantCode, token)).thenReturn(feignResponse);

        ResponseEntity<List<DictDTO>> result = ruleCodeController.getRuleCategoryOptions(userModel);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.getBody().isEmpty());
        verify(aresPlusFeignClient).getRuleCategoryOptions(tenantCode, token);
    }

    /**
     * Passes correct tenantCode and token from UserModel to the feign client.
     */
    @Test
    public void testGetRuleCategoryOptions_passesCorrectTenantCodeAndToken() {
        String tenantCode = "tenant-xyz";
        String token = "Bearer abc123";
        UserModel userModel = buildUserModel(tenantCode, token);

        when(aresPlusFeignClient.getRuleCategoryOptions(tenantCode, token)).thenReturn(ResponseEntity.ok(Collections.emptyList()));

        ruleCodeController.getRuleCategoryOptions(userModel);

        verify(aresPlusFeignClient).getRuleCategoryOptions(tenantCode, token);
    }

    /**
     * listAssistRuleCode sets tenantCode from UserModel on the request before delegating.
     */
    @Test
    public void testListAssistRuleCode_setsTenantCodeAndDelegates() {
        String tenantCode = "shuhe";
        UserModel userModel = buildUserModel(tenantCode, "tok");

        AssistRuleCodeListReq req = new AssistRuleCodeListReq();
        CommonResult<PageResponse<AssistRuleCodeListVo>> expected = new CommonResult<>(true, 200, "ok");
        when(aresPlusFeignClient.listAssistRuleCode(req)).thenReturn(expected);

        CommonResult<PageResponse<AssistRuleCodeListVo>> result = ruleCodeController.listAssistRuleCode(req, userModel);

        Assert.assertEquals(tenantCode, req.getSelectTenantCode());
        Assert.assertNotNull(result);
        verify(aresPlusFeignClient).listAssistRuleCode(req);
    }

    /**
     * addAssistRuleCode maps userName and tenantCode from UserModel into the request's BaseUserModel.
     */
    @Test
    public void testAddAssistRuleCode_mapsUserModelAndDelegates() {
        UserModel userModel = buildUserModel("shuhe", "tok");
        userModel.setUserName("operator1");

        AssistRuleCodeAddReq req = new AssistRuleCodeAddReq();
        CommonResult<?> expected = new CommonResult<>(true, 200, "ok");
        doReturn(expected).when(aresPlusFeignClient).addAssistRuleCode(req);

        CommonResult<?> result = ruleCodeController.addAssistRuleCode(req, userModel);

        Assert.assertNotNull(result);
        Assert.assertNotNull(req.getUserModel());
        Assert.assertEquals("operator1", req.getUserModel().getUserName());
        Assert.assertEquals("shuhe", req.getUserModel().getSelectTenantCode());
        verify(aresPlusFeignClient).addAssistRuleCode(req);
    }

    /**
     * updateAssistRuleCode maps userName from UserModel into the request's BaseUserModel.
     */
    @Test
    public void testUpdateAssistRuleCode_mapsUserNameAndDelegates() {
        UserModel userModel = buildUserModel("shuhe", "tok");
        userModel.setUserName("updater1");

        AssistRuleCodeUpdateReq req = new AssistRuleCodeUpdateReq();
        CommonResult<?> expected = new CommonResult<>(true, 200, "ok");
        doReturn(expected).when(aresPlusFeignClient).updateAssistRuleCode(req);

        CommonResult<?> result = ruleCodeController.updateAssistRuleCode(req, userModel);

        Assert.assertNotNull(result);
        Assert.assertNotNull(req.getUserModel());
        Assert.assertEquals("updater1", req.getUserModel().getUserName());
        verify(aresPlusFeignClient).updateAssistRuleCode(req);
    }

    /**
     * getAssistRuleCode delegates directly to the feign client.
     */
    @Test
    public void testGetAssistRuleCode_delegatesToFeignClient() {
        AssistRuleCodeGetReq req = new AssistRuleCodeGetReq();
        AssistRuleCodeVo vo = new AssistRuleCodeVo();
        CommonResult<AssistRuleCodeVo> expected = new CommonResult<>(200, "ok", vo);
        when(aresPlusFeignClient.getAssistRuleCode(req)).thenReturn(expected);

        CommonResult<AssistRuleCodeVo> result = ruleCodeController.getAssistRuleCode(req);

        Assert.assertNotNull(result);
        Assert.assertEquals(vo, result.getData());
        verify(aresPlusFeignClient).getAssistRuleCode(req);
    }
}
