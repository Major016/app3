package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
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
 * 返回节点。
 * <p>
 * 对应 YAML 标签 !<return>，表示流程结束并输出变量。
 * 不允许有出边。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnNode extends FlowNode {

    /** 输出变量列表 */
    private List<OutputMapping> outputs;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.RETURN;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // outputs 校验
        if (outputs != null) {
            Set<String> outputNames = new HashSet<>();
            for (int i = 0; i < outputs.size(); i++) {
                OutputMapping output = outputs.get(i);
                if (output == null) {
                    continue;
                }

                // outputs.name 唯一性校验
                String outputName = output.getName();
                if (outputName != null && !outputNames.add(outputName)) {
                    errors.add(ValidationError.error(
                            path + ".outputs[" + i + "].name",
                            nodeLabel() + "的outputs中名称 '" + outputName + "' 重复"));
                }

                // outputs.from 必填
                String from = output.getFrom();
                if (from == null || from.trim().isEmpty()) {
                    errors.add(ValidationError.error(
                            path + ".outputs[" + i + "].from",
                            nodeLabel() + "的outputs中from必填"));
                }
            }
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);

        // return 节点不允许有出边
        if (edges != null && !edges.isEmpty()) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges",
                    nodeLabel() + "不允许有出边"));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitReturnNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("outputs", outputs);
        return config;
    }
}
