package cn.caijiajia.collectionmeasure.application.producer;

import cn.caijiajia.collectionmeasure.domain.constant.RabbitMqConstants;
import cn.caijiajia.collectionmeasure.domain.message.PerformanceTaskCompleteMsg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 绩效任务完成消息生产者
 * <p>
 * 该类负责处理与绩效任务完成消息相关的业务逻辑，包括发送绩效任务完成消息等核心操作。
 * 使用了 Spring 的依赖注入机制，并通过 CjjRabbitTemplate 与 RabbitMQ 进行交互。
 * 线程安全：无状态 Bean，由 Spring 容器管理，适用于多线程环境。
 * </p>
 *
 * @author Vinson
 * @version 1.2.0
 * @since 2025-10-20
 *
 * @see PerformanceProducer
 * @see PerformanceTaskCompleteMsg
 * @see org.springframework.stereotype.Service
 *
 * @spring.bean.id performanceProducer
 */

@Slf4j
@Component
public class PerformanceProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送绩效任务完成消息
     * <p>
     * 该方法负责发送绩效任务完成消息到 RabbitMQ 队列。
     * </p>
     *
     * @param msg performanceTaskCompleteMsg 绩效任务完成消息体
     */
    public void sendPlanTaskCompletedMsg(PerformanceTaskCompleteMsg msg) {
        log.info("start,performanceTaskCompleteMsg:{}", msg);
        rabbitTemplate.convertAndSend(RabbitMqConstants.MEASURE_PLAN_SUCCESS, null, msg);
        log.info("end");
    }

}
