package cn.caijiajia.aresjob.consumer;

import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.req.AsrCompletedBo;
import cn.caijiajia.aresjob.service.RealTimeAISummaryService;
import cn.caijiajia.redis.client.IRedisClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 实时AI小结
 *
 * @ClassName RealTimeAISummaryConsumer
 * @Author liuyafei
 * @Date 2025 /9/15 11:32
 * @Version 1.0
 */
@Slf4j
@Service
public class RealTimeAISummaryConsumer implements MessageListener {

    @Autowired
    private RealTimeAISummaryService realTimeAISummaryService;



    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("job execute message:{}", messageBody);
        try{
            AsrCompletedBo asrCompletedBo = JSON.parseObject(messageBody, AsrCompletedBo.class);
            realTimeAISummaryService.receiveAsrCompleted(asrCompletedBo);
        }catch (Exception e){
            log.warn("asrCompleted msg 消费异常：{}", e);
        }
    }
}
