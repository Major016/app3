package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.CallRecordService;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Objects;

/**
 * The type Work phone consumer.
 */
@Slf4j
@Component
public class ChangeCallRecordResultMsgConsumer implements MessageListener {

    @Resource
    private CallRecordService callRecordService;

    /**
     * 接收消息
     * @param message message
     */
    @Override
    public void onMessage(Message message) {
        // 解析消息
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        WorkPhoneCallRecordResultMsg callRecordResultMsg = JSONObject.parseObject(messageBody, WorkPhoneCallRecordResultMsg.class);
        // 消息为空
        if (Objects.isNull(callRecordResultMsg)) {
            log.error("callRecordResultMsg is null");
            return;
        }
        // 处理消息
        callRecordService.changeCallRecordResultMsg(callRecordResultMsg);
    }
}
