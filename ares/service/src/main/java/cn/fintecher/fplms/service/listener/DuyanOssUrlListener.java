package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.service.dto.DuyanOssUrlDTO;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.CallRecordService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import java.nio.charset.Charset;
@Component
@Slf4j
public class DuyanOssUrlListener implements MessageListener {

    @Autowired
    private CallRecordService callRecordService;
    @Autowired
    private PlcCallRecordReposittory callRecordReposittory;
    @Override
    public void onMessage(Message message) {

        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        log.info("度言录音地址回调：{}", messageBody);
        DuyanOssUrlDTO duyanOssUrl = JSONObject.parseObject(messageBody, DuyanOssUrlDTO.class);
        PlcCallRecord plcCallRecord = callRecordReposittory.findByCallUuid(duyanOssUrl.getCallUuid());
        if(plcCallRecord==null){
            log.warn("DuyanOssUrlListener calluuid is null :{}",duyanOssUrl);
            return;
        }
        plcCallRecord.setRecordFileUrl(duyanOssUrl.getShOssUrl());
        callRecordReposittory.save(plcCallRecord);
        callRecordService.sendMqByRecordFileUrlCallBack(plcCallRecord, CallServiceType.DUYAN.getCode());
        
    }
}
