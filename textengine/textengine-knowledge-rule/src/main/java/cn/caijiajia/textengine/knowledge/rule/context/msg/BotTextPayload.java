package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人文本回复消息体
 *
 * @author chatbotflow
 * @since 2026-03-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotTextPayload {

    /** 回复文本 */
    private String content;

    /** 关联问题列表 */
    private List<String> relatedQuestion;
}
