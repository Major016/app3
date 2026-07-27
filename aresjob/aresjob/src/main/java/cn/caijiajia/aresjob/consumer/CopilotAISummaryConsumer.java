package cn.caijiajia.aresjob.consumer;

import cn.caijiajia.aresjob.req.AiSummaryResultMsg;
import cn.caijiajia.aresjob.req.AsrCompletedBo;
import cn.caijiajia.aresjob.service.RealTimeAISummaryService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;

/**
 * 实时AI小结
 *
 * @ClassName CopilotAISummaryConsumer
 * @Author liuyafei
 * @Date 2025 /9/15 11:32
 * @Version 1.0
 */
@Slf4j
@Service
public class CopilotAISummaryConsumer implements MessageListener {

    @Autowired
    private RealTimeAISummaryService realTimeAISummaryService;



    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("job execute message:{}", messageBody);
        try{
            AiSummaryResultMsg aiSummaryResultMsg = JSON.parseObject(messageBody, AiSummaryResultMsg.class);
            realTimeAISummaryService.receiveAiSummaryResult(aiSummaryResultMsg);
        }catch (Exception e){
            log.warn("receiveAiSummaryResult msg 消费异常：{}", e);
        }
    }
}
