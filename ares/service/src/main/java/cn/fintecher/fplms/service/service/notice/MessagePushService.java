package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.common.model.WebSocketMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessagePushService {
    @Autowired
    private WssPushStrategy wssPushStrategy;

    public void pushMsg(Long userId, WebSocketMessage message){
//        MessagePushFactory factory = new MessagePushFactory();
//        MessagePushStrategy strategy = factory.createPushStrategy(userId);
        wssPushStrategy.push(userId, message);
    }
}
