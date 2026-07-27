package cn.caijiajia.collectioncore.consumer;

import cn.caijiajia.collectioncore.service.ConsumerMsgService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Bpm消费者
 * @author wdy
 * @date 2022-03-03
 */
@Slf4j
@Component
public class BpmConsumer {

    @Autowired
    private ConsumerMsgService consumerMsgService;
    /**
     * 消费BPM回调消息
     *
     * @param msg
     */
    public void processBpmMsg(@Payload Map<String, Object> msg){
        log.info("BpmConsumer.processBpmMsg, 接受消息内容为：{}" , JSONObject.toJSONString(msg));
        try {
             if(!consumerMsgService.isConsume(msg)){
                 consumerMsgService.processBpmMsg(msg);
             }else {
                 log.warn("此质检单已完成，不在处理信息");
             }
        }catch (Exception e){
            log.error("BpmConsumer.processBpmMsg error:" + JSONObject.toJSONString(msg), e);
            throw e;
        }
    }
}
