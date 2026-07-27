package cn.caijiajia.textengine.chat.graph.engine.context.node;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 机器人回复节点上下文。
 * <p>
 * 存储 reply 节点执行过程中产生的中间状态：
 * - 话术渲染结果
 * - 意图分类结果
 * - 回复模式（追问/收口）
 *
 * @author AI
 * @date 2026-05-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ReplyNodeContext extends BaseNodeContext {

    /** 回复模式: followUp-追问 / final-收口话术 */
    private String replyMode;

    /** 渲染后的回复文本 */
    private String renderedReply;

    /** 意图分类结果（命中的出边 label） */
    private String classifiedIntentLabel;
}
