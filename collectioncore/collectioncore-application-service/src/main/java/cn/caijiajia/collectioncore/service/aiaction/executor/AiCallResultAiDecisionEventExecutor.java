package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.domain.bo.aiaction.AiCallActionResultMsg;
import cn.caijiajia.collectioncore.domain.bo.aiaction.AiCallDetail;
import cn.caijiajia.collectioncore.domain.enums.TemplateStatus;
import cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.aidecision.ActionExecuteRepository;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.robotdispatcher.common.enums.AnswerStatus;
import cn.caijiajia.robotdispatcher.common.enums.CallStatus;
import cn.caijiajia.robotdispatcher.common.enums.CommunicationResult;
import cn.caijiajia.robotdispatcher.common.req.QueryCallResultReq;
import cn.caijiajia.robotdispatcher.common.resp.QueryCallResultResp;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * 智催外呼结果事件执行器
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class AiCallResultAiDecisionEventExecutor extends AbstractAiDecisionEventExecutor {


    @Autowired
    private AiCallFeignClient aiCallFeignClient;


    @Resource
    private AiCallRecordMapper aiCallRecordMapper;


    @Autowired
    private ActionExecuteRepository actionExecuteRepository;

    @Resource
    private AiCallTemplateBORepository aiCallTemplateBORepository;


    /**
     * 过滤条件
     *
     * @param eventMessage 事件消息
     * @return true 通过  false 不通过
     */
    @Override
    protected boolean filter(EventExecuteRecord eventExecuteRecord) {
        AiCallActionResultMsg aiCallActionResultMsg = JSON.parseObject(eventExecuteRecord.getEventJson(),AiCallActionResultMsg.class);
        return super.filter(eventExecuteRecord) && Objects.nonNull(actionExecuteRepository.queryByBizSerial(aiCallActionResultMsg.getBizSerial()));
    }

    /**
     * 执行智催外呼结果事件的具体处理逻辑。(属于外呼动作)
     *
     * @param eventExecuteRecord 事件执行记录
     */
    @Override
    protected void doExecute(EventExecuteRecord eventExecuteRecord) {

        AiCallActionResultMsg aiCallActionResultMsg = JSON.parseObject(eventExecuteRecord.getEventJson(), AiCallActionResultMsg.class);
        if (Objects.isNull(aiCallActionResultMsg)) {
            throw new CjjServerException(10001, "ai拨打结果事件消息内容为空");
        }
        //贷后
        ActionExecuteRecord actionExecuteRecord = actionExecuteRepository.queryByBizSerial(aiCallActionResultMsg.getBizSerial());

        //插入的时候是订阅id,这个事件订阅id是 bizSerial，在这里更新为正确的uid
        eventExecuteRecord.setUid(actionExecuteRecord.getUid());

        try {
            AiCallRecord aiCallRecord = aiCallRecordMapper.selectTemplateCode(aiCallActionResultMsg.getBizSerial());
            if (Objects.isNull(aiCallRecord)) {
                throw new CjjServerException(10001, "ai外呼记录不存在");
            }

            //模板信息校验
            AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(aiCallRecord.getTemplateCode(), TemplateStatus.ENABLE);
            if (Objects.isNull(aiCallTemplate) || StringUtils.isBlank(aiCallTemplate.getChannelCode())
                    || StringUtils.isBlank(aiCallTemplate.getChannelTemplateCode())) {
                log.warn("[AiCallResultAiDecisionEventExecutor][doExecute]模板不存在或信息不完整;bizSerial:{},aiCallTemplate:{}", aiCallActionResultMsg.getBizSerial(), JSON.toJSONString(aiCallTemplate));
                throw new CjjServerException(10001, "模板不存在或信息不完整");
            }

            AiCallDetail aiCallDetail = AiCallDetail.builder()
                    .callStatus(Optional.ofNullable(CallStatus.getByCode(aiCallActionResultMsg.getCallStatus()))
                            .map(CallStatus::getDesc).orElse(StringUtils.EMPTY))
                    .answerStatus(Optional.ofNullable(AnswerStatus.getByCode(aiCallActionResultMsg.getAnswerStatus()))
                            .map(AnswerStatus::getDesc).orElse(StringUtils.EMPTY))
                    .communicationResult(Optional.ofNullable(CommunicationResult.getByCode(aiCallActionResultMsg.getCommunicationResult()))
                            .map(CommunicationResult::getDesc).orElse(StringUtils.EMPTY))
                    .customTag(aiCallActionResultMsg.getCustomTag())
                    .build();

            //查询外呼明细
            QueryCallResultReq queryCallResultReq = new QueryCallResultReq();
            queryCallResultReq.setBizSerial(aiCallActionResultMsg.getBizSerial());
            queryCallResultReq.setTemplateCode(aiCallTemplate.getChannelTemplateCode());
            QueryCallResultResp queryCallResultResp = aiCallFeignClient.queryCallResult(queryCallResultReq);
            log.info("[AiCallResultAiDecisionEventExecutor][doExecute] queryCallResultReq = {} queryCallResultResp = {}", JSON.toJSONString(queryCallResultReq), JSON.toJSONString(queryCallResultResp));
            if (Objects.nonNull(queryCallResultResp) &&
                    Objects.nonNull(queryCallResultResp.getAiCallRecord())) {
                cn.caijiajia.robotdispatcher.common.vo.AiCallRecord aiCallRecordVo = queryCallResultResp.getAiCallRecord();
                aiCallDetail.setCallTime(aiCallRecordVo.getCallTime());
                aiCallDetail.setAnswerTime(aiCallRecordVo.getAnswerTime());
                aiCallDetail.setHangupTime(aiCallRecordVo.getHangupTime());
                aiCallDetail.setCallDuration(aiCallRecordVo.getDuration());
                aiCallDetail.setCommunicationDesc(aiCallRecordVo.getCommunicationDesc());
            }

            // 结果 = 3成功 其余的都是失败
            if(Objects.equals(CallStatus.COMPLETED.getCode(),aiCallActionResultMsg.getCallStatus())){
                aiDecisionOnEventService.handleActionSuccessEventRecord(eventExecuteRecord,actionExecuteRecord,aiCallDetail);
                return;
            }
            //失败
            aiDecisionOnEventService.handleActionFailEventSuccess(eventExecuteRecord,actionExecuteRecord,aiCallDetail);

        } catch (CjjServerException | CjjClientException e) {
            log.warn("[AiCallResultAiDecisionEventExecutor][doExecute] CjjServerException or CjjClientException", e);
            aiDecisionOnEventService.handleActionFailEventRecord(eventExecuteRecord, actionExecuteRecord, e.getMessage());
        } catch (Exception e) {
            log.warn("[AiCallResultAiDecisionEventExecutor][doExecute] Exception eventExecuteRecord = {}", JSON.toJSONString(eventExecuteRecord), e);
            aiDecisionOnEventService.handleActionFailEventRecord(eventExecuteRecord, actionExecuteRecord, "ai外呼动作失败");
        }
    }

    /**
     * 事件类型。
     *
     * @return 事件类型
     */
    @Override
    public String eventType() {
        return AiDecisionEventType.AI_CALL_RESULT.getCode();
    }
}
