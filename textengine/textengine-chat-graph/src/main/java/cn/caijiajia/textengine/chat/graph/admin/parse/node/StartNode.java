package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.DirectEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.validation.ValidationContext;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 开始节点。
 * <p>
 * 对应 YAML 标签 !<start>，表示流程的起始节点。
 * 每个流程有且仅有一个 start 节点。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StartNode extends FlowNode {

    /** 流程入参声明列表 */
    private List<VariableDeclaration> inputs;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.START;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // inputs 校验
        if (inputs != null) {
            Set<String> names = new HashSet<>();
            for (int i = 0; i < inputs.size(); i++) {
                VariableDeclaration input = inputs.get(i);
                if (input == null) {
                    continue;
                }
                String inputName = input.getName();

                // inputs.name 唯一性校验
                if (inputName != null && !names.add(inputName)) {
                    errors.add(ValidationError.error(
                            path + ".inputs[" + i + "].name",
                            nodeLabel() + "的inputs中名称 '" + inputName + "' 重复"));
                }

                // inputs.type 必填校验
                String inputType = input.getType();
                if (inputType == null || inputType.trim().isEmpty()) {
                    errors.add(ValidationError.error(
                            path + ".inputs[" + i + "].type",
                            nodeLabel() + "的inputs中type必须显式声明"));
                }
            }
        }

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // start 节点只能有 direct 边
        if (!(edge instanceof DirectEdge)) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges[" + index + "]",
                    nodeLabel() + "的边必须为direct类型，当前为'" + edge.getEdgeType().getCode() + "'"));
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);
        String path = context.getCurrentPath();

        // start 节点必须有且仅有一条 direct 边
        long directCount = edges == null ? 0 :
                edges.stream().filter(e -> e instanceof DirectEdge).count();

        if (directCount == 0) {
            errors.add(ValidationError.error(
                    path + ".edges",
                    nodeLabel() + "缺少必需的direct边"));
        } else if (directCount > 1) {
            errors.add(ValidationError.error(
                    path + ".edges",
                    nodeLabel() + "的direct边超过一条，当前有" + directCount + "条"));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitStartNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("inputs", inputs);
        return config;
    }
}
