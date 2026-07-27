package cn.caijiajia.aresjob.consumer;

import cn.caijiajia.aresjob.service.AiScriptService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;


/**
 * The type Ai script by repay consumer.
 */
@Slf4j
@Service
public class AiScriptByRepayConsumer implements MessageListener {

    @Autowired
    private AiScriptService aiScriptService;
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        JSONObject jsonObject = JSONObject.parseObject(messageBody);
        String status = jsonObject.getString("status");
        if(!"SUCCESS".equals(status)){
            return;
        }
        String uid =jsonObject.getString("uid");
        aiScriptService.executeAiScript(uid,"REPAY_SUCCESS",null);
        log.info("job execute message:{}", messageBody);
    }
}
