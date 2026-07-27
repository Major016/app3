package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
@Slf4j
public class ApiLogProducer {

    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送 SpChannel 数据
     * @param messageMap 消息内容
     */
    public void sendApiLogData(Object messageMap){
        String exchange = RabbitMqConstants.EXCHANGE_API_LOG_DATA;
        rabbitTemplate.convertAndSend(exchange, null, messageMap);
    }

    public void sendLawyerLetterMsg(Map<String,Object> params){
        rabbitTemplate.convertAndSend(RabbitMqConstants.EXCHANGE_ELECTRONIC_LAWYER_LETTER,null,params);
    }
}
