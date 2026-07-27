package cn.caijiajia.textengine.chat.graph.admin.parse.edge;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 条件边。
 * <p>
 * 对应 YAML 标签 !<condition>，表示基于 Aviator 表达式条件跳转。
 * 当 expression 为空或 null 时，表示默认分支。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class ConditionEdge extends FlowEdge {

    /** 条件表达式（Aviator），为空时表示默认分支 */
    private String expression;

    @Override
    public FlowEdgeType getEdgeType() {
        return FlowEdgeType.CONDITION;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = super.validate(context);

        // 非默认分支必须配置合法的表达式
        if (!isDefaultBranch()) {
            try {
                AviatorEvaluator.compile(expression);
            } catch (Exception e) {
                log.debug("表达式编译失败: {}", expression, e);
                errors.add(ValidationError.error(
                        context.getCurrentPath() + ".expression",
                        "表达式编译失败: " + e.getMessage()));
            }
        }

        return errors;
    }

    /**
     * 判断是否为默认分支。
     * <p>
     * expression 为 null、空字符串或 "null" 时视为默认分支。
     *
     * @return true-默认分支，false-条件分支
     */
    public boolean isDefaultBranch() {
        if (expression == null) {
            return true;
        }
        if (expression instanceof String) {
            String exprStr = (String) expression;
            return exprStr.trim().isEmpty() || "null".equals(exprStr);
        }
        return false;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = super.toJson();
        // 始终包含 expression 字段（即使为 null）
        json.put("expression", expression);
        return json;
    }
}
