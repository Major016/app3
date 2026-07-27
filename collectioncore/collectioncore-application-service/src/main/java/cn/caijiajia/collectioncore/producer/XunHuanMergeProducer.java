package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.XunHuanMergeResultMsg;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */
@Component
@Slf4j
public class XunHuanMergeProducer {

    @Autowired
    private Configs config;
    @Autowired
    private EventProducer eventProducer;


    public void sendMergeSmsOrWechatResultEvent(XunHuanMergeResultMsg xunHuanMergeResultMsg){
        String wechatResultEventCode = config.getWechatResultEventCode();
        String message = JSON.toJSONString(xunHuanMergeResultMsg);
        log.info("文本归并完成mq,事件code:{};消息体:{}",wechatResultEventCode, message);
        try {
            eventProducer.send(wechatResultEventCode, (new Date()).getTime(), xunHuanMergeResultMsg.getUid(),xunHuanMergeResultMsg);
        } catch (AmqpException e) {
            log.error("文本归并完成mq发送异常,事件code:{};消息体:{}",wechatResultEventCode, message,e);
        }
    }
}
