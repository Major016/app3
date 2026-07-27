package cn.caijiajia.textengine.chat.graph.engine.expression;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledCondition;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Expression;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 条件表达式求值器。
 * 基于 Aviator 表达式引擎，支持 vendorParam / slot / svc 三类变量注入。
 *
 * @author AI
 * @date 2026-05-08
 */
@Component
public class ConditionExpressionEvaluator {

    /** 根变量 vendorParam。 */
    private static final String VENDOR_PARAM_KEY = Constants.EXPR_VAR_VENDOR_PARAM;

    /** 根变量 slot。 */
    private static final String SLOT_KEY = Constants.EXPR_VAR_SLOT;

    /** 根变量 svc。 */
    private static final String SVC_KEY = Constants.EXPR_VAR_SVC;

    /**
     * 编译条件表达式。
     *
     * @param expression 条件表达式
     * @return 编译后的条件表达式
     */
    public CompiledCondition compileCondition(String expression) {
        CompiledCondition condition = new CompiledCondition();
        condition.setExpression(expression);
        if (expression == null || expression.trim().isEmpty() || "null".equals(expression.trim())) {
            condition.setDefaultCondition(true);
            return condition;
        }
        condition.setCompiledExpression(AviatorEvaluator.compile(expression, true));
        return condition;
    }

    /**
     * 执行条件表达式。
     *
     * @param condition 编译后的条件表达式
     * @param variableContext 变量上下文
     * @return 条件是否命中
     */
    public boolean evaluate(CompiledCondition condition, VariableContext variableContext) {
        if (condition == null) {
            return false;
        }
        if (condition.isDefaultCondition()) {
            return true;
        }
        Object result = condition.getCompiledExpression().execute(buildEnv(variableContext));
        if (!(result instanceof Boolean)) {
            throw new IllegalArgumentException(
                    "Condition expression must return boolean: " + condition.getExpression());
        }
        return (Boolean) result;
    }

    /**
     * 编译条件表达式，保留给过渡调用方使用。
     *
     * @param expression 条件表达式
     * @return Aviator 编译表达式
     */
    public Expression compile(String expression) {
        return compileCondition(expression).getCompiledExpression();
    }

    /**
     * 执行原始条件表达式，保留给过渡调用方使用。
     *
     * @param expression 条件表达式
     * @param variableContext 变量上下文
     * @return 条件是否命中
     */
    public boolean evaluate(String expression, VariableContext variableContext) {
        return evaluate(compileCondition(expression), variableContext);
    }

    /**
     * 构造 Aviator 表达式执行环境。
     *
     * @param variableContext 变量上下文
     * @return Aviator 执行环境
     */
    private Map<String, Object> buildEnv(VariableContext variableContext) {
        Map<String, Object> env = new HashMap<String, Object>();
        env.put(VENDOR_PARAM_KEY, variableContext.getVendorParams());
        env.put(SLOT_KEY, variableContext.getSlotVariables());
        env.put(SVC_KEY, variableContext.getSvcVariables());
        return env;
    }
}
