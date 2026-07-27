package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.collectioncore.domain.bo.AppealCallbackBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/05
 */
@Component
@Slf4j
public class AppealProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void sendAppealCallBackMsg(String exchange, AppealCallbackBo appealCallbackBo) {

        try {
            if(StringUtils.isNotEmpty(exchange)) {
                rabbitTemplate.convertAndSend(exchange, null, appealCallbackBo);
            }
        } catch (AmqpException e) {
            log.error("appeal call back result send mq fail,msg:{}", JSON.toJSONString(appealCallbackBo), e);
        }
    }
}
