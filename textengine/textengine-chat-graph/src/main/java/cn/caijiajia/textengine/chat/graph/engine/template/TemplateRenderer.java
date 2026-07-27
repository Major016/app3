package cn.caijiajia.textengine.chat.graph.engine.template;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import com.googlecode.aviator.AviatorEvaluator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 模板渲染器。
 * <p>
 * 支持 {{source.path}} 变量路径和 {{seq.get(...)}} 等 Aviator 表达式模板替换。
 * 替换实际值来自于 VariableContext，通过 Aviator 执行环境解析。
 *
 * @author AI
 * @date 2026-05-09
 */
@Component
public class TemplateRenderer {

    /** 模板变量正则，匹配 {{...}} 形式。 */
    private static final Pattern TEMPLATE_PATTERN = Pattern.compile(Constants.LLM_TEMPLATE_PLACEHOLDER_REGEX);

    @Autowired
    private VariablePathResolver variablePathResolver;

    /**
     * 渲染模板文本，将 {{source.path}} 或 {{expression}} 替换为实际变量值。
     * <p>
     * 未解析到的变量占位符保持原样，不进行替换。
     * 表达式解析失败时按变量路径解析。
     *
     * @param template       模板文本，如 "您好，{{slot.userName}}，您的订单号是{{svc.orderService.output.orderId}}"
     * @param variableContext 变量上下文
     * @return 渲染后的文本
     */
    public String render(String template, VariableContext variableContext) {
        if (template == null || template.isEmpty()) {
            return template;
        }

        StringBuilder result = new StringBuilder();
        Matcher matcher = TEMPLATE_PATTERN.matcher(template);
        int lastEnd = 0;

        while (matcher.find()) {
            result.append(template, lastEnd, matcher.start());

            String ref = matcher.group(1).trim();
            Object value = resolveTemplateValue(ref, variableContext);
            if (value != null) {
                result.append(value);
            } else {
                result.append(matcher.group(0));
            }

            lastEnd = matcher.end();
        }

        result.append(template.substring(lastEnd));
        return result.toString();
    }

    /**
     * 解析模板占位符值。
     * <p>
     * 先按 Aviator 表达式解析，以支持 seq.get、count 等函数；表达式解析失败时
     * 再按 source.path 变量路径解析。
     *
     * @param ref             占位符内部表达式或变量路径
     * @param variableContext 变量上下文
     * @return 解析到的变量值，无法解析时返回 null
     */
    private Object resolveTemplateValue(String ref, VariableContext variableContext) {
        Object expressionValue = evaluateExpression(ref, variableContext);
        if (expressionValue != null) {
            return expressionValue;
        }
        if (variablePathResolver == null || variableContext == null) {
            return null;
        }
        return variablePathResolver.resolve(ref, variableContext);
    }

    /**
     * 执行 Aviator 表达式。
     *
     * @param expression      Aviator 表达式
     * @param variableContext 变量上下文
     * @return 表达式结果，执行失败或结果为 null 时返回 null
     */
    private Object evaluateExpression(String expression, VariableContext variableContext) {
        if (expression == null || expression.isEmpty() || variableContext == null) {
            return null;
        }
        try {
            return AviatorEvaluator.execute(expression, buildEnv(variableContext));
        } catch (RuntimeException runtimeException) {
            return null;
        }
    }

    /**
     * 构造 Aviator 表达式执行环境。
     *
     * @param variableContext 变量上下文
     * @return Aviator 执行环境
     */
    private Map<String, Object> buildEnv(VariableContext variableContext) {
        Map<String, Object> env = new HashMap<String, Object>();
        env.put(Constants.EXPR_VAR_VENDOR_PARAM, safeMap(variableContext.getVendorParams()));
        env.put(Constants.EXPR_VAR_SLOT, safeMap(variableContext.getSlotVariables()));
        env.put(Constants.EXPR_VAR_SVC, safeMap(variableContext.getSvcVariables()));
        return env;
    }

    /**
     * 返回非 null 的变量 Map，避免表达式环境缺少根变量。
     *
     * @param variables 原始变量 Map
     * @return 原始变量 Map 或空 Map
     */
    private Map<String, Object> safeMap(Map<String, Object> variables) {
        if (variables == null) {
            return Collections.emptyMap();
        }
        return variables;
    }
}
