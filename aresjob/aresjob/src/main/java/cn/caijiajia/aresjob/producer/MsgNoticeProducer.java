package cn.caijiajia.aresjob.producer;


import cn.caijiajia.aresjob.model.SendMsgNoticeDTO;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * auditcore 消息生产者
 */
@Component
@Slf4j
public class MsgNoticeProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    private static final Logger logger = LoggerFactory.getLogger(MsgNoticeProducer.class);

    /**
     * 发送审核请求消息
     *
     * @param msgNotice
     */
    public void sendMsgNotice(SendMsgNoticeDTO msgNotice) {
        logger.info("sendMsgNotice-start：{}", msgNotice);
        rabbitTemplate.convertAndSend(CjjRabbitConstants.ARES_SEND_MSG_NOTICE, null, msgNotice);
        logger.info("sendMsgNotice-end：{}", msgNotice);
    }

}
