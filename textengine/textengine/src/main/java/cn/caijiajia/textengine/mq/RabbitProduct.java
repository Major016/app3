package cn.caijiajia.textengine.mq;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.textengine.mq.msg.RabbitMessage;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * RabbitMq
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class RabbitProduct {


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate cjjRabbitTemplate;


    /**
     * send
     *
     * @param msgReq msgReq
     */
    public void send(RabbitMessage msgReq) {
        if (Objects.isNull(msgReq)) {
            log.warn("RabbitMqProduct send msgReq is empty");
            return;
        }
        try {
            long delayMillis = ObjectUtils.defaultIfNull(msgReq.getDelayMillis(), NumberUtils.LONG_ZERO);
            if (delayMillis > NumberUtils.LONG_ZERO) {
                cjjRabbitTemplate.convertAndSend(msgReq.getExchange(), msgReq.getRoutingKey(),
                        msgReq.getBody(), msgReq.getDelayMillis());
                return;
            }

            log.info("[RabbitProduct] [send] msgReq = {}", JSON.toJSONString(msgReq));

            cjjRabbitTemplate.convertAndSend(msgReq.getExchange(), msgReq.getRoutingKey(),
                    msgReq.getBody());
        } catch (Exception e) {
            log.error("RabbitMqProduct send Exception. msgReq --> {}", JSON.toJSONString(msgReq), e);
        }
    }


}
