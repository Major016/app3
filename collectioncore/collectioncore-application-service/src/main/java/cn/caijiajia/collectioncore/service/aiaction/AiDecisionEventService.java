package cn.caijiajia.collectioncore.service.aiaction;

import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.service.aiaction.executor.AiDecisionEventExecutor;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ai策略事件服务类
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class AiDecisionEventService {



    @Resource
    private AiDecisionActionFactory aiDecisionActionFactory;

    @Autowired
    private SwitchConfigs switchConfigs;


    /**
     * ai策略事件处理，用户事件 + 动作结果事件
     *
     * @param message 事件消息
     */
    public void eventExecute(EventMessage message) {

        try {
            if (!Boolean.TRUE.equals(switchConfigs.getAiDecisionCallbackExecuteEventSwitch())) {
                log.info("[AiDecisionEventService][eventExecute]小脑回调执行动作开关关闭");
                return;
            }
            AiDecisionEventExecutor aiDecisionEventExecutor = aiDecisionActionFactory.getAiDecisionEventExecutor(message.getEventCode());
            aiDecisionEventExecutor.execute(message);
        } catch (Exception e) {
            log.error("[AiDecisionEventService][eventExecute] message = {}", JSON.toJSONString(message), e);
        }
    }
}
