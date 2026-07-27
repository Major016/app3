package cn.caijiajia.collectionengine.producer;

import cn.caijiajia.collectionengine.bo.OverdueUserLoginMsg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class OverdueUserLoginProducer {


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;



    public void sendMsg(OverdueUserLoginMsg overdueUserLoginMsg) {
        try {
            rabbitTemplate.convertAndSend(Exchange.OVERDUE_USER_LOGIN_EXCHANGE, null, overdueUserLoginMsg);
        } catch (AmqpException e) {
            log.error("逾期用户登陆消息发送失败,msg:{}", JSON.toJSONString(overdueUserLoginMsg),e);
        }

    }
}
