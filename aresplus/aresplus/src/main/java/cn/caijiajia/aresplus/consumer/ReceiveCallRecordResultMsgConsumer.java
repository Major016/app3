package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.config.SwitchConfigs;
import cn.caijiajia.aresplus.application.service.CallRecordService;
import cn.caijiajia.aresplus.dto.common.QAWorkOrderDTO;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Objects;

/**
 * The type Work phone consumer.
 */
@Slf4j
@Component
public class ReceiveCallRecordResultMsgConsumer implements MessageListener {

    @Resource
    private CallRecordService callRecordService;

    @Resource
    private SwitchConfigs switchConfigs;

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
        //迁移开关
        Integer workPhoneCallRecordSwitch = switchConfigs.getWorkPhoneCallRecordSwitch();
        //关闭
        if (workPhoneCallRecordSwitch != 1) {
            log.info("迁移开关开启,消息由ares消费。callId:{}", callRecordResultMsg.getCallId());
            return;
        }
        //接通回调
        callRecordService.receiveCallRecordResultMsg(callRecordResultMsg);
    }
}
