package cn.caijiajia.textengine.common.log.detail;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 机器人回复日志详情。
 * <p>
 * 对应事件类型 {@code BOT_REPLY}。
 *
 * @author AI
 * @since 2026-05-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotReplyDetail extends FlowLogDetail {

    private static final long serialVersionUID = 1L;

    /**
     * 机器人回复文本。
     */
    private String botReply;

    /**
     * 回复模式。
     */
    private String replyMode;
}
