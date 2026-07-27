package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class SpChannelProducer {

    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送 SpChannel 数据
     * @param messageMap 消息内容
     */
    public void sendSpChannelData(Object messageMap){
        String exchange = RabbitMqConstants.EXCHANGE_SEND_SP_CHANNEL_DATA;
        rabbitTemplate.convertAndSend(exchange, null, messageMap);
    }
}
