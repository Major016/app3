package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordOssUrlMsg;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordResultMsg;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.service.CallRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * The type Work phone consumer.
 */
@Slf4j
@Component
public class WorkPhoneConsumer {

    @Autowired
    private CallRecordService callRecordService;
    @Autowired
    private SwitchConfigs switchConfigs;


    /**
     * Receive call record result msg.
     *
     * @param callRecordResultMsg the call record result msg
     */
    public void receiveCallRecordResultMsg(@Payload WorkPhoneCallRecordResultMsg callRecordResultMsg){
        //迁移开关
        Integer workPhoneCallRecordSwitch = switchConfigs.getWorkPhoneCallRecordSwitch();
        if (workPhoneCallRecordSwitch != 0) {
            log.info("迁移开关开启,消息由aresplus消费。callId:{}", callRecordResultMsg.getCallId());
            return;
        }
        callRecordService.completionWorkPhoneCallRecord(callRecordResultMsg);
    }

    /**
     * Update call record oss url.
     *
     * @param workPhoneCallRecordOssUrlMsg the work phone call record oss url msg
     */
    public void updateCallRecordOssUrl(@Payload WorkPhoneCallRecordOssUrlMsg workPhoneCallRecordOssUrlMsg){
        callRecordService.updateCallRecordOssUrl(workPhoneCallRecordOssUrlMsg);
    }
}
