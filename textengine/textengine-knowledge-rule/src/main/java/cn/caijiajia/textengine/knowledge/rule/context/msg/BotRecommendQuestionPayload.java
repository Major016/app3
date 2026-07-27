package cn.caijiajia.textengine.knowledge.rule.context.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 机器人猜你想问回复消息体
 * <p>
 * 展示推荐问题列表，用户点击后自动发送对应问题。
 *
 * @author chatbotflow
 * @since 2026-03-24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BotRecommendQuestionPayload {

    /** 引导文案（如"猜你想问："） */
    private String guideText;

    /** 推荐问题列表 */
    private List<String> questions;
}
