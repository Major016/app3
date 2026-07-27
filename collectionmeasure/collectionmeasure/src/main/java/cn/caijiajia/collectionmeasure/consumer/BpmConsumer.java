package cn.caijiajia.collectionmeasure.consumer;

import cn.caijiajia.collectionmeasure.application.service.consumer.ConsumerMsgService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * BPM消息消费者
 */
@Slf4j
@Component
public class BpmConsumer {

    @Resource
    private ConsumerMsgService consumerMsgService;

    /**
     * 消费BPM回调消息
     * @param msg 消息内容
     */
    public void processBpmMsg(@Payload Map<String, Object> msg){
        log.info("BpmConsumer.processBpmMsg, 接受消息内容为：{}" , JSONObject.toJSONString(msg));
        try {
            consumerMsgService.processBpmMsg(msg);
        }catch (Exception e){
            log.error("BpmConsumer.processBpmMsg error:" + JSONObject.toJSONString(msg), e);
        }
    }

}
