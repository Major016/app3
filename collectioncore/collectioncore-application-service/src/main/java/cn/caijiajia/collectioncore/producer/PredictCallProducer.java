package cn.caijiajia.collectioncore.producer;

import cn.caijiajia.collectioncore.domain.bo.PredictCallPushCaseResultMsg;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class PredictCallProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendPushCaseResultMsg(PredictCallPushCaseResultMsg predictCallPushCaseResultMsg){

        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.PREDICT_CALL_RESULT_EXCHANGE, null, predictCallPushCaseResultMsg);
        } catch (AmqpException e) {
            log.error("预测外呼推送结果消息发送失败,msg:{}", JSON.toJSONString(predictCallPushCaseResultMsg),e);
        }
    }
}
