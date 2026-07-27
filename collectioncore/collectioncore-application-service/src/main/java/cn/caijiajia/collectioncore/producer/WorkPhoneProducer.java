package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.collectioncore.common.req.WorkPhoneCallInBackReq;
import cn.caijiajia.collectioncore.domain.bo.ShutdownOrRestartResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneAudioResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneMsgRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.contactinfrastructure.common.req.NewPhoneMsgEventReq;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 工作手机生产者
 * @author sukailiang
 * @date 2025/06/18
 */
@Component
@Slf4j
public class WorkPhoneProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送电销电话流水消息
     *
     * @param callRecordResultMsg 消息体
     */
    public void sendCallRecordResultMsg(WorkPhoneCallRecordResultMsg callRecordResultMsg) {

        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.CALL_RECORD_RESULT_EXCHANGE, null, callRecordResultMsg);
        } catch (AmqpException e) {
            log.error("电话流水结果消息发送失败,msg:{}", JSON.toJSONString(callRecordResultMsg), e);
        }
    }

    /**
     * 发送电销工作手机短信流水消息
     *
     * @param workPhoneMsgRecordResultMsg 消息体
     */
    public void sendMsgRecordResultMsg(WorkPhoneMsgRecordResultMsg workPhoneMsgRecordResultMsg) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.MSG_RECORD_RESULT_EXCHANGE, null, workPhoneMsgRecordResultMsg);
        } catch (AmqpException e) {
            log.error("短信流水结果消息发送失败,msg:{}", JSON.toJSONString(workPhoneMsgRecordResultMsg), e);
        }
    }

    /**
     * 发送电销工作手机来电消息
     *
     * @param workPhoneCallBackReq 消息体
     */
    public void sendCallInRecordResult(WorkPhoneCallInBackReq workPhoneCallBackReq) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.CALL_IN_RECORD_RESULT_EXCHANGE, null, workPhoneCallBackReq);
        } catch (AmqpException e) {
            log.error("来电提醒消息发送失败,msg:{}", JSON.toJSONString(workPhoneCallBackReq), e);
        }
    }

    /**
     * 发送电销工作手机关机重启消息
     *
     * @param shutdownOrRestartResultMsg 消息体
     */
    public void sendShutdownOrRestartResult(ShutdownOrRestartResultMsg shutdownOrRestartResultMsg) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.SHUTDOWN_RESTART_RESULT_EXCHANGE, null, shutdownOrRestartResultMsg);
        } catch (AmqpException e) {
            log.error("关机或重启结果消息发送,msg:{}", JSON.toJSONString(shutdownOrRestartResultMsg), e);
        }
    }

    /**
     * 发送电销工作手机回调消息
     *
     * @param workPhoneCallRecord 消息体
     */
    public void sendDxWorkPhoneCallbackMsg(WorkPhoneCallRecord workPhoneCallRecord) {
        try {
            log.info("电销工作手机回调消息开始发送[{}]", JSON.toJSONString(workPhoneCallRecord));
            rabbitTemplate.convertAndSend(RabbitMqConstants.WORKPHONE_CALLBACK_DX, null, workPhoneCallRecord);
        } catch (AmqpException e) {
            log.error("电销工作手机回调消息发送失败,msg:{}", JSON.toJSONString(workPhoneCallRecord), e);
        }
    }

    /**
     * 发送电销工作手机来电消息
     *
     * @param workPhoneCallInBackReq 消息体
     */
    public void sendDxWorkPhoneCallInMsg(WorkPhoneCallInBackReq workPhoneCallInBackReq) {
        try {
            log.info("电销工作手机来电消息开始发送[{}]", JSON.toJSONString(workPhoneCallInBackReq));
            rabbitTemplate.convertAndSend(RabbitMqConstants.WORKPHONE_CALLIN_DX, null, workPhoneCallInBackReq);
        } catch (AmqpException e) {
            log.error("电销工作手机来电消息发送失败,msg:{}", JSON.toJSONString(workPhoneCallInBackReq), e);
        }
    }

    /**
     * 发送电销工作手机来信消息
     *
     * @param newPhoneMsgEventReq 消息体
     */
    public void sendDxWorkPhoneSmsMsg(NewPhoneMsgEventReq newPhoneMsgEventReq) {
        try {
            log.info("电销工作手机来信消息开始发送[{}]", JSON.toJSONString(newPhoneMsgEventReq));
            rabbitTemplate.convertAndSend(RabbitMqConstants.WORKPHONE_SMS_DX, null, newPhoneMsgEventReq);
        } catch (AmqpException e) {
            log.error("电销工作手机来信消息发送失败,msg:{}", JSON.toJSONString(newPhoneMsgEventReq), e);
        }
    }

    /**
     * 发送电销工作手机录音上传消息
     *
     * @param workPhoneAudioResultMsg 消息体
     */
    public void sendDxWorkPhoneAudioUploadMsg(WorkPhoneAudioResultMsg workPhoneAudioResultMsg) {
        try {
            log.info("电销工作手机录音上传成功消息开始发送[{}]", JSON.toJSONString(workPhoneAudioResultMsg));
            rabbitTemplate.convertAndSend(RabbitMqConstants.WORKPHONE_AUDIO_UPLOAD_DX, null, workPhoneAudioResultMsg);
        } catch (AmqpException e) {
            log.error("电销工作手机录音上传成功消息发送失败,msg:{}", JSON.toJSONString(workPhoneAudioResultMsg), e);
        }
    }

    /**
     * 发送奥创通过change事件补偿的话务数据
     * 录音、应答时间、结束时间等数据
     * @param callRecordResultMsg 消息体
     */
    public void sendCallRecordChangeResultMsg(WorkPhoneCallRecordResultMsg callRecordResultMsg) {

        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.CALL_RECORD_CHANGE_RESULT_EXCHANGE, null, callRecordResultMsg);
        } catch (AmqpException e) {
            log.error("奥创Change补偿电话流水结果消息发送失败,msg:{}", JSON.toJSONString(callRecordResultMsg), e);
        }
    }
}
