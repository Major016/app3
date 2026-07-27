package cn.fintecher.fplms.service.service;

import cn.caijiajia.callcenterwebsocket.common.dto.ResultDto;
import cn.caijiajia.callcenterwebsocket.common.req.*;
import cn.caijiajia.callcenterwebsocket.common.resp.AgentStatusResp;
import cn.caijiajia.callcenterwebsocket.common.resp.HeartbeatResp;
import cn.caijiajia.callcenterwebsocket.common.resp.SessionCreateResp;
import cn.caijiajia.callcenterwebsocket.feignclient.AgentAndDnDataFeignClient;
import cn.caijiajia.callcenterwebsocket.feignclient.AgentStatusV2FeignClient;
import cn.caijiajia.callcenterwebsocket.feignclient.SessionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CallWorkStatusEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.request.HccAgentStatusOperateReq;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * dc
 *
 * @ClassName PlcHccAgentStatusServiceTest
 * @Author liuyafei
 * @Date 2025 /9/17 10:48
 * @Version 1.0
 */
@RunWith(MockitoJUnitRunner.class)
public class PlcHccAgentStatusServiceTest {

    @InjectMocks
    private PlcHccAgentStatusService service;

    @Mock private SessionFeignClient sessionFeignClient;
    @Mock private AgentStatusV2FeignClient agentStatusV2FeignClient;
    @Mock private AgentAndDnDataFeignClient agentAndDnDataFeignClient;
    @Mock private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    private UserModel userModel;

    /**
     * Sets up.
     */
    @Before
    public void setUp() {
        userModel = new UserModel();
        userModel.setAgentExt("1001");
    }

    /**
     * Test create call session success.
     */
    @Test
    public void testCreateCallSession_success() {
        SessionCreateResp resp = new SessionCreateResp();
        resp.setSessionId("sid123");
        ResultDto<SessionCreateResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(sessionFeignClient.createSession(any())).thenReturn(resultDto);
        String sid = service.createCallSession(userModel);
        assertEquals("sid123", sid);
    }

    /**
     * Test create call session result null.
     */
    @Test(expected = CjjClientException.class)
    public void testCreateCallSession_resultNull() {
        when(sessionFeignClient.createSession(any())).thenReturn(null);
        service.createCallSession(userModel);
    }

    /**
     * Test create call session code error.
     */
    @Test(expected = CjjClientException.class)
    public void testCreateCallSession_codeError() {
        ResultDto<SessionCreateResp> resultDto = new ResultDto<>();
        resultDto.setCode("999");
        resultDto.setMessage("error");
        when(sessionFeignClient.createSession(any())).thenReturn(resultDto);
        service.createCallSession(userModel);
    }

    /**
     * Test create call session session id empty.
     */
    @Test(expected = CjjClientException.class)
    public void testCreateCallSession_sessionIdEmpty() {
        SessionCreateResp resp = new SessionCreateResp();
        resp.setSessionId("");
        ResultDto<SessionCreateResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(sessionFeignClient.createSession(any())).thenReturn(resultDto);
        service.createCallSession(userModel);
    }

    /**
     * Test close call session success.
     */
    @Test
    public void testCloseCallSession_success() {
        ResultDto<Void> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(sessionFeignClient.endSession(anyString())).thenReturn(resultDto);
        service.closeCallSession("sid123");
    }

    /**
     * Test close call session result null.
     */
    @Test(expected = CjjClientException.class)
    public void testCloseCallSession_resultNull() {
        when(sessionFeignClient.endSession(anyString())).thenReturn(null);
        service.closeCallSession("sid123");
    }

    /**
     * Test close call session code error.
     */
    @Test(expected = CjjClientException.class)
    public void testCloseCallSession_codeError() {
        ResultDto<Void> resultDto = new ResultDto<>();
        resultDto.setCode("999");
        resultDto.setMessage("fail");
        when(sessionFeignClient.endSession(anyString())).thenReturn(resultDto);
        service.closeCallSession("sid123");
    }

    /**
     * Test close call session exception.
     */
    @Test(expected = CjjClientException.class)
    public void testCloseCallSession_exception() {
        when(sessionFeignClient.endSession(anyString())).thenThrow(new RuntimeException("err"));
        service.closeCallSession("sid123");
    }

    /**
     * Test heartbeat session success.
     */
    @Test
    public void testHeartbeatSession_success() {
        HeartbeatResp resp = new HeartbeatResp();
        resp.setStatus("OK");
        ResultDto<HeartbeatResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(sessionFeignClient.heartbeat(any())).thenReturn(resultDto);
        String status = service.heartbeatSession("sid123", userModel);
        assertEquals("OK", status);
    }

    /**
     * Test heartbeat session result null.
     */
    @Test(expected = CjjClientException.class)
    public void testHeartbeatSession_resultNull() {
        when(sessionFeignClient.heartbeat(any())).thenReturn(null);
        service.heartbeatSession("sid123", userModel);
    }

    /**
     * Test heartbeat session code error.
     */
    @Test(expected = CjjClientException.class)
    public void testHeartbeatSession_codeError() {
        ResultDto<HeartbeatResp> resultDto = new ResultDto<>();
        resultDto.setCode("999");
        resultDto.setMessage("fail");
        when(sessionFeignClient.heartbeat(any())).thenReturn(resultDto);
        service.heartbeatSession("sid123", userModel);
    }

