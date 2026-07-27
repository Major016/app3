package cn.caijiajia.collectioncore.producer;

import cn.caijiajia.collectioncore.domain.bo.AiTaskRecordStandardsChangeBo;
import cn.caijiajia.collectioncore.domain.bo.AiTaskRecordStatusChangeBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * AI陪练机器人消息生产者
 *
 * @author sukailiang
 * @date 2025/11/04
 */
@Component
@Slf4j
public class AiBotProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送任务明细状态变更消息
     *
     * @param statusChangeBo 状态变更消息体
     */
    public void sendStatusChangeMsg(AiTaskRecordStatusChangeBo statusChangeBo) {
        try {
            log.info("发送AI陪练机器人任务明细状态变更消息, taskRecordNo={}, uid={}, status={}",
                    statusChangeBo.getTaskRecordNo(), statusChangeBo.getUid(), statusChangeBo.getStatus());
            rabbitTemplate.convertAndSend(RabbitMqConstants.AIBOT_STATUS_CHANGE, null, statusChangeBo);
        } catch (AmqpException e) {
            log.error("AI陪练机器人任务明细状态变更消息发送异常, body:{}", JSON.toJSONString(statusChangeBo), e);
        }
    }

    /**
     * 发送任务明细达标情况变更消息
     *
     * @param standardsChangeBo 达标情况变更消息体
     */
    public void sendStandardsChangeMsg(AiTaskRecordStandardsChangeBo standardsChangeBo) {
        try {
            log.info("发送AI陪练机器人任务明细达标情况变更消息, taskRecordNo={}, uid={}, standardStatus={}",
                    standardsChangeBo.getTaskRecordNo(), standardsChangeBo.getUid(), standardsChangeBo.getStandardStatus());
            rabbitTemplate.convertAndSend(RabbitMqConstants.AIBOT_IS_STANDARDS_CHANGE, null, standardsChangeBo);
        } catch (AmqpException e) {
            log.error("AI陪练机器人任务明细达标情况变更消息发送异常, body:{}", JSON.toJSONString(standardsChangeBo), e);
        }
    }

    /**
     * 批量发送任务暂停消息
     *
     * @param recordNos 任务明细流水号列表
     */
    public void sendTaskPauseMsgBatch(List<String> recordNos) {
        try {
            log.info("批量发送AI陪练机器人任务暂停消息, recordNos={}, 数量={}", recordNos, recordNos.size());
            rabbitTemplate.convertAndSend(RabbitMqConstants.AIBOT_TASK_PAUSE, null, recordNos);
        } catch (AmqpException e) {
            log.error("AI陪练机器人任务暂停消息批量发送异常, recordNos:{}", JSON.toJSONString(recordNos), e);
        }
    }

    /**
     * 批量发送任务重启消息
     *
     * @param recordNos 任务明细流水号列表
     */
    public void sendTaskRestartMsgBatch(List<String> recordNos) {
        try {
            log.info("批量发送AI陪练机器人任务重启消息, recordNos={}, 数量={}", recordNos, recordNos.size());
            rabbitTemplate.convertAndSend(RabbitMqConstants.AIBOT_TASK_RESTART, null, recordNos);
        } catch (AmqpException e) {
            log.error("AI陪练机器人任务重启消息批量发送异常, recordNos:{}", JSON.toJSONString(recordNos), e);
        }
    }
}
