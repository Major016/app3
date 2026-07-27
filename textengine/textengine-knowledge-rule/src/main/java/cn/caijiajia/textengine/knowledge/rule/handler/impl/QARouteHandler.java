package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.QA;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotTextPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.dto.QAAnswerResult;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.common.domain.Context;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 知识问答路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_QA} 策略。</p>
 * <p>当知识召回匹配度高于阈值 B 且知识类型为 QA 时进入此模式，
 * 从知识库查询对应问答答案返回。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class QARouteHandler implements RouteHandler<QA> {

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_QA;
    }

    @Override
    public ProcessResult<?> handle(Context context, QA payload) {
        log.info("[QARouteHandler] 查询知识问答答案, qaId={}, sessionId={}", payload.getQaId(), context.getSessionId());
        return ProcessResult.builder()
                .answer(BotTextPayload.builder()
                        .content(payload.getAnswer())
                        .relatedQuestion(payload.getRelatedQuestion())
                        .build())
                .answerType(MessageType.BOT_TEXT.name())
                .intentionType(KnowledgeType.T_QA.name())
                .intentionId(payload.getQaId())
                .build();
    }
}
