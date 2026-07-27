package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.PushQualityMsg;
import cn.caijiajia.collectioncore.domain.bo.RecordMainInfoBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/13
 */
@Component
@Slf4j
public class WorkPhoneRecordFinishProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Autowired
    private Configs config;
    @Autowired
    private EventProducer eventProducer;


    public void sendRecordingFinishResultMsgEvent(PushQualityMsg pushQualityMsg){
        String recordingFinishResultEventCode = config.getRecordingFinishResultEventCode();
        String message = JSON.toJSONString(pushQualityMsg);
        log.info("工作手机录音推送质检mq,事件code:{};消息体:{}",recordingFinishResultEventCode, message);
        try {
            eventProducer.send(recordingFinishResultEventCode, (new Date()).getTime(), pushQualityMsg.getCallId(),pushQualityMsg);
        } catch (AmqpException e) {
            log.error("工作手机录音推送质检mq发送异常,事件code:{};消息体:{}",recordingFinishResultEventCode, message,e);
        }
    }

    /**
     * 发送MQ消息，奥创录音信息到录音库
     * @param workPhoneCallRecordBo
     */
    public void sendAudioRecordMsg(RecordMainInfoBo workPhoneCallRecordBo){
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.CALL_IN_RECORD_MSG_EXCHANGE, null, workPhoneCallRecordBo);
        } catch (AmqpException e) {
            log.error("奥创外呼录音消息发送异常 body:{}", JSON.toJSONString(workPhoneCallRecordBo),e);
        }
    }
}
