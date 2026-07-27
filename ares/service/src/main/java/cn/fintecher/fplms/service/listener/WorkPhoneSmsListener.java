package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import cn.fintecher.fplms.service.service.enums.SmsRecordStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class WorkPhoneSmsListener implements MessageListener {

    @Autowired
    private SmsRecordRepository smsRecordRepository;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("监听到工作手机短信回调mq消息:{}", messageBody);
        JSONObject jsonObject = JSON.parseObject(messageBody, JSONObject.class);
        String msgId = jsonObject.getString("msgId");
        if (StringUtils.isBlank(msgId)) {
            log.info("工作手机短信回调mq消息msgId为空，不做处理,mqId={}", message.getMessageProperties().getMessageId());
            return;
        }
        Iterable<SmsRecord> iterable = smsRecordRepository.findAll(QSmsRecord.smsRecord.bizNo.eq(msgId));
        List<SmsRecord> smsRecordList = IterableUtils.toList(iterable);
        if (CollectionUtils.isEmpty(smsRecordList)) {
            log.info("工作手机短信回调mq消息msgId={}查不到对应发送记录", msgId);
            return;
        }
        SmsRecord smsRecord = smsRecordList.get(0);
        // 幂等判断是否已经处理过
        if (!Objects.equals(smsRecord.getSmsStatus(), SmsRecordStatusEnum.SENDING.getStatus())) {
            log.info("工作手机短信msgId={}状态不为发送中，无需重复处理", msgId);
            return;
        }
        // 更新状态
        Integer isSend = jsonObject.getInteger("isSend");
        if (isSend == 0) {
            smsRecord.setSmsStatus(1);
        } else if (isSend == 1) {
            smsRecord.setSmsStatus(0);
        }
        smsRecord.setUpdatedAt(new Date());
        smsRecordRepository.save(smsRecord);
    }
}
