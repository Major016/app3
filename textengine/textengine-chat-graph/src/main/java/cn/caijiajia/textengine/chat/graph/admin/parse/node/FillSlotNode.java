package cn.caijiajia.textengine.chat.graph.admin.parse.node;

import cn.caijiajia.textengine.chat.graph.admin.parse.model.VariableDeclaration;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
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
 * 信息收集节点。
 * <p>
 * 对应 YAML 标签 !<fillSlot>，用于收集用户输入填充槽位。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FillSlotNode extends FlowNode {

    /** 信息字段声明列表 */
    private List<VariableDeclaration> slots;

    /** 收集提示语 */
    private String collectPrompt;

    /** 最大停留次数 */
    private Integer maxStayCount;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.FILL_SLOT;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // slots 必填且非空
        if (slots == null || slots.isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".slots",
                    nodeLabel() + "的slots不能为空"));
        } else {
            Set<String> slotNames = new HashSet<>();
            for (int i = 0; i < slots.size(); i++) {
                VariableDeclaration slot = slots.get(i);
                if (slot == null) {
                    continue;
                }

                // slots.name 唯一性校验
                String slotName = slot.getName();
                if (slotName != null && !slotNames.add(slotName)) {
                    errors.add(ValidationError.error(
                            path + ".slots[" + i + "].name",
                            nodeLabel() + "的slots中名称 '" + slotName + "' 重复"));
                }

                // slots.desc 必填
                String desc = slot.getDesc();
                if (desc == null || desc.trim().isEmpty()) {
                    errors.add(ValidationError.error(
                            path + ".slots[" + i + "].desc",
                            nodeLabel() + "的slots中desc不能为空"));
                }
            }
        }

        // collectPrompt 必填
        if (collectPrompt == null || collectPrompt.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".collectPrompt",
                    nodeLabel() + "的collectPrompt不能为空"));
        }

        // maxStayCount 校验
        if (maxStayCount != null && maxStayCount < 1) {
            errors.add(ValidationError.error(
                    path + ".maxStayCount",
                    nodeLabel() + "的maxStayCount必须 ≥ 1，当前为" + maxStayCount));
        }

        return errors;
    }

    @Override
    protected List<ValidationError> validateEdgeConstraint(
            FlowEdge edge, int index, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        // fillSlot 节点只能有 condition 边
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

        // 默认分支最多一条
        if (edges != null) {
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
        visitor.visitFillSlotNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("slots", slots);
        config.put("collectPrompt", collectPrompt);
        config.put("maxStayCount", maxStayCount);
        return config;
    }
}
