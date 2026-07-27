package cn.fintecher.fplms.service.service;



import cn.caijiajia.callcenterwebsocket.common.dto.ResultDto;
import cn.caijiajia.callcenterwebsocket.common.req.CallHoldReq;
import cn.caijiajia.callcenterwebsocket.common.req.HangupReq;
import cn.caijiajia.callcenterwebsocket.common.req.OutboundReq;
import cn.caijiajia.callcenterwebsocket.common.resp.OutboundResp;
import cn.caijiajia.callcenterwebsocket.feignclient.OutboundCallFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.SwitchTypeEnums;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.model.request.HangupCallReq;
import cn.fintecher.fplms.service.model.request.HoldCallReq;
import cn.fintecher.fplms.service.model.request.SingleCallReq;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * test
 *
 * @ClassName HeccCallModelServiceTest
 * @Author liuyafei
 * @Date 2025 /8/29 17:59
 * @Version 1.0
 */
@RunWith(MockitoJUnitRunner.class)
public class HeccCallModelServiceTest {

    @InjectMocks
    private HeccCallModelService service;

    @Mock
    private OutboundCallFeignClient outboundCallFeignClient;
    @Mock
    private CaseInfoService caseInfoService;

    private UserModel userModel;

    /**
     * Sets up.
     */
    @Before
    public void setUp() {
        userModel = new UserModel();
        userModel.setRealName("张三");
        userModel.setUserId(123l);
        userModel.setUid("uid456");
        userModel.setAgentExt("1001");
    }

    /**
     * Test single call normal.
     */
    @Test
    public void testSingleCall_normal() {
        SingleCallReq req = new SingleCallReq();
        req.setUserData(new JSONObject());
        req.setBusinessCode("bcode");
        req.setCaseNumber("case1");
        req.setBizCallId("bizid");
        req.setContId(123L);
        req.setSessionId("sid");
        req.setVirtualCode("vcode");
        req.setCallingNumber("caller");
        req.setCircuitPrefix("prefix");

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid789");
        when(caseInfoService.findCaseInfo("case1")).thenReturn(caseInfo);

        ResultDto<OutboundResp> resultDto = new ResultDto<>();
        resultDto.setCode(Constants.CALL_CENTER_RESULT_CODE);
        OutboundResp outboundResp = new OutboundResp();
        outboundResp.setCallId("callid1");
        resultDto.setData(outboundResp);
        when(outboundCallFeignClient.dail(any(OutboundReq.class))).thenReturn(resultDto);

        String callId = service.singleCall(req, userModel);
        assertEquals("callid1", callId);
    }

    /**
     * Test single call result dto null.
     */
    @Test(expected = CjjClientException.class)
    public void testSingleCall_resultDtoNull() {
        SingleCallReq req = new SingleCallReq();
        req.setUserData(new JSONObject());
        req.setBusinessCode("bcode");
        req.setCaseNumber("case1");
        req.setBizCallId("bizid");
        req.setContId(123L);
        req.setSessionId("sid");
        req.setVirtualCode("vcode");
        req.setCallingNumber("caller");
        req.setCircuitPrefix("prefix");

        when(caseInfoService.findCaseInfo("case1")).thenReturn(null);
        when(outboundCallFeignClient.dail(any(OutboundReq.class))).thenReturn(null);

        service.singleCall(req, userModel);
    }

    /**
     * Test single call result dto code error.
     */
    @Test(expected = CjjClientException.class)
    public void testSingleCall_resultDtoCodeError() {
        SingleCallReq req = new SingleCallReq();
        req.setUserData(new JSONObject());
        req.setBusinessCode("bcode");
        req.setCaseNumber("case1");
        req.setBizCallId("bizid");
        req.setContId(123L);
        req.setSessionId("sid");
        req.setVirtualCode("vcode");
        req.setCallingNumber("caller");
        req.setCircuitPrefix("prefix");

        ResultDto<OutboundResp> resultDto = new ResultDto<>();
        resultDto.setCode("fail");
        when(caseInfoService.findCaseInfo("case1")).thenReturn(null);
        when(outboundCallFeignClient.dail(any(OutboundReq.class))).thenReturn(resultDto);

        service.singleCall(req, userModel);
    }

