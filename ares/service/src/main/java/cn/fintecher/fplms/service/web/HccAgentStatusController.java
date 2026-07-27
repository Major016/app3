package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.HccAgentStatusOperateReq;
import cn.fintecher.fplms.service.model.response.CommonResult;
import cn.fintecher.fplms.service.model.response.HccAgentCreateCallSessionResp;
import cn.fintecher.fplms.service.service.PlcHccAgentStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 呼叫中心终端状态接口
 *
 * @ClassName HccAgentStatusController
 * @Author liuyafei
 * @Date 2025 /6/30 15:19
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/HccAgentStatusController")
@Api(value = "呼叫中心终端状态接口")
public class HccAgentStatusController {

    @Autowired
    private PlcHccAgentStatusService plcHccAgentStatusService;


    /**
     * Create call session string.
     * 此接口废弃，需调整为标准的接口返回
     *
     * @param userModel the user model
     * @return the string
     * @see HccAgentStatusController#createCallSessionV2(UserModel)
     */
    @Deprecated
    @ApiOperation(value = "创建session", notes = "创建session")
    @PostMapping(value = "/createCallSession")
    public String createCallSession(@ApiIgnore @CurrentOperator UserModel userModel) {
        return plcHccAgentStatusService.createCallSession(userModel);
    }

    /**
     * Create call session string.
     *
     * @param userModel the user model
     * @return the string
     */
    @ApiOperation(value = "创建sessionV2", notes = "创建sessionV2")
    @PostMapping(value = "/createCallSessionV2")
    public CommonResult createCallSessionV2(@ApiIgnore @CurrentOperator UserModel userModel) {
        String sessionId = plcHccAgentStatusService.createCallSession(userModel);
        HccAgentCreateCallSessionResp resp = new HccAgentCreateCallSessionResp();
        resp.setSessionId(sessionId);
        return new CommonResult(true, 200, resp);
    }


    /**
     * Close call session for login status
     *
     * @param sessionId the session id
     */
    @ApiOperation(value = "关闭session", notes = "关闭session")
    @GetMapping(value = "/loginCloseCallSession")
    public void loginCloseCallSession(@ApiParam(name = "sessionId", value = "sessionId") @RequestParam("sessionId") String sessionId){
        plcHccAgentStatusService.closeCallSession(sessionId);
    }



    /**
     * Heartbeat session.
     *
     * @param sessionId the session id
     * @param userModel the user model
     */
    @ApiOperation(value = "心跳session", notes = "心跳session")
    @PostMapping(value = "/heartbeatSession/{sessionId}")
    public void heartbeatSession(@ApiParam(name = "sessionId", value = "sessionId") @PathVariable String sessionId, @ApiIgnore @CurrentOperator UserModel userModel){
        plcHccAgentStatusService.heartbeatSession(sessionId,userModel);

    }

    /**
     * Heartbeat session.
     *
     * @param sessionId the session id
     * @param userModel the user model
     */
    @ApiOperation(value = "心跳session", notes = "心跳session")
    @GetMapping(value = "/heartbeatSessionV2")
    public void heartbeatSessionV2( @RequestParam("sessionId") String sessionId, @ApiIgnore @CurrentOperator UserModel userModel){
        plcHccAgentStatusService.heartbeatSession(sessionId,userModel);

    }


    /**
     * Operate agent status.
     *
     * @param agentStatusOperateReq the agent status operate req
     * @param userModel             the user model
     */
    @ApiOperation(value = "签入就绪未就绪签出操作接口", notes = "签入就绪未就绪签出操作接口")
    @PostMapping(value = "/operateAgentStatus")
    public void operateAgentStatus(@Validated @RequestBody HccAgentStatusOperateReq agentStatusOperateReq, @ApiIgnore @CurrentOperator UserModel userModel){
        plcHccAgentStatusService.operateAgentStatus(userModel, agentStatusOperateReq);
    }


    /**
     * Gets agent status.
     *
     * @param sessionId the session id
     * @param userModel the user model
     * @return the agent status
     */
    @ApiOperation(value = "查询终端状态", notes = "查询终端状态")
    @GetMapping(value = "/getAgentStatus/{sessionId}")
    public String getAgentStatus(@ApiParam(name = "sessionId", value = "sessionId") @PathVariable String sessionId, @ApiIgnore @CurrentOperator UserModel userModel){
        return plcHccAgentStatusService.getAgentStatus(sessionId, userModel);
    }


    /**
     * offline agent status.
     *
     * @param sessionId the session id
     * @return the agent status
     */
    @ApiOperation(value = "下线终端", notes = "下线终端")
    @GetMapping(value = "/offlineAgent")
    public void offlineAgent(@ApiParam(name = "sessionId", value = "sessionId") @RequestParam("sessionId") String sessionId){
        plcHccAgentStatusService.offlineAgent(sessionId);
    }



}
