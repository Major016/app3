package cn.caijiajia.aresplus.application.service.callback.notary;

import cn.caijiajia.aresplus.dto.model.NotarySignStatusCallbackReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author admin
 */
@Service
@Slf4j
public class SignStatusEventImpl implements NotaryCallBackEvent{

    @Override
    public void deal(String messageBody) {
        log.info("速猿签署状态回调messageBody:{}",messageBody);
        NotarySignStatusCallbackReq notarySignStatusCallbackReq = JSON.parseObject(messageBody, NotarySignStatusCallbackReq.class);
        log.info("速猿签署状态回调notarySignStatusCallbackReq:{}",JSON.toJSONString(notarySignStatusCallbackReq));
        //TODO 速猿签署状态业务处理
    }
}
