package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.SmsSendResult;
import cn.fintecher.fplms.entity.domain.QSmsRecord;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import cn.fintecher.fplms.service.service.enums.SmsRecordStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 工作手机短信回执监听
 */
@Component
@Slf4j
public class WorkPhoneShortMsgReceiptListener implements MessageListener {

    @Autowired
    private SmsRecordRepository smsRecordRepository;
    /**
     * 当有新消息到达时调用此方法处理消息
     *
     * @param message 接收到的消息对象，包含消息的各种数据和方法
     */
    @Override
    public void onMessage(Message message) {
        try{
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
//            if (!Objects.equals(smsRecord.getSmsStatus(), SmsRecordStatusEnum.SENDING.getStatus())) {
//                log.info("工作手机短信msgId={}状态不为发送中，无需重复处理", msgId);
//                return;
//            }
            String status = jsonObject.getString("sendStatus");
            if(SmsSendResult.SUCCESS.name().equals(status)){
                smsRecord.setSmsStatus(SmsRecordStatusEnum.SUCCESS.getStatus());
            }else if (SmsSendResult.FAIL.name().equals(status)){
                smsRecord.setSmsStatus(SmsRecordStatusEnum.FAILED.getStatus());
                String errorMsg = jsonObject.getString("errorMsg");
                if(StringUtils.isNotBlank(errorMsg)&&errorMsg.length()>200){
                    errorMsg = errorMsg.substring(0,200);
                }
                smsRecord.setErrorContent(errorMsg);
            }
            smsRecord.setUpdatedAt(new Date());
            smsRecordRepository.save(smsRecord);
        }catch (Exception e){
            log.warn("WorkPhoneShortMsgReceiptListener is error",e);
        }


    }
}
