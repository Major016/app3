package cn.caijiajia.collectioncore.service.callback;

import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.AiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.domain.bo.AiCallBackBo;
import cn.caijiajia.collectioncore.domain.bo.AiCallResultBo;
import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.domain.enums.AnswerStatus;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.producer.AiCallProducer;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallChatLogRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.aicall.dx.DxAiCallService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan
 * @date 2021/7/30 4:41 下午
 */
@Service
@Slf4j
public class AiCallCallBackService implements CallBackService {

    @Autowired
    private AiCallRecordBORepository aiCallRecordBORepository;

    @Autowired
    private AiCallChatLogMapper aiCallChatLogMapper;

    @Autowired
    private AiCallChatLogStructMapper aiCallChatLogStructMapper;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Autowired
    private CollectionCoreService collectionCoreService;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private AiCallProducer aiCallProducer;

    @Autowired
    private DxAiCallRecordRepository dxAiCallRecordRepository;

    @Autowired
    private DxAiCallChatLogRepository dxAiCallChatLogRepository;

    @Autowired
    private Configs configs;

    @Resource(name = "aiCallResultHandlerExecutor")
    private ThreadPoolTaskExecutor aiCallResultHandlerExecutor;

    @Autowired
    private DxAiCallService dxAiCallService;

    @Resource
    private AiTimbreRepository aiTimbreRepository;

    /**
     * Ai智催供应商回调
     *
     * @param messageBody
     * @return
     */
    @Override
    public ResultDto callBack(String messageBody) {
        log.info("供应商AI外呼结果回调，messageBody:{}",messageBody);
        CallBackRequest callBackRequest = null;
        try {
            callBackRequest = JSON.parseObject(messageBody, CallBackRequest.class);
        } catch (Exception e) {
            log.error("ai call回调请求参数转换异常,messageBody:{}", messageBody, e);
        }
        if (Objects.isNull(callBackRequest) || StringUtils.isBlank(callBackRequest.getBizSerial())) {
            return ResultDto.fail(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_CODE,
                    String.format(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_MSG,
                            callBackRequest == null ? "null" : callBackRequest.getBizSerial()));
        }

        return callBack(callBackRequest);
    }

    /**
     * AI外呼单条话务回调处理
     *
     * @param callBackRequest 回调请求对象
     * @return 处理结果
     */
    public ResultDto callBack(CallBackRequest callBackRequest) {
        log.info("供应商AI外呼结果回调，callBackRequest:{}", JSON.toJSONString(callBackRequest));

        if (Objects.isNull(callBackRequest) || StringUtils.isBlank(callBackRequest.getBizSerial())) {
            return ResultDto.fail(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_CODE,
                    String.format(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_MSG,
                            callBackRequest == null ? "null" : callBackRequest.getBizSerial()));
        }

        // 先查询贷后ai外呼数据，如不存在，在查询电销ai外呼数据
        boolean isExist = false;
        AiCallRecord aiCallRecord = aiCallRecordBORepository.queryRecordByBizSerial(callBackRequest.getBizSerial());
        log.info("供应商AI外呼结果回调，bizSerial,{},回调callBackRequest,{};对应表中外呼记录aiCallRecord,{}",
                callBackRequest.getBizSerial(), JSON.toJSONString(callBackRequest), JSON.toJSONString(aiCallRecord));
        if (aiCallRecord != null) {
            isExist = true;
            //只有处理中的记录才会被回调
            if (aiCallRecord.getExecStatus().equals(ExecStatus.PROCESSING.name())) {
                dhAiCallBackProcess(callBackRequest, aiCallRecord);
            }
        } else {
            DxAiCallRecord dxAiCallRecord = dxAiCallRecordRepository.queryRecordByBizSerial(callBackRequest.getBizSerial());
            if (dxAiCallRecord != null) {
                isExist = true;
                if (dxAiCallRecord.getExecStatus().equals(ExecStatus.PROCESSING.name())) {
                    dxAiCallBackProcess(callBackRequest, dxAiCallRecord);
                }
            }
        }
        if (!isExist) {
            return ResultDto.fail(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_CODE,
                    String.format(ErrorResponseConstant.RECORD_NOT_EXIST_EXCEPTION_MSG, callBackRequest.getBizSerial()));
        } else {
            return ResultDto.success(null);
        }
    }

