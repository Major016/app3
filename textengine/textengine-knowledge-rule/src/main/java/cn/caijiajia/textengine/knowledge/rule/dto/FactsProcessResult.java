package cn.caijiajia.textengine.knowledge.rule.dto;

import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 解析答案结果
 *
 * <p>封装 {@code MultiTermRouteHandler#parseAnswer} 方法的返回值，
 * 包含回答内容和内容筛选模式下的唯一结果标识。</p>
 *
 * @param <T> the parameter of the class
 * @author claude
 * @since 2026-04-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FactsProcessResult<T> {

    /**
     * 消息类型，取值见 {@link MessageType} 枚举名，
     * 例如 {@code BOT_TEXT}、{@code BOT_OPTIONS}、{@code BOT_FORM} 等
     */
    private String answerType;

    /** 消息详情，与 {@code messageType} 对应的具体 Payload 对象 */
    private T answer;

    /**
     * 需要重试
     */
    private boolean needRetry;
}
