package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.QualityViolationResultMq;
import cn.caijiajia.collectioncore.domain.bo.QualityResultInfoMqMsg;
import cn.caijiajia.collectioncore.domain.bo.QualityResultWorkOrderMq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author andone1024
 * @date 2022/4/11
 * description: QualityResultInfoProducer
 */
@Component
@Slf4j
public class QualityResultInfoProducer {

    @Resource
    private Configs configs;
    @Resource
    private EventProducer eventProducer;


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    public void sendQualityResultEvent(String cycleQualityType,String eventCode,QualityResultInfoMqMsg qualityResultInfoMqMsg) {
        String message = JSON.toJSONString(qualityResultInfoMqMsg);
        log.info("{}质检结果,事件code:{};事件消息体:{}",cycleQualityType, eventCode, message);
        try {
            eventProducer.send(eventCode, (new Date()).getTime(), qualityResultInfoMqMsg.getUid(), qualityResultInfoMqMsg);
        } catch (AmqpException e) {
            log.warn("{}质检结果,事件code:{};事件消息体:{}",cycleQualityType, eventCode, message,e);
        }
    }


    public void sendWorkOrderMq(QualityResultWorkOrderMq workOrderMq) {
        log.info("sendWorkOrderMq:{}", JSON.toJSONString(workOrderMq));
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.QUALITY_WORK_ORDER_EXCHANGE, null, workOrderMq);
        } catch (AmqpException e) {
            log.error("sendWorkOrderMq fail,msg:{}", JSON.toJSONString(workOrderMq), e);
        }
    }

    /**
     * 质检结果信息MQ,质检一期违规项bpm审核结果完成通知交换机(贷后考试场景)
     * @param qualityViolationResultMq  质检一期违规项bpm审核结果
     */
    public void qualityViolationResultMq(QualityViolationResultMq qualityViolationResultMq) {
        log.info("QualityInspectionOrderMq:{}", JSON.toJSONString(qualityViolationResultMq));
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.QUALITY_BPM_VIOLATION_RESULT, "postLoan", qualityViolationResultMq);
        } catch (AmqpException e) {
            log.error("QualityInspectionOrderMq fail,msg:{}", JSON.toJSONString(qualityViolationResultMq));
        }
    }
}
