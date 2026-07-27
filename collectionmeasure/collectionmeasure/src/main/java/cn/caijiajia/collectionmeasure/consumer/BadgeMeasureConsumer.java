package cn.caijiajia.collectionmeasure.consumer;

import cn.caijiajia.collectionmeasure.application.service.consumer.BadgeConsumerMsgService;
import cn.caijiajia.collectionmeasure.domain.message.PerformanceTaskCompleteMsg;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 消费徽章方案消息消息
 */
@Slf4j
@Component
public class BadgeMeasureConsumer {

    @Resource
    private BadgeConsumerMsgService badgeConsumerMsgService;

    /**
     * 消费BPM回调消息
     * @param msg msg
     */
    public void processBadgeMeasureMsg(@Payload PerformanceTaskCompleteMsg msg){
        log.info("BadgeMeasureConsumer.processBadgeMeasureMsg, 接受消息内容为：{}" , JSONObject.toJSONString(msg));
        try {
            badgeConsumerMsgService.processBadgeMeasureMsg(msg);
        }catch (Exception e){
            log.error("BadgeMeasureConsumer.processBadgeMeasureMsg error:" + JSONObject.toJSONString(msg), e);
        }
    }

}
