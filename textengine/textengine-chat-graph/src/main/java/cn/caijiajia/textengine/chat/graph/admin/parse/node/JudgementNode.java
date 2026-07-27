package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 判断节点。
 * <p>
 * 对应 YAML 标签 !<judgement>，用于基于条件表达式分支跳转。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JudgementNode extends FlowNode {

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.JUDGEMENT;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // judgement 节点只能有 condition 边
        if (!(edge instanceof ConditionEdge)) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges[" + index + "]",
                    nodeLabel() + "的边必须为condition类型，当前为'" + edge.getEdgeType().getCode() + "'"));
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);
        String path = context.getCurrentPath();

        // 必须有 condition 边
        if (edges == null || edges.isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".edges",
                    nodeLabel() + "缺少必需的condition边"));
        } else {
            // 默认分支最多一条
            long defaultCount = edges.stream()
                    .filter(e -> e instanceof ConditionEdge)
                    .map(e -> (ConditionEdge) e)
                    .filter(ConditionEdge::isDefaultBranch)
                    .count();

            if (defaultCount > 1) {
                errors.add(ValidationError.error(
                        path + ".edges",
                        nodeLabel() + "的默认分支最多一条，当前有" + defaultCount + "条"));
            }
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitJudgementNode(this);
    }

    @Override
    public JSONObject toConfig() {
        return new JSONObject();
    }
}
