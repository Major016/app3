package cn.caijiajia.collectioncore.listener.aiaction;

import cn.caijiajia.collectioncore.config.configuration.AiDecisionActionConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.service.aiaction.AiDecisionActionFactory;
import cn.caijiajia.collectioncore.service.aiaction.executor.AiDecisionActionExecutor;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import cn.caijiajia.sysconfig.starter.annotation.DynamicValue;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * ai策略动作kafka消息消费
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class AiDecisionActionListener implements ApplicationRunner {


    @Autowired
    private MQConsumerFactory mqConsumerFactory;


    @Autowired
    private Configs configs;

    @Autowired
    private AiDecisionActionFactory aiDecisionActionFactory;


    @DynamicValue("${caijiajia.kafka.clusters.aiaction.clusterName}")
    private String clusterName;


    @DynamicValue("${collectioncore.ai.decision.action.groupId:ai_decision_action_group}")
    private String groupId;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        Map<String, AiDecisionActionConfig.ActionDispatcherData> actionDispatcherDataMap = configs.getAiDecisionActionConfig().getActionDispatcherData();

        if (MapUtils.isEmpty(actionDispatcherDataMap)) {
            return;
        }

        try {
            actionDispatcherDataMap.values()
                    .forEach(actionDispatcherData -> {
                        try {
                            mqConsumerFactory.buildMQAutoConsumer(clusterName, actionDispatcherData.getTopic(), groupId, msg -> {
                                try {
                                    // 1.处理业务消息
                                    // 2.返回消费结果 true：消费成功 false：消费失败，会重试3次。
                                    ActionExecuteRecord actionExecuteRecord = JSON.parseObject(msg.getValue(), ActionExecuteRecord.class);
                                    AiDecisionActionExecutor aiDecisionActionExecutor = aiDecisionActionFactory.getAiDecisionActionExecutor(actionExecuteRecord.getActionType());
                                    aiDecisionActionExecutor.execute(actionExecuteRecord);
                                } catch (Exception e) {
                                    log.error("[AiDecisionActionListener][consume][AiDecisionActionExecutor] Exception.  actionExecuteRecord = {}", JSON.toJSONString(msg), e);
                                }
                                return true;
                            });
                        } catch (Exception e) {
                            log.error("[AiDecisionActionListener][buildMQAutoConsumer] Exception.", e);
                        }

                    });
        } catch (Exception e) {
            log.warn("[AiDecisionActionListener][run] Exception.", e);
        }

    }
}
