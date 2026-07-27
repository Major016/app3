package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class WoYangUpdatePushProducer {

    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;
    public void sendMsg(Object messageMap){
        String exchange = RabbitMqConstants.EXCHANGE_WOYANG_UPDATE_PUSH;
        rabbitTemplate.convertAndSend(exchange, null, messageMap);
    }
}
