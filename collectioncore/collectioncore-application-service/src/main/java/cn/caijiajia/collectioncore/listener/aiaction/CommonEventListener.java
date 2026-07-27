package cn.caijiajia.collectioncore.listener.aiaction;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.bizevent.mq.handler.EventHandler;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * 登录事件
 *
 * @author yaosongbing
 **/

@Component
public class CommonEventListener implements EventHandler {

    @Autowired
    private AiDecisionEventService aiDecisionEventService;

    @Override
    public void onEvent(EventMessage message) {
        aiDecisionEventService.eventExecute(message);
    }
}
