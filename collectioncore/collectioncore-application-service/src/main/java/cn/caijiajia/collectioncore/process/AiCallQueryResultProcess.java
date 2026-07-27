package cn.caijiajia.collectioncore.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallQueryResultResp;
import cn.caijiajia.collectioncore.common.vo.AiCallRecordVo;
import cn.caijiajia.collectioncore.config.structmap.AiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.AnswerStatus;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.robotdispatcher.common.req.QueryCallResultReq;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 20:02
 */
@Slf4j
@Service
public class AiCallQueryResultProcess extends BaseBizFlowProcess<AiCallSendContext> {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private AiCallChatLogStructMapper aiCallChatLogStructMapper;

    @Autowired
    private AiCallFeignClient robotdispatcherAiCallFeignClient;

    @Autowired
    private cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper robotDispatcherMapper;


    @Override
    protected ProcessResult doProcess(ProcessContext<AiCallSendContext> processContext, AiCallSendContext aiCallSendContext) {
        ProcessResult processResult = ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        String channelCode = aiCallSendContext.getAiCallTemplate().getChannelCode();

        // 数禾自研供应商直接调用 queryCallResult
        if (StringUtils.isNotBlank(channelCode) && channelCode.startsWith("shuhe")) {
            try {
                QueryCallResultReq queryCallResultReq = new QueryCallResultReq();
                queryCallResultReq.setBizSerial(aiCallSendContext.getBizSerial());
                queryCallResultReq.setTemplateCode(aiCallSendContext.getAiCallTemplate().getChannelTemplateCode());

                cn.caijiajia.robotdispatcher.common.resp.QueryCallResultResp robotDispatcherResp =
                        robotdispatcherAiCallFeignClient.queryCallResult(queryCallResultReq);

                log.info("数禾自研供应商查询结果成功，bizSerial:{},resp:{}", aiCallSendContext.getBizSerial(), JSON.toJSONString(robotDispatcherResp));

                // 将响应转换为本地响应格式
                AiCallQueryResultResp localResp = new AiCallQueryResultResp();
                localResp.setCode(robotDispatcherResp.getCode());
                localResp.setMessage(robotDispatcherResp.getMessage());
                if (robotDispatcherResp.getAiCallRecord() != null) {
                    AiCallRecordVo localVo = robotDispatcherMapper.toAiCallRecordVo(robotDispatcherResp.getAiCallRecord());
                    localResp.setAiCallRecord(localVo);
                }

                handleQueryResult(localResp, aiCallSendContext);
            } catch (Exception exception) {
                log.warn("数禾自研供应商查询外呼结果接口异常，bizSerial:{}", aiCallSendContext.getBizSerial(), exception);
                processResult.setProcessExecStatus(BizFlowStatus.PAUSED);
            }
        } else {
            // 原有网关逻辑
            AiCallQueryResultRequest aiCallQueryResultRequest = AiCallQueryResultRequest.builder()
                    .bizSerial(aiCallSendContext.getBizSerial())
                    .templateCode(aiCallSendContext.getAiCallTemplate().getChannelTemplateCode())
                    .channelAccount(aiCallSendContext.getAiCallTemplate().getChannelAccount())
                    .build();

            try {
                AiCallQueryResultResp aiCallQueryStatusResp = collectionGatewayAdaptor.sendMsg(channelCode,
                        AiChannelApiEnum.AI_CALL_RECORD_QUERY, JSON.toJSONString(aiCallQueryResultRequest), AiCallQueryResultResp.class);
                handleQueryResult(aiCallQueryStatusResp, aiCallSendContext);
            } catch (Exception e) {
                log.error("AI 外呼同步外呼结果异常 bizserial:{}", aiCallSendContext.getBizSerial(), e);
                processResult.setProcessExecStatus(BizFlowStatus.PAUSED);
            }
        }
        return processResult;
    }

