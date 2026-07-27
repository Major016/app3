package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.common.bo.PredictCallPushCaseResultMsg;
import cn.fintecher.fplms.service.service.PredictCallCommonInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PredictCallConsumer {

    @Autowired
    private PredictCallCommonInfoService predictCallCommonInfoService;

    public void receivePredictCallResultMsg(@Payload PredictCallPushCaseResultMsg predictCallPushCaseResultMsg){
        predictCallCommonInfoService.receivePredictCallResultMsg(predictCallPushCaseResultMsg);
    }
}
