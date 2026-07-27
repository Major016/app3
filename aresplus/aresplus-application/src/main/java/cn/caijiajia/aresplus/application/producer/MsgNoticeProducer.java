package cn.caijiajia.aresplus.application.producer;


import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.aresplus.dto.common.SendMsgNoticeDTO;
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
     * 发送消息通知的函数。
     *
     * @param msgNotice 消息通知对象，包含发送通知的各种信息。
     *                  该对象应包含消息内容、发送者、接收者等必要信息。
     * @return 无返回值。
     */
    public void sendMsgNotice(SendMsgNoticeDTO msgNotice) {
        logger.debug("sendMsgNotice-start：{}", msgNotice);
        rabbitTemplate.convertAndSend(RabbitConstants.ARES_SEND_MSG_NOTICE, null, msgNotice);
        logger.info("sendMsgNotice-end：{}", msgNotice);
    }

}
