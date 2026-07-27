package cn.fintecher.fplms.service.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.common.bo.CaseStopMsg;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 停催消息
 *
 * @author shijianpeng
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
        rabbitTemplate.convertAndSend(CjjRabbitConstants.CASE_STOP_EXCHANGE, null, caseStopMsg);
        logger.info("end");
    }

}
