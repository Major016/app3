package cn.caijiajia.collectioncore.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.ReplyNluMqMsg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 交互式短信生产者
 * @author liuxiang2640
 * @date 2024/4/28
 */
@Component
@Slf4j
public class ReplyNluMqProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    @Resource
    private EventProducer eventProducer;

    @Resource
    private Configs configs;


    /**
     *  nlu延迟消息
     * @param repayNluMqMsg nlu延迟消息
     */
    public void sendReplyNluMsg(ReplyNluMqMsg repayNluMqMsg) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.AI_SMS_REPAY_NLU_DELAY, null, repayNluMqMsg,repayNluMqMsg.getReplyNluConfig().getDelayMillis());
        } catch (AmqpException e) {
            log.error("sendRepayNluMsg body:{}", JSON.toJSONString(repayNluMqMsg), e);
        }
    }


}
