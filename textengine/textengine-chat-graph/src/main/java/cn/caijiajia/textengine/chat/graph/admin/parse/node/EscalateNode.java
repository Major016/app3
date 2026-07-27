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
 * 升级节点。
 * <p>
 * 对应 YAML 标签 !<escalate>，表示升级到目标流程。
 * 不允许有出边。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EscalateNode extends FlowNode {

    /** 升级前回复内容 */
    private String reply;

    /** 目标流程编码 */
    private String targetFlow;

    /** 升级原因 */
    private String reason;

    /** 升级携带参数 */
    private List<EscalateParam> params;

    @Override
    public FlowNodeType getNodeType() {
        return FlowNodeType.ESCALATE;
    }

    @Override
    public List<ValidationError> validate(ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        String path = context.getCurrentPath();

        // 基本属性校验
        errors.addAll(validateBasicProps(context));

        // targetFlow 必填
        if (targetFlow == null || targetFlow.trim().isEmpty()) {
            errors.add(ValidationError.error(
                    path + ".targetFlow",
                    nodeLabel() + "的targetFlow不能为空"));
        }

        // params 校验：同名参数不允许重复
        if (params != null) {
            Set<String> paramNames = new HashSet<>();
            for (int i = 0; i < params.size(); i++) {
                EscalateParam param = params.get(i);
                if (param == null) {
                    continue;
                }
                String paramName = param.getName();
                if (paramName != null && !paramNames.add(paramName)) {
                    errors.add(ValidationError.error(
                            path + ".params[" + i + "].name",
                            nodeLabel() + "的params中名称 '" + paramName + "' 重复"));
                }
            }
        }

        return errors;
    }

    @Override
    public List<ValidationError> validateEdges(ValidationContext context) {
        List<ValidationError> errors = super.validateEdges(context);

        // escalate 节点不允许有出边
        if (edges != null && !edges.isEmpty()) {
            errors.add(ValidationError.error(
                    context.getCurrentPath() + ".edges",
                    nodeLabel() + "不允许有出边"));
        }

        return errors;
    }

    @Override
    protected void dispatchTo(cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor visitor) {
        visitor.visitEscalateNode(this);
    }

    @Override
    public JSONObject toConfig() {
        JSONObject config = new JSONObject();
        config.put("reply", reply);
        config.put("targetFlow", targetFlow);
        config.put("reason", reason);
        config.put("params", params);
        return config;
    }

    /**
     * 升级参数映射。
     *
     * @author wuyongle
     * @date 2026-05-21
     */
    @Data
    public static class EscalateParam {

        /** 参数名称 */
        private String name;

        /** 参数来源路径 */
        private String from;
    }
}