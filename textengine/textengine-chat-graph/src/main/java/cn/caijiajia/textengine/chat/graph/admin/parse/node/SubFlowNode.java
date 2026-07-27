package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.ParamBinding;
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
 * 子流程调用节点。
 * <p>
 * 对应 YAML 标签 !<subFlow>，用于调用另一个流程。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SubFlowNode extends FlowNode {

    /** 子流程编码 */
    private String subFlowCode;

    /** 子流程入参映射列表 */
    private List<ParamBinding> inputsMapping;

    /** 子流程输出槽位列表（子流程返回给父流程的变量） */
    private List<VariableDeclaration> outputSlots;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.SUB_FLOW;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // subFlowCode 必填
        if (subFlowCode == null || subFlowCode.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".subFlowCode",
                    nodeLabel() + "的subFlowCode不能为空"));
        }

        // inputsMapping 校验
        if (inputsMapping != null) {
            Set<String> mappingNames = new HashSet<>();
            for (int i = 0; i < inputsMapping.size(); i++) {
                ParamBinding mapping = inputsMapping.get(i);
                if (mapping == null) {
                    continue;
                }

                // inputsMapping.name 唯一性校验
                String mappingName = mapping.getName();
                if (mappingName != null && !mappingNames.add(mappingName)) {
                    errors.add(ValidationError.error(
                            path + ".inputsMapping[" + i + "].name",
                            nodeLabel() + "的inputsMapping中名称 '" + mappingName + "' 重复"));
                }

                String mode = mapping.getMode();
                if (mode == null) {
                    continue;
                }

                if ("ref".equals(mode)) {
                    String from = mapping.getFrom();
                    if (from == null || from.trim().isEmpty()) {
                        errors.add(ValidationError.error(
                                path + ".inputsMapping[" + i + "].from",
                                nodeLabel() + "的映射mode为'ref'时from必填"));
                    }
                } else if ("literal".equals(mode)) {
                    String value = mapping.getValue();
                    if (value == null || value.trim().isEmpty()) {
                        errors.add(ValidationError.error(
                                path + ".inputsMapping[" + i + "].value",
                                nodeLabel() + "的映射mode为'literal'时value必填"));
                    }
                }
            }
        }

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // subFlow 节点只能有 condition 边
        if (!(edge instanceof ConditionEdge)) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges[" + index + "]",
                    nodeLabel() + "的边必须为condition类型，当前为'" + edge.getEdgeType().getCode() + "'"));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitSubFlowNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("subFlowCode", subFlowCode);
        config.put("inputsMapping", inputsMapping);
        config.put("outputSlots", outputSlots);
        return config;
    }
}
