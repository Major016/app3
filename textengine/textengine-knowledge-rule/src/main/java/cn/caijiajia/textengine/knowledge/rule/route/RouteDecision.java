package cn.caijiajia.textengine.knowledge.rule.route;

import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 路由决策对象
 * <p>前置路由层 routeStrategy 方法的返回值，包含路由策略及上下文数据，
 * 供执行层根据策略调用对应处理方法。</p>
 *
 * @param <T> the parameter of the class
 * @author claude
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDecision<T> {

    /**
     * 路由策略
     */
    private KnowledgeType knowledgeType;

    /**
     * 路由结果
     */
    private T result;
}