    /**
     * 贷后AI外呼催收回调处理
     * @param callBackRequest 回电请求
     * @param aiCallRecord    AI 通话记录
     */
    public void dhAiCallBackProcess(CallBackRequest callBackRequest, AiCallRecord aiCallRecord) {
        distributedLock.lock(DistributedConstants.AI_CALL_RECORD_LOCK + callBackRequest.getBizSerial());
        try{
            //DCL校验，保证原子性
            AiCallRecord callRecord = aiCallRecordBORepository.queryRecordByBizSerial(callBackRequest.getBizSerial());
            if (callRecord == null || !ExecStatus.PROCESSING.name().equals(callRecord.getExecStatus()) || StatusDetail.CALLING.name().equals(StatusDetail.valueOf(callBackRequest.getStatus()).name())) {
                return;
            }
            aiCallRecord.setExecStatus(ExecStatus.SUCCESS.name());
            aiCallRecord.setStatusDetail(StatusDetail.valueOf(callBackRequest.getStatus()).name());
            aiCallRecord.setCallStatus(CallStatus.valueOf(callBackRequest.getStatus()).name());
            if (CallStatus.DONE.getCode() == (callBackRequest.getStatus())) {
                aiCallRecord.setCallTime(DateUtil.convertStrToDate(callBackRequest.getCallTime()));
                aiCallRecord.setAnswerStatus(callBackRequest.getAnswerStatus());
                aiCallRecord.setRecordUrl(StringUtils.isNotEmpty(callBackRequest.getRecordUrl()) ? callBackRequest.getRecordUrl() : null);
                aiCallRecord.setDuration(callBackRequest.getDuration());
                aiCallRecord.setHangupPoint(callBackRequest.getHangupPoint());
                aiCallRecord.setExp1(Objects.nonNull(callBackRequest.getHangupRole()) ? String.valueOf(callBackRequest.getHangupRole()) : null);
                aiCallRecord.setExp4(callBackRequest.getCommunicationDesc());
                aiCallRecord.setCustomTag(callBackRequest.getCustomTag());
                aiCallRecord.setCallSerial(StringUtils.isNotEmpty(callBackRequest.getCallSerial()) ? callBackRequest.getCallSerial() : aiCallRecord.getBizSerial());
                aiCallRecord.setHangupTime(DateUtil.convertStrToDate(callBackRequest.getHangupTime()));
                aiCallRecord.setCommunicationResult(callBackRequest.getCommunicationResult());
                aiCallRecord.setAnswerTime(DateUtil.convertStrToDate(callBackRequest.getAnswerTime()));
                aiCallRecord.setTransferType(callBackRequest.getTransferType());
                aiCallRecord.setRealityCallingNumber(StringUtils.isNotEmpty(callBackRequest.getCallingNumber()) ? callBackRequest.getCallingNumber() : null);
                aiCallRecord.setRealityPhoneCircuitPrefix(StringUtils.isNotEmpty(callBackRequest.getPhoneCircuitPrefix()) ? callBackRequest.getPhoneCircuitPrefix() : null);
                aiCallRecord.setUpdatedAt(new Date());
                //保存聊天记录
                if (CollectionUtil.isNotEmpty(callBackRequest.getChatLogs())) {
                    String callSerial = callBackRequest.getCallSerial();
                    callBackRequest.getChatLogs().forEach(item -> {
                        AiCallChatLog aiCallChatLog = aiCallChatLogStructMapper.mapAiCallChatLogByChatLog(item);
                        aiCallChatLog.setCallSerial(StringUtils.isNotEmpty(callSerial) ? callSerial : aiCallRecord.getBizSerial());
                        if(StringUtils.isNotBlank(aiCallChatLog.getContent())){
                            aiCallChatLogMapper.save(aiCallChatLog);
                        }
                    });
                }
                //实际使用音色更新
                if (StringUtils.isNotEmpty(callBackRequest.getAudioKey())) {
                    aiTimbreRepository.updateAiCallRecordRealTimbre(aiCallRecord.getBizSerial(), callBackRequest.getAudioKey());
                }
            }
            aiCallRecordMapper.updateByPrimaryKey(aiCallRecord);
        } catch (Exception e){
            log.error("dhAiCallBackProcess",e);
        }finally {
            distributedLock.unlock(DistributedConstants.AI_CALL_RECORD_LOCK + callBackRequest.getBizSerial());
        }

        // 异步处理
        aiCallResultHandlerExecutor.execute(() -> {
            // 发送贷后ai外呼结果事件（上游经营计划监听使用）
            collectionCoreService.sendCallResult(aiCallRecord);
            //发送外呼结果mq
            aiCallProducer.sendAiCallBckMsg(AiCallBackBo.builder().uid(aiCallRecord.getUid()).callCode(aiCallRecord.getCommunicationResult()).callTime(aiCallRecord.getCallTime()).build());
            // 录音下载
            if(StringUtils.isNotEmpty(callBackRequest.getRecordUrl())){
                collectionCoreService.dhUpLoadSoundRecord(aiCallRecord);
            }
        });
    }

