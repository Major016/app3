package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.KeyWord;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotTextPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import cn.caijiajia.textengine.common.domain.Context;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 关键词匹配路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_KEY_WORD} 策略。
 * hengine 规则引擎命中关键词后，直接构建关键词命中结果，
 * answer 为空（由下游渠道根据 intentionId 自行处理）。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class KeyWordRouteHandler implements RouteHandler<KeyWord> {

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_KEY_WORD;
    }

    @Override
    public ProcessResult<?> handle(Context context, KeyWord payload) {
        log.info("[KeyWordRouteHandler] 关键词命中, keyword={}, sessionId={}", payload.getKeywordName(), context.getSessionId());
        return ProcessResult.builder()
                .answer(BotTextPayload.builder().content(payload.getAnswer()).build())
                .answerType(MessageType.BOT_TEXT.name())
                .intentionType(KnowledgeType.T_KEY_WORD.name())
                // 将命中的关键词名称作为 intentionId，供下游路由使用
                .intentionId(payload.getQaId())
                .build();
    }
}
