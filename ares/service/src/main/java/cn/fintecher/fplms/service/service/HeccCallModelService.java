package cn.fintecher.fplms.service.service;

import cn.caijiajia.callcenterwebsocket.common.dto.ResultDto;
import cn.caijiajia.callcenterwebsocket.common.req.CallHoldReq;
import cn.caijiajia.callcenterwebsocket.common.req.HangupReq;
import cn.caijiajia.callcenterwebsocket.common.req.OutboundReq;
import cn.caijiajia.callcenterwebsocket.common.resp.OutboundResp;
import cn.caijiajia.callcenterwebsocket.feignclient.OutboundCallFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.SwitchTypeEnums;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.model.request.HangupCallReq;
import cn.fintecher.fplms.service.model.request.HoldCallReq;
import cn.fintecher.fplms.service.model.request.SingleCallReq;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * hecc呼叫模块服务
 *
 * @ClassName HccCallModelService
 * @Author liuyafei
 * @Date 2025 /7/10 17:03
 * @Version 1.0
 */
@Slf4j
@Service
public class HeccCallModelService {

    @Autowired
    private OutboundCallFeignClient outboundCallFeignClient;
    @Autowired
    private CaseInfoService caseInfoService;

    /**
     * Single call string.
     *
     * @param singleCallReq the single call req
     * @param userModel     the user model
     * @return the string
     */
    public String singleCall(SingleCallReq singleCallReq, UserModel userModel) {
        OutboundReq outboundReq = new OutboundReq();
        JSONObject userData = singleCallReq.getUserData();
        if(userData==null||userData.isEmpty()){
            userData = new JSONObject();
        }
        //lastAgnet需要
        userData.put("businessCode",singleCallReq.getBusinessCode());

        //录音库需要
        CaseInfo caseInfo =null;
        if(StringUtils.isNotBlank(singleCallReq.getCaseNumber())){
            caseInfo = caseInfoService.findCaseInfo(singleCallReq.getCaseNumber());
        }
        if(caseInfo!=null){
            userData.put("uid",caseInfo.getUid());
        }
        userData.put("agentRealName",userModel.getRealName());
        userData.put("agentId",userModel.getUserId());
        if(StringUtils.isNotBlank(userModel.getUid())){
            userData.put("agentId",userModel.getUid());
        }

        userData.put("bizCallId",singleCallReq.getBizCallId());
        userData.put("contId",singleCallReq.getContId());
        userData.put("caseNumber",singleCallReq.getCaseNumber());

        outboundReq.setSessionId(singleCallReq.getSessionId());
        outboundReq.setDestNumber(singleCallReq.getVirtualCode());
        outboundReq.setCallerId(singleCallReq.getCallingNumber());
        outboundReq.setDialPrefix(singleCallReq.getCircuitPrefix());
        outboundReq.setTenant(Constants.CALL_CENTER_TENANT);
        outboundReq.setIsEncode(1);
        outboundReq.setDestType(1);
        outboundReq.setAgentDn(userModel.getAgentExt());
        outboundReq.setBusinessCallId(singleCallReq.getBizCallId());
        outboundReq.setUserData(userData);
        try{
            ResultDto<OutboundResp> resultDto = outboundCallFeignClient.dail(outboundReq);
            if (resultDto == null || !Constants.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
                log.error("呼叫中心外呼失败:{}",resultDto);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心外呼失败");
            }
            return resultDto.getData().getCallId();
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("呼叫中心外呼失败", e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心外呼失败");
        }

    }


    /**
     * Hangup call.
     *
     * @param hangupCallReq the hangup call req
     */
    public void hangupCall(HangupCallReq hangupCallReq){
        HangupReq req = new HangupReq();
        req.setCallId(hangupCallReq.getConnId());
        req.setSessionId(hangupCallReq.getSessionId());
        try{
            ResultDto<String> resultDto = outboundCallFeignClient.hangup(req);
            if(resultDto==null||!Constants.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "挂断失败");
            }
        }catch (Exception e){
            log.error("挂断失败",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "挂断失败");
        }
    }

    /**
     * Hold call.
     *
     * @param holdCallReq the hold call req
     * @param userModel   the user model
     */
    public void holdCall(HoldCallReq holdCallReq,UserModel userModel){
        CallHoldReq callHoldReq = new CallHoldReq();
        callHoldReq.setCallId(holdCallReq.getConnId());
        callHoldReq.setSessionId(holdCallReq.getSessionId());
        callHoldReq.setTenant(Constants.CALL_CENTER_TENANT);
        callHoldReq.setAgentDn(userModel.getAgentExt());
        try{
            ResultDto<Void> resultDto=null;
            if(SwitchTypeEnums.OPEN.name().equals(holdCallReq.getType())){
                resultDto=outboundCallFeignClient.hold(callHoldReq);
            }else if(SwitchTypeEnums.CLOSE.name().equals(holdCallReq.getType())){
                resultDto=outboundCallFeignClient.unHold(callHoldReq);
            }
            if(resultDto==null||!Constants.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "保持失败");
            }
        }catch (Exception e){
            log.error("保持失败",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "保持失败");
        }
    }

}
