package cn.caijiajia.aresplus.application.producer;


import cn.caijiajia.aresplus.dto.req.sms.AuditRequest;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * auditcore 消息生产者
 */
@Component
@Slf4j
public class AuditCoreProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_AUDITCORE_AUDIT = "ares.exchange.sms";
    /**
     * 发送审计请求。
     *
     * 这个方法用于将审计请求发送到相关的审计服务。审计请求中包含了需要被审计的操作信息和相关数据。
     *
     * @param auditRequest 审计请求对象，包含了操作信息和相关数据。
     */
    public void sendAudit(AuditRequest auditRequest) {
        log.info("sendAudit-start：{}", auditRequest);
        rabbitTemplate.convertAndSend(EXCHANGE_AUDITCORE_AUDIT, null, auditRequest);
        log.info("sendAudit-end：{}", auditRequest);
    }

}
