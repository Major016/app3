package cn.caijiajia.textengine.knowledge.rule.context.msg;

import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人出站消息通用封装
 *
 * <p>使用泛型 {@code T} 承载不同类型的消息体（如
 * {@link BotTextPayload}、{@link BotOptionsPayload}、{@link BotFormPayload} 等），
 * {@code messageType} 对应 {@link MessageType}
 * 枚举名，用于客户端识别并渲染具体消息形态。</p>
 *
 * @param <T> 消息详情类型，与 {@code messageType} 枚举绑定的 Payload Class 对应
 * @author chatbotflow
 * @since 2026-04-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BotMessage<T> {

    /**
     * 消息类型，取值见 {@link MessageType} 枚举名，
     * 例如 {@code BOT_TEXT}、{@code BOT_OPTIONS}、{@code BOT_FORM} 等
     */
    private String messageType;

    /** 消息详情，与 {@code messageType} 对应的具体 Payload 对象 */
    private T messageDetail;

    /**
     * 消息ID
     */
    private String messageId;
}
