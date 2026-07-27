package cn.caijiajia.collectioncore.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.collectioncore.common.req.AiCallQueryStatusRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallQueryStatusResp;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.robotdispatcher.common.req.QueryCallStatusReq;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/20 17:36
 */
@Slf4j
@Service
public class AiCallQueryStatusProcess extends BaseBizFlowProcess<AiCallSendContext> {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private AiCallFeignClient robotdispatcherAiCallFeignClient;


    @Override
    protected ProcessResult doProcess(ProcessContext<AiCallSendContext> processContext, AiCallSendContext aiCallSendContext) {
        ProcessResult processResult= ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        String bizserial=aiCallSendContext.getBizSerial();
        String channelCode=aiCallSendContext.getAiCallTemplate().getChannelCode();

        // 数禾自研供应商直接调用 queryCallStatus
        if (StringUtils.isNotBlank(channelCode) && channelCode.startsWith("shuhe")) {
            try {
                QueryCallStatusReq queryCallStatusReq = new QueryCallStatusReq();
                queryCallStatusReq.setBizSerial(bizserial);
                queryCallStatusReq.setTemplateCode(aiCallSendContext.getAiCallTemplate().getChannelTemplateCode());
                cn.caijiajia.robotdispatcher.common.resp.QueryCallStatusResp robotDispatcherResp =
                        robotdispatcherAiCallFeignClient.queryCallStatus(queryCallStatusReq);

                log.info("数禾自研供应商查询状态成功，bizSerial:{},resp:{}", bizserial, JSON.toJSONString(robotDispatcherResp));

                // 将响应转换为本地响应格式
                AiCallQueryStatusResp localResp = new AiCallQueryStatusResp();
                localResp.setBizSerial(robotDispatcherResp.getBizSerial());
                localResp.setStatus(robotDispatcherResp.getCallStatus());
                handleStatusResponse(localResp, aiCallSendContext);
            } catch (Exception exception) {
                log.warn("数禾自研供应商查询外呼状态接口异常，bizSerial:{}", bizserial, exception);
            }
        } else {
            // 原有网关逻辑
            AiCallQueryStatusRequest aiCallQueryStatusRequest= AiCallQueryStatusRequest.builder()
                    .bizSerial(bizserial)
                    .templateCode(aiCallSendContext.getAiCallTemplate().getChannelTemplateCode())
                    .channelAccount(aiCallSendContext.getAiCallTemplate().getChannelAccount())
                    .build();

            try {
                AiCallQueryStatusResp aiCallQueryStatusResp=collectionGatewayAdaptor.sendMsg(channelCode,
                        AiChannelApiEnum.AI_CALL_STATUS_QUERY, JSON.toJSONString(aiCallQueryStatusRequest), AiCallQueryStatusResp.class);
                //此处加判断原因是通过日志观察，存在供应商接口未按照正确数据结构返回，导致 status 字段为空，发生 Integer 拆箱发生空指针异常，进而导致该节点抛异常挂起引起经营计划挂起告警，虽然没影响，但是告警烦的要死
                if(Objects.isNull(aiCallQueryStatusResp) || Objects.isNull(aiCallQueryStatusResp.getStatus())){
                    log.warn("供应商状态查询接口异常，未按照接口字段返回");
                    return processResult;
                }
                handleStatusResponse(aiCallQueryStatusResp, aiCallSendContext);
            }catch (Exception exception){
                log.warn("AI 外呼，查询外呼状态接口异常，该次查询经营计划结束，bizSerial:{}", bizserial,exception);
            }
        }

        if(aiCallSendContext.getCallStatus().equals(CallStatus.DONE)){
            processContext.getFacts().put("getResult",1);
        }
        return processResult;

    }

    /**
     * 处理状态响应，设置上下文状态
     */
    private void handleStatusResponse(AiCallQueryStatusResp aiCallQueryStatusResp, AiCallSendContext aiCallSendContext) {
        if(aiCallQueryStatusResp.getStatus()==CallStatus.WAITING.getCode()){
            aiCallSendContext.setExecStatus(ExecStatus.PROCESSING);
            aiCallSendContext.setStatusDetail(StatusDetail.WAITING);
            aiCallSendContext.setCallStatus(CallStatus.WAITING);
        }
        if(aiCallQueryStatusResp.getStatus()==CallStatus.CALLING.getCode()){
            aiCallSendContext.setExecStatus(ExecStatus.PROCESSING);
            aiCallSendContext.setStatusDetail(StatusDetail.CALLING);
            aiCallSendContext.setCallStatus(CallStatus.CALLING);
        }
        if(aiCallQueryStatusResp.getStatus()==CallStatus.ERROR.getCode()){
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.ERROR);
            aiCallSendContext.setCallStatus(CallStatus.ERROR);
        }
        if(aiCallQueryStatusResp.getStatus()==CallStatus.DONE.getCode() ||
                aiCallQueryStatusResp.getStatus()==CallStatus.BLACKLIST.getCode() ||
                aiCallQueryStatusResp.getStatus()==CallStatus.FAIL.getCode()){
            aiCallSendContext.setExecStatus(ExecStatus.SUCCESS);
            aiCallSendContext.setStatusDetail(StatusDetail.valueOf(aiCallQueryStatusResp.getStatus()));
            aiCallSendContext.setCallStatus(CallStatus.valueOf(aiCallQueryStatusResp.getStatus()));
        }
        if(aiCallQueryStatusResp.getStatus()==CallStatus.CANCEL.getCode()){
            aiCallSendContext.setExecStatus(ExecStatus.SUCCESS);
            if(!aiCallSendContext.getStatusDetail().equals(StatusDetail.TIMEOUT)){
                aiCallSendContext.setStatusDetail(StatusDetail.CANCEL);
            }
            aiCallSendContext.setCallStatus(CallStatus.CANCEL);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}