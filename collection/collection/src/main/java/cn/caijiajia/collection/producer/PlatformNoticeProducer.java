package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 平台发送消息
 */
@Component
@Slf4j
public class PlatformNoticeProducer {

    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;
    public void sendMsg(String exchange, Object messageMap){
        try {
            rabbitTemplate.convertAndSend(exchange, null, messageMap);
        } catch (AmqpException e) {
            log.warn("FirstDownloadELawyerLetterProducer sendMsg error", e);
        }
    }
}
