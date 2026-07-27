package cn.caijiajia.textengine.chat.graph.engine.expression;

import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 条件表达式求值器单元测试。
 *
 * @author TextEngine
 * @since 1.0
 */
public class ConditionExpressionEvaluatorTest {

    /** 条件表达式求值器。 */
    private final ConditionExpressionEvaluator evaluator = new ConditionExpressionEvaluator();

    /**
     * 验证 Aviator 表达式可以读取 slot 根变量。
     */
    @Test
    public void evaluateShouldReadSlotVariables() {
        CompiledCondition condition = evaluator.compileCondition("slot.age >= 18");
        VariableContext context = variableContext(
                Collections.singletonMap("age", 20),
                Collections.<String, Object>emptyMap(),
                Collections.<String, Object>emptyMap());

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 验证 Aviator 表达式可以读取 vendorParam 和 svc 根变量。
     */
    @Test
    public void evaluateShouldReadVendorParamAndSvcVariables() {
        CompiledCondition condition = evaluator.compileCondition(
                "vendorParam.channel == 'app' && svc.order.status == 'PAID'");
        Map<String, Object> vendorParam =
                Collections.<String, Object>singletonMap("channel", "app");
        Map<String, Object> order =
                Collections.<String, Object>singletonMap("status", "PAID");
        Map<String, Object> svc = Collections.<String, Object>singletonMap("order", order);
        VariableContext context = variableContext(
                Collections.<String, Object>emptyMap(), svc, vendorParam);

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 验证空表达式被识别为默认条件。
     */
    @Test
    public void compileConditionShouldTreatBlankExpressionAsDefault() {
        CompiledCondition condition = evaluator.compileCondition(" ");

        Assert.assertTrue(condition.isDefaultCondition());
        Assert.assertNull(condition.getCompiledExpression());
    }

    /**
     * 验证 null 表达式被识别为默认条件。
     */
    @Test
    public void compileConditionShouldTreatNullExpressionAsDefault() {
        CompiledCondition condition = evaluator.compileCondition(null);

        Assert.assertTrue(condition.isDefaultCondition());
        Assert.assertNull(condition.getCompiledExpression());
    }

    /**
     * 验证默认条件求值返回 true。
     */
    @Test
    public void evaluateShouldReturnTrueForDefaultCondition() {
        CompiledCondition condition = evaluator.compileCondition(null);
        VariableContext context = variableContext(
                Collections.<String, Object>emptyMap(),
                Collections.<String, Object>emptyMap(),
                Collections.<String, Object>emptyMap());

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 验证条件不满足时返回 false。
     */
    @Test
    public void evaluateShouldReturnFalseWhenConditionNotMet() {
        CompiledCondition condition = evaluator.compileCondition("slot.age >= 18");
        VariableContext context = variableContext(
                Collections.singletonMap("age", 10),
                Collections.<String, Object>emptyMap(),
                Collections.<String, Object>emptyMap());

        Assert.assertFalse(evaluator.evaluate(condition, context));
    }

    /**
     * 验证嵌套属性访问正确工作。
     */
    @Test
    public void evaluateShouldAccessNestedProperties() {
        CompiledCondition condition = evaluator.compileCondition(
                "slot.order.status == 'OPEN'");
        Map<String, Object> order =
                Collections.<String, Object>singletonMap("status", "OPEN");
        Map<String, Object> slot =
                Collections.<String, Object>singletonMap("order", order);
        VariableContext context = variableContext(
                slot, Collections.<String, Object>emptyMap(),
                Collections.<String, Object>emptyMap());

        Assert.assertTrue(evaluator.evaluate(condition, context));
    }

    /**
     * 构造变量上下文。
     *
     * @param slot 槽位变量
     * @param svc 服务变量
     * @param vendorParam 厂商入参
     * @return 变量上下文
     */
    private VariableContext variableContext(Map<String, Object> slot,
                                            Map<String, Object> svc,
                                            Map<String, Object> vendorParam) {
        ExecutionFrame frame = ExecutionFrame.builder()
                .slotVariables(new HashMap<String, Object>(slot))
                .svcVariables(new HashMap<String, Object>(svc))
                .vendorParams(new HashMap<String, Object>(vendorParam))
                .build();
        ArrayDeque<ExecutionFrame> stack = new ArrayDeque<ExecutionFrame>();
        stack.addLast(frame);
        return new VariableContext(stack);
    }
}
