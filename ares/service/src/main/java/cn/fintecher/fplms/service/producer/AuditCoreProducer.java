package cn.fintecher.fplms.service.producer;


import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.service.model.request.AuditRequest;
import cn.fintecher.fplms.service.service.SmsSendService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.logging.Level;


/**
 * auditcore 消息生产者
 */
@Component
@Slf4j
public class AuditCoreProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    private static final Logger logger = LoggerFactory.getLogger(AuditCoreProducer.class);

    /**
     * 发送审核请求消息
     *
     * @param auditRequest
     */
    public void sendAudit(AuditRequest auditRequest) {
        logger.info("sendAudit-start：{}", auditRequest);
        rabbitTemplate.convertAndSend(CjjRabbitConstants.EXCHANGE_AUDITCORE_AUDIT, null, auditRequest);
        logger.info("sendAudit-end：{}", auditRequest);
    }

}