    /**
     * 处理查询结果，设置上下文和外呼记录
     */
    private void handleQueryResult(AiCallQueryResultResp aiCallQueryStatusResp, AiCallSendContext aiCallSendContext) {
        if (aiCallQueryStatusResp == null || aiCallQueryStatusResp.getCode() != 200) {
            log.error("AI 外呼同步外呼结果异常 bizserial:{}", aiCallSendContext.getBizSerial());
            return;
        }
        if (aiCallQueryStatusResp.getCode() == 200 && Objects.nonNull(aiCallQueryStatusResp.getAiCallRecord())) {
            //外呼记录
            AiCallRecordVo aiCallRecordVo = aiCallQueryStatusResp.getAiCallRecord();
            AiCallRecord aiCallRecord = aiCallSendContext.getAiCallRecord();
            aiCallRecord.setAnswerTime(DateUtil.convertStrToDate(aiCallRecordVo.getAnswerTime()));
            aiCallRecord.setAnswerStatus(aiCallRecordVo.getAnswerStatus());
            aiCallRecord.setCallStatus(CallStatus.valueOf(aiCallRecordVo.getStatus()).name());
            aiCallRecord.setCallTime(DateUtil.convertStrToDate(aiCallRecordVo.getCallTime()));
            aiCallRecord.setCommunicationResult(aiCallRecordVo.getCommunicationResult());
            aiCallRecord.setCustomTag(aiCallRecordVo.getCustomTag());
            aiCallRecord.setDuration(aiCallRecordVo.getDuration());
            aiCallRecord.setHangupTime(DateUtil.convertStrToDate(aiCallRecordVo.getHangupTime()));
            aiCallRecord.setHangupPoint(aiCallRecordVo.getHangupPoint());
            aiCallRecord.setRecordUrl(StringUtils.isNotEmpty(aiCallRecordVo.getRecordUrl()) ? aiCallRecordVo.getRecordUrl() : null);
            aiCallRecord.setExecStatus(aiCallSendContext.getExecStatus().toString());
            aiCallRecord.setStatusDetail(aiCallSendContext.getStatusDetail().toString());
            String callSerial = StringUtils.isNotBlank(aiCallRecordVo.getCallSerial()) ? aiCallRecordVo.getCallSerial() : aiCallRecord.getBizSerial();
            aiCallRecord.setCallSerial(callSerial);
            aiCallRecord.setTransferType(aiCallRecordVo.getTransferType());
            aiCallRecord.setRealityCallingNumber(StringUtils.isNotEmpty(aiCallRecordVo.getCallingNumber()) ? aiCallRecordVo.getCallingNumber() : null);
            aiCallRecord.setRealityPhoneCircuitPrefix(StringUtils.isNotEmpty(aiCallRecordVo.getPhoneCircuitPrefix()) ? aiCallRecordVo.getPhoneCircuitPrefix() : null);
            aiCallSendContext.setAnswerStatus(AnswerStatus.valueOf(AnswerStatus.valueOf(aiCallRecordVo.getAnswerStatus()).name()));
            //聊天记录
            if (CollectionUtils.isNotEmpty(aiCallRecordVo.getChatLogs())) {
                List<AiCallChatLog> aiCallChatLogList = aiCallRecordVo.getChatLogs().stream().map(chatLogVo -> {
                    AiCallChatLog aiCallChatLog = aiCallChatLogStructMapper.mapAiCallChatLog(chatLogVo);
                    if (StringUtils.isBlank(aiCallChatLog.getCallSerial())) {
                        aiCallChatLog.setCallSerial(callSerial);
                    }
                    if (StringUtils.isNotEmpty(aiCallChatLog.getIntention()) && aiCallChatLog.getIntention().length() > 200) {
                        aiCallChatLog.setIntention(aiCallChatLog.getIntention().substring(0, 200));
                    }
                    return aiCallChatLog;
                }).collect(Collectors.toList());
                aiCallSendContext.setCallChatLogList(aiCallChatLogList);
            }
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}