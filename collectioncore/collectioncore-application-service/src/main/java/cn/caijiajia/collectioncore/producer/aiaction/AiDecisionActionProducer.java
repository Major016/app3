package cn.caijiajia.collectioncore.producer.aiaction;

import cn.caijiajia.collectioncore.domain.bo.aiaction.ManualDeductResultMsg;
import cn.caijiajia.collectioncore.producer.RabbitMqConstants;
import cn.caijiajia.kafka.api.AsyncCallbackFailed;
import cn.caijiajia.kafka.api.AsyncCallbackSuccessfully;
import cn.caijiajia.kafka.api.MQProducer;
import cn.caijiajia.kafka.api.Msg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.sysconfig.starter.annotation.DynamicValue;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ai策略动作kafka生产者
 *
 * @author yaosongbing
 **/
@Component
@Slf4j
public class AiDecisionActionProducer {

    @Autowired
    private MQProducer producer;

    @DynamicValue("${caijiajia.kafka.clusters.aiaction.clusterName}")
    private String clusterName;


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    /**
     * 异步发送消息
     *
     * @param msg                  msg
     * @param callbackSuccessfully 成功回调
     * @param callbackFailed       失败回调
     */
    public void sendAsync(Msg msg, AsyncCallbackSuccessfully callbackSuccessfully, AsyncCallbackFailed callbackFailed) {
        producer.sendAsync(clusterName, msg, callbackSuccessfully, callbackFailed);
    }


    /**
     * 扣款结果消息
     *
     * @param resultMsg 消息体
     */
    public void sendAiActionDeduction(ManualDeductResultMsg resultMsg) {
        try {
            log.info("[AiDecisionActionProducer][sendAiActionDeduction] resultMsg = {}", JSON.toJSONString(resultMsg));
            rabbitTemplate.convertAndSend(RabbitMqConstants.AI_ACTION_DEDUCTION_RESULT, null, resultMsg, resultMsg.getDelayMillis());
        } catch (AmqpException e) {
            log.error("[AiDecisionActionProducer][sendAiActionDeduction] resultMsg = {}", JSON.toJSONString(resultMsg), e);
        }
    }


}
