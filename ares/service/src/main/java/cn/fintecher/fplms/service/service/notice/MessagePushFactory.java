package cn.fintecher.fplms.service.service.notice;

import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.service.enums.PushTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class MessagePushFactory {

    @Autowired
    private WssPushStrategy wssPushStrategy;
    public  MessagePushStrategy createPushStrategy(Long userId) {

        return wssPushStrategy;
    }

}
