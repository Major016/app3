package cn.caijiajia.collectioncore.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.collectioncore.common.req.AiCallAssistRequest;
import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallAssistResp;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.service.feign.CallAssistFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.ConnectRateExtendInfoHelper;
import cn.caijiajia.collectioncore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/18 17:51
 */

@Slf4j
@Service
public class AiCallSendProcess extends BaseBizFlowProcess<AiCallSendContext> {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private Configs config;

    @Autowired
    private CallAssistFeignClient callAssistFeignClient;

    @Autowired
    private ConnectRateExtendInfoHelper connectRateExtendInfoHelper;

    @Override
    protected ProcessResult doProcess(ProcessContext<AiCallSendContext> processContext, AiCallSendContext aiCallSendContext) {

        ProcessResult processResult = ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS)
                .build();
        String channelTemplateCode = aiCallSendContext.getAiCallTemplate().getChannelTemplateCode();
        String properties = aiCallSendContext.getAiCallRecord().getParam();
        String channelCode = aiCallSendContext.getAiCallTemplate().getChannelCode();
        String uid = aiCallSendContext.getUid();
        String mobile = aiCallSendContext.getAiCallRecord().getMobile();
        String caseNumber = aiCallSendContext.getAiCallRecord().getCaseNumber();
        Long contId = aiCallSendContext.getAiCallRecord().getContId();


        AiCallSendGetwayRequest aiCallSendGetwayRequest = AiCallSendGetwayRequest.builder()
                .templateCode(channelTemplateCode)
                .bizSerial(aiCallSendContext.getBizSerial())
                .mobile(mobile)
                .uid(uid)
                .name(aiCallSendContext.getName())
                .channelAccount(aiCallSendContext.getAiCallTemplate().getChannelAccount())
                .caseNumber(caseNumber)
                .contId(contId)
                .outbondTarget(config.getOutboundObject().get(aiCallSendContext.getAiCallTemplate().getOutbondTarget()))
                .properties(JSON.parseObject(properties))
                .build();

        if (!allowCall(aiCallSendContext, aiCallSendGetwayRequest)) {
            return processResult;
        }
        try {
            AiCallSendGetWayResp aiCallSendGetWayResp = collectionGatewayAdaptor.sendMsg(channelCode,
                    AiChannelApiEnum.AI_CALL_SEND, JSON.toJSONString(aiCallSendGetwayRequest), AiCallSendGetWayResp.class);
            if (aiCallSendGetWayResp.getCode() != 200) {
                aiCallSendContext.setExecStatus(ExecStatus.FAIL);
                aiCallSendContext.setCallStatus(CallStatus.ERROR);
                aiCallSendContext.setStatusDetail(StatusDetail.ERROR_CORE);
            } else {
                aiCallSendContext.setExecStatus(ExecStatus.PROCESSING);
                aiCallSendContext.setCallStatus(CallStatus.WAITING);
                aiCallSendContext.setStatusDetail(StatusDetail.SUCCESS);
            }
        } catch (Exception e) {
            log.error("AI外呼任务推送，调用网关异常，bizSerial,{}", aiCallSendContext.getBizSerial(), e);
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.ERROR_CORE);
        }
        return processResult;

    }

    /**
     * 执行贷后AI外呼户呼叫辅助，决策是否外呼；默认都是可以外呼，只有配置要走辅助的供应商并且策略执行失败或不允许外呼才不外呼
     * @param aiCallSendContext 外呼上下文
     * @param aiCallSendGetwayRequest 供应商请求
     * @return 是否允许外呼
     */
    private boolean allowCall(AiCallSendContext aiCallSendContext, AiCallSendGetwayRequest aiCallSendGetwayRequest) {
        boolean allowCall=true;
        Map<String, Boolean> callAssistSwitch = config.getCallAssistSwitch();
        if (null != callAssistSwitch && callAssistSwitch.get(aiCallSendContext.getAiCallTemplate().getChannelCode())) {
            AiCallAssistRequest aiCallAssistRequest = this.buildCallAssistVo(aiCallSendContext.getBizSerial(), aiCallSendContext.getUid(), aiCallSendContext.getAiCallRecord().getMobile(), aiCallSendContext.getAiCallTemplate().getChannelCode());
            AiCallAssistResp aiCallAssistResp = null;
            try {
                log.info("aiCallAssist req:{}", JSON.toJSONString(aiCallAssistRequest));
                aiCallAssistResp = callAssistFeignClient.aiCallAssist(aiCallAssistRequest);
                log.info("aiCallAssist response:{}", JSON.toJSONString(aiCallAssistResp));
            } catch (Exception e) {
                log.warn("调用callAssist呼叫辅助接口异常;bizSerial,{}", aiCallSendContext.getBizSerial(), e);
            }
            //策略显示允许外呼才进行任务推送
            if (Objects.nonNull(aiCallAssistResp) && Objects.nonNull(aiCallAssistResp.getIsAllowCall()) && aiCallAssistResp.getIsAllowCall()) {
                String phoneCircuitPrefix = aiCallAssistResp.getPhoneCircuitPrefix();
                String callingNumber = aiCallAssistResp.getCallingNumber();
                if (StringUtils.isNotBlank(phoneCircuitPrefix)) {
                    aiCallSendGetwayRequest.setPhoneCircuitPrefix(phoneCircuitPrefix);
                    aiCallSendContext.getAiCallRecord().setPhoneCircuitPrefix(phoneCircuitPrefix);
                }
                if (StringUtils.isNotBlank(callingNumber)) {
                    aiCallSendGetwayRequest.setCallingNumber(callingNumber);
                    aiCallSendContext.getAiCallRecord().setCallingNumber(callingNumber);
                }
            } else {
                log.warn("呼叫辅助拦截或调用异常:{}", JSON.toJSONString(aiCallAssistResp));
                allowCall=false;
                aiCallSendContext.setExecStatus(ExecStatus.FAIL);
                aiCallSendContext.setStatusDetail(StatusDetail.NOT_ALLOW_CALL);
            }
        }
        return allowCall;
    }


    public AiCallAssistRequest buildCallAssistVo(String bizSerial, String uid, String phone, String channelCode) {
        String outBoundScenes = config.getChannelApiMapping().get(channelCode).get("outBoundScenes");
        AiCallAssistRequest callAssistVo = new AiCallAssistRequest();
        callAssistVo.setBizCode("postLoan");
        callAssistVo.setBizSerial(bizSerial);
        callAssistVo.setOutBoundScenes(outBoundScenes);
        callAssistVo.setOutBoundTime(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
        callAssistVo.setUid(uid);
        callAssistVo.setOperator(outBoundScenes);
        callAssistVo.setPhone(phone);
        Map<String, Object> extendInfo = new HashMap();
        extendInfo.put("bizScenes", outBoundScenes);
        // REQ-34649：透传贷后线路接通率（dh_line_callanswer_rate_off / _1h）
        connectRateExtendInfoHelper.putDhRates(extendInfo);
        callAssistVo.setExtendInfo(extendInfo);
        return callAssistVo;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