    /**
     * Test single call exception.
     */
    @Test(expected = CjjClientException.class)
    public void testSingleCall_exception() {
        SingleCallReq req = new SingleCallReq();
        req.setUserData(new JSONObject());
        req.setBusinessCode("bcode");
        req.setCaseNumber("case1");
        req.setBizCallId("bizid");
        req.setContId(123L);
        req.setSessionId("sid");
        req.setVirtualCode("vcode");
        req.setCallingNumber("caller");
        req.setCircuitPrefix("prefix");

        when(caseInfoService.findCaseInfo("case1")).thenReturn(null);
        when(outboundCallFeignClient.dail(any(OutboundReq.class))).thenThrow(new RuntimeException("fail"));

        service.singleCall(req, userModel);
    }

    /**
     * Test hangup call normal.
     */
    @Test
    public void testHangupCall_normal() {
        HangupCallReq req = new HangupCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode(Constants.CALL_CENTER_RESULT_CODE);
        when(outboundCallFeignClient.hangup(any(HangupReq.class))).thenReturn(resultDto);

        service.hangupCall(req);
    }

    /**
     * Test hangup call result dto null.
     */
    @Test(expected = CjjClientException.class)
    public void testHangupCall_resultDtoNull() {
        HangupCallReq req = new HangupCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        when(outboundCallFeignClient.hangup(any(HangupReq.class))).thenReturn(null);

        service.hangupCall(req);
    }

    /**
     * Test hangup call result dto code error.
     */
    @Test(expected = CjjClientException.class)
    public void testHangupCall_resultDtoCodeError() {
        HangupCallReq req = new HangupCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode("fail");
        when(outboundCallFeignClient.hangup(any(HangupReq.class))).thenReturn(resultDto);

        service.hangupCall(req);
    }

    /**
     * Test hangup call exception.
     */
    @Test(expected = CjjClientException.class)
    public void testHangupCall_exception() {
        HangupCallReq req = new HangupCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        when(outboundCallFeignClient.hangup(any(HangupReq.class))).thenThrow(new RuntimeException("fail"));

        service.hangupCall(req);
    }

    /**
     * Test hold call open normal.
     */
    @Test
    public void testHoldCall_open_normal() {
        HoldCallReq req = new HoldCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        req.setType(SwitchTypeEnums.OPEN.name());
        ResultDto<Void> resultDto = new ResultDto<>();
        resultDto.setCode(Constants.CALL_CENTER_RESULT_CODE);
        when(outboundCallFeignClient.hold(any(CallHoldReq.class))).thenReturn(resultDto);

        service.holdCall(req, userModel);
    }

    /**
     * Test hold call close normal.
     */
    @Test
    public void testHoldCall_close_normal() {
        HoldCallReq req = new HoldCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        req.setType(SwitchTypeEnums.CLOSE.name());
        ResultDto<Void> resultDto = new ResultDto<>();
        resultDto.setCode(Constants.CALL_CENTER_RESULT_CODE);
        when(outboundCallFeignClient.unHold(any(CallHoldReq.class))).thenReturn(resultDto);

        service.holdCall(req, userModel);
    }

    /**
     * Test hold call result dto null.
     */
    @Test(expected = CjjClientException.class)
    public void testHoldCall_resultDtoNull() {
        HoldCallReq req = new HoldCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        req.setType(SwitchTypeEnums.OPEN.name());
        when(outboundCallFeignClient.hold(any(CallHoldReq.class))).thenReturn(null);

        service.holdCall(req, userModel);
    }

    /**
     * Test hold call result dto code error.
     */
    @Test(expected = CjjClientException.class)
    public void testHoldCall_resultDtoCodeError() {
        HoldCallReq req = new HoldCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        req.setType(SwitchTypeEnums.OPEN.name());
        ResultDto<Void> resultDto = new ResultDto<>();
        resultDto.setCode("fail");
        when(outboundCallFeignClient.hold(any(CallHoldReq.class))).thenReturn(resultDto);

        service.holdCall(req, userModel);
    }

    /**
     * Test hold call exception.
     */
    @Test(expected = CjjClientException.class)
    public void testHoldCall_exception() {
        HoldCallReq req = new HoldCallReq();
        req.setConnId("conn1");
        req.setSessionId("sid");
        req.setType(SwitchTypeEnums.OPEN.name());
        when(outboundCallFeignClient.hold(any(CallHoldReq.class))).thenThrow(new RuntimeException("fail"));

        service.holdCall(req, userModel);
    }

}
