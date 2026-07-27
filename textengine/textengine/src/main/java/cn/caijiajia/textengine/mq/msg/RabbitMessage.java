package cn.caijiajia.textengine.mq.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RabbitMessage
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RabbitMessage {
    /**
     * 交换机key
     */
    private String exchange;

    /**
     * 路由key
     */
    private String routingKey;

    /**
     * 消息体
     */
    private Object body;

    /**
     * 消息延迟时间
     */
    private Long delayMillis;

}
