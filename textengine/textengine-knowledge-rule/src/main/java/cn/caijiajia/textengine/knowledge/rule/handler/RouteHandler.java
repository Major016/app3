package cn.caijiajia.textengine.knowledge.rule.handler;

import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.common.domain.Context;

/**
 * 路由处理器接口（策略模式）
 *
 * <p>每个实现类对应一种路由策略（{@link KnowledgeType}），
 * 由 Spring 自动注册到 {@code KnowledgeRuleExecutor} 的路由表中。
 * 新增路由策略时只需新增实现类，无需修改主流程（开闭原则）。</p>
 *
 * <p>调用链：</p>
 * <pre>
 * KnowledgeRuleExecutor.executeRuleFlow()
 *   └─→ routeHandlerMap.get(strategy).handle(context, payload)
 *         └─→ RouteHandler.handle()  ← 各策略实现
 * </pre>
 *
 * @param <T> 该策略对应的 payload 类型，与 {@link KnowledgeType#getPayloadClass()} 一致
 * @author claude
 * @since 2026-04-08
 */
public interface RouteHandler<T> {

    /**
     * 返回该 handler 处理的路由策略
     *
     * @return 路由策略枚举值
     */
    KnowledgeType getStrategy();

    /**
     * 执行路由对应的对话业务逻辑
     *
     * @param context 会话上下文
     * @param payload 路由决策携带的 payload，类型由 {@code T} 泛型决定；
     *                无需 payload 的策略（如 T_NO_ANSWER）传入 null
     * @return 处理结果
     */
    ProcessResult<?> handle(Context context, T payload);
}
