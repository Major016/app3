package cn.caijiajia.collectioncore.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.req.AiCallTask;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.AiCallBackBo;
import cn.caijiajia.collectioncore.domain.bo.AiCallResultBo;
import cn.caijiajia.collectioncore.domain.bo.RecordMainInfoBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 21:30
 */

@Component
@Slf4j
public class AiCallProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private Configs config;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private SwitchConfigs switchConfigs;


    public void sendAiRecordMsg(RecordMainInfoBo recordMainInfoBo) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.CALL_IN_RECORD_MSG_EXCHANGE, null, recordMainInfoBo);
        } catch (AmqpException e) {
            log.error("外呼录音消息发送异常 body:{}", JSON.toJSONString(recordMainInfoBo), e);
        }
    }

    /**
     * 发送 AI 调用结果事件
     *
     * @param eventCode      事件代码
     * @param aiCallResultBo AI 调用 结果 bo
     */
    public void sendAiCallResultEvent(String eventCode, AiCallResultBo aiCallResultBo) {
        if (Objects.isNull(aiCallResultBo.getCallStatus())) {
            aiCallResultBo.setCallStatus(999);
        }
        if (Objects.isNull(aiCallResultBo.getAnswerStatus())) {
            aiCallResultBo.setAnswerStatus(999);
        }
        if (StringUtils.isBlank(aiCallResultBo.getCommunicationResult())) {
            aiCallResultBo.setCommunicationResult("");
        }
        if (StringUtils.isBlank(aiCallResultBo.getCustomTag())) {
            aiCallResultBo.setCustomTag("");
        }
        String message = JSON.toJSONString(aiCallResultBo);
        log.info("智催平台AI外呼结果同步mq,事件code:{};消息体:{}", eventCode, message);
        try {
            eventProducer.send(eventCode, (new Date()).getTime(), aiCallResultBo.getUid(), aiCallResultBo);
        } catch (AmqpException e) {
            log.error("智催平台AI外呼结果同步mq发送失败,事件code:{};消息体:{}", eventCode, message, e);
        }
    }

    public void sendAiCallBckMsg(AiCallBackBo aiCallBackBo) {
        try {
            if (switchConfigs.getAiCallbackSwitch()) {
                if (StringUtils.isNotEmpty(aiCallBackBo.getUid()) && StringUtils.isNotEmpty(aiCallBackBo.getCallCode()) && Objects.nonNull(aiCallBackBo.getCallTime())) {
                    rabbitTemplate.convertAndSend(RabbitMqConstants.AI_CALLBACK_RESSULT, null, aiCallBackBo);
                }
            }
        } catch (AmqpException e) {
            log.error("ai callback result send mq fail,msg:{}", JSON.toJSONString(aiCallBackBo), e);
        }
    }



    /**
     * AI外呼任务推送流量削峰、异步；
     * AiCallTenantEnum#DX 消费 see DxAiCallTaskFlowPeakShavingListener
     * AiCallTenantEnum#DH 消费 see DhAiCallTaskFlowPeakShavingListener
     * @param req 任务信息
     * @param tenant 租户 see AiCallTenantEnum
     */
    public void aiCallTaskFlowPeakShaving(AiCallTask req, String tenant) {
        log.info("aiCallTaskFlowPeakShaving,tenant,{}; AiCallTask:{}",tenant, JSON.toJSONString(req));
        rabbitTemplate.convertAndSend(RabbitMqConstants.AI_CALL_TASK_FLOW_PEAK_SHAVING, tenant, req);
    }

    /**
     *  发送话务结果回调超时监听器延时消息；
     *  AiCallTenantEnum#DX 消费 see DxAiCallBackTimeoutListener
     *  AiCallTenantEnum#DH 消费 see DhAiCallBackTimeoutListener
     * @param aiCallQueryResultRequest 消息体
     * @param tenant ai外呼租户 see AiCallTenantEnum
     */
    public void sendCallBackTimeOutListeningMsg(AiCallQueryResultRequest aiCallQueryResultRequest, String tenant) {
        log.info("sendCallBackTimeOutListeningMsg,tenant,{}; AiCallQueryResultRequest:{}",tenant, JSON.toJSONString(aiCallQueryResultRequest));
        rabbitTemplate.convertAndSend(RabbitMqConstants.AI_CALL_BACK_TIMEOUT_LISTENING_DELAY, tenant, aiCallQueryResultRequest,config.getAiCallConfig().getDelayMillis().get(tenant));
    }

}
