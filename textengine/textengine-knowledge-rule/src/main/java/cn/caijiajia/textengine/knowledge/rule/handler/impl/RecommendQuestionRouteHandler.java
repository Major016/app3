package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.RecommendQuestion;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotRecommendQuestionPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.common.domain.Context;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 猜你想问路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_RECOMMEND_QUESTION} 策略。</p>
 * <p>当知识召回匹配度介于阈值 A 和 B 之间时进入此模式：
 * 取召回的前 topK 知识点构建"猜你想问"选项列表返回给用户。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class RecommendQuestionRouteHandler implements RouteHandler<RecommendQuestion> {

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_RECOMMEND_QUESTION;
    }

    @Override
    public ProcessResult<?> handle(Context context, RecommendQuestion recommendQuestion) {
        log.info("[RecommendQuestionRouteHandler] 进入猜你想问模式, sessionId={}", context.getSessionId());
        return ProcessResult.builder()
                .answer(BotRecommendQuestionPayload.builder()
                        .questions(recommendQuestion.getQuestions())
                        .guideText("您可能想问：")
                        .build())
                .answerType(MessageType.BOT_RECOMMEND_QUESTION.name())
                .intentionType(KnowledgeType.T_RECOMMEND_QUESTION.name())
                .build();
    }
}
