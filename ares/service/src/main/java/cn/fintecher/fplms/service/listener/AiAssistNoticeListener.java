package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.dto.AIAssistMqDTO;
import cn.fintecher.fplms.service.dto.PhoneCodeMqDTO;
import cn.fintecher.fplms.service.service.AiAssistService;
import cn.fintecher.fplms.service.service.PhoneCodeServer;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;

@Component
@Slf4j
public class AiAssistNoticeListener implements MessageListener {

    @Autowired
    private AiAssistService aiAssistService;


    @Override
    public void onMessage(Message message) {

        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        log.info("ai辅助消息：{}", messageBody);
        AIAssistMqDTO aiAssistMqDTO = JSONObject.parseObject(messageBody, AIAssistMqDTO.class);

        aiAssistService.mqSendNotice(aiAssistMqDTO);

    }
}
