package cn.caijiajia.textengine.chat.graph.engine.context.trace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 对话历史。
 * <p>
 * 记录流程执行过程中的所有对话消息。
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationHistory {

    /** 对话轮次 */
    @Builder.Default
    private int turnCount = 0;

    /** 消息列表 */
    @Builder.Default
    private List<ConversationMessage> messages = new ArrayList<>();

    /**
     * 添加消息。
     *
     * @param message 对话消息
     */
    public void addMessage(ConversationMessage message) {
        messages.add(message);
    }

    /**
     * 增加轮次。
     */
    public void incrementTurn() {
        turnCount++;
    }
}
