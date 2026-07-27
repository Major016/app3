package cn.caijiajia.collectionengine.consumer;

import cn.caijiajia.collectionengine.bo.UserLoginMsg;
import cn.caijiajia.collectionengine.service.OverdueUserLoginMsgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserLoginConsumer {

    @Autowired
    private OverdueUserLoginMsgService overdueUserLoginMsgService;


    public void receiveUserLoginMsg(@Payload UserLoginMsg userLoginMsg){
        overdueUserLoginMsgService.compute(userLoginMsg);
    }
}
