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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文件名：PlcHccAgentStatusService
 * 创建日期：2025/7/7
 * 作者：wangtianqi
 */
@Slf4j
@Service
public class PlcHccAgentStatusService {
    @Autowired
    private SessionFeignClient sessionFeignClient;

    @Autowired
    private AgentStatusV2FeignClient agentStatusV2FeignClient;

    @Autowired
    private AgentAndDnDataFeignClient agentAndDnDataFeignClient;


    /**
     * Create call session string.
     *
     * @param userModel the user model
     * @return the string
     */
    public String createCallSession(UserModel userModel) {
        SessionCreateReq sessionCreateReq =  SessionCreateReq.builder()
                .agentDn(userModel.getAgentExt())
                .sessionType(Constant.SESSION_TYPE)
                .sessionName(Constant.SESSION_NAME)
                .tenant(Constant.CALL_TENANT)
                .build();
        ResultDto<SessionCreateResp> resultDto = sessionFeignClient.createSession(sessionCreateReq);
        if(resultDto==null){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心处理异常");
        }
        if(!Constant.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, resultDto.getMessage());
        }
        String sessionId = resultDto.getData().getSessionId();
        if(StringUtils.isEmpty(sessionId)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心创建session失败");
        }
        return resultDto.getData().getSessionId();
    }


    /**
     * Close call session.
     *
     * @param sessionId the session id
     */
    public void closeCallSession(String sessionId) {
        try {
            ResultDto<Void> resultDto = sessionFeignClient.endSession(sessionId);
            if(resultDto==null){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心处理异常");
            }
            if(!Constant.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, resultDto.getMessage());
            }
        }catch (Exception e){
            log.warn("关闭session失败",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心请求异常");
        }
    }




    /**
     * Heartbeat session string.
     *
     * @param sessionId the session id
     * @param userModel the user model
     * @return the string
     */
    public String heartbeatSession(String sessionId, UserModel userModel) {
        // 查询用户话务账号
        HeartbeatReq heartbeatReq = new HeartbeatReq();
        try {
            heartbeatReq.setSessionId(sessionId);
            heartbeatReq.setMessage(Constant.PING);
            heartbeatReq.setAgentDn(userModel.getAgentExt());
            heartbeatReq.setTenant(Constant.CALL_TENANT);
            ResultDto<HeartbeatResp> resultDto = sessionFeignClient.heartbeat(heartbeatReq);
            if(resultDto==null){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心处理异常");
            }
            if(!Constant.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, resultDto.getMessage());
            }
            return resultDto.getData().getStatus();
        }catch (Exception e){
            log.warn("session心跳失败",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心请求异常");
        }
    }


    /**
     * 坐席状态操作
     *
     * @param userModel                用户信息
     * @param hccAgentStatusOperateReq 坐席状态操作参数
     */
    public void operateAgentStatus(UserModel userModel, HccAgentStatusOperateReq hccAgentStatusOperateReq) {
        ResultDto<String> resultDto = null;
        switch (hccAgentStatusOperateReq.getOperateStatus()) {
            case ONLINE:
                AgentLoginReq agentLoginReq = new AgentLoginReq();
                agentLoginReq.setSessionId(hccAgentStatusOperateReq.getSessionId());
                agentLoginReq.setAgentDn(userModel.getAgentExt());
                agentLoginReq.setTenant(Constant.CALL_TENANT);
                resultDto = agentStatusV2FeignClient.login(agentLoginReq);
                break;
            case READY:
                AgentReadyReq agentReadyReq = new AgentReadyReq();
                agentReadyReq.setSessionId(hccAgentStatusOperateReq.getSessionId());
                agentReadyReq.setTenant(Constant.CALL_TENANT);
                resultDto = agentStatusV2FeignClient.ready(agentReadyReq);
                break;
            case ACW: case NOTREADY:
                AgentNotReadyReq agentNotReadyReq = new AgentNotReadyReq();
                agentNotReadyReq.setSessionId(hccAgentStatusOperateReq.getSessionId());
                agentNotReadyReq.setTenant(Constant.CALL_TENANT);
                if(CallWorkStatusEnum.ACW.equals(hccAgentStatusOperateReq.getOperateStatus())){
                    agentNotReadyReq.setReason(3);
                }else {
                    agentNotReadyReq.setReason(8);
                }
                resultDto = agentStatusV2FeignClient.notReady(agentNotReadyReq);
                break;
            case OFFLINE:
                AgentLogoutReq agentLogoutReq = new AgentLogoutReq();
                agentLogoutReq.setSessionId(hccAgentStatusOperateReq.getSessionId());
                agentLogoutReq.setTenant(Constant.CALL_TENANT);
                resultDto = agentStatusV2FeignClient.logout(agentLogoutReq);
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "参数异常");
        }
        if(resultDto==null){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心处理异常");
        }
        if(!Constant.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, resultDto.getMessage());
        }
    }


    /**
     * 查询终端状态
     *
     * @param sessionId 会话id
     * @param userModel 用户信息
     * @return String string
     */
    public String getAgentStatus(String sessionId, UserModel userModel){
        AgentStatusReq agentStatusReq = new AgentStatusReq();
        agentStatusReq.setAgentDn(userModel.getAgentExt());
        agentStatusReq.setSessionId(sessionId);
        agentStatusReq.setTenant(Constant.CALL_TENANT);

        try{
            ResultDto<AgentStatusResp> resultDto=agentAndDnDataFeignClient.agentStatus(agentStatusReq);
            if(resultDto==null){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "呼叫中心处理异常");
            }
            if(!Constant.CALL_CENTER_RESULT_CODE.equals(resultDto.getCode())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, resultDto.getMessage());
            }
            AgentStatusResp resp = resultDto.getData();
            if(resp==null){
                return StringUtils.EMPTY;
            }
            if(StringUtils.isNotBlank(resp.getAgentStatus())){
                return resp.getAgentStatus();
            }
            if(StringUtils.isNotBlank(resp.getAgentChatStatus())){
                return resp.getAgentChatStatus();
            }
            return StringUtils.EMPTY;
        }catch (Exception e){
            log.warn("获取坐席状态失败",e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取坐席状态失败");
        }

    }


    /**
     * 下线终端
     *
     * @param sessionId 会话id
     * @return void
     */
    public void offlineAgent(String sessionId){
        try {
            AgentLogoutReq agentLogoutReq = new AgentLogoutReq();
            agentLogoutReq.setSessionId(sessionId);
            agentLogoutReq.setTenant(Constant.CALL_TENANT);
            agentStatusV2FeignClient.logout(agentLogoutReq);
        } catch (Exception e) {
            log.warn("下线终端失败",e);
        }
    }


}