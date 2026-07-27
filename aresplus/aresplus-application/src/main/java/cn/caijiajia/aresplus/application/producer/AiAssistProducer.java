package cn.caijiajia.aresplus.application.producer;

import cn.caijiajia.aresplus.domain.bo.CaseStopMsg;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * AiAssistProducer
 */
@Component
public class AiAssistProducer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    /**
     * 发送消息的函数。
     * 该方法采用一个Map作为参数，封装了任务相关的各种信息，并据此发送消息。
     * @param taskInfo 包含任务信息的Map对象。键值对的形式提供了任务的各种参数，具体的键值含义根据使用场景定义。
     *                 该参数用于配置和传递消息发送过程所需的所有信息。
     * @return 无返回值。
     */
    public void sendMsg(Map<String,Object> taskInfo) {
        logger.info("start,taskInfo:{}", taskInfo);
        rabbitTemplate.convertAndSend(RabbitConstants.AI_ASSIST_EXECUTE_TASK_EXCHANGE, null, taskInfo);
        logger.info("end");
    }

    /**
     * 发送Ares通知消息
     *
     * @param noticeInfo 包含通知信息的Map对象，其中键值对代表通知的不同属性和其对应的值。
     *                   该参数用于定制通知的内容和目标等信息。
     * @return 无返回值
     */
    public void sendAresNoticeMsg(Map<String,Object> noticeInfo) {
        logger.info("start,sendAresNoticeMsg:{}", noticeInfo);
        rabbitTemplate.convertAndSend(RabbitConstants.AI_AIISIT_NOTICE_EXCHANGE, null, noticeInfo);
        logger.info("end");
    }

}