    /**
     * Test heartbeat session exception.
     */
    @Test(expected = CjjClientException.class)
    public void testHeartbeatSession_exception() {
        when(sessionFeignClient.heartbeat(any())).thenThrow(new RuntimeException("err"));
        service.heartbeatSession("sid123", userModel);
    }

    /**
     * Test operate agent status online.
     */
    @Test
    public void testOperateAgentStatus_online() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.ONLINE);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(agentStatusV2FeignClient.login(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status ready.
     */
    @Test
    public void testOperateAgentStatus_ready() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.READY);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(agentStatusV2FeignClient.ready(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status acw.
     */
    @Test
    public void testOperateAgentStatus_acw() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.ACW);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(agentStatusV2FeignClient.notReady(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status notready.
     */
    @Test
    public void testOperateAgentStatus_notready() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.NOTREADY);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(agentStatusV2FeignClient.notReady(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status offline.
     */
    @Test
    public void testOperateAgentStatus_offline() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.OFFLINE);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        when(agentStatusV2FeignClient.logout(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status default.
     */
    @Test(expected = CjjClientException.class)
    public void testOperateAgentStatus_default() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.ONLINE);
        req.setOperateStatus(null);
        req.setSessionId("sid123");
//        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status result null.
     */
    @Test(expected = CjjClientException.class)
    public void testOperateAgentStatus_resultNull() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.ONLINE);
        req.setSessionId("sid123");
        when(agentStatusV2FeignClient.login(any())).thenReturn(null);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test operate agent status code error.
     */
    @Test(expected = CjjClientException.class)
    public void testOperateAgentStatus_codeError() {
        HccAgentStatusOperateReq req = new HccAgentStatusOperateReq();
        req.setOperateStatus(CallWorkStatusEnum.ONLINE);
        req.setSessionId("sid123");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode("999");
        resultDto.setMessage("fail");
        when(agentStatusV2FeignClient.login(any())).thenReturn(resultDto);
        service.operateAgentStatus(userModel, req);
    }

    /**
     * Test get agent status success agent status.
     */
    @Test
    public void testGetAgentStatus_success_agentStatus() {
        AgentStatusResp resp = new AgentStatusResp();
        resp.setAgentStatus("READY");
        ResultDto<AgentStatusResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(resultDto);
        String status = service.getAgentStatus("sid123", userModel);
        assertEquals("READY", status);
    }

    /**
     * Test get agent status success agent chat status.
     */
    @Test
    public void testGetAgentStatus_success_agentChatStatus() {
        AgentStatusResp resp = new AgentStatusResp();
        resp.setAgentStatus("");
        resp.setAgentChatStatus("CHAT");
        ResultDto<AgentStatusResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(resultDto);
        String status = service.getAgentStatus("sid123", userModel);
        assertEquals("CHAT", status);
    }

    /**
     * Test get agent status success empty.
     */
    @Test
    public void testGetAgentStatus_success_empty() {
        AgentStatusResp resp = new AgentStatusResp();
        resp.setAgentStatus("");
        resp.setAgentChatStatus("");
        ResultDto<AgentStatusResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(resp);
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(resultDto);
        String status = service.getAgentStatus("sid123", userModel);
        assertEquals("", status);
    }

    /**
     * Test get agent status result null.
     */
    @Test(expected = CjjClientException.class)
    public void testGetAgentStatus_resultNull() {
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(null);
        service.getAgentStatus("sid123", userModel);
    }

    /**
     * Test get agent status code error.
     */
    @Test(expected = CjjClientException.class)
    public void testGetAgentStatus_codeError() {
        ResultDto<AgentStatusResp> resultDto = new ResultDto<>();
        resultDto.setCode("999");
        resultDto.setMessage("fail");
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(resultDto);
        service.getAgentStatus("sid123", userModel);
    }

    /**
     * Test get agent status data null.
     */
    @Test
    public void testGetAgentStatus_dataNull() {
        ResultDto<AgentStatusResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constant.CALL_CENTER_RESULT_CODE);
        resultDto.setData(null);
        when(agentAndDnDataFeignClient.agentStatus(any())).thenReturn(resultDto);
        String status = service.getAgentStatus("sid123", userModel);
        assertEquals("", status);
    }

    /**
     * Test get agent status exception.
     */
    @Test(expected = CjjClientException.class)
    public void testGetAgentStatus_exception() {
        when(agentAndDnDataFeignClient.agentStatus(any())).thenThrow(new RuntimeException("err"));
        service.getAgentStatus("sid123", userModel);
    }

    /**
     * Test offline agent success.
     */
    @Test
    public void testOfflineAgent_success() {
        AgentLogoutReq req = new AgentLogoutReq();
        when(agentStatusV2FeignClient.logout(any())).thenReturn(null);
        service.offlineAgent("sid123");
        verify(agentStatusV2FeignClient).logout(any());
    }

    /**
     * Test offline agent exception.
     */
    @Test
    public void testOfflineAgent_exception() {
        doThrow(new RuntimeException("err")).when(agentStatusV2FeignClient).logout(any());
        service.offlineAgent("sid123");
        // 日志分支覆盖
    }
}
