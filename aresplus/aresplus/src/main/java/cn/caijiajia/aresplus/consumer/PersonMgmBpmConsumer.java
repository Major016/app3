package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmBpmService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Date;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/18
 */
@Component("personMgmBpmConsumer")
@Slf4j
public class PersonMgmBpmConsumer implements MessageListener {

    @Autowired
    private PersonMgmBpmService personMgmBpmService;
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("人员管理自动化bpm工单回调消息：{}", messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        String orderNo = jsonObject.getString("orderNo");
        String status = jsonObject.getString("status");
        try {
            personMgmBpmService.bpmResultDeal(orderNo, status, new Date());
        } catch (Exception e) {
            log.error("人员管理自动化bpm工单回调处理异常{}", e.getMessage());
        }

    }


}
