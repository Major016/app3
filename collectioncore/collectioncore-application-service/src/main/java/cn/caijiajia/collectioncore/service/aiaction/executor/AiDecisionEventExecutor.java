package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.bizevent.bo.EventMessage;

/**
 * ai策略事件执行器
 *
 * @author yaosongbing
 **/
public interface AiDecisionEventExecutor {

    /**
     * 执行事件
     *
     * @param message 事件消息
     */
    void execute(EventMessage message);


    /**
     * 事件类型
     *
     * @return 事件类型
     * @see cn.caijiajia.collectioncore.domain.enums.aiaction.AiDecisionEventType
     */
    String eventType();
}
