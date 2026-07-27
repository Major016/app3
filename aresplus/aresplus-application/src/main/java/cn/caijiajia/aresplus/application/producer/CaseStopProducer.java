package cn.caijiajia.aresplus.application.producer;

import cn.caijiajia.aresplus.domain.bo.CaseStopMsg;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * CaseStopProducer
 */
@Component
public class CaseStopProducer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送停催消息
     *
     * @param caseStopMsg caseStopMsg
     */
    public void sendMsg(CaseStopMsg caseStopMsg) {
        logger.info("start,caseStopMsg:{}", caseStopMsg);
        rabbitTemplate.convertAndSend(RabbitConstants.CASE_STOP_EXCHANGE, null, caseStopMsg);
        logger.info("end");
    }

}
