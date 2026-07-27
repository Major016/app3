package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
@Slf4j
public class OutsourceProducer {

    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送邮件用消息
     * @param messageMap 邮件参数
     */
    public void sendEmailMsg(Map<String, Object> messageMap){
        String exchange = RabbitMqConstants.EXCHANGE_OUTSOURCE_EMAIL_TOPIC;

        try {
            rabbitTemplate.convertAndSend(exchange, null, messageMap);
        } catch (Exception e) {
            log.error("Failed to send msg into queue: " + exchange + ",msg:" + JSON.toJSONString(messageMap), e);
        }
    }
}
