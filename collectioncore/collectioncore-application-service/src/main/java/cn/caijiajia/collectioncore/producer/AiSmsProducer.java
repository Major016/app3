package cn.caijiajia.collectioncore.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiSmsNluEvent;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 交互式短信，事件生产者
 * @author liuxiang2640
 * @date 2024/8/2
 */
@Component
@Slf4j
public class AiSmsProducer {


    @Autowired
    private Configs config;

    @Autowired
    private EventProducer eventProducer;


    /**
     * 交互式短信nlu识别事件
     * @param aiSmsNluEvent nlu识别事件
     */
    public void sendAiCallResultEvent(AiSmsNluEvent aiSmsNluEvent) {
        String aiSmsNluEventCode = config.getAiSmsNluEventCode();
        String eventMsg = JSON.toJSONString(aiSmsNluEvent);
        log.info("交互式短信nlu事件code:{};消息体:{}", aiSmsNluEventCode, eventMsg);
        try {
            eventProducer.send(aiSmsNluEventCode, (new Date()).getTime(), aiSmsNluEvent.getUid(), aiSmsNluEvent);
        } catch (AmqpException e) {
            log.warn("交互式短信nlu事件code:{};消息体:{},发送失败", aiSmsNluEventCode, eventMsg,e);
        }
    }


}
