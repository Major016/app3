package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.sms.SmsSendService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.MessageResultMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 闪信发送结果消费者
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class FlashLetterSendResultConsumer implements MessageListener {
    @Resource
    private SmsSendService smsSendService;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            // 消息体为空
            return;
        }
        // 解析
        MessageResultMsg messageResultMsg = JsonUtil.readValue(messageBody, MessageResultMsg.class);
        if (messageResultMsg == null) {
            // 解析失败
            log.error("message body parse error,message:{}", messageBody);
            return;
        }
        // 处理数据
        try {
            smsSendService.flashLetterSendResultMsg(messageResultMsg);
        } catch (Exception e) {
            log.error("deal sms result msg error", e);
        }
    }
}
