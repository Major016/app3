package cn.fintecher.fplms.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.service.job.sendmessage.MessageMqEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MqProducer {

    @Autowired
    private CjjRabbitTemplate rabbitTemplate;
    //同步模式

    @Autowired
    private CjjRabbitTemplate asyncRabbitTemplate;
    //异步模式

    /**
     * queue/exchange/listener 配置在 resources/applicationContext.xml中
     * <p>
     * <p>
     * here we send message and you will receive message in class QueueConsumer.java
     *
     */
    public void sendLoginMessage(MessageMqEntity msg) {
        rabbitTemplate.convertAndSend("loanmgr.exchange.amqueSendSmsReceipt", null, msg);

    }
}
