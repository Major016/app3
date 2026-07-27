package cn.caijiajia.textengine.knowledge.rule.context.knowledge;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 知识路由 payload 基类
 *
 * <p>提取各路由策略 payload（{@link KeyWord}、{@link MultiTerm}、
 * {@link QA}、{@link KgTreeQA}、{@link RecommendQuestion}）
 * 中共有的 {@code userInput} 字段，避免重复定义。</p>
 *
 * <p>子类需同时使用 {@code @SuperBuilder} 和 {@code @EqualsAndHashCode(callSuper = true)}，
 * 以确保 Lombok Builder 能正确继承父类字段。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class BaseKnowledge {

    /**
     * 用户当前轮次的输入文本
     */
    private String userInput;

    /**
     * 命中的知识点ID
     */
    private String qaId;
}