    public List<Long> aiCallChatLogList(String bizSerial) {
        Condition<AiCallChatLog> condition = new Condition<>(AiCallChatLog.class);
        condition.and().andEqual(AiCallChatLog::getBizSerial, bizSerial);
        List<AiCallChatLog> chatLogList = aiCallChatLogMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(chatLogList)) {
            return new ArrayList<>();
        }
        return chatLogList.stream().map(AiCallChatLog::getId).collect(Collectors.toList());
    }


    /**
     * 电销AI外呼话务结果处理
     * @param callBackRequest 回电请求
     * @param dxAiCallRecord    AI 通话记录
     */
    public void dxAiCallBackProcess(CallBackRequest callBackRequest, DxAiCallRecord dxAiCallRecord) {
        distributedLock.lock(DistributedConstants.AI_CALL_RECORD_LOCK + callBackRequest.getBizSerial());
        try{
            DxAiCallRecord callRecord = dxAiCallRecordRepository.queryRecordByBizSerial(callBackRequest.getBizSerial());
            //DCL校验，保证原子性
            if (callRecord == null || !ExecStatus.PROCESSING.name().equals(dxAiCallRecord.getExecStatus()) || StatusDetail.CALLING.name().equals(StatusDetail.valueOf(callBackRequest.getStatus()).name())) {
                return;
            }
            dxAiCallRecord.setExecStatus(ExecStatus.SUCCESS.name());
            dxAiCallRecord.setStatusDetail(StatusDetail.valueOf(callBackRequest.getStatus()).name());
            dxAiCallRecord.setCallStatus(CallStatus.valueOf(callBackRequest.getStatus()).name());
            if (CallStatus.DONE.getCode() == (callBackRequest.getStatus())) {
                dxAiCallRecord.setCallTime(DateUtil.convertStrToDate(callBackRequest.getCallTime()));
                dxAiCallRecord.setAnswerStatus(callBackRequest.getAnswerStatus());
                dxAiCallRecord.setRecordUrl(StringUtils.isNotEmpty(callBackRequest.getRecordUrl()) ? callBackRequest.getRecordUrl() : null);
                dxAiCallRecord.setDuration(callBackRequest.getDuration());
                dxAiCallRecord.setHangupPoint(callBackRequest.getHangupPoint());
                dxAiCallRecord.setExp1(Objects.nonNull(callBackRequest.getHangupRole()) ? String.valueOf(callBackRequest.getHangupRole()) : null);
                dxAiCallRecord.setExp4(callBackRequest.getCommunicationDesc());
                dxAiCallRecord.setCustomTag(callBackRequest.getCustomTag());
                String callSerial = StringUtils.isNotEmpty(callBackRequest.getCallSerial()) ? callBackRequest.getCallSerial() : dxAiCallRecord.getBizSerial();
                dxAiCallRecord.setCallSerial(callSerial);
                dxAiCallRecord.setHangupTime(DateUtil.convertStrToDate(callBackRequest.getHangupTime()));
                dxAiCallRecord.setCommunicationResult(callBackRequest.getCommunicationResult());
                dxAiCallRecord.setAnswerTime(DateUtil.convertStrToDate(callBackRequest.getAnswerTime()));
                dxAiCallRecord.setTransferType(callBackRequest.getTransferType());
                dxAiCallRecord.setRealityCallingNumber(StringUtils.isNotEmpty(callBackRequest.getCallingNumber()) ? callBackRequest.getCallingNumber() : null);
                dxAiCallRecord.setRealityPhoneCircuitPrefix(StringUtils.isNotEmpty(callBackRequest.getPhoneCircuitPrefix()) ? callBackRequest.getPhoneCircuitPrefix() : null);
                dxAiCallRecord.setUpdatedAt(new Date());
                //保存聊天记录
                if (CollectionUtil.isNotEmpty(callBackRequest.getChatLogs())) {
                    // 转换并保存数据
                    dxAiCallChatLogRepository.convertAndInsert(callBackRequest.getChatLogs(), callSerial);
                }
                //实际使用音色更新
                if (StringUtils.isNotEmpty(callBackRequest.getAudioKey())) {
                    aiTimbreRepository.updateAiCallRecordRealTimbre(dxAiCallRecord.getBizSerial(), callBackRequest.getAudioKey());
                }
            }
            dxAiCallRecordRepository.updateByPrimaryKey(dxAiCallRecord);
        } catch (Exception e){
            log.error("telMarketCallBackProcess",e);
        }finally {
            distributedLock.unlock(DistributedConstants.AI_CALL_RECORD_LOCK + callBackRequest.getBizSerial());
        }
        // 异步处理
        aiCallResultHandlerExecutor.execute(() -> {
            // 发送电销ai外呼结果事件
            sendDxCallResultMessage(dxAiCallRecord);
            // 录音下载
            String recordLocalUrl = dxAiCallService.dxUpLoadSoundRecord(dxAiCallRecord.getBizSerial(), dxAiCallRecord.getId(), dxAiCallRecord.getRecordUrl(), dxAiCallRecord.getCallSerial(), dxAiCallRecord.getChannelCode());
            // 通知中心回调
            dxAiCallService.callbackMessageCore(recordLocalUrl,dxAiCallRecord, callBackRequest.getChatLogs());
        });
    }


    /**
     * 发送电销ai通话结果消息
     *
     * @param dxAiCallRecord 电销ai外呼记录
     */
    public void sendDxCallResultMessage(DxAiCallRecord dxAiCallRecord) {
        AiCallResultBo aiCallResultBo = AiCallResultBo.builder()
                .execStatus(StringUtils.isBlank(dxAiCallRecord.getExecStatus()) ? null : ExecStatus.valueOf(dxAiCallRecord.getExecStatus()).getCode())
                .callStatus(StringUtils.isBlank(dxAiCallRecord.getCallStatus()) ? null : CallStatus.valueOf(dxAiCallRecord.getCallStatus()).getCode())
                .statusDetail(StringUtils.isBlank(dxAiCallRecord.getStatusDetail()) ? null : StatusDetail.valueOf(dxAiCallRecord.getStatusDetail()).getCode())
                .answerStatus(dxAiCallRecord.getAnswerStatus() == null ? null : AnswerStatus.valueOf(dxAiCallRecord.getAnswerStatus()).getCode())
                .communicationResult(dxAiCallRecord.getCommunicationResult())
                .customTag(dxAiCallRecord.getCustomTag())
                .actionSerial(dxAiCallRecord.getBizSerial())
                .bizSerial(dxAiCallRecord.getBizPlanSerial())
                .taskId(dxAiCallRecord.getTaskId())
                .uid(dxAiCallRecord.getUid())
                .build();
        String aiEventCode = configs.getDxAiEventCode();
        aiCallProducer.sendAiCallResultEvent(aiEventCode, aiCallResultBo);
    }
}
