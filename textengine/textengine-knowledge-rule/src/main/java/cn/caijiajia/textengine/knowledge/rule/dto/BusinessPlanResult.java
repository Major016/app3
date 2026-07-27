package cn.caijiajia.textengine.knowledge.rule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 经营计划执行结果
 *
 * <p>当知识召回匹配度高于 B 值且知识类型为 MULTI，或多轮重入时，
 * 调用经营计划接口执行多轮对话逻辑。</p>
 * @param <T> the parameter of the class
 * @author claude
 * @since 2026-04-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessPlanResult<T> {

    /** 消息详情，与 {@code messageType} 对应的具体 Payload 对象 */
    private T answer;

    /**
     * 回答类型
     */
    private String answerType;

    /**
     * 经营计划ID (flow_key)
     */
    private String flowKey;

    /**
     * 经营计划流水 (flow_serial)
     */
    private String flowSerial;

    /**
     * 经营计划输入项 (facts)
     */
    private Map<String, Object> facts;

    /**
     * 是否需要重新执行
     * 当 ordersList 数量仅为 1 条时，设为 true，由上层触发重新执行
     */
    private boolean needRetry;
}
