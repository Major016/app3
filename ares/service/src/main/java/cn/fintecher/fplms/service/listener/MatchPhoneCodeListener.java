package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.dto.PhoneCodeMqDTO;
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
public class MatchPhoneCodeListener implements MessageListener {

    @Autowired
    private PhoneCodeServer phoneCodeServer;


    @Override
    public void onMessage(Message message) {

        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        log.info("电话码监听ai消息：{}", messageBody);
        PhoneCodeMqDTO phoneCode = JSONObject.parseObject(messageBody, PhoneCodeMqDTO.class);
        if(StringUtils.isBlank(phoneCode.getUid())||StringUtils.isBlank(phoneCode.getCallCode())||phoneCode.getCallTime()==null){
            return;
        }
        phoneCodeServer.saveCaseInfoExtendByMq(phoneCode.getUid(),phoneCode.getCallCode(),phoneCode.getCallTime());
        
    }
}
