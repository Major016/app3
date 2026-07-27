package cn.caijiajia.collectionmeasure.domain.constant;

/**
 * MQ 常量定义接口
 * <p>
 * 该类负责定义 MQ 相关的常量，包括交换机、队列、路由键等。
 * </p>
 *
 * @author Vinson
 * @version 1.2.0
 * @since 2025-10-20
 */
public interface RabbitMqConstants {

    /**
     * 绩效方案任务完成消息交换机
     */
    String MEASURE_PLAN_SUCCESS = "collectionmeasure.exchange.measurePlanSuccess";
}
