package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.bo.kafka.SafeLogMsg;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 发送col bank日志
 *
 * @author: cy
 * @create: 2020-09-17 11:33
 */
@Slf4j
@Component
public class SafeLogMessageProducer {



    /**
     * 异步发送消息
     *
     * @param safeLogMsg
     */
    public void sendAsync(SafeLogMsg safeLogMsg) {
        log.info("start send col bank log message:{}", JSON.toJSONString(safeLogMsg));
    }


}
